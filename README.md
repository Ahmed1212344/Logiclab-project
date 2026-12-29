# ⚡ Logic Lab — Interactive Digital & Analog Circuit Simulator
> **Logic Lab is a native Android application built with Kotlin, Jetpack Compose, and Firebase Cloud Sync that enables students, educators, and electronics enthusiasts to design, simulate, document, sync across devices, and collaborate on digital logic and analog circuits directly on mobile.**

![Version](https://img.shields.io/badge/Version-V3.8-7C3AED?style=for-the-badge)
![Android](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026--37)-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.02-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Cloud](https://img.shields.io/badge/Cloud-Firebase%20Auth%20%26%20Firestore-FF6F00?style=for-the-badge&logo=firebase&logoColor=white)
![Storage](https://img.shields.io/badge/Local-Jetpack%20DataStore-FFCA28?style=for-the-badge&logo=android&logoColor=black)
![Localization](https://img.shields.io/badge/Languages-EN%20%7C%20AR%20(RTL)-00BFA5?style=for-the-badge)

> **Release:** **V3.8 (`30800`) — Authentication, Google Account & Cloud Updated** (previous builds: `V3.7`, `V3.5.2`, `V3.5`, `V2.4`).

---
## 📱 Requirements

| Requirement | Value |
|---|---|
| Platform | Android |
| Minimum Android Version | Android 7.0 (API 24) |
| Compile SDK | API 36 |
| Target SDK | API 36 |
| Application Version | 3.8 |

Some features require permissions, such as Microphone, Notification and Camera for record and captur image in team Chat.

---
## 📌 Project Overview

**Logic Lab** bridges the gap between theoretical Boolean algebra and practical breadboard electronics on mobile devices. Learners can wire real 14-pin 74xx integrated circuits, test sequential feedback loops, inspect paginated truth tables of arbitrary input width, verify analog voltage/current behavior, and seamlessly synchronize their profile, settings, projects, share codes, and study teams across devices via **Google Account Authentication** and **Cloud Firestore**—while retaining full offline capability via Jetpack DataStore.

### 🎯 Problems Solved
- **For Digital Logic Students:** Instant visual feedback on combinational and sequential circuits (`AND`, `OR`, `XOR`, `NAND`, `NOR`, `Adders`, `Subtractors`, `MUX/DEMUX`, `Latches`, `Flip-Flops`) with automatic `BigInteger`-backed truth table verification.
- **For Electronics Learners:** Realistic Modified Nodal Analysis in **Full Mode** requiring proper `VCC`/`GND` IC power connections, current-limiting resistors, BJT biasing, and pull-down resistors for 2-pin switches.
- **For Cross-Device Workflows:** Automatic Google Sign-In via Jetpack Credential Manager, seamless migration of legacy local accounts, real-time cross-device project & settings sync, and cloud-backed 8-character circuit share codes (`XXXX-XXXX`).
- **For Classrooms, Labs & Teams:** Multi-tenant **Organization** workspaces with Role-Based Access Control (RBAC), batch student provisioning, and cloud-synced **Team** hubs featuring circuit sharing and real-time team chat.
- **For Documentation & Portability:** One-tap export and import of self-contained Markdown (`.md`) and `.logiclab` schematic files containing human-readable Bills of Materials, pin-to-pin netlists, truth tables, and machine-parseable circuit blocks.

---

## 📱 Features

### 1. Dual Simulation Modes

* **Normal Mode (Pure Digital Logic):**
    * Focuses on pure logic behavior (`0` and `1`) using standard 14-pin DIP integrated circuits (`7408` AND, `7432` OR, `7400` NAND, `7402` NOR, `7486` XOR, `74266` XNOR, `7404` NOT, `7407` BUF).
    * Automatically disables `VCC` (pin 14) and `GND` (pin 7) so learners can focus purely on logic gates, switches, push buttons, clocks, lamps, and 7-segment hex displays.

* **Full Mode (Modified Nodal Analog Simulation):**
    * Simulates real electrical behavior including **Batteries**, **Ground (GND)**, **Resistors** (supporting `k` and `M` multipliers like `4.7k` or `1M`), **Diodes**, **2-Pin SPST Switches**, and **NPN / PNP Transistors**.
    * Requires 74xx ICs to be properly powered through pins 14 (`VCC`) and 7 (`GND`).
    * **Overcurrent / Overvoltage Protection Warning:** Automatically calculates real branch currents; if a lamp/LED receives excessive voltage or current (e.g., high battery voltage without a current-limiting resistor), the lamp remains lit (`1`) while displaying a red warning badge (`!`).

### 2. Interactive Infinite Canvas & Multi-Touch Gestures

* **Two-Finger Pinch-to-Zoom & Pan:** Smooth centroid-based zooming (`25%` to `400%`) and panning across the workspace, plus one-finger canvas panning on empty space and a **Fit-to-Screen** control.
* **90° Component Rotation & Copy/Paste:** Select any component in **Move** mode to rotate it in 90-degree increments (automatically updating pin positions and cubic-Bezier wire tangents) or duplicate components with preserved properties and pin roles.
* **Five Dedicated Workspace Tools:**
    * **Move:** Drag components across the grid; tap switches to toggle or hold push buttons.
    * **Wire:** Drag between pins to draw smooth cubic-Bezier wires that glow when carrying a `HIGH` (`1`) or `LOW` (`0`) signal.
    * **Erase:** Tap any component or wire to remove it.
    * **Label:** Rename components or customize resistance ($\Omega$) and battery voltage ($V$) values.
    * **Table:** Generate truth tables with $2^n$ input binary combinations based on the active inputs in the editor.

### 3. Educational Curriculum & Truth Table Engine

* **Unbounded Paginated Truth Table Generator (`TruthTableEngine`):** Evaluates $2^n$ input combinations on demand in 64-row pages using `BigInteger` (removing any input-count ceiling) without disrupting your live switch states.
* **35 Built-In Interactive Lessons & Templates (`DemoTemplates`):**
    * **Combinational Logic (18):** Basic Gates (`AND`, `OR`, `NOT`, `BUF`, `NAND`, `NOR`, `XOR`, `XNOR`), `Half/Full Adders`, `Half/Full Subtractors`, `2-to-1 MUX`, `1-to-2 DEMUX`, `2-to-4 Decoder`, `4-to-2 Encoder`, `1-Bit Comparator`, and `3-Bit Even Parity`.
    * **Sequential Logic (6):** `SR Latch (NOR)`, `S'R' Latch (NAND)`, `Gated SR Latch`, `Gated D Latch`, `Master-Slave D Flip-Flop`, and `T Flip-Flop`.
    * **Analog & Electronics (11):** `LED + Resistor`, `NPN Transistor Switch`, `PNP High-Side Switch`, `NPN Inverter (NOT)`, `Diode Polarity & Protection`, `Diode AND/OR Gates`, `Series/Parallel Switches`, and `Powered 74xx ICs`.
* **60-Step Undo / Redo History:** Full state snapshot history (`History`) for fearless circuit experimentation.

### 4. Markdown Schematic Codec & File Interoperability

* **Rich Markdown Export (`MarkdownCodec`):** Generates structured `.md` schematic documents containing:
    * **Circuit Overview & Explanation** (mode, component/net counts, operating summary)
    * **Bill of Materials (BOM)** (designators, types, values, labels)
    * **Netlist Connections** (human-readable pin-to-pin wiring table)
    * **Truth Table Snapshot**
    * **Embedded ```` ```logiclab ```` Netlist Block** (`M|`, `N|`, `W|`)
* **System-Wide File Opening:** Registering `.md` and `.logiclab` intent filters allows opening schematics directly from Android file managers, shares, or Storage Access Framework (SAF) folders via scoped `FileProvider` URIs.

### 5. Multi-User Accounts, Organizations & Cloud Teams

* **Individual & Organization Accounts:**
    * **Organizations:** Create institutional workspaces with separated **Owner Login Keys** (`XXXX-XXXX-XXXX`) and rotatable **Member Enrollment Keys** (`XXXX-XXXX`), batch-provision student/employee accounts, configure granular per-user permissions (create, edit, save, delete, Full Mode, import, export), broadcast announcements, and inspect activity logs.
* **Cloud-Synced Study & Engineering Teams (`TeamScreen`):**
    * Create or join teams via invite keys synced to Cloud Firestore, customize role names and badge colors (`Leader`, `Admin`, `Standard`, or custom roles), moderate/ban members, publish shared team circuits, and collaborate via built-in team chat supporting **real-time text messages** (plus local image and voice notes).
* **Bilingual UI (English & Arabic RTL) & Adaptive Themes:** Instant switching between English and Arabic (`LayoutDirection.Rtl`) as well as Light/Dark themes and multiple accent palettes without losing editor state.

### 6. Authentication, Google Account & Cross-Device Cloud Sync (New in V3.8)

* **Google Sign-In & Clean Sign-Out:** Native Google Account sign-in powered by Jetpack `CredentialManager` and Firebase Authentication (`GoogleAuthHelper`), non-blocking auto-sign-in across launches, and full **Sign Out of Google** in Settings.
* **Legacy Local Account Migration (`LegacyMigrationScreen`):** Guided verification screen allowing existing pre-V3.8 local accounts to link a verified Google account while preserving 100% of saved projects, roles, and permissions.
* **Real-Time Cross-Device Sync (`AccountSyncRepository` & `AccountSyncController`):** Bidirectional Firestore synchronization across devices for:
    * Profile identity, custom **nickname**, and **avatar icon**
    * Appearance & workspace settings (**Light/Dark mode**, **Follow System**, **Accent Palette**, **Language EN/AR**, and **Canvas Grid**)
    * Saved projects (creation, updates, renames, and soft deletes with timestamps)
    * Teams and real-time team chat messages
    * Live **Cloud Sync Status** card & manual **Sync** button right inside **Settings** with explicit short Firestore error reporting (`PERMISSION_DENIED`, `TIMEOUT`, etc.)
* **Cloud 8-Character Share & Import Project Codes (`XXXX-XXXX`):** Export any circuit to a cloud-backed share code and import it on another device—with 12-second timeouts, direct cloud writes, and automatic local DataStore fallback.

### 7. Remote Policy, Update Checker & Developer Console (New in V3.8)

* **What's New in V3.8 (`WhatsNewScreen`):** Dedicated in-app feature showcase screen accessible from the **Splash** screen (`V3.8`) and **Settings → What's New in V3.8**.
* **In-App Check for Updates & Access Gate (`AccessScreens`):** Live check in **Settings → Check for Updates** (`V3.8` / `30800`), plus clean maintenance mode, blacklist/whitelist, and force-update screens with safe `https://` release links.
* **Role-Gated Developer Console (`DevConsoleScreen`):** Maintainer-only console backed by Cloud Firestore security rules for managing global maintenance mode, minimum/latest app versions, feature flags, per-version overrides, access rules, connected devices, and admin allowlists.

---

## 🔒 Security & Privacy Controls

See [`SECURITY.md`](SECURITY.md) for full details:
* **Google Identity & Verified Email Enforcement:** Cloud profile writes and developer console privileges require a Firebase-authenticated user with a verified email (`request.auth.token.email_verified == true`), enforced server-side in `firestore.rules`.
* **Cryptographic Password Hashing:** Local passwords are salted with 16-byte `SecureRandom` salts and hashed with `PBKDF2WithHmacSHA256` (12,000 iterations), verified via constant-time `MessageDigest.isEqual`.
* **Cryptographic Key & OTP Generation:** Owner keys, enrollment keys, team keys, share codes, temporary credentials, and verification OTPs use `java.security.SecureRandom`.
* **No Hardcoded Bootstrap Secrets:** Bootstrap developer identity is injected at build time via `BuildConfig.BOOTSTRAP_DEV_EMAIL` (`secrets.properties` / environment variable) and excluded from public version control.
* **Backup Exclusion & Scoped Storage:** `android:allowBackup="false"`, `backup_rules.xml`, and `data_extraction_rules.xml` prevent sensitive account/key records from leaking into cloud backups; file sharing uses scoped `FileProvider` URIs and SAF.

---

## 📱 App Screenshots

All screenshots below are captured directly from **Logic Lab** on Android.

### 1. Onboarding & Authentication
| Splash & Quick Guide | Login Screen | Register Screen |
| :---: | :---: | :---: |
| <img src="docs/screenshots/Screenshot_20261223_202430_Logiclab.jpg" width="210" alt="Splash and Quick Guide" /> | <img src="docs/screenshots/Screenshot_20261223_202439_Logiclab.jpg" width="210" alt="Login Screen" /> | <img src="docs/screenshots/Screenshot_20261223_202452_Logiclab.jpg" width="210" alt="Register Screen" /> |
| Workbench overview, `V3.8` What's New & Quick Guide | User / Organization login, Google Sign-In & Guest mode | Account creation & organization enrollment |

### 2. Home Hub, Lessons, Teams, New Project & Settings
| Projects Tab | Learn Tab | Teams Tab | New Project | Settings & Themes |
| :---: | :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/Screenshot_20261223_202610_Logiclab.jpg" width="165" alt="Home Projects Tab" /> | <img src="docs/screenshots/Screenshot_20261223_202653_Logiclab.jpg" width="165" alt="Home Learn Tab" /> | <img src="docs/screenshots/Screenshot_20261223_202658_Logiclab.jpg" width="165" alt="Home Teams Tab" /> | <img src="docs/screenshots/Screenshot_20261223_202717_Logiclab.jpg" width="165" alt="New Project Screen" /> | <img src="docs/screenshots/Screenshot_20261223_202801_Logiclab.jpg" width="165" alt="Settings and Accent Themes" /> |

### 3. Circuit Editor, Import/Export, Truth Table & Full Analog Mode
| Digital Editor (Normal) | Import Project | Export Project | Truth Table | Full Analog & Warning |
| :---: | :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/Screenshot_20261223_202823_Logiclab.jpg" width="165" alt="Digital Circuit Editor" /> | <img src="docs/screenshots/Screenshot_20261223_202917_Logiclab.jpg" width="165" alt="Import Project Dialog" /> | <img src="docs/screenshots/Screenshot_20261223_202930_Logiclab.jpg" width="165" alt="Export Project Dialog" /> | <img src="docs/screenshots/Screenshot_20261223_202946_Logiclab.jpg" width="165" alt="Truth Table Dialog" /> | <img src="docs/screenshots/Screenshot_20261223_203027_Logiclab.jpg" width="165" alt="Full Analog Mode with Overcurrent Warning" /> |

### 4. V3.8 New Screens & Cloud Features Showcase
| Screen / Dialog | Purpose in V3.8 |
| :--- | :--- |
| **What's New in V3.8 (`WhatsNewScreen`)** | Full-screen release showcase accessible from **Splash (`V3.8`)** and **Settings → What's New in V3.8**, detailing Google Sign-In, Legacy Migration, Cloud Sync, Cloud Share/Import Codes, Cloud Teams, and Developer Controls. |
| **Google Sign-In & Migration (`GoogleAuthGateScreen` / `LegacyMigrationScreen`)** | Credential Manager Google account picker and legacy local-to-verified Google account migration preserving existing local projects and roles. |
| **Settings Cloud Sync & Update Checker (`SettingsDialog`)** | Live Cloud Sync status bar (`Synced · N projects · N teams`), one-tap manual **Sync** button, **Check for Updates**, **What's New in V3.8**, and **Sign Out of Google**. |
| **Cloud Share & Import Dialogs (`ProjectDialogs`)** | Generates cloud-backed 8-character codes (`XXXX-XXXX`) across devices with local fallback and explicit Firestore status codes. |
| **Developer Console (`DevConsoleScreen`)** | Role-gated remote management for App Policy, Maintenance Mode, Force Updates, Global Feature Flags, Per-Version Overrides, Access Rules, and Connected Devices. |
| **Access Restricted Gate (`AccessScreens`)** | Enforces maintenance notices, account/device access rules, and minimum-version updates with release link and retry actions. |

---

## 🏗️ Project Architecture

```text
app/src/main/java/com/legendAhmed/logiclab/
├── MainActivity.kt                  # Entry point, Google Credential auto-sign-in, IO repo init, localization & routing
├── core/
│   ├── localization/
│   │   ├── Localization.kt          # AppLanguage (EN/AR), CompositionLocals, AppStrings contract
│   │   ├── EnStrings.kt             # English localization strings & lesson translations
│   │   └── ArStrings.kt             # Arabic localization strings & RTL lesson translations
│   ├── model/
│   │   ├── CircuitModels.kt         # Node, Wire, Kind, Role, Mode, Dim geometry, GateUnit, History
│   │   ├── RemoteControlModels.kt   # AppPolicy, AccessRule, FeatureFlags, VersionOverrides & PolicyEvaluator
│   │   └── UserModels.kt            # UserAccount, OrganizationProfile, RBAC UserPermissions, Team, PBKDF2 utils
│   └── simulation/
│       ├── CircuitEngine.kt         # Circuit state, Disjoint-Set digital solver, MNA analog matrix solver
│       ├── TruthTableEngine.kt      # BigInteger-backed paginated 2^n truth table evaluator
│       └── DemoTemplates.kt         # 35 categorized Combinational, Sequential & Analog lessons/templates
├── data/
│   ├── Store.kt                     # Jetpack DataStore persistence, SAF storage & remote sync merge helpers
│   ├── GoogleAuthHelper.kt          # Jetpack CredentialManager Google Sign-In & Firebase Auth linking/sign-out
│   ├── AccountSyncRepository.kt     # Firestore sync for profiles, settings, projects, teams, chat & share codes
│   ├── RemoteControlRepository.kt   # Firestore policy, access rules, device telemetry & admin verification
│   ├── FirestoreErrorHandler.kt     # Structured Firestore error logging & diagnostics
│   └── MarkdownCodec.kt             # Structured Markdown (.md) exporter & netlist block parser
└── ui/
    ├── AccountSyncController.kt     # Bidirectional live sync lifecycle, SyncStatus StateFlow & manual Sync
    ├── viewmodel/
    │   ├── AppViewModel.kt          # Root app navigation, theme/language state & migration triggers
    │   ├── HomeViewModel.kt         # Home dashboard, project management & dialogs state
    │   ├── EditorViewModel.kt       # Editor canvas, tools, selection & share/export state
    │   ├── LoginViewModel.kt        # Sign-in/registration & OTP verification state
    │   ├── TeamViewModel.kt         # Teams & chat UI state
    │   ├── RemoteControlViewModel.kt# Effective policy evaluation & remote updates stream
    │   └── DevConsoleViewModel.kt   # Developer Console remote mutations & telemetry state
    ├── components/
    │   ├── CircuitDrawing.kt        # Compose Canvas rendering for 74xx ICs, analog parts, Bezier wires & glows
    │   └── SharedComponents.kt      # Reusable UI cards, badges, headers & controls
    ├── dialogs/
    │   ├── OrganizationDialogs.kt   # Org workspace management, key rotation, member provisioning & activity logs
    │   ├── ProjectDialogs.kt        # Project save/load, cloud 8-char share/import & external storage dialogs
    │   └── SettingsDialogs.kt       # Profile customization, Cloud Sync status/manual Sync, Updates & Sign Out
    ├── screens/
    │   ├── SplashScreen.kt          # Welcome onboarding, V3.8 What's New entry & interactive quick-start guide
    │   ├── WhatsNewScreen.kt        # V3.8 Features Showcase screen (EN/AR)
    │   ├── LoginScreen.kt           # Google Sign-In, Individual & Organization auth with OTP verification
    │   ├── HomeScreen.kt            # Project dashboard, lessons browser, notifications & navigation hub
    │   ├── NewProjectScreen.kt      # Blank workspace & template launcher with file import
    │   ├── EditorScreen.kt          # Infinite canvas, multi-touch gestures, component palette & truth table
    │   ├── TeamScreen.kt            # Cloud-synced team hub, custom roles, project sharing & real-time chat
    │   ├── AccessScreens.kt         # GoogleAuthGateScreen, LegacyMigrationScreen & AccessRestrictedScreen
    │   ├── DevConsoleScreen.kt      # Developer Console container & policy controls
    │   ├── DevConsoleAccessAndDevices.kt # Access rules, connected devices & admin management tabs
    │   └── DevConsoleTogglesAndVersions.kt # Global feature flags & per-version disable overrides
    └── theme/
        ├── Color.kt                 # Brand gradients, signal colors & dynamic Light/Dark palette (Pal)
        ├── Theme.kt                 # Material 3 LogicLabTheme wrapper & edge-to-edge system bar styling
        └── Type.kt                  # Typography definitions & TechMonoFont
```

### How the Simulation Engine Works (`core/simulation/`)

1. **Digital Solver (`CircuitEngine.settleDigital`):** Uses a Disjoint-Set (`Nets`) structure with path compression to merge connected pins into electrical nets and iteratively evaluates IC gate units (`memo[14]`) until outputs converge—allowing sequential feedback circuits such as **SR Latches and Master-Slave Flip-Flops** to hold state reliably.
2. **Analog Solver (`CircuitEngine.settleAnalog`):** Builds a conductance matrix $A$ and current source vector $b$ using Modified Nodal Analysis (MNA) and solves $Ax = b$ via Gaussian elimination with partial pivoting (`solve`), iteratively resolving non-linear junctions (diodes, LEDs, and NPN/PNP BJT junctions) and flagging overcurrent/overvoltage conditions.
3. **Truth Table Solver (`TruthTableEngine.buildTruthTable`):** Snapshots existing input states, evaluates requested 64-row slices using `BigInteger` bitmasks across all input sources, and restores original states cleanly after settling.

---

## 🛠️ Tech Stack

* **Language:** Kotlin `2.2.10`
* **UI Framework:** Jetpack Compose (BOM `2026.02.01`, Material Design 3 `1.5.0`, Navigation Compose `2.10.1`)
* **Authentication & Cloud:** Firebase BOM `34.14.1` (Firebase Auth & Cloud Firestore), Jetpack Credential Manager (`1.3.0`), Google Identity (`googleid 1.1.1`)
* **Graphics & Gestures:** Compose `Canvas`, `DrawScope`, `TextMeasurer`, `withTransform`, `pointerInput`, `awaitEachGesture`
* **Concurrency & Media:** Kotlin Coroutines (`kotlinx-coroutines-play-services 1.10.2`, `Channel` write serialization, `LaunchedEffect` clocks), Android `MediaRecorder` / `MediaPlayer`, `FileProvider`
* **Local Persistence:** Jetpack `DataStore<Preferences>` (`1.1.7`) with automatic `SharedPreferencesMigration` + Android Storage Access Framework (SAF)
* **Build & SDK:** AGP `9.5.3` | Minimum SDK `26` (Android 8.0) | Target & Compile SDK `37`

---

## 🚀 Getting Started

1. **Clone the repository:**

   ```bash
   git clone https://github.com/Ahmed1212344/Logiclab-project.git
   ```

2. **Open in Android Studio:**

   * Launch **Android Studio** (Ladybug or newer recommended).
   * Select **File > Open** and choose the project root directory.

3. **Private Maintainer Configuration (Owner Builds Only):**

   * Firebase configuration (`app/google-services.json`, `firebase_applet_config.xml`), `secrets.properties` (`BOOTSTRAP_DEV_EMAIL`), and release signing keystores are intentionally excluded from public Git so forks never receive private credentials.
   * To build with your own Firebase project, place your `google-services.json` under `app/`, configure `firestore_database_id` if using a named Firestore database, and deploy `firestore.rules`.

4. **Sync & Run:**

   * Let Gradle sync dependencies automatically.
   * Run the `app` configuration on an Android emulator or physical device.

---

## 🔄 Updating Installed APKs (In-Place Upgrade)

Installing a newer official GitHub Release APK will **overwrite the previous version in place** and preserve your local projects as long as:

* The package ID (`com.legendAhmed.logiclab`) stays unchanged.
* The release `versionCode` increases with every build (`V3.8` is `30800`; previous releases: `V3.7`, `V3.5.2`, `V3.5`, `V2.4`).
* The APK is signed with the same maintainer keystore as previous GitHub releases.

Inside the app, tap **Settings → Check for Updates** to see whether a newer release is available on GitHub Releases, or **Settings → What's New in V3.8** to review what changed.

---

## 👥 Development Team

* **Level 3 — Computer Science Department - MET**
* Built with Native Android & Jetpack Compose.
