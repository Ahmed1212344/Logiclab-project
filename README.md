# ⚡ Logic Lab — Interactive Digital & Analog Circuit Simulator
> **Logic Lab is a native, offline-first Android application built with Kotlin and Jetpack Compose that enables students, educators, and electronics enthusiasts to design, simulate, document, and collaborate on digital logic and analog circuits directly on mobile devices.**

![Android](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026--37)-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.02-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Storage](https://img.shields.io/badge/Storage-Jetpack%20DataStore-FFCA28?style=for-the-badge&logo=android&logoColor=black)
![Localization](https://img.shields.io/badge/Languages-EN%20%7C%20AR%20(RTL)-00BFA5?style=for-the-badge)

> **Note:** The app is in Devolpment, so you may Notice some  minor bugs or experimental features.

---

## 📌 Project Overview

**Logic Lab** bridges the gap between theoretical Boolean algebra and practical breadboard electronics on mobile devices. Instead of relying on desktop-only simulators, students can wire real 14-pin 74xx integrated circuits, test sequential feedback loops, inspect paginated truth tables of arbitrary input width, verify analog voltage/current behavior, and collaborate in local classroom teams—completely offline.

### 🎯 Problems Solved
- **For Digital Logic Students:** Instant visual feedback on combinational and sequential circuits (`AND`, `OR`, `XOR`, `NAND`, `NOR`, `Adders`, `Subtractors`, `MUX/DEMUX`, `Latches`, `Flip-Flops`) with automatic `BigInteger`-backed truth table verification.
- **For Electronics Learners:** Realistic Modified Nodal Analysis in **Full Mode** requiring proper `VCC`/`GND` IC power connections, current-limiting resistors, BJT biasing, and pull-down resistors for 2-pin switches.
- **For Classrooms, Labs & Teams:** Multi-tenant **Organization** workspaces with Role-Based Access Control (RBAC), batch student provisioning, and **Team** hubs featuring circuit sharing and multimedia chat—all running locally without external servers.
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
* **Four Dedicated Workspace Tools:**
    * **Move:** Drag components across the grid; tap switches to toggle or hold push buttons.
    * **Wire:** Drag between pins to draw smooth cubic-Bezier wires that glow with a gradient when carrying a `HIGH` (`1`) signal , `LOW` (`0`) signal.
    * **Erase:** Tap any component or wire to remove it.
    * **Label:** Rename components or customize resistance ($\Omega$) and battery voltage ($V$) values.
    * **Table:** Generate truth table with 2^n Input binary value Depending on how many input element exsist in editor.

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

### 5. Multi-User Accounts, Organizations & Teams

* **Individual & Organization Accounts:**
    * **Organizations:** Create institutional workspaces with separated **Owner Login Keys** (`XXXX-XXXX-XXXX`) and rotatable **Member Enrollment Keys** (`XXXX-XXXX`), batch-provision student/employee accounts, configure granular per-user permissions (create, edit, save, delete, Full Mode, import, export), broadcast announcements, and inspect activity logs.
* **Local Study & Engineering Teams (`TeamScreen`):**
    * Create or join teams via invite keys, customize role names and badge colors (`Leader`, `Admin`, `Standard`, or custom roles), moderate members, publish shared team circuits, and collaborate via built-in team chat supporting **text, images, and voice notes**.
* **Bilingual UI (English & Arabic RTL) & Adaptive Themes:** Instant switching between English and Arabic (`LayoutDirection.Rtl`) as well as Light and Dark themes without losing editor state.

---

## 🔒 Security & Privacy Controls

See [`SECURITY.md`](SECURITY.md) for full details:
* **Cryptographic Password Hashing:** Passwords are salted with 16-byte `SecureRandom` salts and hashed locally with `PBKDF2WithHmacSHA256` (12,000 iterations), verified via constant-time `MessageDigest.isEqual`.
* **Cryptographic Key & OTP Generation:** Owner keys, enrollment keys, team keys, temporary credentials, and verification OTPs are generated using `java.security.SecureRandom`.
* **Backup Exclusion & Scoped Storage:** `android:allowBackup="false"`, `backup_rules.xml`, and `data_extraction_rules.xml` prevent sensitive account/key records from leaking into cloud backups; file sharing uses scoped `FileProvider` URIs and SAF.

---

## 📱 App Screenshots

### 1. Splash Screen, Authentication, Home, Project & Settings (Dark Mode)
| Splash Screen | Login Screen | Register Screen | Home Screen | Project Screen | Settings & Appearance |
| :---: | :---: | :---: | :---: || :---: | :---: |
| <img src="docs/screenshots/" width="200" alt="Login Screen" /> | <img src="docs/screenshots/" width="200" alt="Home Light" /> | <img src="docs/screenshots/" width="200" alt="Home Dark" /> | <img src="docs/screenshots/" width="200" alt="Settings Dialog" /> | <img src="docs/screenshots/" width="200" alt="Settings Dialog" /> | <img src="docs/screenshots/" width="200" alt="Settings Dialog" /> | <img src="docs/screenshots/" width="200" alt="Settings Dialog" /> |

### 2. Splash Screen, Authentication, Home, Project & Settings (Dark Mode)
| Splash Screen | Login Screen | Register Screen | Home Screen | Project Screen | Settings & Appearance |
| :---: | :---: | :---: | :---: || :---: | :---: |
| <img src="docs/screenshots/" width="200" alt="Login Screen" /> | <img src="docs/screenshots/" width="200" alt="Home Light" /> | <img src="docs/screenshots/" width="200" alt="Home Dark" /> | <img src="docs/screenshots/" width="200" alt="Settings Dialog" /> | <img src="docs/screenshots/" width="200" alt="Settings Dialog" /> | <img src="docs/screenshots/" width="200" alt="Settings Dialog" /> | <img src="docs/screenshots/" width="200" alt="Settings Dialog" /> |


### 3. Circuit Editor, Rotation, Truth Table, & Full Analog Mode
| Digital Logic Editor | Import & Export Screens | Paginated Truth Table | Full Analog Mode & Warning |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/05_editor_digital.jpg" width="200" alt="Digital Editor" /> | <img src="docs/screenshots/06_rotation.jpg" width="200" alt="Component Rotation" /> | <img src="docs/screenshots/07_truth_table.jpg" width="200" alt="Truth Table" /> | <img src="docs/screenshots/08_full_analog.jpg" width="200" alt="Full Analog Mode" /> |

---

## 🏗️ Project Architecture

```text
app/src/main/java/com/legendAhmed/logiclab/
├── MainActivity.kt                  # Entry point, theme/RTL localization providers, external URI intent handling
├── core/
│   ├── localization/
│   │   ├── Localization.kt          # AppLanguage (EN/AR), CompositionLocals, AppStrings contract
│   │   ├── EnStrings.kt             # English localization strings & lesson translations
│   │   └── ArStrings.kt             # Arabic localization strings & RTL lesson translations
│   ├── model/
│   │   ├── CircuitModels.kt         # Node, Wire, Kind, Role, Mode, Dim geometry, GateUnit, History
│   │   └── UserModels.kt            # UserAccount, OrganizationProfile, RBAC UserPermissions, Team, PBKDF2 security utils
│   └── simulation/
│       ├── CircuitEngine.kt         # Circuit state, Disjoint-Set digital solver, MNA analog matrix solver
│       ├── TruthTableEngine.kt      # BigInteger-backed paginated 2^n truth table evaluator
│       └── DemoTemplates.kt         # 35 categorized Combinational, Sequential & Analog lessons/templates
├── data/
│   ├── Store.kt                     # Asynchronous Jetpack DataStore persistence (with SharedPreferences migration) & SAF storage
│   └── MarkdownCodec.kt             # Structured Markdown (.md) exporter & netlist block parser
└── ui/
    ├── components/
    │   ├── CircuitDrawing.kt        # Compose Canvas rendering for 74xx ICs, analog parts, Bezier wires & signal glows
    │   └── SharedComponents.kt      # Reusable UI cards, badges, headers & controls
    ├── dialogs/
    │   ├── OrganizationDialogs.kt   # Org workspace management, key rotation, member provisioning & activity logs
    │   ├── ProjectDialogs.kt        # Project save/load, external storage & security permission dialogs
    │   └── SettingsDialogs.kt       # Profile customization, language/theme toggles, export & account settings
    ├── screens/
    │   ├── SplashScreen.kt          # Welcome onboarding & interactive quick-start guide
    │   ├── LoginScreen.kt           # Individual & Organization sign-in/registration with OTP verification
    │   ├── HomeScreen.kt            # Project dashboard, lessons browser, notifications & navigation hub
    │   ├── NewProjectScreen.kt      # Blank workspace & template launcher with file import
    │   ├── EditorScreen.kt          # Infinite canvas, multi-touch gestures, component palette & truth table sheet
    │   └── TeamScreen.kt            # Team hub, custom roles, public project sharing & multimedia chat
    └── theme/
        ├── Color.kt                 # Brand gradients, signal colors & dynamic Light/Dark palette (Pal)
        ├── Theme.kt                 # Material 3 LogicLabTheme wrapper & edge-to-edge system bar styling
        └── Type.kt                  # Typography definitions
        
```
### How the Simulation Engine Works (`core/simulation/`)

1. **Digital Solver (`CircuitEngine.settleDigital`):** Uses a Disjoint-Set (`Nets`) structure with path compression to merge connected pins into electrical nets and iteratively evaluates IC gate units (`memo[14]`) until outputs converge—allowing sequential feedback circuits such as **SR Latches and Master-Slave Flip-Flops** to hold state reliably.

2. **Analog Solver (`CircuitEngine.settleAnalog`):** Builds a conductance matrix $A$ and current source vector $b$ using Modified Nodal Analysis (MNA) and solves $Ax = b$ via Gaussian elimination with partial pivoting (`solve`), iteratively resolving non-linear junctions (diodes, LEDs, and NPN/PNP BJT junctions) and flagging overcurrent/overvoltage conditions.

3.**Truth Table Solver (`TruthTableEngine.buildTruthTable`):** Snapshots existing input states, evaluates requested 64-row slices using `BigInteger` bitmasks across all input sources, and restores original states cleanly after settling.


## 🛠️ Tech Stack

* **Language:** Kotlin `2.2.10`

* **UI Framework:** Jetpack Compose (BOM `2026.02.01`, Material Design 3 `1.5.0`, Navigation Compose `2.10.1`)

* **Graphics & Gestures:** Compose `Canvas`, `DrawScope`, `TextMeasurer`, `withTransform`, `pointerInput`, `awaitEachGesture`

* **Concurrency & Media:** Kotlin Coroutines (`Channel` write serialization, `LaunchedEffect` clocks), Android `MediaRecorder` / `MediaPlayer`, `FileProvider`

* **Local Persistence:** Jetpack `DataStore<Preferences>` (`1.1.7`) with automatic `SharedPreferencesMigration` + Android Storage Access Framework (SAF)

* **Build & SDK:** AGP 9.5.3 | Minimum SDK 26 (Android 8.0) | Target & Compile SDK 37

## 🚀 Getting Started

1. **Clone the repository:**

   ```
   git clone https://github.com/Ahmed1212344/Logiclab-project.git
   
   ```

2. **Open in Android Studio:**

   * Launch **Android Studio** (Ladybug or newer recommended).

   * Select **File > Open** and choose the project root directory.

3. **Sync & Run:**

   * Let Gradle sync dependencies automatically.

   * Run the `app` configuration on an Android emulator or physical device.

## 👥 Development Team

* **Level 3 — Computer Science Department - MET**

* Built with Native Android & Jetpack Compose.
