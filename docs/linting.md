# Linting and static analysis

detekt runs as a check of the Kotlin Toolchain build, so it runs with the tests:

```bash
./kotlin check                 # every test on every platform, plus detekt on each library module
./kotlin check -m terminal     # one module (module names are the leaf directory)
./kotlin check detekt          # detekt only
```

Run `./kotlin check` before finishing a change. CI runs the same command.

## detekt

[detekt](https://detekt.dev) 2.0 runs through a local toolchain plugin, `build-config/detekt`
(`RunDetekt.kt` calls `detekt-cli`). The module templates in `templates/` enable it for the 13
library modules; `androidApp` and `desktopApp` are not checked yet. It runs three rule sets:

- **detekt's own rules**: complexity, naming, potential bugs, style and so on.
- **ktlint** (`detekt-rules-ktlint-wrapper`): formatting. The style comes from `.editorconfig`
  (`ktlint_official`, 120 columns).
- **Compose rules** (`io.nlopez.compose.rules:detekt`): modifier conventions, state hoisting,
  lambdas captured by effects, and similar checks.

It analyses every `src*/` and `test*/` directory of the module, without type resolution. There is
no auto-correct mode: fix formatting findings by hand (or with Android Studio's ktlint formatting).

Reports: `build/tasks/_<module>_detekt@detekt/detekt.{html,sarif}`.

### Configuration

`config/detekt/detekt.yml` holds overrides only. Everything else is detekt's default config
(`--build-upon-default-config`). Some notable choices:

- `MagicNumber` is off. Geometry, animation timings, shader parameters and puzzle tuning values are
  clearer inline.
- `@Composable` functions are exempt from `FunctionNaming`, `LongMethod`, `LongParameterList`
  and `CyclomaticComplexMethod`. Review covers UI size.
- Scenario content in `domain/scenario/cases/` is exempt from line length and `LongMethod`.
- `PreviewPublic` and `PreviewAnnotationNaming` are off. Previews were shared with the (parked)
  `:androidApp` screenshot tests, and `@FormFactorPreviews` / `@FontScalePreview` are the project names.
- Allowed CompositionLocals are listed under `Compose > CompositionLocalAllowlist`. Add new ones there.

When a rule fights the project's style, change `detekt.yml`. For a one-off, put
`@Suppress("RuleId")` on the declaration with a comment that says why. There is no baseline.

## Android Lint

Android Lint doesn't run any more: the Kotlin Toolchain has no Android Lint integration yet
(see `SPIKE_FINDINGS.md`). `config/lint/lint.xml` is kept for when it comes back.
