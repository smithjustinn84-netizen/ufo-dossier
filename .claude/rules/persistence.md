---
paths:
  - "data/**"
  - "domain/src/**/model/**/*.kt"
---

# Save format and Room

- `CaseState` is stored as JSON in Room (`data/.../local/CaseDao.kt`, table `case_state`, column
  `stateJson`). Players' saves must keep loading: a renamed or removed field in a serialized model
  breaks old saves unless the repository's fallback handles it.
- Schema changes need a Room migration and an exported schema in `data/schemas/`.
- Tests to update or run (details in `docs/testing.md`):
  - `RoomCaseRepositoryTest` (host): JSON round-trip, unknown keys, corrupt/legacy/old-schema fallback.
  - `InMemoryCaseDaoContractTest` (`:core:testing`) keeps the fake DAO in step with the real one.
  - `CaseDaoTest` and `DossierDatabaseMigrationTest` (`data/_gradle_only/androidDeviceTest`) need a device
    and are parked: the Kotlin Toolchain build can't run device tests yet. Until it can, check migrations by
    hand (open an old save on a device) and say so when finishing a schema change.
