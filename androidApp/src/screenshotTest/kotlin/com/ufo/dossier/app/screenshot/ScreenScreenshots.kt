package com.ufo.dossier.app.screenshot

import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import com.ufo.dossier.core.ui.FormFactorPreviews
import com.ufo.dossier.feature.archive.CaseArchivePreview
import com.ufo.dossier.feature.settings.SettingsScreenPreview
import com.ufo.dossier.feature.start.UfoStartScreenResumePreview
import com.ufo.dossier.feature.terminal.Incident1994Turn0Preview

// Screen-level screenshot tests. Each one renders an existing :composeApp preview at every
// @FormFactorPreviews size (compact 412dp, medium 673dp, expanded 892/1280/1920dp) and once
// at font scale 1.5. Reference images: androidApp/src/screenshotTestDefaultDebug/reference/ (see docs/testing.md).

@PreviewTest
@FormFactorPreviews
@FontScalePreview
@Composable
fun StartScreenScreenshot() = UfoStartScreenResumePreview()

@PreviewTest
@FormFactorPreviews
@FontScalePreview
@Composable
fun CaseArchiveScreenshot() = CaseArchivePreview()

@PreviewTest
@FormFactorPreviews
@FontScalePreview
@Composable
fun SettingsScreenScreenshot() = SettingsScreenPreview()

@PreviewTest
@FormFactorPreviews
@FontScalePreview
@Composable
fun FieldTerminalScreenshot() = Incident1994Turn0Preview()
