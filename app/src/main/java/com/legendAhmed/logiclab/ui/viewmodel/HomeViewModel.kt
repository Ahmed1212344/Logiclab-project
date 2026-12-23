package com.legendAhmed.logiclab.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.legendAhmed.logiclab.core.model.LessonCategory
import com.legendAhmed.logiclab.core.model.Mode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class DeletedProjectSnapshot(
    val name: String,
    val data: String,
    val isPublic: Boolean
)

data class HomeUiState(
    val version: Int = 0,
    val chooser: Boolean = false,
    val nameStep: Boolean = false,
    val templateKey: String? = null,
    val pickedMode: Mode = Mode.NORMAL,
    val importedData: String? = null,
    val importedDefaultName: String = "",
    val pendingCreateName: String = "",
    val selectedLearnCategory: LessonCategory = LessonCategory.ALL,
    val searchQuery: String = "",
    val copySourceName: String? = null,
    val copySourceData: String? = null,
    val pendingCopyNewName: String = "",
    val renameSourceName: String? = null,
    val renameSourceData: String? = null,
    val renameSourceIsPublic: Boolean = false,
    val pendingRenameNewName: String = "",
    val deletedSnapshot: DeletedProjectSnapshot? = null,
    val showSettings: Boolean = false,
    val showAvatarPicker: Boolean = false,
    val showNotifications: Boolean = false,
    val showOrgPanel: Boolean = false,
    val showSwitchUser: Boolean = false,
    val showTerms: Boolean = false,
    val showCredits: Boolean = false,
    val showImportDialog: Boolean = false
) {
    val copySourceProject: Pair<String, String>?
        get() = if (copySourceName != null && copySourceData != null) copySourceName to copySourceData else null

    val renameSourceProject: Triple<String, String, Boolean>?
        get() = if (renameSourceName != null && renameSourceData != null) {
            Triple(renameSourceName, renameSourceData, renameSourceIsPublic)
        } else null
}

class HomeViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    companion object {
        private const val K_CHOOSER = "home_chooser"
        private const val K_NAME_STEP = "home_name_step"
        private const val K_TEMPLATE_KEY = "home_template_key"
        private const val K_PICKED_MODE = "home_picked_mode"
        private const val K_IMPORTED_DATA = "home_imported_data"
        private const val K_IMPORTED_DEFAULT_NAME = "home_imported_default_name"
        private const val K_PENDING_CREATE_NAME = "home_pending_create_name"
        private const val K_LEARN_CATEGORY = "home_learn_category"
        private const val K_SEARCH_QUERY = "home_search_query"
        private const val K_COPY_SRC_NAME = "home_copy_src_name"
        private const val K_COPY_SRC_DATA = "home_copy_src_data"
        private const val K_PENDING_COPY_NAME = "home_pending_copy_name"
        private const val K_RENAME_SRC_NAME = "home_rename_src_name"
        private const val K_RENAME_SRC_DATA = "home_rename_src_data"
        private const val K_RENAME_SRC_PUBLIC = "home_rename_src_public"
        private const val K_PENDING_RENAME_NAME = "home_pending_rename_name"
        private const val K_DEL_NAME = "home_del_name"
        private const val K_DEL_DATA = "home_del_data"
        private const val K_DEL_PUBLIC = "home_del_public"
        private const val K_SHOW_SETTINGS = "home_show_settings"
        private const val K_SHOW_AVATAR = "home_show_avatar"
        private const val K_SHOW_NOTIFS = "home_show_notifs"
        private const val K_SHOW_ORG = "home_show_org"
        private const val K_SHOW_SWITCH = "home_show_switch"
        private const val K_SHOW_TERMS = "home_show_terms"
        private const val K_SHOW_CREDITS = "home_show_credits"
        private const val K_SHOW_IMPORT = "home_show_import"
    }

    private fun restoreDeletedSnapshot(): DeletedProjectSnapshot? {
        val name = savedStateHandle.get<String>(K_DEL_NAME) ?: return null
        val data = savedStateHandle.get<String>(K_DEL_DATA) ?: return null
        val isPub = savedStateHandle.get<Boolean>(K_DEL_PUBLIC) ?: false
        return DeletedProjectSnapshot(name, data, isPub)
    }

    private val _uiState = MutableStateFlow(
        HomeUiState(
            chooser = savedStateHandle.get<Boolean>(K_CHOOSER) ?: false,
            nameStep = savedStateHandle.get<Boolean>(K_NAME_STEP) ?: false,
            templateKey = savedStateHandle.get<String>(K_TEMPLATE_KEY),
            pickedMode = savedStateHandle.get<String>(K_PICKED_MODE)
                ?.let { runCatching { Mode.valueOf(it) }.getOrNull() } ?: Mode.NORMAL,
            importedData = savedStateHandle.get<String>(K_IMPORTED_DATA),
            importedDefaultName = savedStateHandle.get<String>(K_IMPORTED_DEFAULT_NAME) ?: "",
            pendingCreateName = savedStateHandle.get<String>(K_PENDING_CREATE_NAME) ?: "",
            selectedLearnCategory = savedStateHandle.get<String>(K_LEARN_CATEGORY)
                ?.let { runCatching { LessonCategory.valueOf(it) }.getOrNull() } ?: LessonCategory.ALL,
            searchQuery = savedStateHandle.get<String>(K_SEARCH_QUERY) ?: "",
            copySourceName = savedStateHandle.get<String>(K_COPY_SRC_NAME),
            copySourceData = savedStateHandle.get<String>(K_COPY_SRC_DATA),
            pendingCopyNewName = savedStateHandle.get<String>(K_PENDING_COPY_NAME) ?: "",
            renameSourceName = savedStateHandle.get<String>(K_RENAME_SRC_NAME),
            renameSourceData = savedStateHandle.get<String>(K_RENAME_SRC_DATA),
            renameSourceIsPublic = savedStateHandle.get<Boolean>(K_RENAME_SRC_PUBLIC) ?: false,
            pendingRenameNewName = savedStateHandle.get<String>(K_PENDING_RENAME_NAME) ?: "",
            deletedSnapshot = restoreDeletedSnapshot(),
            showSettings = savedStateHandle.get<Boolean>(K_SHOW_SETTINGS) ?: false,
            showAvatarPicker = savedStateHandle.get<Boolean>(K_SHOW_AVATAR) ?: false,
            showNotifications = savedStateHandle.get<Boolean>(K_SHOW_NOTIFS) ?: false,
            showOrgPanel = savedStateHandle.get<Boolean>(K_SHOW_ORG) ?: false,
            showSwitchUser = savedStateHandle.get<Boolean>(K_SHOW_SWITCH) ?: false,
            showTerms = savedStateHandle.get<Boolean>(K_SHOW_TERMS) ?: false,
            showCredits = savedStateHandle.get<Boolean>(K_SHOW_CREDITS) ?: false,
            showImportDialog = savedStateHandle.get<Boolean>(K_SHOW_IMPORT) ?: false
        )
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun bumpVersion() {
        _uiState.update { it.copy(version = it.version + 1) }
    }

    fun setSearchQuery(q: String) {
        savedStateHandle[K_SEARCH_QUERY] = q
        _uiState.update { it.copy(searchQuery = q) }
    }

    fun setLearnCategory(cat: LessonCategory) {
        savedStateHandle[K_LEARN_CATEGORY] = cat.name
        _uiState.update { it.copy(selectedLearnCategory = cat) }
    }

    fun setChooserOpen(open: Boolean) {
        savedStateHandle[K_CHOOSER] = open
        _uiState.update { it.copy(chooser = open) }
    }

    fun startNewFromTemplate(key: String?, mode: Mode) {
        savedStateHandle[K_IMPORTED_DATA] = null
        savedStateHandle[K_IMPORTED_DEFAULT_NAME] = ""
        savedStateHandle[K_TEMPLATE_KEY] = key
        savedStateHandle[K_PICKED_MODE] = mode.name
        savedStateHandle[K_NAME_STEP] = true
        _uiState.update {
            it.copy(
                importedData = null,
                importedDefaultName = "",
                templateKey = key,
                pickedMode = mode,
                nameStep = true
            )
        }
    }

    fun startNewFromImport(data: String, defaultName: String) {
        savedStateHandle[K_IMPORTED_DATA] = data
        savedStateHandle[K_IMPORTED_DEFAULT_NAME] = defaultName
        savedStateHandle[K_TEMPLATE_KEY] = null
        savedStateHandle[K_SHOW_IMPORT] = false
        savedStateHandle[K_NAME_STEP] = true
        _uiState.update {
            it.copy(
                importedData = data,
                importedDefaultName = defaultName,
                templateKey = null,
                showImportDialog = false,
                nameStep = true
            )
        }
    }

    fun dismissNameStep() {
        savedStateHandle[K_NAME_STEP] = false
        savedStateHandle[K_IMPORTED_DATA] = null
        _uiState.update { it.copy(nameStep = false, importedData = null) }
    }

    fun preparePendingCreate(name: String, closeDialogsNow: Boolean) {
        savedStateHandle[K_PENDING_CREATE_NAME] = name
        if (closeDialogsNow) {
            savedStateHandle[K_NAME_STEP] = false
        }
        _uiState.update {
            it.copy(
                pendingCreateName = name,
                nameStep = if (closeDialogsNow) false else it.nameStep
            )
        }
    }

    fun finishPendingCreate() {
        savedStateHandle[K_NAME_STEP] = false
        savedStateHandle[K_CHOOSER] = false
        savedStateHandle[K_IMPORTED_DATA] = null
        savedStateHandle[K_PENDING_CREATE_NAME] = ""
        _uiState.update {
            it.copy(
                nameStep = false,
                chooser = false,
                importedData = null,
                pendingCreateName = "",
                version = it.version + 1
            )
        }
    }

    fun startCopyProject(origName: String, origData: String) {
        savedStateHandle[K_COPY_SRC_NAME] = origName
        savedStateHandle[K_COPY_SRC_DATA] = origData
        savedStateHandle[K_PENDING_COPY_NAME] = ""
        _uiState.update {
            it.copy(copySourceName = origName, copySourceData = origData, pendingCopyNewName = "")
        }
    }

    fun preparePendingCopy(newName: String, hideDialog: Boolean) {
        savedStateHandle[K_PENDING_COPY_NAME] = newName
        _uiState.update {
            if (hideDialog) {
                // Keep copySourceName/Data for execution after auth, hide modal using copySourceName? No, keep flag or execute before clearing.
                it.copy(pendingCopyNewName = newName)
            } else {
                it.copy(pendingCopyNewName = newName)
            }
        }
    }

    fun clearCopyProject() {
        savedStateHandle[K_COPY_SRC_NAME] = null
        savedStateHandle[K_COPY_SRC_DATA] = null
        savedStateHandle[K_PENDING_COPY_NAME] = ""
        _uiState.update {
            it.copy(copySourceName = null, copySourceData = null, pendingCopyNewName = "")
        }
    }

    fun startRenameProject(origName: String, origData: String, isPublic: Boolean) {
        savedStateHandle[K_RENAME_SRC_NAME] = origName
        savedStateHandle[K_RENAME_SRC_DATA] = origData
        savedStateHandle[K_RENAME_SRC_PUBLIC] = isPublic
        savedStateHandle[K_PENDING_RENAME_NAME] = ""
        _uiState.update {
            it.copy(
                renameSourceName = origName,
                renameSourceData = origData,
                renameSourceIsPublic = isPublic,
                pendingRenameNewName = ""
            )
        }
    }

    fun preparePendingRename(newName: String) {
        savedStateHandle[K_PENDING_RENAME_NAME] = newName
        _uiState.update { it.copy(pendingRenameNewName = newName) }
    }

    fun clearRenameProject() {
        savedStateHandle[K_RENAME_SRC_NAME] = null
        savedStateHandle[K_RENAME_SRC_DATA] = null
        savedStateHandle[K_RENAME_SRC_PUBLIC] = false
        savedStateHandle[K_PENDING_RENAME_NAME] = ""
        _uiState.update {
            it.copy(
                renameSourceName = null,
                renameSourceData = null,
                renameSourceIsPublic = false,
                pendingRenameNewName = ""
            )
        }
    }

    fun setDeletedSnapshot(snapshot: DeletedProjectSnapshot?) {
        savedStateHandle[K_DEL_NAME] = snapshot?.name
        savedStateHandle[K_DEL_DATA] = snapshot?.data
        savedStateHandle[K_DEL_PUBLIC] = snapshot?.isPublic ?: false
        _uiState.update { it.copy(deletedSnapshot = snapshot) }
    }

    fun setShowSettings(show: Boolean) {
        savedStateHandle[K_SHOW_SETTINGS] = show
        _uiState.update { it.copy(showSettings = show) }
    }

    fun setShowAvatarPicker(show: Boolean) {
        savedStateHandle[K_SHOW_AVATAR] = show
        _uiState.update { it.copy(showAvatarPicker = show) }
    }

    fun setShowNotifications(show: Boolean) {
        savedStateHandle[K_SHOW_NOTIFS] = show
        _uiState.update { it.copy(showNotifications = show) }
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

    fun setShowImportDialog(show: Boolean) {
        savedStateHandle[K_SHOW_IMPORT] = show
        _uiState.update { it.copy(showImportDialog = show) }
    }
}
