package com.ufo.dossier.core.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import okio.Path.Companion.toPath

const val TERMINAL_PREFERENCES_FILE_NAME = "ufo_terminal.preferences_pb"

/**
 * User-configurable terminal preferences persisted across app restarts.
 */
data class TerminalSettings(
    val isSoundMuted: Boolean = false,
    val isHapticsEnabled: Boolean = true,
    val isCrtEffectsEnabled: Boolean = true,
    val isMusicMuted: Boolean = false,
    val showClueOutlinesByDefault: Boolean = true,
) {
    val isDefault: Boolean
        get() = this == Default

    companion object {
        val Default = TerminalSettings()
    }
}

/**
 * Reactive store for persisting [TerminalSettings].
 */
interface TerminalPreferences {
    val settings: Flow<TerminalSettings>

    suspend fun setSoundMuted(muted: Boolean)

    suspend fun setMusicMuted(muted: Boolean) {}

    suspend fun setHapticsEnabled(enabled: Boolean)

    suspend fun setCrtEffectsEnabled(enabled: Boolean)

    suspend fun setShowClueOutlinesByDefault(enabled: Boolean) {}

    suspend fun resetToDefaults() {
        val defaults = TerminalSettings.Default
        setSoundMuted(defaults.isSoundMuted)
        setMusicMuted(defaults.isMusicMuted)
        setHapticsEnabled(defaults.isHapticsEnabled)
        setCrtEffectsEnabled(defaults.isCrtEffectsEnabled)
        setShowClueOutlinesByDefault(defaults.showClueOutlinesByDefault)
    }
}

/**
 * In-memory [TerminalPreferences] implementation used for defaults and unit tests.
 */
class InMemoryTerminalPreferences(initialSettings: TerminalSettings = TerminalSettings()) : TerminalPreferences {
    private val _settings = MutableStateFlow(initialSettings)
    override val settings: StateFlow<TerminalSettings> = _settings.asStateFlow()

    override suspend fun setSoundMuted(muted: Boolean) {
        _settings.update { it.copy(isSoundMuted = muted) }
    }

    override suspend fun setMusicMuted(muted: Boolean) {
        _settings.update { it.copy(isMusicMuted = muted) }
    }

    override suspend fun setHapticsEnabled(enabled: Boolean) {
        _settings.update { it.copy(isHapticsEnabled = enabled) }
    }

    override suspend fun setCrtEffectsEnabled(enabled: Boolean) {
        _settings.update { it.copy(isCrtEffectsEnabled = enabled) }
    }

    override suspend fun setShowClueOutlinesByDefault(enabled: Boolean) {
        _settings.update { it.copy(showClueOutlinesByDefault = enabled) }
    }

    override suspend fun resetToDefaults() {
        _settings.value = TerminalSettings.Default
    }
}

/**
 * Jetpack DataStore Preferences implementation of [TerminalPreferences].
 */
class DataStoreTerminalPreferences(
    private val dataStore: DataStore<Preferences>,
    private val ioDispatcher: CoroutineDispatcher? = null,
) : TerminalPreferences {

    override val settings: Flow<TerminalSettings> = dataStore.data
        .map { prefs ->
            TerminalSettings(
                isSoundMuted = prefs[KEY_IS_SOUND_MUTED] ?: false,
                isHapticsEnabled = prefs[KEY_IS_HAPTICS_ENABLED] ?: true,
                isCrtEffectsEnabled = prefs[KEY_IS_CRT_EFFECTS_ENABLED] ?: true,
                isMusicMuted = prefs[KEY_IS_MUSIC_MUTED] ?: false,
                showClueOutlinesByDefault = prefs[KEY_SHOW_CLUE_OUTLINES_BY_DEFAULT] ?: true,
            )
        }
        .let { upstream -> if (ioDispatcher != null) upstream.flowOn(ioDispatcher) else upstream }

    override suspend fun setSoundMuted(muted: Boolean) {
        editOffMain { prefs ->
            prefs[KEY_IS_SOUND_MUTED] = muted
        }
    }

    override suspend fun setMusicMuted(muted: Boolean) {
        editOffMain { prefs ->
            prefs[KEY_IS_MUSIC_MUTED] = muted
        }
    }

    override suspend fun setHapticsEnabled(enabled: Boolean) {
        editOffMain { prefs ->
            prefs[KEY_IS_HAPTICS_ENABLED] = enabled
        }
    }

    override suspend fun setCrtEffectsEnabled(enabled: Boolean) {
        editOffMain { prefs ->
            prefs[KEY_IS_CRT_EFFECTS_ENABLED] = enabled
        }
    }

    override suspend fun setShowClueOutlinesByDefault(enabled: Boolean) {
        editOffMain { prefs ->
            prefs[KEY_SHOW_CLUE_OUTLINES_BY_DEFAULT] = enabled
        }
    }

    override suspend fun resetToDefaults() {
        editOffMain { prefs ->
            prefs.clear()
        }
    }

    private suspend fun editOffMain(
        transform: suspend (androidx.datastore.preferences.core.MutablePreferences) -> Unit,
    ) {
        if (ioDispatcher != null) {
            withContext(ioDispatcher) {
                dataStore.edit(transform)
            }
        } else {
            dataStore.edit(transform)
        }
    }

    private companion object {
        val KEY_IS_SOUND_MUTED = booleanPreferencesKey("is_sound_muted")
        val KEY_IS_MUSIC_MUTED = booleanPreferencesKey("is_music_muted")
        val KEY_IS_HAPTICS_ENABLED = booleanPreferencesKey("is_haptics_enabled")
        val KEY_IS_CRT_EFFECTS_ENABLED = booleanPreferencesKey("is_crt_effects_enabled")
        val KEY_SHOW_CLUE_OUTLINES_BY_DEFAULT = booleanPreferencesKey("show_clue_outlines_by_default")
    }
}

/**
 * Creates a KMP-compatible Jetpack DataStore Preferences instance at the path returned by [producePath].
 */
fun createTerminalPreferencesDataStore(producePath: () -> String): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
        produceFile = { producePath().toPath() },
    )
