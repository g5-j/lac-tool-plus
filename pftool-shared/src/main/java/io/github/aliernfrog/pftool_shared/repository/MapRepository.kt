package io.github.aliernfrog.pftool_shared.repository

import android.content.Context
import io.github.aliernfrog.pftool_shared.impl.FileWrapper
import io.github.aliernfrog.pftool_shared.impl.IMapFile
import io.github.aliernfrog.shared.util.manager.BasePreferenceManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class MapRepository(
    private val importedMapsFinder: MapFileFinder,
    private val exportedMapsFinder: MapFileFinder,
    private val getFileAsMapFile: suspend (FileWrapper, Context) -> IMapFile,
    private val fileRepository: FileRepository
) {
    private val _importedMaps = MutableStateFlow(listOf<IMapFile>())
    val importedMaps = _importedMaps.asStateFlow()
    private val _exportedMaps = MutableStateFlow(listOf<IMapFile>())
    val exportedMaps = _exportedMaps.asStateFlow()
    private val _sharedMaps = MutableStateFlow(listOf<IMapFile>())
    val sharedMaps = _sharedMaps.asStateFlow()
    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()
    private val reloadMutex = Mutex()

    fun getImportedMapsFile(context: Context): FileWrapper? =
        fileRepository.getFile(importedMapsFinder.pathPref().value, context)

    fun getExportedMapsFile(context: Context): FileWrapper? =
        fileRepository.getFile(exportedMapsFinder.pathPref().value, context)

    suspend fun reloadMaps(context: Context) = reloadMutex.withLock {
        withContext(Dispatchers.IO) {
            _isLoading.value = true
            try {
                reloadSegment(importedMapsFinder, _importedMaps, context)
                reloadSegment(exportedMapsFinder, _exportedMaps, context)
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun reloadSegment(
        finder: MapFileFinder,
        state: MutableStateFlow<List<IMapFile>>,
        context: Context
    ) {
        val directory = fileRepository.getFile(finder.pathPref().value, context)
        if (directory == null) {
            state.value = emptyList()
            return
        }

        val previousByPath = state.value.associateBy { it.path }
        val refreshed = mutableListOf<IMapFile>()

        for (file in directory.listFiles()) {
            if (!finder.isMapFile(file)) continue

            val previous = previousByPath[file.path]
            val mapFile = if (
                previous != null &&
                previous.size == file.size &&
                previous.lastModified == file.lastModified
            ) {
                previous
            } else {
                getFileAsMapFile(file, context)
            }
            refreshed.add(mapFile)
        }

        state.value = refreshed
    }

    fun setSharedMaps(maps: List<IMapFile>) {
        _sharedMaps.value = maps
    }
}

data class MapFileFinder(
    val pathPref: () -> BasePreferenceManager.Preference<String>,
    val isMapFile: (FileWrapper) -> Boolean
)
