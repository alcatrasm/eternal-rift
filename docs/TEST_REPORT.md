# Test Report — Eternal Rift: Idle Ascension

## 1. Automated JVM & Robolectric Suite (`gradle :app:testDebugUnitTest`)
- **Result**: `BUILD SUCCESSFUL` (All tests passed)
- **Covered Suites**:
  - `EternalRiftUnitTests`:
    - `BigNum` `1e1200+` arithmetic, formatting (Standard/Scientific/Engineering), `NaN`/`Infinity`/negative clamping, exact geometric series `bulkCost` & `maxAffordable`.
    - `ContentValidator.validateAll()`: 0 validation issues across 12 worlds, 60 enemies, 12 bosses, 32 equipment, 151 upgrades, 106 acyclic reachable skill nodes, 20 companions, 10 buildings, 52 recipes, 10 NPCs, 104 cycle-free quests, and 156 achievements.
    - `EconomyCalculator`: Offline reward cap & negative clock-skew rejection, Ascension non-double-conversion, 10m–90d Progression Simulator stability.
    - `GameEngine`: Gravity, jump, double-jump, ground landing, and World Boss spawning.
    - `GameStrings`: Distinct TR/EN localization coverage.
  - `ExampleRobolectricTest` (API 36):
    - `R.string.app_name` equals `"Eternal Rift"`.
    - `SaveCodec` JSON roundtrip, SHA-256 tamper detection, and legacy v1→v2 migration.
    - `LocalSaveRepository` (Room in-memory DB) automatic recovery from backup slot on primary slot corruption.

## 2. Firestore Security Rules Suite (`firestore.test.js`)
- **Result**: `4/4 PASS` against local Firestore emulator (`127.0.0.1:8085`)
- **Verified Rules**:
  - Unauthenticated reads/writes rejected (`PERMISSION_DENIED`).
  - Authenticated owner read/write to `/users/{uid}/saves/{slotId}` with valid native schema allowed.
  - Cross-user read/write blocked (`PERMISSION_DENIED`).
  - Malformed/tampered payload (missing fields, immutable `userId` change) rejected (`PERMISSION_DENIED`).
- **Deployment**: Rules deployed to named database via `fax.DeployRules`.
