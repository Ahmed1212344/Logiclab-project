package com.legendAhmed.logiclab.core.localization

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.legendAhmed.logiclab.core.model.Kind
import com.legendAhmed.logiclab.core.model.Lesson
import com.legendAhmed.logiclab.core.model.LessonCategory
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
    val showTopHeaderDesc: String
    val hideTopHeaderDesc: String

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
    val ageLabel: String
    val orgInfoTitle: String
    val orgNameLabel: String
    val orgDepartmentLabel: String
    val orgContactLabel: String
    val orgKeyTestLabel: String
    val orgKeyLoginLabel: String
    val orgKeyLoginHint: String
    val orgKeyRequiredError: String
    val enrollKeyGenLabel: String
    val enrollToOrgOption: String
    val enrollToOrgDesc: String
    val enrollKeyLabel: String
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
    val orgCreatedEnrollKeyLabel: String
    val provisionedEmployeesLabel: String
    val orgProvisionHint: String
    val continueBtn: String

    // Home Dashboard & Learn Categories
    val tabProjects: String
    val tabLearn: String
    val tabTeams: String
    val categoryAll: String
    val categoryCombinational: String
    val categorySequential: String
    val categoryRegisters: String
    val categoryCounters: String
    val categoryMemory: String
    val categoryElectronics: String
    val signInBtn: String
    val externalSub: (String) -> String
    val guestSub: String
    val workspaceSub: String
    val signInTeamsToast: String
    val signInPublishToast: String
    val permDisabledCreate: String
    val permDisabledDelete: String
    val permDisabledSave: String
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
    val searchProjectsAndTemplatesHint: String
    val clearSearchDesc: String
    val noSearchResults: (String) -> String
    val clearSearchBtn: String
    val copyProjectDesc: String
    val copyProjectDialogTitle: String
    val renameProjectDesc: String
    val renameProjectDialogTitle: String
    val projectAlreadyExistsToast: (String) -> String
    val copiedProjectToast: (String) -> String
    val renamedProjectToast: (String) -> String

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
    val toolSelect: String
    val toolWire: String
    val toolErase: String
    val toolLabel: String
    val rotateBtn: String
    val pauseBtn: String
    val runBtn: String
    val tableBtn: String
    val fitBtn: String
    val hintReadOnly: String
    val hintMove: String
    val hintSelect: String
    val hintWire: String
    val hintErase: String
    val hintLabel: String
    val removeFullPartsFirst: String
    val holdItemFirstToCopy: String
    val copyItem: (String) -> String
    val pasteItem: (String) -> String
    val copiedItemToast: (String) -> String
    val selectedCountLabel: (Int) -> String
    val copySelectionBtn: String
    val pasteSelectionBtn: String
    val clearSelectionDesc: String
    val copySelectionMenu: (Int) -> String
    val pasteGroupMenu: (Int, Int) -> String
    val copiedGroupToast: (Int, Int) -> String
    val addElementTitle: String
    val groupGates: String
    val groupBlocks: String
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
    val pageOf: (String, String) -> String
    val prevPage: String
    val nextPage: String
    val rowsRange: (String, String, String) -> String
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

    // Settings & Account Deletion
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
    val deleteAccountBtn: String
    val deleteAccountTitle: String
    val deleteAccountConfirm: (String) -> String
    val deleteOrgAccountConfirm: (String) -> String
    val accountDeletedToast: String
    val signInCreateBtn: String
    val switchedAccountToast: (String) -> String
    val chooseExternalFolderToast: String

    // Security & Permissions (Upfront in Settings)
    val securityPermissionsTitle: String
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
    val orgOwnerLoginKeyLabel: String
    val memberEnrollKeyLabel: String
    val regenerateEnrollKeyBtn: String
    val enrolledOrgBadge: String
    val provisionedOrgBadge: String
    val keepPasswordHint: String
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
    val permSaveProjects: String
    val permFullAnalog: String
    val permExportShare: String
    val permImportProjects: String
}

fun stringsFor(lang: AppLanguage): AppStrings = if (lang == AppLanguage.AR) ArStrings else EnStrings

fun AppPalette.localizedName(s: AppStrings): String = if (s.isArabic) displayNameAr else displayName

fun LessonCategory.localizedLabel(s: AppStrings): String = when (this) {
    LessonCategory.ALL -> s.categoryAll
    LessonCategory.COMBINATIONAL -> s.categoryCombinational
    LessonCategory.SEQUENTIAL -> s.categorySequential
    LessonCategory.REGISTERS -> s.categoryRegisters
    LessonCategory.COUNTERS -> s.categoryCounters
    LessonCategory.MEMORY -> s.categoryMemory
    LessonCategory.ELECTRONICS -> s.categoryElectronics
}

fun Kind.localizedLabel(s: AppStrings): String = if (!s.isArabic) label else when (this) {
    Kind.SWITCH -> "مفتاح"
    Kind.BUTTON -> "زر ضغط"
    Kind.CLOCK -> "نبض ساعة"
    Kind.LAMP -> "مصباح"
    Kind.HEX -> "شاشة Hex"
    Kind.D_FF -> "قلاب D"
    Kind.T_FF -> "قلاب T"
    Kind.JK_FF -> "قلاب JK"
    Kind.BC -> "خلية BC"
    Kind.DEC24 -> "مفكك 2×4"
    Kind.ROM24 -> "ذاكرة ROM"
    Kind.BATTERY -> "بطارية"
    Kind.RESISTOR -> "مقاومة"
    Kind.DIODE -> "ثنائي"
    Kind.SPST -> "مفتاح ثنائي"
    else -> label
}

fun paletteGroupLabel(group: String, s: AppStrings): String = when (group) {
    "Gates" -> s.groupGates
    "Blocks" -> s.groupBlocks
    "Inputs" -> s.groupInputs
    "Outputs" -> s.groupOutputs
    "Power" -> s.groupPower
    "Parts" -> s.groupParts
    else -> group
}

fun Lesson.localizedName(s: AppStrings): String = if (!s.isArabic) name else when (key) {
    "AND" -> "بوابة AND"
    "OR" -> "بوابة OR"
    "NOT" -> "بوابة NOT (عاكس)"
    "BUF" -> "مخزن مؤقت BUF"
    "NAND" -> "بوابة NAND"
    "NOR" -> "بوابة NOR"
    "XOR" -> "بوابة XOR"
    "XNOR" -> "بوابة XNOR"
    "HALF", "Half adder" -> "جامع نصفي (Half Adder)"
    "FULLADD" -> "جامع كامل (Full Adder)"
    "HALFSUB" -> "طارح نصفي (Half Subtractor)"
    "FULLSUB" -> "طارح كامل (Full Subtractor)"
    "MUX21" -> "مُجمّع بيانات 2-to-1 MUX"
    "DEMUX12" -> "موزّع بيانات 1-to-2 DEMUX"
    "DEC24" -> "مُفكك شفرة 2-to-4 Decoder"
    "ENC42" -> "مُرمّز 4-to-2 Encoder"
    "COMP1" -> "مقارن بت واحد (Comparator)"
    "PARITY3" -> "مولّد بت التكافؤ الزوجي (3-bit Parity)"
    "SR" -> "قلاب SR ببوابات NOR"
    "SRNAND" -> "قلاب S'R' ببوابات NAND"
    "GATEDSR" -> "قلاب SR متزامن (Gated SR)"
    "DLATCH" -> "قلاب D الشفاف (D Latch)"
    "DFF" -> "قلاب D بحافة النبض (D Flip-Flop)"
    "TFF" -> "قلاب T التبديلي (T Flip-Flop)"
    "LEDRES" -> "LED + مقاومة"
    "NPNSW" -> "مفتاح ترانزستور NPN"
    "PNPSW" -> "مفتاح ترانزستور PNP علوي"
    "NPNNOT" -> "عاكس ترانزستور NPN (NOT)"
    "DIODELED" -> "حماية القطب بالثنائي (Diode + LED)"
    "DIODEOR" -> "بوابة OR بالثنائيات (Diode OR)"
    "DIODEAND" -> "بوابة AND بالثنائيات (Diode AND)"
    "SERIES2" -> "مفاتيح على التوالي (AND)"
    "PARALLEL2" -> "مفاتيح على التوازي (OR)"
    "POWAND" -> "دارة AND مغذاة"
    "POWANDSWP2" -> "دارة AND مع مفتاح 2p"
    else -> curriculumLocalizedNameAr(key) ?: name
}

fun Lesson.localizedIdea(s: AppStrings): String = if (!s.isArabic) idea else when (key) {
    "AND" -> "يكون الخرج 1 فقط عندما تكون كل المدخلات 1."
    "OR" -> "يكون الخرج 1 عندما يكون مدخل واحد على الأقل 1."
    "NOT" -> "يعكس المدخل: يصبح 0 واحداً ويصبح 1 صفراً."
    "BUF" -> "ينقل نفس قيمة المدخل لتقوية الإشارة أو عزلها دون عكس."
    "NAND" -> "بوابة AND متبوعة ببوابة NOT. بوابة شاملة."
    "NOR" -> "بوابة OR متبوعة ببوابة NOT. بوابة شاملة أيضاً."
    "XOR" -> "يكون الخرج 1 عندما يختلف المدخلان."
    "XNOR" -> "يكون الخرج 1 عندما يتساوى المدخلان."
    "HALF" -> "يجمع بتّين: تعطي XOR المجموع وتعطي AND الحمل."
    "FULLADD" -> "يجمع بتّين مع بت حمل داخل باستخدام دارات XOR و AND و OR."
    "HALFSUB" -> "يطرح بتّين: D = A ⊕ B (الفرق)، و Bout = A'·B (الاستلاف)."
    "FULLSUB" -> "يطرح بتّين مع استلاف داخل (Bin) عبر دمج طارحين نصفيين."
    "MUX21" -> "يختار الخرج Y بين I0 أو I1 بناءً على خط الاختيار S."
    "DEMUX12" -> "يوجه المدخل D إلى Y0 عند S=0 أو إلى Y1 عند S=1."
    "DEC24" -> "يفعل مخرجاً واحداً فقط (Y0..Y3) حسب القيمة الثنائية للمدخلين A1,A0."
    "ENC42" -> "يحوّل 4 مدخلات (D3..D0) إلى خرج ثنائي من بتّين (Y1=D2+D3 و Y0=D1+D3)."
    "COMP1" -> "يقارن بين بتّين A و B ويعطي ثلاث نتائج: A>B و A=B و A<B."
    "PARITY3" -> "يحسب بت التكافؤ الزوجي P = A ⊕ B ⊕ C ليكون عدد الوحدات زوجياً."
    "SR" -> "بوابتا NOR داخل 7402 تحفظان بتّاً واحداً. انبض S للضبط و R لإعادة التصفير."
    "SRNAND" -> "قلاب NAND يعمل بالمستوى المنخفض الفعال: S'=0 يضبط Q=1 و R'=0 يصفره."
    "GATEDSR" -> "يقبل مدخلي S و R فقط عندما يكون خط التمكين EN=1 ويحتفظ بالحالة عند EN=0."
    "DLATCH" -> "يتتبع المدخل D عندما يكون EN=1 ويحفظ آخر قيمة عند EN=0 باستخدام NAND و NOT."
    "DFF" -> "مرحلتي رئيسي-تابع (Master-Slave) تلتقطان قيمة D وتحدثان Q مع نبضة الساعة CLK."
    "TFF" -> "يبدّل حالة الخرج Q مع كل نبضة ساعة عندما يكون T=1 عبر تغذية عكسية XOR + D."
    "LEDRES" -> "بطارية ومقاومة و LED في حلقة مغلقة؛ تحد المقاومة من شدة التيار."
    "NPNSW" -> "تيار قاعدة صغير يفعّل ترانزستور NPN فيضيء المصباح."
    "PNPSW" -> "تحكّم بالجانب المرتفع عبر ترانزستور PNP: إغلاق المفتاح يسحب القاعدة للأسفل ويضيء LED."
    "NPNNOT" -> "عاكس منطقي بالترانزستور: يضيء المصباح عندما يكون الدخل 0 وينطفئ عند تشبّع NPN بالدخل 1."
    "DIODELED" -> "ثنائي مستقطب أمامياً (هبوط 0.7V) يحمي قطبية الدارة قبل مقاومة 330Ω والـ LED."
    "DIODEOR" -> "بوابة OR بالثنائيات مع مقاومة سحب لأسفل 1kΩ: أي دخل مرتفع يضيء الـ LED."
    "DIODEAND" -> "بوابة AND بالثنائيات: يسحب أي دخل منخفض عقدة الخرج لأسفل، ويضيء الـ LED فقط عند 1 معاً."
    "SERIES2" -> "مفتاحان موصولان على التوالي مع البطارية: يضيء الـ LED فقط عند إغلاق المفتاحين معاً."
    "PARALLEL2" -> "مفتاحان موصولان على التوازي: يضيء الـ LED عند إغلاق أيّ من المفتاحين."
    "POWAND" -> "في الوضع الكامل تحتاج الدارة إلى تغذية: Battery+ على الطرف 14 (VCC) و GND على الطرف 7."
    "POWANDSWP2" -> "في الوضع الكامل تستخدم الدارة مفاتيح ثنائية مع مقاومات سحب لأسفل 330Ω نحو GND."
    else -> curriculumLocalizedIdeaAr(key) ?: idea
}
