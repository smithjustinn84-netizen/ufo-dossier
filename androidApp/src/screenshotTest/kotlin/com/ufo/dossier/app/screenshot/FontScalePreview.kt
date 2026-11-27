package com.ufo.dossier.app.screenshot

import androidx.compose.ui.tooling.preview.Preview

/** A phone-sized window with the system font scale at 150%, to catch clipped or overlapping text.
 * The name has no dot: the engine treats one as an extension and the reference files collide. */
@Preview(name = "FontScale150", showBackground = true, widthDp = 400, heightDp = 500, fontScale = 1.5f)
annotation class FontScalePreview
