package com.ufo.dossier.buildconfig.detekt

import org.jetbrains.amper.plugins.Configurable

@Configurable
interface DetektSettings {
    /** Path of config/detekt/detekt.yml relative to the module directory. */
    val configFromModule: String get() = "../../config/detekt/detekt.yml"
}
