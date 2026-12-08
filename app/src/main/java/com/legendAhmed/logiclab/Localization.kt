package com.legendAhmed.logiclab

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.legendAhmed.logiclab.ui.theme.AppPalette

enum class AppLanguage(val code: String) {
    EN("en"),
    AR("ar");

    companion object {
        fun fromCode(code: String?): AppLanguage = if (code.equals("ar", ignoreCase = true)) AR else EN
    }
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.EN }
val LocalAppStrings = staticCompositionLocalOf<AppStrings> { EnStrings }

@Immutable
interface AppStrings {
    val isArabic: Boolean
    val quickLangBadge: String
    val appName: String
    val appSubtitle: String

    // Common
    val ok: String
    val cancel: String
    val close: String
    val done: String
    val save: String
    val saved: String
    val delete: String
    val locked: String
    val edit: String
    val create: String
    val open: String
    val send: String
    val leave: String
    val show: String
    val hide: String
    val copy: String
    val copied: String
    val you: String
    val yearsUnit: String
    val toggleThemeDesc: String
    val settingsDesc: String
    val notificationsDesc: String
    val backDesc: String

    // Splash / Welcome
    val skip: String
    val workbenchTag: String
    val workbenchDesc: String
    val newCircuit: String
    val openProject: String
    val icLibrary: String
    val badge74xx: String
    val badgeNodal: String
    val badgeTruthTables: String
    val quickGuide: String
    val quickGuideSub: String
    val guide1Title: String
    val guide1Desc: String
    val guide2Title: String
    val guide2Desc: String
    val guide3Title: String
    val guide3Desc: String
    val guide4Title: String
    val guide4Desc: String
    val explore: String

    // Login & Register
    val backToGuide: String
    val createWorkspaceAccount: String
    val signInWithUserOrEmail: String
    val accountRole: String
    val roleUser: String
    val roleOrganization: String
    val roleUserSub: String
    val roleOrgSub: String
    val usernameOrEmail: String
    val ownerUsername: String
    val usernameLabel: String
    val emailAddress: String
    val sendOtp: String
    val resendOtp: String
    val enterValidEmailFirst: String
    val otpSentToast: (String, String) -> String
    val testOtpBanner: (String, String) -> String
    val enterSixDigitOtp: String
    val verify: String
    val emailVerifiedToast: String
    val incorrectOtp: String
    val passwordLabel: String
    val selectPlan: String
    val planBasic: String
    val planStandard: String
    val planPremium: String
    val ageLabel: String
    val orgInfoTitle: String
    val orgNameLabel: String
    val orgDepartmentLabel: String
    val orgContactLabel: String
    val orgKeyTestLabel: String
    val newKeyBtn: String
    val accountCountLabel: String
    val assignRolesHeader: (Int) -> String
    val empRoleLabel: (Int) -> String
    val agreePrefix: String
    val termsAndConditions: String
    val agreeTermsError: String
    val verifyOtpFirstError: String
    val invalidAccountCountError: String
    val createOrgAccount: String
    val createUserAccount: String
    val loginAsOrg: String
    val loginAsUser: String
    val continueAsGuest: String
    val alreadyHaveAccount: String
    val newHereCreateAccount: String
    val developerCredits: String
    val orgCreatedTitle: String
    val orgCreatedKeyLabel: String
    val provisionedEmployeesLabel: String
    val orgProvisionHint: String
    val continueBtn: String

    // Home Dashboard
    val tabProjects: String
    val tabLearn: String
    val tabTeams: String
    val signInBtn: String
    val externalSub: (String) -> String
    val guestSub: String
    val workspaceSub: String
    val signInTeamsToast: String
    val signInPublishToast: String
    val permDisabledCreate: String
    val permDisabledDelete: String
    val permDisabledFull: String
    val permDisabledImport: String
    val permDisabledExport: String
    val readOnlyEditingDisabled: String
    val projectStats: (Int, Int, String) -> String
    val modeNormal: String
    val modeFull: String
    val modeFullLocked: String
    val statusPublic: String
    val statusPrivate: String
    val markedPublicToast: (String) -> String
    val markedPrivateToast: (String) -> String
    val loadCircuit: String
    val viewingPublicProjectToast: (String, String) -> String
    val deletedBanner: (String) -> String
    val undoUpper: String
    val restoredToast: (String) -> String
    val newProjectFab: String
    val projectNameTitle: String
    val untitledPrefix: String
    val invalidCircuitFile: String
    val importedCircuitToast: String
    val copiedOrgKeyToast: String

    // New Project Screen
    val newProjectTitle: String
    val modeLabel: String
    val normalModeDesc: String
    val fullModeDesc: String
    val startFromScratch: String
    val emptyProjectTitle: String
    val emptyProjectDesc: String
    val importProjectTitle: String
    val importProjectDesc: String
    val templatesLabel: String

    // Editor
    val untitledCircuit: String
    val toolMove: String
    val toolPan: String
    val toolErase: String
    val toolLabel: String
    val rotateBtn: String
    val pauseBtn: String
    val runBtn: String
    val tableBtn: String
    val fitBtn: String
    val hintReadOnly: String
    val hintMove: String
    val hintPan: String
    val hintErase: String
    val hintLabel: String
    val removeFullPartsFirst: String
    val holdItemFirstToCopy: String
    val copyItem: (String) -> String
    val pasteItem: (String) -> String
    val copiedItemToast: (String) -> String
    val addElementTitle: String
    val groupGates: String
    val groupInputs: String
    val groupOutputs: String
    val groupPower: String
    val groupParts: String
    val importAction: String
    val exportAction: String
    val exportedFileToast: String
    val exportFailedToast: String
    val truthTableTitle: String
    val truthTableNeedIo: String
    val truthTableMaxInputs: (Int) -> String
    val pageOf: (Int, Int) -> String
    val prevPage: String
    val nextPage: String
    val rowsRange: (Int, Int, Int) -> String
    val labelAndValueTitle: String
    val labelOnlyTitle: String
    val labelField: String
    val voltsField: String
    val ohmsField: String

    // Profile & Avatar Picker
    val roleOrgOwner: String
    val profileIconTitle: String
    val customizeAvatarSub: (String) -> String
    val chooseIconLabel: String
    val pickPhotoGallery: String
    val resetDefaultIcon: String

    // Notifications
    val notificationsTitle: String
    val markRead: String
    val noNotificationsYet: String
    val clearAll: String

    // Settings
    val settingsTitle: String
    val signedInAs: (String, String) -> String
    val guestPrefsSub: String
    val changeProfileIconBtn: String
    val projectStorageTitle: String
    val inAppStorage: String
    val externalFolderStorage: String
    val deviceFolderLabel: String
    val chooseFolderBtn: String
    val inAppDataStoreNote: String
    val appearanceLanguageTitle: String
    val followSystemTitle: String
    val followSystemOnDesc: String
    val followSystemOffDesc: String
    val languageLabel: String
    val langEnglishLabel: String
    val langArabicLabel: String
    val darkModeTitle: String
    val darkModeOnSub: String
    val darkModeSystemSub: String
    val canvasGridTitle: String
    val canvasGridSub: String
    val accentThemeTitle: String
    val orgOwnerPanelBtn: String
    val aboutLegalTitle: String
    val switchUserBtn: String
    val logOutBtn: String
    val signInCreateBtn: String
    val switchedAccountToast: (String) -> String
    val chooseExternalFolderToast: String

    // Security & Permissions
    val securityPermissionsTitle: String
    val recommendedSecurityTitle: String
    val skipBtn: String
    val changeBtn: String
    val savePermLabel: String
    val savePermReadyBadge: String
    val savePermAskBadge: String
    val fileRecSub: String
    val notifRecSub: String
    val cameraRecSub: String
    val micRecSub: String
    val fileAccessPermTitle: String
    val fileAccessFolderSub: (String) -> String
    val fileAccessAppSub: String
    val fileAccessLockedSub: String
    val authorizeBtn: String
    val revokeBtn: String
    val notifPermTitle: String
    val notifPermGrantedSub: String
    val notifPermOffSub: String
    val allowBtn: String
    val grantedBadge: String
    val lockedBadge: String
    val fileSecurityDialogTitle: String
    val fileSecurityDialogBody: String
    val allowFolderAccessBtn: String
    val allowAppSaveOnlyBtn: String
    val saveBlockedNoPermToast: String
    val fileAccessAuthorizedToast: String
    val fileAccessRevokedToast: String
    val notifPermissionGrantedToast: String
    val notifPermissionDeniedToast: String
    val cameraPermTitle: String
    val cameraPermGrantedSub: String
    val cameraPermOffSub: String
    val micPermTitle: String
    val micPermGrantedSub: String
    val micPermOffSub: String
    val cameraPermGrantedToast: String
    val cameraPermDeniedToast: String
    val micPermGrantedToast: String
    val micPermDeniedToast: String
    val attachImageDesc: String
    val photoGalleryOption: String
    val takePhotoOption: String
    val recordVoiceDesc: String
    val recordingBadge: String
    val cancelRecordingDesc: String
    val sendVoiceDesc: String
    val voiceNoteLabel: String
    val playVoiceDesc: String
    val stopVoiceDesc: String
    val imageAttachmentLabel: String
    val imagePreviewTitle: String
    val cameraLaunchErrorToast: String
    val recordingFailedToast: String
    val playbackFailedToast: String
    val schematicLabel: String

    // Terms & Credits
    val termsSection1Title: String
    val termsSection1Body: String
    val termsSection2Title: String
    val termsSection2Body: String
    val termsSection3Title: String
    val termsSection3Body: String
    val creditsBuiltWith: String
    val creditsAuthors: String
    val creditsRole: String
    val creditsDetails: String
    val creditsDept: String
    val creditsAcademic: String
    val creditsAcademicDesc: String

    // Import & Export
    val importProjectDialogTitle: String
    val fromUserKeyTab: String
    val fromLocalFileTab: String
    val enter8CharKeyPrompt: String
    val shareKeyLabel: String
    val full8CharKeyError: String
    val noCircuitForKey: (String) -> String
    val browseDeviceFileDesc: String
    val chooseLocalFileBtn: String
    val importBtn: String
    val exportProjectDialogTitle: String
    val forUserKeyTab: String
    val localFileTab: String
    val shareKeyPrompt: String
    val copyShareKeyBtn: String
    val saveCircuitFileDesc: String
    val saveToDeviceBtn: String

    // Teams
    val joinTeamTitle: String
    val joinTeamSub: String
    val createTeamTitle: String
    val createTeamSub: String
    val searchTeamTitle: String
    val searchTeamSub: String
    val myTeamsCount: (Int) -> String
    val noTeamsJoined: String
    val noTeamsJoinedSub: String
    val leaderBadge: String
    val membersAndKey: (Int, String) -> String
    val leaderAndMembers: (String, Int) -> String
    val rolesBtn: String
    val inviteKeyBtn: String
    val publicCountTab: (Int) -> String
    val chatCountTab: (Int) -> String
    val membersCountTab: (Int) -> String
    val noPublicProjectsYet: String
    val noPublicProjectsSub: String
    val projectBySummary: (String, Int, Int, String) -> String
    val noChatMessagesYet: (String) -> String
    val messagePlaceholder: (String) -> String
    val teamRolesModTitle: String
    val teamRolesModSub: String
    val customizeBtn: String
    val promoteBtn: String
    val demoteBtn: String
    val promotedToast: (String) -> String
    val demotedToast: (String) -> String
    val bannedUsersCount: (Int) -> String
    val unbanBtn: String
    val unbannedToast: (String) -> String
    val leaveTeamTitle: (String) -> String
    val leaveLeaderTransfer: String
    val leaveLeaderDelete: (String) -> String
    val leaveMemberWarn: (String) -> String
    val leftTeamToast: (String) -> String
    val enterTeamCodeHint: (String) -> String
    val pasteTeamKeyHint: String
    val inviteKeyExampleLabel: String
    val joinBtn: String
    val joinedTeamToast: (String) -> String
    val teamCreatedToast: (String) -> String
    val teamNameLabel: String
    val teamDescLabel: String
    val teamInviteKeyInputLabel: String
    val teamShareKeyNote: String
    val searchTeamsTitle: String
    val searchTeamsQueryLabel: String
    val noMatchingTeams: String
    val enterKeyBtn: String
    val teamInviteKeyTitle: String
    val teamInviteKeySub: String
    val inviteKeyOnlyLabel: String
    val updateKeyBtn: String
    val inviteKeyUpdatedToast: (String) -> String
    val teamRolesColorsTitle: String
    val tapRoleToCustomize: String
    val colorForRole: (String) -> String
    val addCustomRoleTitle: String
    val roleNameHint: String
    val addCustomRoleBtn: String
    val manageMemberTitle: (String) -> String
    val currentRoleLabel: (String) -> String
    val assignRoleLabel: String
    val moderationLabel: String
    val kickBtn: String
    val banBtn: String
    val memberNowRoleToast: (String, String) -> String
    val kickedToast: (String, String) -> String
    val bannedToast: (String, String) -> String

    // Organization Dialogs
    val switchUserTitle: String
    val switchUserSub: String
    val noSavedAccounts: String
    val signInAnotherAccount: String
    val orgControlTitle: String
    val manageMembersSub: String
    val addMemberBtn: String
    val announceBtn: String
    val orgMembersTab: (Int) -> String
    val orgActivityTab: (Int) -> String
    val noOrgMembersYet: String
    val memberLineStats: (String, Int, Int) -> String
    val noOrgActivityYet: String
    val clearLogBtn: String
    val editMemberTitle: (String) -> String
    val addOrgMemberTitle: String
    val orgAnnouncementTitle: String
    val sendAnnToMembers: (Int) -> String
    val annTitleLabel: String
    val annMessageLabel: String
    val roleTitleHint: String
    val permissionsLabel: String
    val allowAllBtn: String
    val lockAllBtn: String
    val permCreateProjects: String
    val permDeleteProjects: String
    val permEditCanvas: String
    val permFullAnalog: String
    val permExportShare: String
    val permImportProjects: String
}

object EnStrings : AppStrings {
    override val isArabic = false
    override val quickLangBadge = "EN"
    override val appName = "Logic Lab"
    override val appSubtitle = "Digital & Analog Circuit Simulator"

    override val ok = "OK"
    override val cancel = "Cancel"
    override val close = "Close"
    override val done = "Done"
    override val save = "Save"
    override val saved = "Saved"
    override val delete = "Delete"
    override val locked = "Locked"
    override val edit = "Edit"
    override val create = "Create"
    override val open = "Open"
    override val send = "Send"
    override val leave = "Leave"
    override val show = "Show"
    override val hide = "Hide"
    override val copy = "Copy"
    override val copied = "Copied"
    override val you = "You"
    override val yearsUnit = "years"
    override val toggleThemeDesc = "Toggle theme"
    override val settingsDesc = "Settings"
    override val notificationsDesc = "Notifications"
    override val backDesc = "Back"

    override val skip = "Skip"
    override val workbenchTag = "WORKBENCH"
    override val workbenchDesc = "Build 14-pin 74xx logic schematics, test sequential latches, generate truth tables, and run DC nodal analysis with resistors, diodes, and transistors."
    override val newCircuit = "New Circuit"
    override val openProject = "Open Project"
    override val icLibrary = "74xx IC Library"
    override val badge74xx = "74xx ICs"
    override val badgeNodal = "Nodal Analog"
    override val badgeTruthTables = "Truth Tables"
    override val quickGuide = "Quick Guide"
    override val quickGuideSub = "Review the workflow or open the login screen below."
    override val guide1Title = "Sign In or Continue as Guest"
    override val guide1Desc = "Sign in with a User or Organization account, or enter the local workspace directly in Guest mode."
    override val guide2Title = "Create or Import Schematics"
    override val guide2Desc = "Open New project for a blank canvas, load a 74xx template, or import circuits by 8-character key (XXXX-XXXX) or local file."
    override val guide3Title = "Wire, Copy and Simulate"
    override val guide3Desc = "Use Move to drag parts and toggle switches, Pan to wire pins or configure IC pin directions, and Table to inspect logic outputs."
    override val guide4Title = "Storage and Export"
    override val guide4Desc = "Switch between In-App DataStore and External device folder storage in Settings, and export circuits by key or .md file."
    override val explore = "Explore"

    override val backToGuide = "< Guide"
    override val createWorkspaceAccount = "Create workspace account"
    override val signInWithUserOrEmail = "Sign in with username or email"
    override val accountRole = "Account Role"
    override val roleUser = "User"
    override val roleOrganization = "Organization"
    override val roleUserSub = "Standard / Emp#"
    override val roleOrgSub = "Owner & team"
    override val usernameOrEmail = "Username or Email"
    override val ownerUsername = "Owner Username"
    override val usernameLabel = "Username"
    override val emailAddress = "Email Address"
    override val sendOtp = "Send OTP"
    override val resendOtp = "Resend"
    override val enterValidEmailFirst = "Enter a valid email address first (e.g. name@domain.com)."
    override val otpSentToast: (String, String) -> String = { em, code -> "OTP Code sent to $em: $code" }
    override val testOtpBanner: (String, String) -> String = { em, code -> "Test OTP for $em: $code" }
    override val enterSixDigitOtp = "Enter 6-digit OTP"
    override val verify = "Verify"
    override val emailVerifiedToast = "Email verified"
    override val incorrectOtp = "Incorrect OTP code. Check the banner above."
    override val passwordLabel = "Password"
    override val selectPlan = "Select Plan"
    override val planBasic = "Basic"
    override val planStandard = "Standard"
    override val planPremium = "Premium"
    override val ageLabel = "Age"
    override val orgInfoTitle = "Organization Information"
    override val orgNameLabel = "Organization Name"
    override val orgDepartmentLabel = "Department / Field"
    override val orgContactLabel = "Contact / Location"
    override val orgKeyTestLabel = "Organization Key (Test)"
    override val newKeyBtn = "New Key"
    override val accountCountLabel = "Number of Accounts (1-20)"
    override val assignRolesHeader: (Int) -> String = { n -> "Assign Roles for Default Emp# Accounts ($n)" }
    override val empRoleLabel: (Int) -> String = { idx -> "Emp#$idx Role" }
    override val agreePrefix = "I agree to the "
    override val termsAndConditions = "Terms & Conditions"
    override val agreeTermsError = "Please agree to the Terms & Conditions first."
    override val verifyOtpFirstError = "Please send and verify the 6-digit email OTP first."
    override val invalidAccountCountError = "Enter a valid number of organization accounts (1-20)."
    override val createOrgAccount = "Create Organization Account"
    override val createUserAccount = "Create User Account"
    override val loginAsOrg = "Login as Organization"
    override val loginAsUser = "Login as User"
    override val continueAsGuest = "Continue as Guest"
    override val alreadyHaveAccount = "Already have an account? Login"
    override val newHereCreateAccount = "New here? Create an account"
    override val developerCredits = "Developer Credits"
    override val orgCreatedTitle = "Organization Created"
    override val orgCreatedKeyLabel = "Your 12-character Organization Key:"
    override val provisionedEmployeesLabel = "Provisioned Employee Accounts:"
    override val orgProvisionHint = "You can edit all usernames, passwords, ages & permissions anytime in Settings."
    override val continueBtn = "Continue"

    override val tabProjects = "Projects"
    override val tabLearn = "Learn"
    override val tabTeams = "Teams"
    override val signInBtn = "Sign In"
    override val externalSub: (String) -> String = { f -> "External: $f" }
    override val guestSub = "Local guest workspace"
    override val workspaceSub = "Digital & analog CAD workspace"
    override val signInTeamsToast = "Sign in to access Teams"
    override val signInPublishToast = "Sign in to publish projects"
    override val permDisabledCreate = "Permission disabled by Organization: Create project"
    override val permDisabledDelete = "Permission disabled by Organization: Delete project"
    override val permDisabledFull = "Permission disabled by Organization: Full mode"
    override val permDisabledImport = "Permission disabled by Organization: Import"
    override val permDisabledExport = "Permission disabled by Organization: Export"
    override val readOnlyEditingDisabled = "Read-only: Editing disabled by Organization"
    override val projectStats: (Int, Int, String) -> String = { n, w, m -> "$n elements | $w wires | $m" }
    override val modeNormal = "Normal"
    override val modeFull = "Full"
    override val modeFullLocked = "Full (Locked)"
    override val statusPublic = "Public"
    override val statusPrivate = "Private"
    override val markedPublicToast: (String) -> String = { name -> "'$name' is now Public (visible to teams)" }
    override val markedPrivateToast: (String) -> String = { name -> "'$name' is now Private" }
    override val loadCircuit = "Load Circuit"
    override val viewingPublicProjectToast: (String, String) -> String = { owner, proj -> "Viewing $owner's public project: $proj. Tap Save to keep a copy." }
    override val deletedBanner: (String) -> String = { name -> "Deleted '$name'" }
    override val undoUpper = "UNDO"
    override val restoredToast: (String) -> String = { name -> "Restored '$name'" }
    override val newProjectFab = "+ New project"
    override val projectNameTitle = "Project name"
    override val untitledPrefix = "Untitled"
    override val invalidCircuitFile = "Invalid circuit file"
    override val importedCircuitToast = "Imported circuit"
    override val copiedOrgKeyToast = "Copied organization key"

    override val newProjectTitle = "New project"
    override val modeLabel = "Mode"
    override val normalModeDesc = "Gates, inputs and outputs. VCC and GND pins of 74xx ICs are disabled."
    override val fullModeDesc = "Adds Battery, GND, resistors, diodes and transistors. 74xx ICs require power on pins 14 and 7."
    override val startFromScratch = "Start from scratch"
    override val emptyProjectTitle = "Empty project"
    override val emptyProjectDesc = "Blank schematic canvas."
    override val importProjectTitle = "+ Import project"
    override val importProjectDesc = "Load from 8-char user key (XXXX-XXXX) or local file."
    override val templatesLabel = "Templates"

    override val untitledCircuit = "Untitled"
    override val toolMove = "Move"
    override val toolPan = "Pan"
    override val toolErase = "Erase"
    override val toolLabel = "Label"
    override val rotateBtn = "Rotate"
    override val pauseBtn = "Pause"
    override val runBtn = "Run"
    override val tableBtn = "Table"
    override val fitBtn = "Fit"
    override val hintReadOnly = "Read-only mode (editing disabled by Organization). Tap switches to test simulation."
    override val hintMove = "Move: drag items, tap switches, or hold an item to Copy / empty space to Paste."
    override val hintPan = "Pan: drag from a pin to another pin to draw a wire. Tap an IC pin to set In, Out or NC."
    override val hintErase = "Erase: tap an item or a wire to remove it."
    override val hintLabel = "Label: tap an item to rename it or set its value."
    override val removeFullPartsFirst = "Remove Battery, GND and parts first"
    override val holdItemFirstToCopy = "Hold an item first to copy it"
    override val copyItem: (String) -> String = { l -> "Copy $l" }
    override val pasteItem: (String) -> String = { l -> "Paste $l" }
    override val copiedItemToast: (String) -> String = { l -> "Copied $l" }
    override val addElementTitle = "Add element"
    override val groupGates = "Gates"
    override val groupInputs = "Inputs"
    override val groupOutputs = "Outputs"
    override val groupPower = "Power"
    override val groupParts = "Parts"
    override val importAction = "Import"
    override val exportAction = "Export"
    override val exportedFileToast = "Exported circuit file"
    override val exportFailedToast = "Export failed"
    override val truthTableTitle = "Truth table"
    override val truthTableNeedIo = "Add at least one input and one output (lamp or display)."
    override val truthTableMaxInputs: (Int) -> String = { c -> "Truth tables support up to 11 inputs. This circuit has $c." }
    override val pageOf: (Int, Int) -> String = { p, t -> "Page $p / $t" }
    override val prevPage = "< Prev"
    override val nextPage = "Next >"
    override val rowsRange: (Int, Int, Int) -> String = { a, b, t -> "Rows $a-$b of $t" }
    override val labelAndValueTitle = "Label and value"
    override val labelOnlyTitle = "Label"
    override val labelField = "Label"
    override val voltsField = "Volts (for example 5)"
    override val ohmsField = "Ohms (for example 330 or 4.7k)"

    override val roleOrgOwner = "Organization | Owner"
    override val profileIconTitle = "Profile Icon"
    override val customizeAvatarSub: (String) -> String = { u -> "Customize $u's icon or photo" }
    override val chooseIconLabel = "Choose an icon"
    override val pickPhotoGallery = "Pick Photo from Gallery"
    override val resetDefaultIcon = "Reset to Default Icon"

    override val notificationsTitle = "Notifications"
    override val markRead = "Mark Read"
    override val noNotificationsYet = "No notifications yet. Updates, organization announcements, and invite codes appear here."
    override val clearAll = "Clear All"

    override val settingsTitle = "Settings"
    override val signedInAs: (String, String) -> String = { u, r -> "Signed in as $u ($r)" }
    override val guestPrefsSub = "Guest workspace preferences"
    override val changeProfileIconBtn = "Change Profile Icon / Photo"
    override val projectStorageTitle = "Project Storage"
    override val inAppStorage = "In-App"
    override val externalFolderStorage = "External Folder"
    override val deviceFolderLabel = "Device Folder"
    override val chooseFolderBtn = "Choose"
    override val inAppDataStoreNote = "Saved locally on device with Jetpack DataStore."
    override val appearanceLanguageTitle = "Appearance & Language"
    override val followSystemTitle = "Follow System Preferences"
    override val followSystemOnDesc = "Language, theme, font size & weight synced to Android"
    override val followSystemOffDesc = "Use in-app language, theme, and fixed CAD fonts"
    override val languageLabel = "Language"
    override val langEnglishLabel = "English"
    override val langArabicLabel = "العربية"
    override val darkModeTitle = "Dark Mode"
    override val darkModeOnSub = "Balanced accent-tinted CAD surfaces"
    override val darkModeSystemSub = "Controlled by Android system theme"
    override val canvasGridTitle = "Canvas Grid"
    override val canvasGridSub = "Alignment dots on schematic canvas"
    override val accentThemeTitle = "Accent Theme"
    override val orgOwnerPanelBtn = "Organization Owner Control Panel"
    override val aboutLegalTitle = "About & Legal"
    override val switchUserBtn = "Switch User"
    override val logOutBtn = "Log Out"
    override val signInCreateBtn = "Sign In / Create Account"
    override val switchedAccountToast: (String) -> String = { u -> "Switched to $u" }
    override val chooseExternalFolderToast = "Choose an external folder for projects"

    override val securityPermissionsTitle = "Security & Permissions"
    override val recommendedSecurityTitle = "Recommended Security & Permissions"
    override val skipBtn = "Skip"
    override val changeBtn = "Change"
    override val savePermLabel = "Save Permission"
    override val savePermReadyBadge = "AUTHORIZED"
    override val savePermAskBadge = "ASK ON SAVE"
    override val fileRecSub = "Recommended: choose a device folder (.md) or in-app storage before saving."
    override val notifRecSub = "Recommended: get system alerts for team messages, org updates, and saves."
    override val cameraRecSub = "Recommended: capture and share circuit photos directly in team chat."
    override val micRecSub = "Recommended: record and share voice notes in team chat."
    override val fileAccessPermTitle = "File Save & Folder Access"
    override val fileAccessFolderSub: (String) -> String = { f -> "Authorized folder: $f" }
    override val fileAccessAppSub = "Authorized for in-app DataStore saves"
    override val fileAccessLockedSub = "Locked: prompt required before saving or exporting .md"
    override val authorizeBtn = "Authorize"
    override val revokeBtn = "Revoke"
    override val notifPermTitle = "System Notifications"
    override val notifPermGrantedSub = "Allowed for team, org, and save alerts"
    override val notifPermOffSub = "Off: alerts stay inside the app inbox only"
    override val allowBtn = "Allow"
    override val grantedBadge = "ALLOWED"
    override val lockedBadge = "LOCKED"
    override val fileSecurityDialogTitle = "Choose File Save Permission"
    override val fileSecurityDialogBody = "Choose where Logic Lab may save your circuits and explained .md schematics. You can authorize a device folder or use in-app storage only."
    override val allowFolderAccessBtn = "Authorize Device Folder (.md)"
    override val allowAppSaveOnlyBtn = "Allow In-App Storage Only"
    override val saveBlockedNoPermToast = "Save blocked: file access permission denied"
    override val fileAccessAuthorizedToast = "File save permission authorized"
    override val fileAccessRevokedToast = "File access permission revoked"
    override val notifPermissionGrantedToast = "System notifications allowed"
    override val notifPermissionDeniedToast = "Notification permission denied"
    override val cameraPermTitle = "Camera"
    override val cameraPermGrantedSub = "Allowed for taking circuit photos in team chat"
    override val cameraPermOffSub = "Locked: tap Allow to capture photos in chat"
    override val micPermTitle = "Microphone"
    override val micPermGrantedSub = "Allowed for recording voice notes in team chat"
    override val micPermOffSub = "Locked: tap Allow to record voice messages"
    override val cameraPermGrantedToast = "Camera permission granted"
    override val cameraPermDeniedToast = "Camera permission denied"
    override val micPermGrantedToast = "Microphone permission granted"
    override val micPermDeniedToast = "Microphone permission denied"
    override val attachImageDesc = "Attach image"
    override val photoGalleryOption = "Photo Gallery"
    override val takePhotoOption = "Take Photo (Camera)"
    override val recordVoiceDesc = "Record voice message"
    override val recordingBadge = "REC"
    override val cancelRecordingDesc = "Cancel recording"
    override val sendVoiceDesc = "Send voice message"
    override val voiceNoteLabel = "Voice Note"
    override val playVoiceDesc = "Play voice note"
    override val stopVoiceDesc = "Stop playback"
    override val imageAttachmentLabel = "Photo"
    override val imagePreviewTitle = "Image Preview"
    override val cameraLaunchErrorToast = "Unable to open camera"
    override val recordingFailedToast = "Unable to record audio"
    override val playbackFailedToast = "Audio file unavailable"
    override val schematicLabel = "SCHEMATIC"

    override val termsSection1Title = "1. Offline Educational Workspace"
    override val termsSection1Body = "Logic Lab runs offline on your device. User accounts, organization keys, circuit projects, and share keys are stored locally in Jetpack DataStore or in the external folder you select."
    override val termsSection2Title = "2. User & Organization Roles"
    override val termsSection2Body = "Organization owners can provision Emp# accounts, assign custom roles, update credentials, and manage permissions for organization members on the same device."
    override val termsSection3Title = "3. Simulation Scope"
    override val termsSection3Body = "Logic Lab is built for studying digital logic and nodal DC analysis. Always verify physical hardware designs before powering real components."
    override val creditsBuiltWith = "Built with Kotlin & Jetpack Compose"
    override val creditsAuthors = "Ahmed & Yousef"
    override val creditsRole = "Developers"
    override val creditsDetails = "Digital 74xx IC logic solver, Modified Nodal Analysis engine, schematic canvas, and multi-user workspace."
    override val creditsDept = "Computer Science Department - MET"
    override val creditsAcademic = "Level 3 Academic Project"
    override val creditsAcademicDesc = "Built for students studying Boolean algebra, sequential latches, and basic DC electronics."

    override val importProjectDialogTitle = "Import Project"
    override val fromUserKeyTab = "From User Key"
    override val fromLocalFileTab = "From Local File"
    override val enter8CharKeyPrompt = "Enter the 8-character share key (format XXXX-XXXX) shared by a user:"
    override val shareKeyLabel = "Share Key (XXXX-XXXX)"
    override val full8CharKeyError = "Please enter a full 8-character key (XXXX-XXXX)."
    override val noCircuitForKey: (String) -> String = { k -> "No circuit found for key $k." }
    override val browseDeviceFileDesc = "Browse your device to select a saved .md or legacy .logiclab circuit file."
    override val chooseLocalFileBtn = "Choose Local File"
    override val importBtn = "Import"
    override val exportProjectDialogTitle = "Export Project"
    override val forUserKeyTab = "For User (Key)"
    override val localFileTab = "Markdown (.md)"
    override val shareKeyPrompt = "Share this 8-character key so another user can import your circuit:"
    override val copyShareKeyBtn = "Copy Share Key"
    override val saveCircuitFileDesc = "Save this circuit as a styled CAD .md file (Title Block, BOM & Netlist) on your device."
    override val saveToDeviceBtn = "Save .md File"

    override val joinTeamTitle = "+ Join Team"
    override val joinTeamSub = "Paste an invite key (XXXX or custom) to join a group"
    override val createTeamTitle = "+ Create New Team"
    override val createTeamSub = "Start a team with an XXXX invite code or custom key"
    override val searchTeamTitle = "Search Team"
    override val searchTeamSub = "Find existing teams and groups by name or leader"
    override val myTeamsCount: (Int) -> String = { c -> "My Teams ($c)" }
    override val noTeamsJoined = "No teams joined"
    override val noTeamsJoinedSub = "Join with a 4-character invite code, create your own team, or search above."
    override val leaderBadge = "Leader"
    override val membersAndKey: (Int, String) -> String = { m, k -> "$m members | Key: $k" }
    override val leaderAndMembers: (String, Int) -> String = { l, m -> "Leader: $l | $m members" }
    override val rolesBtn = "Roles"
    override val inviteKeyBtn = "Invite Key"
    override val publicCountTab: (Int) -> String = { c -> "Public ($c)" }
    override val chatCountTab: (Int) -> String = { c -> "Chat ($c)" }
    override val membersCountTab: (Int) -> String = { c -> "Members ($c)" }
    override val noPublicProjectsYet = "No Public Team Projects Yet"
    override val noPublicProjectsSub = "Projects stay Private by default. Any member can switch a project to Public on the Projects tab to share it here."
    override val projectBySummary: (String, Int, Int, String) -> String = { o, n, w, m -> "By $o | $n items, $w wires ($m)" }
    override val noChatMessagesYet: (String) -> String = { name -> "No messages in $name yet." }
    override val messagePlaceholder: (String) -> String = { name -> "Message $name..." }
    override val teamRolesModTitle = "Team Roles & Moderation"
    override val teamRolesModSub = "Promote/demote members, customize roles & colors, kick or ban"
    override val customizeBtn = "Customize"
    override val promoteBtn = "Promote"
    override val demoteBtn = "Demote"
    override val promotedToast: (String) -> String = { u -> "Promoted $u to Admin" }
    override val demotedToast: (String) -> String = { u -> "Demoted $u to Standard" }
    override val bannedUsersCount: (Int) -> String = { c -> "Banned Users ($c)" }
    override val unbanBtn = "Unban"
    override val unbannedToast: (String) -> String = { u -> "Unbanned $u" }
    override val leaveTeamTitle: (String) -> String = { name -> "Leave $name?" }
    override val leaveLeaderTransfer = "You are the team leader. Leaving will automatically transfer leadership to an Admin or the next member."
    override val leaveLeaderDelete: (String) -> String = { name -> "You are the only member. Leaving will delete '$name'." }
    override val leaveMemberWarn: (String) -> String = { name -> "You will no longer see $name's chat or team projects unless you rejoin with an invite key." }
    override val leftTeamToast: (String) -> String = { name -> "Left $name" }
    override val enterTeamCodeHint: (String) -> String = { hint -> "Enter the invite code for '$hint':" }
    override val pasteTeamKeyHint = "Paste the 4-character (XXXX) or custom invite key shared by the team leader:"
    override val inviteKeyExampleLabel = "Invite Key (e.g. A7K2)"
    override val joinBtn = "Join"
    override val joinedTeamToast: (String) -> String = { name -> "Joined $name" }
    override val teamCreatedToast: (String) -> String = { key -> "Team created! Key: $key" }
    override val teamNameLabel = "Team Name"
    override val teamDescLabel = "Description (optional)"
    override val teamInviteKeyInputLabel = "Invite Key (XXXX or custom)"
    override val teamShareKeyNote = "Share this key with members so they can join, view public projects, and chat."
    override val searchTeamsTitle = "Search Teams"
    override val searchTeamsQueryLabel = "Team name or leader"
    override val noMatchingTeams = "No matching teams found."
    override val enterKeyBtn = "Enter Key"
    override val teamInviteKeyTitle = "Team Invite Key"
    override val teamInviteKeySub = "Generate a new XXXX key or type a custom key:"
    override val inviteKeyOnlyLabel = "Invite Key"
    override val updateKeyBtn = "Update Key"
    override val inviteKeyUpdatedToast: (String) -> String = { k -> "Invite key updated to $k" }
    override val teamRolesColorsTitle = "Team Roles & Colors"
    override val tapRoleToCustomize = "Tap a role to customize its badge color:"
    override val colorForRole: (String) -> String = { r -> "Color for '$r':" }
    override val addCustomRoleTitle = "Add Custom Role"
    override val roleNameHint = "Role Name (e.g. Mentor, Reviewer)"
    override val addCustomRoleBtn = "Add Custom Role"
    override val manageMemberTitle: (String) -> String = { u -> "Manage $u" }
    override val currentRoleLabel: (String) -> String = { r -> "Current role: $r" }
    override val assignRoleLabel = "Assign Role"
    override val moderationLabel = "Moderation"
    override val kickBtn = "Kick"
    override val banBtn = "Ban"
    override val memberNowRoleToast: (String, String) -> String = { u, r -> "$u is now $r" }
    override val kickedToast: (String, String) -> String = { u, t -> "Kicked $u from $t" }
    override val bannedToast: (String, String) -> String = { u, t -> "Banned $u from $t" }

    override val switchUserTitle = "Switch User"
    override val switchUserSub = "Pick a saved account or sign in"
    override val noSavedAccounts = "No saved accounts on this device yet."
    override val signInAnotherAccount = "Sign in with another account"
    override val orgControlTitle = "Organization Control"
    override val manageMembersSub = "Manage member accounts & permissions"
    override val addMemberBtn = "Add Member"
    override val announceBtn = "Announce"
    override val orgMembersTab: (Int) -> String = { c -> "Members ($c)" }
    override val orgActivityTab: (Int) -> String = { c -> "Activity ($c)" }
    override val noOrgMembersYet = "No employee accounts yet. Tap 'Add Member' to create one."
    override val memberLineStats: (String, Int, Int) -> String = { role, age, permsCount -> "$role | Age $age | $permsCount/6 perms" }
    override val noOrgActivityYet = "No activity recorded yet for users in this organization. Sign-ins, projects, team chats, role changes, and alerts appear here automatically."
    override val clearLogBtn = "Clear Log"
    override val editMemberTitle: (String) -> String = { u -> "Edit $u" }
    override val addOrgMemberTitle = "Add Organization Member"
    override val orgAnnouncementTitle = "Organization Announcement"
    override val sendAnnToMembers: (Int) -> String = { c -> "Send a notification to all $c organization members:" }
    override val annTitleLabel = "Announcement Title"
    override val annMessageLabel = "Message"
    override val roleTitleHint = "Role Title (e.g. Engineer, Tester)"
    override val permissionsLabel = "Permissions"
    override val allowAllBtn = "Allow All"
    override val lockAllBtn = "Lock All"
    override val permCreateProjects = "Create Projects"
    override val permDeleteProjects = "Delete Projects"
    override val permEditCanvas = "Edit Canvas & Wire"
    override val permFullAnalog = "Full Analog Mode"
    override val permExportShare = "Export / Share"
    override val permImportProjects = "Import Projects"
}

object ArStrings : AppStrings {
    override val isArabic = true
    override val quickLangBadge = "ع"
    override val appName = "مختبر المنطق"
    override val appSubtitle = "محاكي الدوائر الرقمية والتماثلية"

    override val ok = "موافق"
    override val cancel = "إلغاء"
    override val close = "إغلاق"
    override val done = "تم"
    override val save = "حفظ"
    override val saved = "تم الحفظ"
    override val delete = "حذف"
    override val locked = "مقفل"
    override val edit = "تعديل"
    override val create = "إنشاء"
    override val open = "فتح"
    override val send = "إرسال"
    override val leave = "مغادرة"
    override val show = "إظهار"
    override val hide = "إخفاء"
    override val copy = "نسخ"
    override val copied = "تم النسخ"
    override val you = "أنت"
    override val yearsUnit = "سنة"
    override val toggleThemeDesc = "تبديل المظهر"
    override val settingsDesc = "الإعدادات"
    override val notificationsDesc = "الإشعارات"
    override val backDesc = "رجوع"

    override val skip = "تخطي"
    override val workbenchTag = "بيئة العمل"
    override val workbenchDesc = "صمم مخططات دارات 74xx ذات 14 طرفاً، واختبر القلابات التتابعية، وأنشئ جداول الحقيقة، ونفّذ تحليل التيار المستمر العقدي بالمقاومات والثنائيات والترانزستورات."
    override val newCircuit = "دائرة جديدة"
    override val openProject = "فتح مشروع"
    override val icLibrary = "مكتبة 74xx IC"
    override val badge74xx = "دارات 74xx"
    override val badgeNodal = "تحليل عقدي"
    override val badgeTruthTables = "جداول الحقيقة"
    override val quickGuide = "الدليل السريع"
    override val quickGuideSub = "راجع خطوات العمل أو افتح شاشة تسجيل الدخول بالأسفل."
    override val guide1Title = "تسجيل الدخول أو المتابعة كضيف"
    override val guide1Desc = "سجّل الدخول بحساب مستخدم أو مؤسسة، أو ادخل مباشرة إلى مساحة العمل المحلية بوضع الضيف."
    override val guide2Title = "إنشاء أو استيراد المخططات"
    override val guide2Desc = "افتح مشروعاً جديداً للوحة فارغة، أو حمّل قالب 74xx، أو استورد الدوائر بمفتاح من 8 رموز (XXXX-XXXX) أو ملف محلي."
    override val guide3Title = "التوصيل والنسخ والمحاكاة"
    override val guide3Desc = "استخدم تحريك لسحب العناصر وتبديل المفاتيح، وسحب لتوصيل الأطراف أو ضبط اتجاه أطراف IC، والجدول لفحص المخرجات."
    override val guide4Title = "التخزين والتصدير"
    override val guide4Desc = "بدّل بين التخزين الداخلي أو مجلد الجهاز الخارجي من الإعدادات، وصدّر الدوائر بمفتاح مشاركة أو ملف .md."
    override val explore = "استكشاف"

    override val backToGuide = "< الدليل"
    override val createWorkspaceAccount = "إنشاء حساب عمل جديد"
    override val signInWithUserOrEmail = "تسجيل الدخول باسم المستخدم أو البريد"
    override val accountRole = "نوع الحساب"
    override val roleUser = "مستخدم"
    override val roleOrganization = "مؤسسة"
    override val roleUserSub = "قياسي / Emp#"
    override val roleOrgSub = "المالك والفريق"
    override val usernameOrEmail = "اسم المستخدم أو البريد الإلكتروني"
    override val ownerUsername = "اسم مستخدم المالك"
    override val usernameLabel = "اسم المستخدم"
    override val emailAddress = "البريد الإلكتروني"
    override val sendOtp = "إرسال الرمز"
    override val resendOtp = "إعادة إرسال"
    override val enterValidEmailFirst = "أدخل بريداً إلكترونياً صحيحاً أولاً (مثال: name@domain.com)."
    override val otpSentToast: (String, String) -> String = { em, code -> "تم إرسال رمز التحقق إلى $em: $code" }
    override val testOtpBanner: (String, String) -> String = { em, code -> "رمز التحقق التجريبي للبريد $em: $code" }
    override val enterSixDigitOtp = "أدخل الرمز المكون من 6 أرقام"
    override val verify = "تحقق"
    override val emailVerifiedToast = "تم التحقق من البريد الإلكتروني"
    override val incorrectOtp = "رمز التحقق غير صحيح. راجع الشريط أعلاه."
    override val passwordLabel = "كلمة المرور"
    override val selectPlan = "اختر الخطة"
    override val planBasic = "أساسي"
    override val planStandard = "قياسي"
    override val planPremium = "متقدم"
    override val ageLabel = "العمر"
    override val orgInfoTitle = "بيانات المؤسسة"
    override val orgNameLabel = "اسم المؤسسة"
    override val orgDepartmentLabel = "القسم / التخصص"
    override val orgContactLabel = "جهة الاتصال / الموقع"
    override val orgKeyTestLabel = "مفتاح المؤسسة (تجريبي)"
    override val newKeyBtn = "مفتاح جديد"
    override val accountCountLabel = "عدد الحسابات (1-20)"
    override val assignRolesHeader: (Int) -> String = { n -> "تعيين الأدوار لحسابات Emp# الافتراضية ($n)" }
    override val empRoleLabel: (Int) -> String = { idx -> "دور Emp#$idx" }
    override val agreePrefix = "أوافق على "
    override val termsAndConditions = "الشروط والأحكام"
    override val agreeTermsError = "يرجى الموافقة على الشروط والأحكام أولاً."
    override val verifyOtpFirstError = "يرجى إرسال رمز التحقق (6 أرقام) وتأكيده أولاً."
    override val invalidAccountCountError = "أدخل عدداً صحيحاً لحسابات المؤسسة (1-20)."
    override val createOrgAccount = "إنشاء حساب مؤسسة"
    override val createUserAccount = "إنشاء حساب مستخدم"
    override val loginAsOrg = "تسجيل الدخول كمؤسسة"
    override val loginAsUser = "تسجيل الدخول كمستخدم"
    override val continueAsGuest = "المتابعة كضيف"
    override val alreadyHaveAccount = "لديك حساب بالفعل؟ تسجيل الدخول"
    override val newHereCreateAccount = "جديد هنا؟ إنشاء حساب"
    override val developerCredits = "حقوق المطورين"
    override val orgCreatedTitle = "تم إنشاء المؤسسة"
    override val orgCreatedKeyLabel = "مفتاح المؤسسة (12 رمزاً):"
    override val provisionedEmployeesLabel = "حسابات الموظفين المُنشأة:"
    override val orgProvisionHint = "يمكنك تعديل أسماء المستخدمين وكلمات المرور والأعمار والصلاحيات في أي وقت من الإعدادات."
    override val continueBtn = "متابعة"

    override val tabProjects = "المشاريع"
    override val tabLearn = "تعلّم"
    override val tabTeams = "الفِرَق"
    override val signInBtn = "تسجيل الدخول"
    override val externalSub: (String) -> String = { f -> "مجلد خارجي: $f" }
    override val guestSub = "مساحة عمل محلية للضيف"
    override val workspaceSub = "مساحة عمل CAD رقمية وتماثلية"
    override val signInTeamsToast = "سجّل الدخول للوصول إلى الفِرَق"
    override val signInPublishToast = "سجّل الدخول لنشر المشاريع"
    override val permDisabledCreate = "تم تعطيل الصلاحية من المؤسسة: إنشاء مشروع"
    override val permDisabledDelete = "تم تعطيل الصلاحية من المؤسسة: حذف مشروع"
    override val permDisabledFull = "تم تعطيل الصلاحية من المؤسسة: الوضع الكامل"
    override val permDisabledImport = "تم تعطيل الصلاحية من المؤسسة: الاستيراد"
    override val permDisabledExport = "تم تعطيل الصلاحية من المؤسسة: التصدير"
    override val readOnlyEditingDisabled = "للقراءة فقط: التعديل معطل من المؤسسة"
    override val projectStats: (Int, Int, String) -> String = { n, w, m -> "$n عنصر | $w سلك | $m" }
    override val modeNormal = "عادي"
    override val modeFull = "كامل"
    override val modeFullLocked = "كامل (مقفل)"
    override val statusPublic = "عام"
    override val statusPrivate = "خاص"
    override val markedPublicToast: (String) -> String = { name -> "أصبح '$name' عاماً (مرئياً للفِرَق)" }
    override val markedPrivateToast: (String) -> String = { name -> "أصبح '$name' خاصاً" }
    override val loadCircuit = "تحميل الدائرة"
    override val viewingPublicProjectToast: (String, String) -> String = { owner, proj -> "عرض مشروع $owner العام: $proj. اضغط حفظ للاحتفاظ بنسخة." }
    override val deletedBanner: (String) -> String = { name -> "تم حذف '$name'" }
    override val undoUpper = "تراجع"
    override val restoredToast: (String) -> String = { name -> "تمت استعادة '$name'" }
    override val newProjectFab = "+ مشروع جديد"
    override val projectNameTitle = "اسم المشروع"
    override val untitledPrefix = "بدون عنوان"
    override val invalidCircuitFile = "ملف دائرة غير صالح"
    override val importedCircuitToast = "تم استيراد الدائرة"
    override val copiedOrgKeyToast = "تم نسخ مفتاح المؤسسة"

    override val newProjectTitle = "مشروع جديد"
    override val modeLabel = "الوضع"
    override val normalModeDesc = "بوابات ومدخلات ومخرجات فقط. يتم تعطيل أطراف VCC و GND لدارات 74xx."
    override val fullModeDesc = "يضيف البطارية و GND والمقاومات والثنائيات والترانزستورات. تحتاج دارات 74xx لطاقة على الطرفين 14 و 7."
    override val startFromScratch = "ابدأ من الصفر"
    override val emptyProjectTitle = "مشروع فارغ"
    override val emptyProjectDesc = "لوحة رسم تخطيطي فارغة."
    override val importProjectTitle = "+ استيراد مشروع"
    override val importProjectDesc = "تحميل بمفتاح من 8 رموز (XXXX-XXXX) أو ملف محلي."
    override val templatesLabel = "القوالب"

    override val untitledCircuit = "بدون عنوان"
    override val toolMove = "تحريك"
    override val toolPan = "سحب"
    override val toolErase = "مسح"
    override val toolLabel = "تسمية"
    override val rotateBtn = "تدوير"
    override val pauseBtn = "إيقاف"
    override val runBtn = "تشغيل"
    override val tableBtn = "الجدول"
    override val fitBtn = "ملاءمة"
    override val hintReadOnly = "وضع القراءة فقط (التعديل معطل من المؤسسة). اضغط المفاتيح لاختبار المحاكاة."
    override val hintMove = "تحريك: اسحب العناصر أو بدّل المفاتيح أو اضغط مطولاً للنسخ واللصق."
    override val hintPan = "سحب: اسحب من طرف لآخر لرسم سلك، أو اضغط طرف IC لتبديل In / Out / NC."
    override val hintErase = "مسح: اضغط على عنصر أو سلك لإزالته."
    override val hintLabel = "تسمية: اضغط على عنصر لإعادة تسميته أو ضبط قيمته."
    override val removeFullPartsFirst = "أزل البطارية و GND والعناصر التماثلية أولاً"
    override val holdItemFirstToCopy = "اضغط مطولاً على عنصر أولاً لنسخه"
    override val copyItem: (String) -> String = { l -> "نسخ $l" }
    override val pasteItem: (String) -> String = { l -> "لصق $l" }
    override val copiedItemToast: (String) -> String = { l -> "تم نسخ $l" }
    override val addElementTitle = "إضافة عنصر"
    override val groupGates = "البوابات"
    override val groupInputs = "المدخلات"
    override val groupOutputs = "المخرجات"
    override val groupPower = "الطاقة"
    override val groupParts = "العناصر"
    override val importAction = "استيراد"
    override val exportAction = "تصدير"
    override val exportedFileToast = "تم تصدير ملف الدائرة"
    override val exportFailedToast = "فشل التصدير"
    override val truthTableTitle = "جدول الحقيقة"
    override val truthTableNeedIo = "أضف مدخلاً واحداً ومخرجاً واحداً على الأقل (مصباح أو شاشة)."
    override val truthTableMaxInputs: (Int) -> String = { c -> "تدعم جداول الحقيقة حتى 11 مدخلاً. هذه الدائرة تحتوي على $c." }
    override val pageOf: (Int, Int) -> String = { p, t -> "صفحة $p / $t" }
    override val prevPage = "< السابق"
    override val nextPage = "التالي >"
    override val rowsRange: (Int, Int, Int) -> String = { a, b, t -> "الصفوف $a-$b من $t" }
    override val labelAndValueTitle = "التسمية والقيمة"
    override val labelOnlyTitle = "التسمية"
    override val labelField = "التسمية"
    override val voltsField = "فولت (مثلاً 5)"
    override val ohmsField = "أوم (مثلاً 330 أو 4.7k)"

    override val roleOrgOwner = "مؤسسة | المالك"
    override val profileIconTitle = "أيقونة الملف الشخصي"
    override val customizeAvatarSub: (String) -> String = { u -> "تخصيص أيقونة أو صورة $u" }
    override val chooseIconLabel = "اختر أيقونة"
    override val pickPhotoGallery = "اختيار صورة من المعرض"
    override val resetDefaultIcon = "إعادة للأيقونة الافتراضية"

    override val notificationsTitle = "الإشعارات"
    override val markRead = "تحديد كمقروء"
    override val noNotificationsYet = "لا توجد إشعارات بعد. ستظهر هنا التحديثات وإعلانات المؤسسة ورموز الدعوة."
    override val clearAll = "مسح الكل"

    override val settingsTitle = "الإعدادات"
    override val signedInAs: (String, String) -> String = { u, r -> "مسجل الدخول باسم $u ($r)" }
    override val guestPrefsSub = "تفضيلات مساحة الضيف"
    override val changeProfileIconBtn = "تغيير أيقونة / صورة الملف الشخصي"
    override val projectStorageTitle = "تخزين المشاريع"
    override val inAppStorage = "داخل التطبيق"
    override val externalFolderStorage = "مجلد خارجي"
    override val deviceFolderLabel = "مجلد الجهاز"
    override val chooseFolderBtn = "اختيار"
    override val inAppDataStoreNote = "يُحفظ محلياً على الجهاز عبر Jetpack DataStore."
    override val appearanceLanguageTitle = "المظهر واللغة"
    override val followSystemTitle = "اتباع تفضيلات النظام"
    override val followSystemOnDesc = "اللغة والمظهر وحجم الخط وسمكه تتبع إعدادات Android"
    override val followSystemOffDesc = "استخدام لغة التطبيق ومظهره وخطوط CAD الثابتة"
    override val languageLabel = "اللغة"
    override val langEnglishLabel = "English"
    override val langArabicLabel = "العربية"
    override val darkModeTitle = "الوضع الداكن"
    override val darkModeOnSub = "أسطح CAD داكنة متوازنة بلون الواجهة"
    override val darkModeSystemSub = "يتبع سمة نظام Android تلقائياً"
    override val canvasGridTitle = "شبكة اللوحة"
    override val canvasGridSub = "نقاط المحاذاة على لوحة المخطط"
    override val accentThemeTitle = "لون الواجهة"
    override val orgOwnerPanelBtn = "لوحة تحكم مالك المؤسسة"
    override val aboutLegalTitle = "حول التطبيق والشروط"
    override val switchUserBtn = "تبديل المستخدم"
    override val logOutBtn = "تسجيل الخروج"
    override val signInCreateBtn = "تسجيل الدخول / إنشاء حساب"
    override val switchedAccountToast: (String) -> String = { u -> "تم التبديل إلى $u" }
    override val chooseExternalFolderToast = "اختر مجلداً خارجياً للمشاريع"

    override val securityPermissionsTitle = "الأمان والأذونات"
    override val recommendedSecurityTitle = "التوصيات · الأمان والأذونات"
    override val skipBtn = "تخطي"
    override val changeBtn = "تغيير"
    override val savePermLabel = "إذن الحفظ"
    override val savePermReadyBadge = "مصرّح"
    override val savePermAskBadge = "السؤال عند الحفظ"
    override val fileRecSub = "موصى به: اختر مجلد الجهاز (.md) أو تخزين التطبيق قبل الحفظ."
    override val notifRecSub = "موصى به: تلقّ تنبيهات النظام لرسائل الفريق وتحديثات المؤسسة والحفظ."
    override val cameraRecSub = "موصى به: التقط وشارك صور الدوائر مباشرة في محادثة الفريق."
    override val micRecSub = "موصى به: سجّل وشارك الرسائل الصوتية في محادثة الفريق."
    override val fileAccessPermTitle = "إذن حفظ الملفات والمجلدات"
    override val fileAccessFolderSub: (String) -> String = { f -> "مجلد مصرّح له: $f" }
    override val fileAccessAppSub = "مصرّح بالحفظ داخل تخزين التطبيق الآمن"
    override val fileAccessLockedSub = "مقفل: يتطلب موافقة قبل حفظ أو تصدير ملف .md"
    override val authorizeBtn = "تصريح"
    override val revokeBtn = "إلغاء الإذن"
    override val notifPermTitle = "إشعارات النظام"
    override val notifPermGrantedSub = "مفعّلة لتنبيهات الفريق والمؤسسة والحفظ"
    override val notifPermOffSub = "معطّلة: تبقى التنبيهات داخل صندوق التطبيق فقط"
    override val allowBtn = "سماح"
    override val grantedBadge = "مسموح"
    override val lockedBadge = "مقفل"
    override val fileSecurityDialogTitle = "اختر إذن حفظ الملفات"
    override val fileSecurityDialogBody = "اختر أين يمكن لمختبر المنطق حفظ الدوائر وملفات .md المشروحة. يمكنك التصريح لمجلد على الجهاز أو السماح بالتخزين الداخلي للتطبيق فقط."
    override val allowFolderAccessBtn = "تصريح مجلد الجهاز (.md)"
    override val allowAppSaveOnlyBtn = "السماح بالتخزين الداخلي فقط"
    override val saveBlockedNoPermToast = "تم إيقاف الحفظ: لم يُمنح إذن الوصول للملفات"
    override val fileAccessAuthorizedToast = "تم تفعيل إذن حفظ الملفات"
    override val fileAccessRevokedToast = "تم إلغاء إذن الوصول للملفات"
    override val notifPermissionGrantedToast = "تم السماح بإشعارات النظام"
    override val notifPermissionDeniedToast = "تم رفض إذن الإشعارات"
    override val cameraPermTitle = "الكاميرا"
    override val cameraPermGrantedSub = "مفعّلة لالتقاط صور الدوائر في محادثة الفريق"
    override val cameraPermOffSub = "مقفلة: اضغط سماح لالتقاط الصور في المحادثة"
    override val micPermTitle = "الميكروفون"
    override val micPermGrantedSub = "مفعّل لتسجيل الرسائل الصوتية في محادثة الفريق"
    override val micPermOffSub = "مقفل: اضغط سماح لتسجيل رسائل صوتية"
    override val cameraPermGrantedToast = "تم السماح باستخدام الكاميرا"
    override val cameraPermDeniedToast = "تم رفض إذن الكاميرا"
    override val micPermGrantedToast = "تم السماح باستخدام الميكروفون"
    override val micPermDeniedToast = "تم رفض إذن الميكروفون"
    override val attachImageDesc = "إرفاق صورة"
    override val photoGalleryOption = "معرض الصور"
    override val takePhotoOption = "التقاط صورة (الكاميرا)"
    override val recordVoiceDesc = "تسجيل رسالة صوتية"
    override val recordingBadge = "تسجيل"
    override val cancelRecordingDesc = "إلغاء التسجيل"
    override val sendVoiceDesc = "إرسال الرسالة الصوتية"
    override val voiceNoteLabel = "رسالة صوتية"
    override val playVoiceDesc = "تشغيل الرسالة الصوتية"
    override val stopVoiceDesc = "إيقاف التشغيل"
    override val imageAttachmentLabel = "صورة"
    override val imagePreviewTitle = "معاينة الصورة"
    override val cameraLaunchErrorToast = "تعذّر فتح الكاميرا"
    override val recordingFailedToast = "تعذّر بدء التسجيل الصوتي"
    override val playbackFailedToast = "ملف الصوت غير متوفر"
    override val schematicLabel = "المخطط"

    override val termsSection1Title = "1. مساحة عمل تعليمية دون اتصال"
    override val termsSection1Body = "يعمل مختبر المنطق دون اتصال على جهازك. يتم حفظ الحسابات ومفاتيح المؤسسة والمشاريع ومفاتيح المشاركة محلياً عبر Jetpack DataStore أو في المجلد الخارجي الذي تختاره."
    override val termsSection2Title = "2. أدوار المستخدمين والمؤسسات"
    override val termsSection2Body = "يمكن لمالكي المؤسسات إنشاء حسابات Emp# وتعيين أدوار مخصصة وتحديث البيانات وإدارة الصلاحيات لأعضاء المؤسسة على نفس الجهاز."
    override val termsSection3Title = "3. نطاق المحاكاة"
    override val termsSection3Body = "صُمم مختبر المنطق لدراسة المنطق الرقمي والتحليل العقدي للتيار المستمر. تأكد دائماً من التصميم الفيزيائي قبل تشغيل القطع الحقيقية."
    override val creditsBuiltWith = "مبني باستخدام Kotlin و Jetpack Compose"
    override val creditsAuthors = "أحمد ويوسف"
    override val creditsRole = "المطورون"
    override val creditsDetails = "محلل دارات 74xx الرقمية، ومحرك التحليل العقدي المعدل، ولوحة الرسم التخطيطي، ومساحة العمل متعددة المستخدمين."
    override val creditsDept = "قسم علوم الحاسوب - MET"
    override val creditsAcademic = "مشروع أكاديمي للمستوى الثالث"
    override val creditsAcademicDesc = "مصمم للطلاب لدراسة الجبر البوليني والقلابات التتابعية وأساسيات الإلكترونيات."

    override val importProjectDialogTitle = "استيراد مشروع"
    override val fromUserKeyTab = "بمفتاح المستخدم"
    override val fromLocalFileTab = "من ملف محلي"
    override val enter8CharKeyPrompt = "أدخل مفتاح المشاركة من 8 رموز (XXXX-XXXX) الذي شاركه مستخدم آخر:"
    override val shareKeyLabel = "مفتاح المشاركة (XXXX-XXXX)"
    override val full8CharKeyError = "يرجى إدخال المفتاح كاملاً من 8 رموز (XXXX-XXXX)."
    override val noCircuitForKey: (String) -> String = { k -> "لم يتم العثور على دائرة للمفتاح $k." }
    override val browseDeviceFileDesc = "تصفح جهازك لاختيار ملف دائرة .md أو .logiclab محفوظ."
    override val chooseLocalFileBtn = "اختيار ملف محلي"
    override val importBtn = "استيراد"
    override val exportProjectDialogTitle = "تصدير مشروع"
    override val forUserKeyTab = "للمستخدم (مفتاح)"
    override val localFileTab = "ملف Markdown (.md)"
    override val shareKeyPrompt = "شارك هذا المفتاح المكون من 8 رموز ليستورد مستخدم آخر دائرتك:"
    override val copyShareKeyBtn = "نسخ مفتاح المشاركة"
    override val saveCircuitFileDesc = "احفظ هذه الدائرة كملف .md منسق هندسياً (Title Block و BOM و Netlist) على جهازك."
    override val saveToDeviceBtn = "حفظ ملف .md"

    override val joinTeamTitle = "+ الانضمام لفريق"
    override val joinTeamSub = "الصق رمز الدعوة (XXXX أو مخصص) للانضمام لمجموعة"
    override val createTeamTitle = "+ إنشاء فريق جديد"
    override val createTeamSub = "ابدأ فريقاً برمز دعوة XXXX أو مفتاح مخصص"
    override val searchTeamTitle = "البحث عن فريق"
    override val searchTeamSub = "ابحث عن الفِرَق والمجموعات بالاسم أو القائد"
    override val myTeamsCount: (Int) -> String = { c -> "فِرَقي ($c)" }
    override val noTeamsJoined = "لم تنضم إلى أي فريق"
    override val noTeamsJoinedSub = "انضم برمز دعوة من 4 رموز، أو أنشئ فريقك، أو ابحث أعلاه."
    override val leaderBadge = "القائد"
    override val membersAndKey: (Int, String) -> String = { m, k -> "$m عضو | المفتاح: $k" }
    override val leaderAndMembers: (String, Int) -> String = { l, m -> "القائد: $l | $m عضو" }
    override val rolesBtn = "الأدوار"
    override val inviteKeyBtn = "مفتاح الدعوة"
    override val publicCountTab: (Int) -> String = { c -> "العامة ($c)" }
    override val chatCountTab: (Int) -> String = { c -> "المحادثة ($c)" }
    override val membersCountTab: (Int) -> String = { c -> "الأعضاء ($c)" }
    override val noPublicProjectsYet = "لا توجد مشاريع عامة للفريق بعد"
    override val noPublicProjectsSub = "تبقى المشاريع خاصة افتراضياً. يمكن لأي عضو تحويل مشروعه إلى عام من تبويب المشاريع لمشاركته هنا."
    override val projectBySummary: (String, Int, Int, String) -> String = { o, n, w, m -> "بواسطة $o | $n عنصر، $w سلك ($m)" }
    override val noChatMessagesYet: (String) -> String = { name -> "لا توجد رسائل في $name بعد." }
    override val messagePlaceholder: (String) -> String = { name -> "مراسلة $name..." }
    override val teamRolesModTitle = "أدوار الفريق والإدارة"
    override val teamRolesModSub = "ترقية/تخفيض الأعضاء، تخصيص الأدوار والألوان، طرد أو حظر"
    override val customizeBtn = "تخصيص"
    override val promoteBtn = "ترقية"
    override val demoteBtn = "تخفيض"
    override val promotedToast: (String) -> String = { u -> "تمت ترقية $u إلى Admin" }
    override val demotedToast: (String) -> String = { u -> "تم تخفيض $u إلى Standard" }
    override val bannedUsersCount: (Int) -> String = { c -> "الأعضاء المحظورون ($c)" }
    override val unbanBtn = "رفع الحظر"
    override val unbannedToast: (String) -> String = { u -> "تم رفع الحظر عن $u" }
    override val leaveTeamTitle: (String) -> String = { name -> "مغادرة $name؟" }
    override val leaveLeaderTransfer = "أنت قائد الفريق. ستنتقل القيادة تلقائياً إلى أحد المشرفين أو العضو التالي."
    override val leaveLeaderDelete: (String) -> String = { name -> "أنت العضو الوحيد. مغادرتك ستحذف '$name'." }
    override val leaveMemberWarn: (String) -> String = { name -> "لن ترى محادثات أو مشاريع $name ما لم تنضم مجدداً بمفتاح الدعوة." }
    override val leftTeamToast: (String) -> String = { name -> "غادرت $name" }
    override val enterTeamCodeHint: (String) -> String = { hint -> "أدخل رمز الدعوة للفريق '$hint':" }
    override val pasteTeamKeyHint = "الصق رمز الدعوة (XXXX) أو المفتاح المخصص من قائد الفريق:"
    override val inviteKeyExampleLabel = "مفتاح الدعوة (مثلاً A7K2)"
    override val joinBtn = "انضمام"
    override val joinedTeamToast: (String) -> String = { name -> "انضممت إلى $name" }
    override val teamCreatedToast: (String) -> String = { key -> "تم إنشاء الفريق! المفتاح: $key" }
    override val teamNameLabel = "اسم الفريق"
    override val teamDescLabel = "الوصف (اختياري)"
    override val teamInviteKeyInputLabel = "مفتاح الدعوة (XXXX أو مخصص)"
    override val teamShareKeyNote = "شارك هذا المفتاح مع الأعضاء للانضمام ومشاهدة المشاريع العامة والمحادثة."
    override val searchTeamsTitle = "البحث عن الفِرَق"
    override val searchTeamsQueryLabel = "اسم الفريق أو القائد"
    override val noMatchingTeams = "لا توجد فِرَق مطابقة."
    override val enterKeyBtn = "إدخال المفتاح"
    override val teamInviteKeyTitle = "مفتاح دعوة الفريق"
    override val teamInviteKeySub = "ولّد رمز XXXX جديداً أو اكتب مفتاحاً مخصصاً:"
    override val inviteKeyOnlyLabel = "مفتاح الدعوة"
    override val updateKeyBtn = "تحديث المفتاح"
    override val inviteKeyUpdatedToast: (String) -> String = { k -> "تم تحديث مفتاح الدعوة إلى $k" }
    override val teamRolesColorsTitle = "أدوار الفريق والألوان"
    override val tapRoleToCustomize = "اضغط على دور لتخصيص لون شارته:"
    override val colorForRole: (String) -> String = { r -> "لون '$r':" }
    override val addCustomRoleTitle = "إضافة دور مخصص"
    override val roleNameHint = "اسم الدور (مثلاً: مرشد، مراجع)"
    override val addCustomRoleBtn = "إضافة دور مخصص"
    override val manageMemberTitle: (String) -> String = { u -> "إدارة $u" }
    override val currentRoleLabel: (String) -> String = { r -> "الدور الحالي: $r" }
    override val assignRoleLabel = "تعيين دور"
    override val moderationLabel = "الإشراف"
    override val kickBtn = "طرد"
    override val banBtn = "حظر"
    override val memberNowRoleToast: (String, String) -> String = { u, r -> "أصبح $u الآن $r" }
    override val kickedToast: (String, String) -> String = { u, t -> "تم طرد $u من $t" }
    override val bannedToast: (String, String) -> String = { u, t -> "تم حظر $u من $t" }

    override val switchUserTitle = "تبديل المستخدم"
    override val switchUserSub = "اختر حساباً محفوظاً أو سجّل الدخول"
    override val noSavedAccounts = "لا توجد حسابات محفوظة على هذا الجهاز بعد."
    override val signInAnotherAccount = "تسجيل الدخول بحساب آخر"
    override val orgControlTitle = "إدارة المؤسسة"
    override val manageMembersSub = "إدارة حسابات الأعضاء والصلاحيات"
    override val addMemberBtn = "إضافة عضو"
    override val announceBtn = "إعلان"
    override val orgMembersTab: (Int) -> String = { c -> "الأعضاء ($c)" }
    override val orgActivityTab: (Int) -> String = { c -> "النشاط ($c)" }
    override val noOrgMembersYet = "لا توجد حسابات موظفين بعد. اضغط 'إضافة عضو' للإنشاء."
    override val memberLineStats: (String, Int, Int) -> String = { role, age, permsCount -> "$role | العمر $age | $permsCount/6 صلاحيات" }
    override val noOrgActivityYet = "لا يوجد نشاط مسجل بعد لمستخدمي هذه المؤسسة. ستظهر عمليات الدخول والمشاريع والمحادثات هنا تلقائياً."
    override val clearLogBtn = "مسح السجل"
    override val editMemberTitle: (String) -> String = { u -> "تعديل $u" }
    override val addOrgMemberTitle = "إضافة عضو للمؤسسة"
    override val orgAnnouncementTitle = "إعلان المؤسسة"
    override val sendAnnToMembers: (Int) -> String = { c -> "إرسال إشعار إلى جميع أعضاء المؤسسة ($c):" }
    override val annTitleLabel = "عنوان الإعلان"
    override val annMessageLabel = "الرسالة"
    override val roleTitleHint = "المسمى الوظيفي (مثلاً: مهندس، مختبر)"
    override val permissionsLabel = "الصلاحيات"
    override val allowAllBtn = "السماح للكل"
    override val lockAllBtn = "قفل الكل"
    override val permCreateProjects = "إنشاء المشاريع"
    override val permDeleteProjects = "حذف المشاريع"
    override val permEditCanvas = "تعديل اللوحة والأسلاك"
    override val permFullAnalog = "الوضع التماثلي الكامل"
    override val permExportShare = "التصدير والمشاركة"
    override val permImportProjects = "استيراد المشاريع"
}

fun stringsFor(lang: AppLanguage): AppStrings = if (lang == AppLanguage.AR) ArStrings else EnStrings

fun AppPalette.localizedName(s: AppStrings): String = if (s.isArabic) displayNameAr else displayName

fun Kind.localizedLabel(s: AppStrings): String = if (!s.isArabic) label else when (this) {
    Kind.SWITCH -> "مفتاح"
    Kind.BUTTON -> "زر ضغط"
    Kind.CLOCK -> "نبض ساعة"
    Kind.LAMP -> "مصباح"
    Kind.HEX -> "شاشة Hex"
    Kind.BATTERY -> "بطارية"
    Kind.RESISTOR -> "مقاومة"
    Kind.DIODE -> "ثنائي"
    Kind.SPST -> "مفتاح ثنائي"
    else -> label
}

fun paletteGroupLabel(group: String, s: AppStrings): String = when (group) {
    "Gates" -> s.groupGates
    "Inputs" -> s.groupInputs
    "Outputs" -> s.groupOutputs
    "Power" -> s.groupPower
    "Parts" -> s.groupParts
    else -> group
}

fun Lesson.localizedName(s: AppStrings): String = if (!s.isArabic) name else when (key) {
    "Half adder" -> "جامع نصفي"
    "HALF" -> "جامع نصفي"
    "FULLADD" -> "جامع كامل"
    "SR" -> "قلاب SR"
    "LEDRES" -> "LED + مقاومة"
    "NPNSW" -> "مفتاح ترانزستور"
    "POWAND" -> "دارة AND مغذاة"
    "POWANDSWP2" -> "دارة AND مع مفتاح 2p"
    else -> name
}

fun Lesson.localizedIdea(s: AppStrings): String = if (!s.isArabic) idea else when (key) {
    "AND" -> "يكون الخرج 1 فقط عندما تكون كل المدخلات 1."
    "OR" -> "يكون الخرج 1 عندما يكون مدخل واحد على الأقل 1."
    "NOT" -> "يعكس المدخل: يصبح 0 واحداً ويصبح 1 صفراً."
    "XOR" -> "يكون الخرج 1 عندما يختلف المدخلان."
    "NAND" -> "بوابة AND متبوعة ببوابة NOT. بوابة شاملة."
    "NOR" -> "بوابة OR متبوعة ببوابة NOT. بوابة شاملة أيضاً."
    "XNOR" -> "يكون الخرج 1 عندما يتساوى المدخلان."
    "HALF" -> "يجمع بتّين: تعطي XOR المجموع وتعطي AND الحمل."
    "FULLADD" -> "يجمع بتّين مع بت حمل داخل باستخدام دارات XOR و AND و OR."
    "SR" -> "بوابتا NOR داخل 7402 تحفظان بتّاً واحداً. انبض S للضبط و R لإعادة التصفير."
    "LEDRES" -> "بطارية ومقاومة و LED في حلقة مغلقة؛ تحد المقاومة من شدة التيار."
    "NPNSW" -> "تيار قاعدة صغير يفعّل ترانزستور NPN فيضيء المصباح."
    "POWAND" -> "في الوضع الكامل تحتاج الدارة إلى تغذية: Battery+ على الطرف 14 (VCC) و GND على الطرف 7."
    "POWANDSWP2" -> "في الوضع الكامل تستخدم الدارة مفاتيح ثنائية مع مقاومات سحب لأسفل 330Ω نحو GND."
    else -> idea
}
