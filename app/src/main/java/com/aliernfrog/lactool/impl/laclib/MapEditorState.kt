package com.aliernfrog.lactool.impl.laclib

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.aliernfrog.laclib.data.LACMapDownloadableMaterial
import com.aliernfrog.laclib.data.LACMapObject
import com.aliernfrog.laclib.enum.LACMapType
import com.aliernfrog.laclib.map.LACMapEditor

class MapEditorState(
    val editor: LACMapEditor
) {
    private val holoSignPrefix = "Holo Sign:"
    private val initialHoloSignLine = editor.getCurrentContent()
        .lineSequence()
        .firstOrNull { it.startsWith(holoSignPrefix) }

    val hasHoloSign: Boolean = initialHoloSignLine != null

    private var _holoSignCoordinates by mutableStateOf(
        initialHoloSignLine
            ?.removePrefix(holoSignPrefix)
            ?.substringBefore("*")
            ?: ""
    )
    var holoSignCoordinates: String
        get() = _holoSignCoordinates
        set(value) {
            _holoSignCoordinates = value
        }

    private var _holoSignText by mutableStateOf(
        initialHoloSignLine
            ?.substringAfter("*", "")
            ?: ""
    )
    var holoSignText: String
        get() = _holoSignText
        set(value) {
            _holoSignText = value
        }

    fun applyChanges(): String {
        val content = editor.applyChanges()
        if (!hasHoloSign) return content

        val lines = content.split("\\n").toMutableList()
        val holoSignLine = lines.indexOfFirst { it.startsWith(holoSignPrefix) }
        if (holoSignLine != -1) {
            lines[holoSignLine] = "$holoSignPrefix$holoSignCoordinates*$holoSignText"
        }
        return lines.joinToString("\\n")
    }
    private var _serverName by mutableStateOf(editor.serverName)
    var serverName: String?
        get() = _serverName
        set(value) {
            _serverName = value
            editor.serverName = value
        }

    private var _mapType by mutableStateOf(editor.mapType)
    var mapType: LACMapType?
        get() = _mapType
        set(value) {
            _mapType = value
            editor.mapType = value
        }

    private var _aiNavmeshObjects by mutableStateOf(editor.aiNavmeshObjects?.toList())
    var aiNavmeshObjects: List<String>?
        get() = _aiNavmeshObjects
        set(value) {
            _aiNavmeshObjects = value
            editor.aiNavmeshObjects = value?.toMutableList()
        }

    private var _mapRoles by mutableStateOf(editor.mapRoles?.toList())
    var mapRoles: List<String>?
        get() = _mapRoles
        set(value) {
            _mapRoles = value
            editor.mapRoles = value?.toMutableList()
        }

    private var _mapOptions by mutableStateOf(editor.mapOptions.map { MutableMapOption(it) })
    var mapOptions: List<MutableMapOption>
        get() = _mapOptions
        set(value) {
            _mapOptions = value
            editor.mapOptions = value.map { it.toImmutable() }.toMutableList()
        }

    fun pushMapOptionsState() {
        editor.mapOptions = mapOptions.map { it.toImmutable() }.toMutableList()
    }

    private var _replaceableObjects by mutableStateOf(editor.replaceableObjects.toList())
    var replaceableObjects: List<LACMapObject>
        get() = _replaceableObjects
        set(value) {
            _replaceableObjects = value
            editor.replaceableObjects = value.toMutableList()
        }

    private var _downloadableMaterials by mutableStateOf(editor.downloadableMaterials.toList())
    var downloadableMaterials: List<LACMapDownloadableMaterial>
        get() = _downloadableMaterials
        set(value) {
            _downloadableMaterials = value
            editor.downloadableMaterials = value.toMutableList()
        }

    fun replaceOldObjects(): Int {
        val replaced = editor.replaceOldObjects()
        _replaceableObjects = editor.replaceableObjects.toList()
        return replaced
    }

    fun addRole(
        role: String,
        onIllegalChar: (String) -> Unit,
        onSuccess: () -> Unit
    ) {
        editor.addRole(
            role = role,
            onIllegalChar = onIllegalChar,
            onSuccess = onSuccess
        )
        _mapRoles = editor.mapRoles?.toList()
    }

    fun updateRole(oldRole: String, newRole: String): Boolean {
        val roles = editor.mapRoles ?: return false
        val index = roles.indexOf(oldRole)
        if (index == -1) return false
        val updatedRoles = roles.toMutableList()
        updatedRoles[index] = newRole
        mapRoles = updatedRoles
        return true
    }

    fun deleteRole(role: String) {
        editor.deleteRole(role)
        _mapRoles = editor.mapRoles?.toList()
    }

    fun removeDownloadableMaterial(url: String): Int? {
        val removed = editor.removeDownloadableMaterial(url)
        _downloadableMaterials = editor.downloadableMaterials.toList()
        return removed
    }
}