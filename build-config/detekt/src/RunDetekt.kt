package com.ufo.dossier.buildconfig.detekt

import org.jetbrains.amper.plugins.Classpath
import org.jetbrains.amper.plugins.Input
import org.jetbrains.amper.plugins.ModuleSources
import org.jetbrains.amper.plugins.Output
import org.jetbrains.amper.plugins.TaskAction
import java.io.File
import java.nio.file.Path
import kotlin.io.path.absolutePathString
import kotlin.io.path.exists

@TaskAction
fun runDetekt(
    @Input sources: ModuleSources,
    @Input config: Path,
    @Input detektClasspath: Classpath,
    @Input ruleClasspath: Classpath,
    @Output reportDir: Path,
) {
    // Gradle linted src/** (main + tests, every platform); ModuleSources only gives the main jvm view.
    val moduleDir = sources.sourceDirectories.first().parent
    val inputs = (sources.sourceDirectories + (moduleDir.toFile().listFiles().orEmpty()
        .filter { it.isDirectory && (it.name.startsWith("src") || it.name.startsWith("test")) }
        .map { it.toPath() })).distinct().filter { it.exists() }
    if (inputs.isEmpty()) return
    val java = ProcessHandle.current().info().command().orElse("java")
    val args = listOf<String>(
        java, "-cp", detektClasspath.resolvedFiles.joinToString(File.pathSeparator) { it.absolutePathString() },
        "dev.detekt.cli.Main",
    ) + inputs.flatMap { listOf("--input", it.absolutePathString()) } + listOf(
        "--config", config.absolutePathString(),
        "--build-upon-default-config",
        "--parallel",
        "--report", "html:${reportDir.resolve("detekt.html")}",
        "--report", "sarif:${reportDir.resolve("detekt.sarif")}",
    )
    // Rule-set jars plus their own deps, minus what detekt-cli already ships (stdlib, detekt-core...).
    val cliJars = detektClasspath.resolvedFiles.map { it.fileName.toString() }.toSet()
    val pluginJars = ruleClasspath.resolvedFiles.filter { it.fileName.toString() !in cliJars }
    val allArgs = args + pluginJars.flatMap { listOf("--plugins", it.absolutePathString()) }
    val exit = ProcessBuilder(allArgs).inheritIO().start().waitFor()
    check(exit == 0) { "detekt found issues (exit $exit); report: ${reportDir.resolve("detekt.html")}" }
}
