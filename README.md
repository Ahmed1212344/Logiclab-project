# ⚡ Logic Lab — Interactive Digital & Analog Circuit Simulator
> **Logic Lab is A native, offline-first Android application built with Kotlin and Jetpack Compose that allows students and electronics enthusiasts to design, simulate, and test digital logic circuits and basic analog electronics directly on their mobile devices.**

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Offline First](https://img.shields.io/badge/Storage-Local%20SharedPreferences-FFCA28?style=for-the-badge&logo=android&logoColor=black)

> **Note:** The app is actively evolving, so you may encounter minor bugs or experimental features.



---

## 📌 Project Overview

**Logic Lab** bridges the gap between theoretical Boolean algebra and practical breadboard electronics on mobile devices. Instead of relying on desktop-only simulators, students can wire real 14-pin 74xx integrated circuits, test sequential feedback loops, inspect live truth tables, and verify analog voltage/current behavior anywhere—completely offline.

### 🎯 Problems Solved
- **For Digital Logic Students:** Instant visual feedback on combinational and sequential circuits (`AND`, `OR`, `XOR`, `NAND`, `NOR`, `Half/Full Adders`, `SR Latches`) with automatic truth table verification.
- **For Electronics Learners:** Realistic nodal analysis in **Full Mode** requiring proper `VCC`/`GND` IC power connections, current-limiting resistors, and pull-down resistors for 2-pin switches.
- **For Multi-User / Shared Devices:** Local multi-account authentication so each student maintains their own isolated workspace and saved projects without needing an external server or internet connection.

---


## 📱 Features

### 1. Dual Simulation Modes

* **Normal Mode (Pure Digital Logic):**

  * Focuses on pure logic behavior (`0` and `1`) using standard 14-pin DIP integrated circuits (`7408` AND, `7432` OR, `7400` NAND, `7402` NOR, `7486` XOR, `74266` XNOR, `7404` NOT, `7407` BUF).

  * Automatically disables `VCC` (pin 14) and `GND` (pin 7) so users can focus purely on logic gates, switches, push buttons, clocks, lamps, and 7-segment hex displays.

* **Full Mode (Modified Nodal Analog Simulation):**

  * Simulates real electrical behavior including **Batteries**, **Ground (GND)**, **Resistors** (supporting `k` and `M` multipliers like `4.7k` or `1M`), **Diodes**, **SPST Switches**, and **NPN / PNP Transistors**.

  * Requires 74xx ICs to be properly powered through pins 14 (`VCC`) and 7 (`GND`).

  * **Overcurrent / Overvoltage Protection Warning:** Automatically calculates real branch currents; if a lamp/LED receives excessive voltage/current (e.g., high battery voltage without a proper current-limiting resistor), the lamp stays lit (`1`) while displaying a red warning badge (`!`).

### 2. Interactive Infinite Canvas & Multi-Touch Gestures

* **Two-Finger Pinch-to-Zoom & Pan:** Smooth centroid-based zooming (`25%` to `400%`) and panning across the workspace, plus one-finger canvas panning on empty space and a **Fit-to-Screen** button.
 
* **90° Component Rotation:** Select any component in **Move** mode and tap **Rotate ↻** to rotate it in 90-degree increments while keeping its center aligned and updating pin coordinates and wire tangents automatically.

* **Four Dedicated Workspace Tools:**

  * **Move:** Drag components freely across the grid; tap switches to toggle or hold push buttons.

  * **Pan / Wire:** Drag between pins to draw smooth cubic-Bezier wires that glow with a gradient when carrying a `HIGH` (`1`) signal. Tap IC pins to cycle pin roles (`In`, `Out`, `NC`).

  * **Erase:** Tap any component or wire to remove it.

  * **Label:** Rename components or customize resistance ($\Omega$) and battery voltage ($V$) values.

### 3. Educational & Productivity Tools

* **Automatic Truth Table Generator:** Evaluates all $2^n$ input combinations (up to 11 inputs) in real time and displays a formatted truth table without disrupting your current switch states.

* **Interactive Lessons & Templates:** Built-in step-by-step lessons and ready-to-run templates (*Half Adder*, *Full Adder*, *SR Latch*, *LED + Resistor*, *Transistor Switch*, and *Powered AND IC*).

* **Undo / Redo History:** 60-step state snapshot history (`History`) for fearless experimentation.

* **Offline Local Persistence:** Saves and loads projects locally in application via `SharedPreferences` using a lightweight pipe-delimited serialization format (`M|`, `N|`, `W|`).

* **Adaptive Light & Dark Themes:** Automatically syncs with the Android system theme while also providing an instant in-app Light/Dark mode toggle without losing editor state.
  
  ---
  
## 📱 App Screenshots

> *(Add your captured screenshots to `docs/screenshots/` to display them in the gallery below)*

### 1. Authentication, Home, & Settings (Light & Dark Mode)
| Login & Register | Home (Light Mode) | Home (Dark Mode) | Settings & Appearance |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/01_login.jpg" width="200" alt="Login Screen" /> | <img src="docs/screenshots/02_home_light.jpg" width="200" alt="Home Light" /> | <img src="docs/screenshots/03_home_dark.jpg" width="200" alt="Home Dark" /> | <img src="docs/screenshots/04_settings.jpg" width="200" alt="Settings Dialog" /> |

### 2. Circuit Editor, Rotation, Truth Table, & Full Analog Mode
| Digital Logic Editor | Component Rotation | Paginated Truth Table | Full Analog Mode & Warning |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/05_editor_digital.jpg" width="200" alt="Digital Editor" /> | <img src="docs/screenshots/06_rotation.jpg" width="200" alt="Component Rotation" /> | <img src="docs/screenshots/07_truth_table.jpg" width="200" alt="Truth Table" /> | <img src="docs/screenshots/08_full_analog.jpg" width="200" alt="Full Analog Mode" /> |

---

## For Developers Section

## 🏗️ Project Architecture


```
app/logiclab
├── MainActivity.kt          # App entry point, Navigation, HomeScreen, EditorScreen, Canvas rendering & gestures
├── Model.kt                 # Data models (Node, Wire, Kind), Geometry (Dim), Digital & Nodal Solvers, Store & History
└── ui.theme/
    ├── Color.kt             # Brand gradients, signal colors, and dynamic Light/Dark palette (Pal)
    ├── Theme.kt             # Material 3 LogicLabTheme wrapper & system status bar styling
    └── Type.kt              # Typography definitions

```
### How the Simulation Engine Works (`Model.kt`)

1. **Digital Solver (`settleDigital`):** Uses a Disjoint-Set (`Nets`) structure to merge connected pins into electrical nets and iteratively evaluates IC gate units (`memo[14]`) until outputs converge—allowing sequential feedback circuits like **SR Latches** to hold state reliably.

2. **Analog Solver (`settleAnalog`):** Builds a conductance matrix $A$ and current source vector $b$ using **Modified Nodal Analysis (MNA)** and solves $Ax = b$ via **Gaussian elimination with partial pivoting (`solve`)**, iteratively resolving non-linear junctions (diodes, LEDs, and BJT base-emitter junctions).


## 🛠️ Tech Stack

* **Language:** Kotlin

* **UI Framework:** Jetpack Compose (Material Design 3)

* **Graphics & Gestures:** Compose `Canvas`, `DrawScope`, `TextMeasurer`, `withTransform`, `pointerInput`

* **Concurrency:** Kotlin Coroutines (`LaunchedEffect` for real-time clock pulses)

* **Local Storage:** Android `SharedPreferences`

* **Minimum SDK:** Android 7.0 (API 24) / Target SDK 35

## 🚀 Getting Started

1. **Clone the repository:**

   ```
   git clone https://github.com/your-username/logic-lab.git
   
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
