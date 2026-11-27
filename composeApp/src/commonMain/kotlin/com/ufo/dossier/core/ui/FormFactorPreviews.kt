package com.ufo.dossier.core.ui

import androidx.compose.ui.tooling.preview.Preview

/**
 * Renders a screen at each major window size, so layout changes can be checked on phones,
 * landscape phones, unfolded foldables, tablets and desktop windows in one pass.
 */
@Preview(name = "Phone", showBackground = true, widthDp = 412, heightDp = 892)
@Preview(name = "Phone landscape", showBackground = true, widthDp = 892, heightDp = 412)
@Preview(name = "Foldable", showBackground = true, widthDp = 673, heightDp = 841)
@Preview(name = "Tablet", showBackground = true, widthDp = 1280, heightDp = 800)
@Preview(name = "Desktop", showBackground = true, widthDp = 1920, heightDp = 1080)
annotation class FormFactorPreviews
