package com.ufo.dossier.di

import com.ufo.dossier.feature.archive.CaseArchiveViewModel
import com.ufo.dossier.feature.settings.SettingsViewModel
import com.ufo.dossier.feature.start.StartScreenViewModel
import com.ufo.dossier.feature.terminal.FieldTerminalViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val featureModule: Module = module {
    viewModelOf(::StartScreenViewModel)
    viewModelOf(::CaseArchiveViewModel)
    viewModelOf(::SettingsViewModel)
    viewModel { (caseId: String) ->
        FieldTerminalViewModel(
            caseId = caseId,
            scenarioCatalog = get(),
            caseRepository = get(),
            caseReducer = get(),
            audioRouter = get(),
            clockProvider = get(),
        )
    }
}
