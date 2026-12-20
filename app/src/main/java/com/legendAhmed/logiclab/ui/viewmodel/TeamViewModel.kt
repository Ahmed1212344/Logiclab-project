package com.legendAhmed.logiclab.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class TeamUiState(
    val teamVersion: Int = 0,
    val selectedTeamId: String? = null,
    val showJoinDialog: Boolean = false,
    val showCreateDialog: Boolean = false,
    val showSearchDialog: Boolean = false,
    val prefillJoinTeamName: String? = null,
    val detailSubTab: Int = 0,
    val msgText: String = "",
    val chatVersion: Int = 0,
    val showKeyDialog: Boolean = false,
    val showRolesDialog: Boolean = false,
    val showLeaveConfirm: Boolean = false,
    val moderationTarget: String? = null,
    val showAttachMenu: Boolean = false,
    val previewImageMsgId: String? = null,
    val pendingCameraFilePath: String? = null
)

class TeamViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    companion object {
        private const val K_SELECTED_TEAM_ID = "team_selected_id"
        private const val K_SHOW_JOIN = "team_show_join"
        private const val K_SHOW_CREATE = "team_show_create"
        private const val K_SHOW_SEARCH = "team_show_search"
        private const val K_PREFILL_JOIN = "team_prefill_join"
        private const val K_DETAIL_TAB = "team_detail_tab"
        private const val K_MSG_TEXT = "team_msg_text"
        private const val K_SHOW_KEY = "team_show_key"
        private const val K_SHOW_ROLES = "team_show_roles"
        private const val K_SHOW_LEAVE = "team_show_leave"
        private const val K_MOD_TARGET = "team_mod_target"
        private const val K_SHOW_ATTACH = "team_show_attach"
        private const val K_PREVIEW_MSG_ID = "team_preview_msg_id"
        private const val K_PENDING_CAM_PATH = "team_pending_cam_path"
    }

    private val _uiState = MutableStateFlow(
        TeamUiState(
            selectedTeamId = savedStateHandle.get<String>(K_SELECTED_TEAM_ID),
            showJoinDialog = savedStateHandle.get<Boolean>(K_SHOW_JOIN) ?: false,
            showCreateDialog = savedStateHandle.get<Boolean>(K_SHOW_CREATE) ?: false,
            showSearchDialog = savedStateHandle.get<Boolean>(K_SHOW_SEARCH) ?: false,
            prefillJoinTeamName = savedStateHandle.get<String>(K_PREFILL_JOIN),
            detailSubTab = savedStateHandle.get<Int>(K_DETAIL_TAB) ?: 0,
            msgText = savedStateHandle.get<String>(K_MSG_TEXT) ?: "",
            showKeyDialog = savedStateHandle.get<Boolean>(K_SHOW_KEY) ?: false,
            showRolesDialog = savedStateHandle.get<Boolean>(K_SHOW_ROLES) ?: false,
            showLeaveConfirm = savedStateHandle.get<Boolean>(K_SHOW_LEAVE) ?: false,
            moderationTarget = savedStateHandle.get<String>(K_MOD_TARGET),
            showAttachMenu = savedStateHandle.get<Boolean>(K_SHOW_ATTACH) ?: false,
            previewImageMsgId = savedStateHandle.get<String>(K_PREVIEW_MSG_ID),
            pendingCameraFilePath = savedStateHandle.get<String>(K_PENDING_CAM_PATH)
        )
    )
    val uiState: StateFlow<TeamUiState> = _uiState.asStateFlow()

    fun bumpTeamVersion() {
        _uiState.update { it.copy(teamVersion = it.teamVersion + 1) }
    }

    fun bumpChatVersion() {
        _uiState.update { it.copy(chatVersion = it.chatVersion + 1) }
    }

    fun selectTeam(teamId: String?) {
        val changed = teamId != _uiState.value.selectedTeamId
        savedStateHandle[K_SELECTED_TEAM_ID] = teamId
        if (changed) {
            savedStateHandle[K_DETAIL_TAB] = 0
            savedStateHandle[K_MSG_TEXT] = ""
            savedStateHandle[K_SHOW_KEY] = false
            savedStateHandle[K_SHOW_ROLES] = false
            savedStateHandle[K_SHOW_LEAVE] = false
            savedStateHandle[K_MOD_TARGET] = null
            savedStateHandle[K_SHOW_ATTACH] = false
            savedStateHandle[K_PREVIEW_MSG_ID] = null
        }
        _uiState.update {
            if (changed) {
                it.copy(
                    selectedTeamId = teamId,
                    detailSubTab = 0,
                    msgText = "",
                    showKeyDialog = false,
                    showRolesDialog = false,
                    showLeaveConfirm = false,
                    moderationTarget = null,
                    showAttachMenu = false,
                    previewImageMsgId = null
                )
            } else {
                it.copy(selectedTeamId = teamId)
            }
        }
    }

    fun setShowJoinDialog(show: Boolean, prefillName: String? = null) {
        savedStateHandle[K_SHOW_JOIN] = show
        savedStateHandle[K_PREFILL_JOIN] = prefillName
        _uiState.update { it.copy(showJoinDialog = show, prefillJoinTeamName = prefillName) }
    }

    fun setShowCreateDialog(show: Boolean) {
        savedStateHandle[K_SHOW_CREATE] = show
        _uiState.update { it.copy(showCreateDialog = show) }
    }

    fun setShowSearchDialog(show: Boolean) {
        savedStateHandle[K_SHOW_SEARCH] = show
        _uiState.update { it.copy(showSearchDialog = show) }
    }

    fun setDetailSubTab(tab: Int) {
        savedStateHandle[K_DETAIL_TAB] = tab
        _uiState.update { it.copy(detailSubTab = tab) }
    }

    fun setMsgText(text: String) {
        savedStateHandle[K_MSG_TEXT] = text
        _uiState.update { it.copy(msgText = text) }
    }

    fun setShowKeyDialog(show: Boolean) {
        savedStateHandle[K_SHOW_KEY] = show
        _uiState.update { it.copy(showKeyDialog = show) }
    }

    fun setShowRolesDialog(show: Boolean) {
        savedStateHandle[K_SHOW_ROLES] = show
        _uiState.update { it.copy(showRolesDialog = show) }
    }

    fun setShowLeaveConfirm(show: Boolean) {
        savedStateHandle[K_SHOW_LEAVE] = show
        _uiState.update { it.copy(showLeaveConfirm = show) }
    }

    fun setModerationTarget(username: String?) {
        savedStateHandle[K_MOD_TARGET] = username
        _uiState.update { it.copy(moderationTarget = username) }
    }

    fun setShowAttachMenu(show: Boolean) {
        savedStateHandle[K_SHOW_ATTACH] = show
        _uiState.update { it.copy(showAttachMenu = show) }
    }

    fun setPreviewImageMsgId(msgId: String?) {
        savedStateHandle[K_PREVIEW_MSG_ID] = msgId
        _uiState.update { it.copy(previewImageMsgId = msgId) }
    }

    fun setPendingCameraFilePath(path: String?) {
        savedStateHandle[K_PENDING_CAM_PATH] = path
        _uiState.update { it.copy(pendingCameraFilePath = path) }
    }
}
