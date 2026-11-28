---
paths:
  - "feature/**/*.kt"
  - "core/ui/**/*.kt"
  - "core/designsystem/**/*.kt"
---

# Compose UI changes

- Check UI changes with previews first, not the emulator. Listing and rendering: `docs/previews.md`
  (render through `"?:androidApp" --all`; a `ClassNotFoundException ...AnimateValueAsStateToolingHandle`
  log is harmless, so check the output PNG instead of the exit message).
- Build preview state from `PreviewFixtures` (`core/ui/.../preview/PreviewFixtures.kt`), never from
  hand-written `CaseState.copy(...)`, so every preview shows a state the game can reach.
- Some screen previews back the screenshot tests. If you change their output, update the references
  as `docs/testing.md` describes, and check `jj st` lists every new PNG (large ones can be skipped by jj).
- Features never depend on each other. Shared pieces go down into `:core:*` or `:domain`.
