# Linting and static analysis

Two tools run over the code, and one task runs both:

```bash
./gradlew lintAll
```

`lintAll` runs detekt on every project, plus Android Lint on `:androidApp` (`lintDebug`) and on
every KMP module (`lintAndroidMain`, applied by the `ufo.kmp.library` convention plugin). Run it before finishing a change. `./gradlew check` also runs detekt.

## detekt

[detekt](https://detekt.dev) 2.0 (`dev.detekt`, configured in the root `build.gradle.kts`) runs three rule sets:

- **detekt's own rules**: complexity, naming, potential bugs, style and so on.
- **ktlint** (`detekt-rules-ktlint-wrapper`): formatting. The style comes from `.editorconfig`
  (`ktlint_official`, 120 columns).
- **Compose rules** (`io.nlopez.compose.rules:detekt`): modifier conventions, state hoisting,
  lambdas captured by effects, and similar checks.

```bash
./gradlew detekt                            # check every project
./gradlew :feature:terminal:detekt          # one module
./gradlew detekt -PdetektAutoCorrect=true   # apply auto-fixes (formatting, imports, trailing commas)
```

The plain `detekt` task analyses every `src/**/*.kt` file and the module's `*.kts`, without type resolution.
The type-resolved variants (`detektMainAndroid`, `detektDebug`, …) exist but are not wired in yet.

Reports: `<module>/build/reports/detekt/detekt.{html,sarif}`.

### Configuration

`config/detekt/detekt.yml` holds overrides only. Everything else is detekt's default config
(`buildUponDefaultConfig = true`). Some notable choices:

- `MagicNumber` is off. Geometry, animation timings, shader parameters and puzzle tuning values are
  clearer inline.
- `@Composable` functions are exempt from `FunctionNaming`, `LongMethod`, `LongParameterList`
  and `CyclomaticComplexMethod`. Screenshot tests and review cover UI size.
- Scenario content in `domain/scenario/cases/` is exempt from line length and `LongMethod`.
- `PreviewPublic` and `PreviewAnnotationNaming` are off. Previews are shared with `:androidApp`
  screenshot tests, and `@FormFactorPreviews` / `@FontScalePreview` are the project names.
- Allowed CompositionLocals are listed under `Compose > CompositionLocalAllowlist`. Add new ones there.

When a rule fights the project's style, change `detekt.yml`. For a one-off, put
`@Suppress("RuleId")` on the declaration with a comment that says why. There is no baseline.

## Android Lint

```bash
./gradlew :androidApp:lintDebug
./gradlew :feature:terminal:lintAndroidMain   # any KMP module; ufo.kmp.library applies com.android.lint
```

All modules share `config/lint/lint.xml`. It ignores dependency-version warnings (upgrades are done
deliberately) and `RestrictedApi` in Room's KSP-generated code. Builds fail on lint errors
(`abortOnError = true`). There is no baseline.

Reports: `androidApp/build/reports/lint-results-debug.html` and
`<module>/build/reports/lint-results-androidMain.html` (e.g. `feature/terminal/build/...`).
