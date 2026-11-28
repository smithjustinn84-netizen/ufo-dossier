// Field-terminal look: colours, type, terminal components, CRT shaders, redaction text.
plugins {
    id("ufo.kmp.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // FieldTerminalTheme reads TerminalSettings (CRT effects, text scale).
            api(projects.core.preferences)
        }
        jvmTest.dependencies {
            // Skia natives, so shader tests can compile and render SkSL off-screen.
            implementation(compose.desktop.currentOs)
        }
    }
}
