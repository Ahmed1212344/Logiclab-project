package com.legendAhmed.logiclab.ui.viewmodel

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.legendAhmed.logiclab.core.model.CopiedGroup
import com.legendAhmed.logiclab.core.model.parseCopiedGroup
import com.legendAhmed.logiclab.core.model.serializeCopiedGroup
import java.math.BigInteger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class EditorUiState(
    val permVersion: Int = 0,
    val tool: String = "move",
    val running: Boolean = true,
    val showPalette: Boolean = false,
    val selectedIds: Set<Int> = emptySet(),
    val hasViewportInitialized: Boolean = false,
    val panX: Float = 0f,
    val panY: Float = 0f,
    val zoom: Float = 1f,
    val fitted: Boolean = false,
    val copiedGroup: CopiedGroup? = null,
    val pasteCascadeCount: Int = 0,
    val tableOpen: Boolean = false,
    val tablePageStr: String = "0",
    val labelTargetNodeId: Int? = null,
    val askName: Boolean = false,
    val pendingSaveName: String = "",
    val showSettings: Boolean = false,
    val showAvatarPicker: Boolean = false,
    val showOrgPanel: Boolean = false,
    val showSwitchUser: Boolean = false,
    val showTerms: Boolean = false,
    val showCredits: Boolean = false,
    val showShareMenu: Boolean = false,
    val showImportDialog: Boolean = false,
    val exportKey: String? = null,
    val boundSessionId: Long = -1L,
    val headerExpandedPortrait: Boolean = true,
    val headerExpandedLandscape: Boolean = false
) {
    val pan: Offset get() = Offset(panX, panY)
    val tablePage: BigInteger get() = tablePageStr.toBigIntegerOrNull() ?: BigInteger.ZERO
    fun isHeaderVisible(isLandscape: Boolean): Boolean =
        if (isLandscape) headerExpandedLandscape else headerExpandedPortrait
}

class EditorViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    companion object {
        private const val K_TOOL = "ed_tool"
        private const val K_RUNNING = "ed_running"
        private const val K_SHOW_PALETTE = "ed_show_palette"
        private const val K_SELECTED_IDS = "ed_selected_ids"
        private const val K_HAS_VIEWPORT = "ed_has_viewport"
        private const val K_PAN_X = "ed_pan_x"
        private const val K_PAN_Y = "ed_pan_y"
        private const val K_ZOOM = "ed_zoom"
        private const val K_FITTED = "ed_fitted"
        private const val K_COPIED_JSON = "ed_copied_json"
        private const val K_PASTE_CASCADE = "ed_paste_cascade"
        private const val K_TABLE_OPEN = "ed_table_open"
        private const val K_TABLE_PAGE = "ed_table_page"
        private const val K_LABEL_TARGET = "ed_label_target"
        private const val K_ASK_NAME = "ed_ask_name"
        private const val K_PENDING_SAVE_NAME = "ed_pending_save_name"
        private const val K_SHOW_SETTINGS = "ed_show_settings"
        private const val K_SHOW_AVATAR = "ed_show_avatar"
        private const val K_SHOW_ORG = "ed_show_org"
        private const val K_SHOW_SWITCH = "ed_show_switch"
        private const val K_SHOW_TERMS = "ed_show_terms"
        private const val K_SHOW_CREDITS = "ed_show_credits"
        private const val K_SHOW_SHARE = "ed_show_share"
        private const val K_SHOW_IMPORT = "ed_show_import"
        private const val K_EXPORT_KEY = "ed_export_key"
        private const val K_BOUND_SESSION_ID = "ed_bound_session_id"
        private const val K_HEADER_PORTRAIT = "ed_header_portrait"
        private const val K_HEADER_LANDSCAPE = "ed_header_landscape"
    }

    private val _uiState = MutableStateFlow(
        EditorUiState(
            tool = savedStateHandle.get<String>(K_TOOL) ?: "move",
            running = savedStateHandle.get<Boolean>(K_RUNNING) ?: true,
            showPalette = savedStateHandle.get<Boolean>(K_SHOW_PALETTE) ?: false,
            selectedIds = savedStateHandle.get<IntArray>(K_SELECTED_IDS)?.toSet() ?: emptySet(),
            hasViewportInitialized = savedStateHandle.get<Boolean>(K_HAS_VIEWPORT) ?: false,
            panX = savedStateHandle.get<Float>(K_PAN_X) ?: 0f,
            panY = savedStateHandle.get<Float>(K_PAN_Y) ?: 0f,
            zoom = savedStateHandle.get<Float>(K_ZOOM) ?: 1f,
            fitted = savedStateHandle.get<Boolean>(K_FITTED) ?: false,
            copiedGroup = parseCopiedGroup(savedStateHandle.get<String>(K_COPIED_JSON)),
            pasteCascadeCount = savedStateHandle.get<Int>(K_PASTE_CASCADE) ?: 0,
            tableOpen = savedStateHandle.get<Boolean>(K_TABLE_OPEN) ?: false,
            tablePageStr = savedStateHandle.get<String>(K_TABLE_PAGE) ?: "0",
            labelTargetNodeId = savedStateHandle.get<Int>(K_LABEL_TARGET)?.takeIf { it >= 0 },
            askName = savedStateHandle.get<Boolean>(K_ASK_NAME) ?: false,
            pendingSaveName = savedStateHandle.get<String>(K_PENDING_SAVE_NAME) ?: "",
            showSettings = savedStateHandle.get<Boolean>(K_SHOW_SETTINGS) ?: false,
            showAvatarPicker = savedStateHandle.get<Boolean>(K_SHOW_AVATAR) ?: false,
            showOrgPanel = savedStateHandle.get<Boolean>(K_SHOW_ORG) ?: false,
            showSwitchUser = savedStateHandle.get<Boolean>(K_SHOW_SWITCH) ?: false,
            showTerms = savedStateHandle.get<Boolean>(K_SHOW_TERMS) ?: false,
            showCredits = savedStateHandle.get<Boolean>(K_SHOW_CREDITS) ?: false,
            showShareMenu = savedStateHandle.get<Boolean>(K_SHOW_SHARE) ?: false,
            showImportDialog = savedStateHandle.get<Boolean>(K_SHOW_IMPORT) ?: false,
            exportKey = savedStateHandle.get<String>(K_EXPORT_KEY),
            boundSessionId = savedStateHandle.get<Long>(K_BOUND_SESSION_ID) ?: -1L,
            headerExpandedPortrait = savedStateHandle.get<Boolean>(K_HEADER_PORTRAIT) ?: true,
            headerExpandedLandscape = savedStateHandle.get<Boolean>(K_HEADER_LANDSCAPE) ?: false
        )
    )
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    fun bumpPermVersion() {
        _uiState.update { it.copy(permVersion = it.permVersion + 1) }
    }

    fun setTool(tool: String) {
        savedStateHandle[K_TOOL] = tool
        _uiState.update { it.copy(tool = tool) }
    }

    fun toggleRunning() {
        val next = !_uiState.value.running
        savedStateHandle[K_RUNNING] = next
        _uiState.update { it.copy(running = next) }
    }

    fun setShowPalette(show: Boolean) {
        savedStateHandle[K_SHOW_PALETTE] = show
        _uiState.update { it.copy(showPalette = show) }
    }

    fun setSelectedIds(ids: Set<Int>) {
        savedStateHandle[K_SELECTED_IDS] = ids.toIntArray()
        _uiState.update { it.copy(selectedIds = ids) }
    }

    fun ensureDefaultPan(density: Float) {
        if (!_uiState.value.hasViewportInitialized) {
            val px = 24f * density
            val py = 24f * density
            savedStateHandle[K_HAS_VIEWPORT] = true
            savedStateHandle[K_PAN_X] = px
            savedStateHandle[K_PAN_Y] = py
            _uiState.update {
                it.copy(hasViewportInitialized = true, panX = px, panY = py)
            }
        }
    }

    fun updateViewport(pan: Offset, zoom: Float, fitted: Boolean = _uiState.value.fitted) {
        savedStateHandle[K_HAS_VIEWPORT] = true
        savedStateHandle[K_PAN_X] = pan.x
        savedStateHandle[K_PAN_Y] = pan.y
        savedStateHandle[K_ZOOM] = zoom
        savedStateHandle[K_FITTED] = fitted
        _uiState.update {
            it.copy(
                hasViewportInitialized = true,
                panX = pan.x,
                panY = pan.y,
                zoom = zoom,
                fitted = fitted
            )
        }
    }

    fun setPan(pan: Offset) {
        updateViewport(pan, _uiState.value.zoom, _uiState.value.fitted)
    }

    fun resetViewportForNewCircuit(sessionId: Long = _uiState.value.boundSessionId) {
        savedStateHandle[K_BOUND_SESSION_ID] = sessionId
        savedStateHandle[K_HAS_VIEWPORT] = false
        savedStateHandle[K_FITTED] = false
        savedStateHandle[K_ZOOM] = 1f
        savedStateHandle[K_PAN_X] = 0f
        savedStateHandle[K_PAN_Y] = 0f
        savedStateHandle[K_SELECTED_IDS] = intArrayOf()
        savedStateHandle[K_TOOL] = "move"
        savedStateHandle[K_TABLE_OPEN] = false
        savedStateHandle[K_SHOW_PALETTE] = false
        savedStateHandle[K_LABEL_TARGET] = -1
        savedStateHandle[K_ASK_NAME] = false
        savedStateHandle[K_HEADER_PORTRAIT] = true
        savedStateHandle[K_HEADER_LANDSCAPE] = false
        _uiState.update {
            it.copy(
                boundSessionId = sessionId,
                hasViewportInitialized = false,
                fitted = false,
                zoom = 1f,
                panX = 0f,
                panY = 0f,
                selectedIds = emptySet(),
                tool = "move",
                tableOpen = false,
                showPalette = false,
                labelTargetNodeId = null,
                askName = false,
                headerExpandedPortrait = true,
                headerExpandedLandscape = false
            )
        }
    }

    fun ensureSessionBound(sessionId: Long) {
        if (_uiState.value.boundSessionId != sessionId) {
            resetViewportForNewCircuit(sessionId)
        }
    }

    fun toggleHeaderVisibility(isLandscape: Boolean) {
        if (isLandscape) {
            val next = !_uiState.value.headerExpandedLandscape
            savedStateHandle[K_HEADER_LANDSCAPE] = next
            _uiState.update { it.copy(headerExpandedLandscape = next) }
        } else {
            val next = !_uiState.value.headerExpandedPortrait
            savedStateHandle[K_HEADER_PORTRAIT] = next
            _uiState.update { it.copy(headerExpandedPortrait = next) }
        }
    }

    fun setCopiedGroup(group: CopiedGroup?, cascadeCount: Int = 0) {
        savedStateHandle[K_COPIED_JSON] = group?.let(::serializeCopiedGroup)
        savedStateHandle[K_PASTE_CASCADE] = cascadeCount
        _uiState.update { it.copy(copiedGroup = group, pasteCascadeCount = cascadeCount) }
    }

    fun restoreCopiedGroupJsonIfEmpty(rawJson: String?) {
        if (_uiState.value.copiedGroup != null || rawJson.isNullOrBlank()) return
        val parsed = parseCopiedGroup(rawJson) ?: return
        savedStateHandle[K_COPIED_JSON] = rawJson
        _uiState.update { it.copy(copiedGroup = parsed) }
    }

    fun incrementPasteCascade() {
        val next = _uiState.value.pasteCascadeCount + 1
        savedStateHandle[K_PASTE_CASCADE] = next
        _uiState.update { it.copy(pasteCascadeCount = next) }
    }

    fun serializedCopiedGroupOrNull(): String? =
        _uiState.value.copiedGroup?.let(::serializeCopiedGroup)

    fun setTruthTable(open: Boolean, page: BigInteger = BigInteger.ZERO) {
        val pStr = page.toString()
        savedStateHandle[K_TABLE_OPEN] = open
        savedStateHandle[K_TABLE_PAGE] = pStr
        _uiState.update { it.copy(tableOpen = open, tablePageStr = pStr) }
    }

    fun setLabelTargetNodeId(nodeId: Int?) {
        savedStateHandle[K_LABEL_TARGET] = nodeId ?: -1
        _uiState.update { it.copy(labelTargetNodeId = nodeId) }
    }

    fun setAskName(ask: Boolean) {
        savedStateHandle[K_ASK_NAME] = ask
        _uiState.update { it.copy(askName = ask) }
    }

    fun setPendingSaveName(name: String) {
        savedStateHandle[K_PENDING_SAVE_NAME] = name
        _uiState.update { it.copy(pendingSaveName = name) }
    }

    fun setShowSettings(show: Boolean) {
        savedStateHandle[K_SHOW_SETTINGS] = show
        _uiState.update { it.copy(showSettings = show) }
    }

    fun setShowAvatarPicker(show: Boolean) {
        savedStateHandle[K_SHOW_AVATAR] = show
        _uiState.update { it.copy(showAvatarPicker = show) }
    }

    fun setShowOrgPanel(show: Boolean) {
        savedStateHandle[K_SHOW_ORG] = show
        _uiState.update { it.copy(showOrgPanel = show) }
    }

    fun setShowSwitchUser(show: Boolean) {
        savedStateHandle[K_SHOW_SWITCH] = show
        _uiState.update { it.copy(showSwitchUser = show) }
    }

    fun setShowTerms(show: Boolean) {
        savedStateHandle[K_SHOW_TERMS] = show
        _uiState.update { it.copy(showTerms = show) }
    }

    fun setShowCredits(show: Boolean) {
        savedStateHandle[K_SHOW_CREDITS] = show
        _uiState.update { it.copy(showCredits = show) }
    }

    fun setShowShareMenu(show: Boolean) {
        savedStateHandle[K_SHOW_SHARE] = show
        _uiState.update { it.copy(showShareMenu = show) }
    }

    fun setShowImportDialog(show: Boolean) {
        savedStateHandle[K_SHOW_IMPORT] = show
        _uiState.update { it.copy(showImportDialog = show) }
    }

    fun setExportKey(key: String?) {
        savedStateHandle[K_EXPORT_KEY] = key
        _uiState.update { it.copy(exportKey = key) }
    }
}
