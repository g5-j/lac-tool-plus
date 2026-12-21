package io.github.aliernfrog.pftool_shared.ui.screen.maps

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesomeMosaic
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Deselect
import androidx.compose.material.icons.filled.HideImage
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import io.github.aliernfrog.pftool_shared.data.MapAction
import io.github.aliernfrog.pftool_shared.data.MapsListSegment
import io.github.aliernfrog.pftool_shared.enum.ListSorting
import io.github.aliernfrog.pftool_shared.enum.ListStyle
import io.github.aliernfrog.pftool_shared.impl.DefaultMapActionArguments
import io.github.aliernfrog.pftool_shared.impl.IMapFile
import io.github.aliernfrog.pftool_shared.ui.component.LazyAdaptiveVerticalGrid
import io.github.aliernfrog.pftool_shared.ui.component.maps.GridMapItem
import io.github.aliernfrog.pftool_shared.ui.component.maps.ListMapItem
import io.github.aliernfrog.pftool_shared.ui.sheet.ListViewOptionsSheet
import io.github.aliernfrog.pftool_shared.ui.viewmodel.IMapsListViewModel
import io.github.aliernfrog.pftool_shared.util.PFToolSharedString
import io.github.aliernfrog.pftool_shared.util.manager.base.PFToolBasePreferenceManager
import io.github.aliernfrog.pftool_shared.util.sharedStringResource
import io.github.aliernfrog.shared.ui.component.AppScaffoldNoContentPadding
import io.github.aliernfrog.shared.ui.component.AppTopBar
import io.github.aliernfrog.shared.ui.component.BasicSearchField
import io.github.aliernfrog.shared.ui.component.ErrorWithIcon
import io.github.aliernfrog.shared.ui.component.IconButtonWithTooltip
import io.github.aliernfrog.shared.ui.component.LocalMiuixUiEnabled
import io.github.aliernfrog.shared.ui.component.MiuixInfiniteProgressIndicator
import io.github.aliernfrog.shared.ui.component.MiuixGlassMenuItem
import io.github.aliernfrog.shared.ui.component.MiuixGlassPopupMenu
import io.github.aliernfrog.shared.ui.component.OutlinedSizedButton
import io.github.aliernfrog.shared.ui.component.SEGMENTOR_DEFAULT_ROUNDNESS
import io.github.aliernfrog.shared.ui.component.SEGMENTOR_SMALL_ROUNDNESS
import io.github.aliernfrog.shared.ui.component.SingleChoiceConnectedButtonGroup
import io.github.aliernfrog.shared.ui.component.buildBottomSheetEnabledValues
import io.github.aliernfrog.shared.ui.component.util.BottomSpacer
import io.github.aliernfrog.shared.ui.component.util.LazyGridScrollAccessibilityListener
import io.github.aliernfrog.shared.ui.component.util.LazyListScrollAccessibilityListener
import io.github.aliernfrog.shared.ui.component.verticalSegmentedShape
import io.github.aliernfrog.shared.ui.theme.AppFABPadding
import io.github.aliernfrog.shared.util.manager.BasePreferenceManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.compose.koinViewModel
import kotlin.collections.filter
import top.yukonga.miuix.kmp.preference.CheckboxPreference
import top.yukonga.miuix.kmp.basic.Text as MiuixText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapsListScreen(
    title: String = sharedStringResource(PFToolSharedString::maps),
    mapsListSegments: List<MapsListSegment>,
    mapActions: List<MapAction>,
    selectedMaps: List<IMapFile>,
    listViewOptions: PFToolBasePreferenceManager.ListViewOptionsPreference,
    showThumbnailsInListPref: BasePreferenceManager.Preference<Boolean>,
    showMultiSelectionActions: Boolean = true,
    extraBottomPadding: Dp = 0.dp,
    vm: IMapsListViewModel = koinViewModel(),
    settingsButton: (@Composable () -> Unit)? = null,
    onToggleMapSelectionRequest: (List<IMapFile>) -> Unit,
    onClearMapSelectionRequest: () -> Unit,
    onBackClick: (() -> Unit)?,
    onMapPick: (Any) -> Unit
) {
    val onToggleMapSelectionRequest: (IMapFile) -> Unit = {
        onToggleMapSelectionRequest(listOf(it))
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val hazeState = rememberHazeState()

    val listViewOptionsSheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = buildBottomSheetEnabledValues(skipPartiallyExpanded = true)
    )
    val pagerState = rememberPagerState {
        mapsListSegments.size
    }
    val currentlyShownSegment = mapsListSegments.getOrNull(pagerState.currentPage)
    val sharedMaps = vm.sharedMaps.collectAsStateWithLifecycle().value
    val isLoading = vm.isLoading.collectAsStateWithLifecycle().value
    val isMultiSelecting = selectedMaps.isNotEmpty()
    val listStylePref = listViewOptions.styleGroup.getCurrent()
    val gridMaxLineSpanPref = listViewOptions.gridMaxLineSpanGroup.getCurrent()
    val listStyle = ListStyle.entries[listStylePref.value]
    var multiSelectionDropdownShown by remember { mutableStateOf(false) }
    var multiSelectionAnchorBounds by remember { mutableStateOf(Rect.Zero) }
    var areAllShownMapsSelected by remember { mutableStateOf(false) }
    var showFABLabel by remember { mutableStateOf(true) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            vm.reloadMaps(context)
        }
    }

    LaunchedEffect(sharedMaps, mapsListSegments.size) {
        if (vm.scrolledToShared || sharedMaps.isEmpty()) return@LaunchedEffect
        val sharedMapsPage = mapsListSegments.indexOfFirst {
            it.label === PFToolSharedString::mapsListSegmentShared
        }
        pagerState.scrollToPage(sharedMapsPage)
        vm.scrolledToShared = true
    }

    if (isMultiSelecting) LaunchedEffect(
        pagerState.currentPage,
        selectedMaps.size
    ) {
        currentlyShownSegment?.let { segment ->
            val maps = vm.getMapsForSegment(segment)
            areAllShownMapsSelected = selectedMaps.containsAll(maps)
        }
    }

    BackHandler(
        enabled = isMultiSelecting || onBackClick != null
    ) {
        if (isMultiSelecting) onClearMapSelectionRequest()
        else onBackClick?.invoke()
    }

    ListViewOptionsSheet(
        sheetState = listViewOptionsSheetState,
        listViewOptionsPreference = listViewOptions,
        extraStyleOptions = {
            if (LocalMiuixUiEnabled.current) {
                CheckboxPreference(
                    title = sharedStringResource(PFToolSharedString::mapsListShowThumbnails),
                    checked = showThumbnailsInListPref.value,
                    onCheckedChange = { showThumbnailsInListPref.value = it },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            } else {
                ToggleButton(
                    checked = showThumbnailsInListPref.value,
                    onCheckedChange = { showThumbnailsInListPref.value = it },
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Crossfade(showThumbnailsInListPref.value) { shown ->
                        Icon(
                            imageVector = if (shown) Icons.Default.Image else Icons.Default.HideImage,
                            contentDescription = null,
                            modifier = Modifier.size(ToggleButtonDefaults.IconSize)
                        )
                    }
                    Spacer(Modifier.width(ToggleButtonDefaults.IconSpacing))
                    Text(sharedStringResource(PFToolSharedString::mapsListShowThumbnails))
                }
            }
        }
    )

    AppScaffoldNoContentPadding(
        topBar = { scrollBehavior ->
            AnimatedContent(targetState = isMultiSelecting) { multiSelecting ->
                AppTopBar(
                    title = if (!multiSelecting) title
                    else sharedStringResource(PFToolSharedString::mapsListMultiSelection)
                        .replace("{COUNT}", selectedMaps.size.toString()),
                    hazeState = hazeState,
                    scrollBehavior = scrollBehavior,
                    navigationIcon = if (multiSelecting) Icons.Default.Close else Icons.AutoMirrored.Rounded.ArrowBack,
                    onNavigationClick = if (multiSelecting) { {
                        onClearMapSelectionRequest()
                    } } else onBackClick,
                    actions = {
                        if (multiSelecting) {
                            IconButtonWithTooltip(
                                icon = rememberVectorPainter(
                                    if (areAllShownMapsSelected) Icons.Default.Deselect else Icons.Default.SelectAll
                                ),
                                contentDescription = sharedStringResource(
                                    if (areAllShownMapsSelected) PFToolSharedString::actionSelectDeselectAll
                                    else PFToolSharedString::actionSelectSelectAll
                                ),
                                tooltipPositioning = TooltipAnchorPosition.Below,
                                onClick = {
                                    currentlyShownSegment?.let { segment ->
                                        val maps = vm.getMapsForSegment(segment)
                                        if (areAllShownMapsSelected) onToggleMapSelectionRequest(maps)
                                        else onToggleMapSelectionRequest(
                                            maps.filter { !selectedMaps.contains(it) }
                                        )
                                    }
                                }
                            )
                            if (showMultiSelectionActions) Box(
                                modifier = Modifier.onGloballyPositioned {
                                    multiSelectionAnchorBounds = it.boundsInWindow()
                                }
                            ) {
                                IconButtonWithTooltip(
                                    icon = rememberVectorPainter(Icons.Default.MoreVert),
                                    contentDescription = sharedStringResource(PFToolSharedString::actionMore),
                                    tooltipPositioning = TooltipAnchorPosition.Below,
                                    onClick = { multiSelectionDropdownShown = true }
                                )
                                MultiSelectionDropdown(
                                    expanded = multiSelectionDropdownShown,
                                    anchorBounds = multiSelectionAnchorBounds,
                                    maps = selectedMaps,
                                    actions = mapActions.filter { action ->
                                        action.availableForMultiSelection && !selectedMaps.any { map ->
                                            !action.availableFor(map)
                                        }
                                    },
                                    onDismissRequest = { clearSelection ->
                                        multiSelectionDropdownShown = false
                                        if (clearSelection) onClearMapSelectionRequest()
                                    }
                                )
                            }
                        } else {
                            Crossfade(isLoading) { showLoading ->
                                if (showLoading) {
                                    if (LocalMiuixUiEnabled.current) MiuixInfiniteProgressIndicator(
                                        modifier = Modifier.size(48.dp).padding(8.dp)
                                    ) else CircularProgressIndicator(
                                        modifier = Modifier.size(48.dp).padding(8.dp)
                                    )
                                }
                                else IconButtonWithTooltip(
                                    icon = rememberVectorPainter(Icons.Default.Refresh),
                                    contentDescription = sharedStringResource(PFToolSharedString::mapsListReload),
                                    tooltipPositioning = TooltipAnchorPosition.Below,
                                    onClick = {
                                        vm.reloadMaps(context)
                                    }
                                )
                            }
                            settingsButton?.invoke()
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        @Composable
        fun SegmentSummary(
            segment: MapsListSegment,
            shownMaps: List<IMapFile>,
            modifier: Modifier = Modifier
        ) {
            SegmentSummary(
                isLoadingMaps = isLoading,
                isSearching = searchQuery.isNotEmpty(),
                currentSegment = segment,
                shownMapCount = shownMaps.size,
                modifier = modifier,
                onShowListOptionsRequest = { scope.launch {
                    listViewOptionsSheetState.show()
                } }
            )
        }

        @Composable
        fun MapItem(map: IMapFile, isGrid: Boolean, modifier: Modifier = Modifier) {
            val selected = if (isMultiSelecting) selectedMaps.any {
                it.path == map.path
            } else null

            fun toggleSelection() {
                onToggleMapSelectionRequest(map)
            }

            val scale by animateFloatAsState(
                if (selected == true) 0.95f else 1f
            )
            val roundness by animateDpAsState(
                if (selected == true) SEGMENTOR_DEFAULT_ROUNDNESS else SEGMENTOR_SMALL_ROUNDNESS
            )

            if (isGrid) GridMapItem(
                map = map,
                selected = selected,
                showMapThumbnail = showThumbnailsInListPref.value,
                onSelectedChange = { toggleSelection() },
                onLongClick = { toggleSelection() },
                aspectRatio = 1f,
                modifier = modifier
                    .scale(scale)
                    .clip(RoundedCornerShape(roundness))
            ) {
                if (isMultiSelecting) toggleSelection()
                else onMapPick(map)
            }
            else ListMapItem(
                map = map,
                selected = selected,
                showMapThumbnail = showThumbnailsInListPref.value,
                onSelectedChange = { toggleSelection() },
                onLongClick = { toggleSelection() },
                modifier = modifier.scale(scale).clip(RoundedCornerShape(roundness))
            ) {
                if (isMultiSelecting) toggleSelection()
                else onMapPick(map)
            }
        }

        @Composable
        fun Footer() {
            BottomSpacer(Modifier.padding(top = AppFABPadding + extraBottomPadding))
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState)
                .padding(paddingValues)
        ) {
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val segment = mapsListSegments[page]
                val segmentMaps = vm.getMapsForSegment(segment)
                val sorting = listViewOptions.sorting.value
                val sortingReversed = listViewOptions.sortingReversed.value
                val mapsToShow = remember(
                    segmentMaps,
                    searchQuery,
                    sorting,
                    sortingReversed
                ) {
                    segmentMaps
                        .filter { it.name.contains(searchQuery, ignoreCase = true) }
                        .sortedWith { m1, m2 ->
                            ListSorting.entries[sorting].comparator.compare(m1.file, m2.file)
                        }
                        .let {
                            if (sortingReversed) it.reversed() else it
                        }
                }

                val lazyListState = rememberLazyListState()
                val lazyGridState = rememberLazyGridState()

                LazyListScrollAccessibilityListener(
                    lazyListState = lazyListState,
                    onShowLabelsStateChange = { showFABLabel = it }
                )

                LazyGridScrollAccessibilityListener(
                    lazyGridState = lazyGridState,
                    onShowLabelsStateChange = { showFABLabel = it }
                )

                AnimatedContent(
                    targetState = listStyle,
                    modifier = Modifier.fillMaxSize()
                ) { style ->
                    when (style) {
                        ListStyle.LIST -> LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            state = lazyListState
                        ) {
                            item(key = "maps-search") {
                                Search(
                                    searchQuery = searchQuery,
                                    onSearchQueryChange = { searchQuery = it },
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                            }

                            item(key = "maps-segments") {
                                SingleChoiceConnectedButtonGroup(
                                    choices = mapsListSegments.map {
                                        sharedStringResource(it.label)
                                    },
                                    selectedIndex = pagerState.currentPage,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp)
                                ) { selectedPage ->
                                    scope.launch {
                                        pagerState.animateScrollToPage(
                                            selectedPage,
                                            animationSpec = tween(300)
                                        )
                                    }
                                }
                            }

                            item(key = "maps-summary") {
                                SegmentSummary(
                                    segment = segment,
                                    shownMaps = mapsToShow,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                            }

                            itemsIndexed(
                                mapsToShow,
                                key = { _, map -> map.path }
                            ) { index, map ->
                                MapItem(
                                    map = map,
                                    isGrid = false,
                                    modifier = Modifier
                                        .padding(horizontal = 12.dp)
                                        .verticalSegmentedShape(
                                            index = index,
                                            totalSize = mapsToShow.size,
                                            spacing = 4.dp,
                                            containerColor = Color.Transparent
                                        )
                                )
                            }

                            item(key = "maps-footer") {
                                Footer()
                            }
                        }

                        ListStyle.GRID -> LazyAdaptiveVerticalGrid(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp),
                            state = lazyGridState,
                            maxLineSpan = gridMaxLineSpanPref.value
                        ) { maxLineSpan: Int ->
                            item(
                                key = "maps-search",
                                span = { GridItemSpan(maxLineSpan) }
                            ) {
                                Search(
                                    searchQuery = searchQuery,
                                    onSearchQueryChange = { searchQuery = it },
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                            }

                            item(
                                key = "maps-segments",
                                span = { GridItemSpan(maxLineSpan) }
                            ) {
                                SingleChoiceConnectedButtonGroup(
                                    choices = mapsListSegments.map {
                                        sharedStringResource(it.label)
                                    },
                                    selectedIndex = pagerState.currentPage,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 2.dp)
                                ) { selectedPage ->
                                    scope.launch {
                                        pagerState.animateScrollToPage(
                                            selectedPage,
                                            animationSpec = tween(300)
                                        )
                                    }
                                }
                            }

                            item(
                                key = "maps-summary",
                                span = { GridItemSpan(maxLineSpan) }
                            ) {
                                SegmentSummary(
                                    segment = segment,
                                    shownMaps = mapsToShow,
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                            }

                            items(mapsToShow, key = { map -> map.path }) { map ->
                                MapItem(
                                    map = map,
                                    isGrid = true,
                                    modifier = Modifier.padding(2.dp)
                                )
                            }

                            item(
                                key = "maps-footer",
                                span = { GridItemSpan(maxLineSpan) }
                            ) {
                                Footer()
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SegmentSummary(
    isLoadingMaps: Boolean,
    isSearching: Boolean,
    currentSegment: MapsListSegment,
    shownMapCount: Int,
    onShowListOptionsRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        AnimatedContent(shownMapCount == 0) { isEmpty ->
            if (isEmpty) {
                if (isLoadingMaps) Box(Modifier.fillMaxSize()) {
                    if (LocalMiuixUiEnabled.current) {
                        MiuixInfiniteProgressIndicator(
                            modifier = Modifier.align(Alignment.Center).padding(vertical = 24.dp),
                            size = 32.dp
                        )
                    } else {
                        ContainedLoadingIndicator(
                            modifier = Modifier.align(Alignment.Center).padding(vertical = 24.dp)
                        )
                    }
                }
                else AnimatedContent(isSearching) { searching ->
                    ErrorWithIcon(
                        description = sharedStringResource(
                            if (searching) PFToolSharedString::mapsListSearchNoMatches else currentSegment.noMapsText
                        ),
                        icon = rememberVectorPainter(
                            if (searching) Icons.Rounded.SearchOff else Icons.Rounded.LocationOff
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else Row(
                modifier = Modifier.padding(
                    horizontal = 6.dp, vertical = 4.dp
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val countLabel = sharedStringResource(PFToolSharedString::mapsListCount)
                    .replace("{COUNT}", shownMapCount.toString())
                if (LocalMiuixUiEnabled.current) {
                    MiuixText(
                        text = countLabel,
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    )
                } else {
                    Text(
                        text = countLabel,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    )
                }

                OutlinedSizedButton(
                    onClick = onShowListOptionsRequest,
                    size = ButtonDefaults.ExtraSmallContainerHeight
                ) { textStyle, iconSpacing, iconSize ->
                    Icon(
                        imageVector = Icons.Default.AutoAwesomeMosaic,
                        contentDescription = null,
                        modifier = Modifier.size(iconSize)
                    )
                    Spacer(Modifier.width(iconSpacing))
                    if (LocalMiuixUiEnabled.current) {
                        MiuixText(text = sharedStringResource(PFToolSharedString::listStyle))
                    } else {
                        Text(
                            text = sharedStringResource(PFToolSharedString::listStyle),
                            style = textStyle
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Search(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BasicSearchField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null
            )
        },
        trailingIcon = {
            AnimatedVisibility(
                visible = searchQuery.isNotEmpty(),
                enter = slideInHorizontally { it } + scaleIn() + fadeIn(),
                exit = slideOutHorizontally { it } + scaleOut() + fadeOut()
            ) {
                IconButtonWithTooltip(
                    icon = rememberVectorPainter(Icons.Default.Clear),
                    contentDescription = sharedStringResource(PFToolSharedString::mapsListSearchClear),
                    onClick = { onSearchQueryChange("") }
                )
            }
        },
        placeholder = {
            Text(sharedStringResource(PFToolSharedString::mapsListSearch))
        },
        miuixLabel = sharedStringResource(PFToolSharedString::mapsListSearch)
    )
}

@Composable
private fun MultiSelectionDropdown(
    expanded: Boolean,
    anchorBounds: Rect,
    maps: List<IMapFile>,
    actions: List<MapAction>,
    onDismissRequest: (clearSelection: Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    if (maps.isEmpty()) return

    if (LocalMiuixUiEnabled.current) {
        Box(modifier = Modifier.fillMaxSize()) {
            MiuixGlassPopupMenu(
                show = expanded,
                anchorBounds = anchorBounds,
                items = actions.map { action ->
                MiuixGlassMenuItem(
                    text = context.getString(action.shortLabel),
                    summary = null,
                    onClick = {
                        scope.launch {
                            action.execute(context, maps.toList(), DefaultMapActionArguments())
                            onDismissRequest(true)
                        }
                    }
                )
            },
                onDismissRequest = { onDismissRequest(false) }
            )
        }
    } else {
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { onDismissRequest(false) }
        ) {
            actions.forEach { action ->
                DropdownMenuItem(
                    text = { Text(stringResource(action.shortLabel)) },
                    leadingIcon = {
                        Icon(imageVector = action.icon, contentDescription = null)
                    },
                    colors = if (action.destructive) MenuDefaults.itemColors(
                        textColor = MaterialTheme.colorScheme.error,
                        leadingIconColor = MaterialTheme.colorScheme.error
                    ) else MenuDefaults.itemColors(),
                    onClick = {
                        scope.launch {
                            onDismissRequest(false)
                            action.execute(context, maps.toList(), DefaultMapActionArguments())
                            onDismissRequest(true)
                        }
                    }
                )
            }
        }
    }
}