---
paths:
  - "data/**"
  - "domain/src/commonMain/**/model/**/*.kt"
---

# Save format and Room

- `CaseState` is stored as JSON in Room (`data/.../local/CaseDao.kt`, table `case_state`, column
  `stateJson`). Players' saves must keep loading: a renamed or removed field in a serialized model
  breaks old saves unless the repository's fallback handles it.
- Schema changes need a Room migration and an exported schema in `data/schemas/`.
- Tests to update or run (details in `docs/testing.md`):
  - `RoomCaseRepositoryTest` (host): JSON round-trip, unknown keys, corrupt/legacy/old-schema fallback.
  - `InMemoryCaseDaoContractTest` (`:core:testing`) keeps the fake DAO in step with the real one.
  - `CaseDaoTest` and `DossierDatabaseMigrationTest` (`data/src/androidDeviceTest`) need a device:
    `ANDROID_SERIAL=emulator-5554 ./gradlew :data:connectedAndroidDeviceTest`.
