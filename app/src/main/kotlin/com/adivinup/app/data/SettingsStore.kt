package com.adivinup.app.data

import android.content.Context
import android.content.SharedPreferences
import com.adivinup.app.model.AppLanguage
import com.adivinup.app.model.GameSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface SettingsRepository {
  val settings: StateFlow<GameSettings>
  fun update(transform: (GameSettings) -> GameSettings)
}

class SharedPrefsSettingsRepository(context: Context) : SettingsRepository {
  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences("adivinup_prefs", Context.MODE_PRIVATE)

  private val _settings = MutableStateFlow(load())
  override val settings: StateFlow<GameSettings> = _settings.asStateFlow()

  private fun load(): GameSettings {
    val duration = prefs.getInt(KEY_DURATION, 60).coerceIn(15, 300)
    val langCode = prefs.getString(KEY_LANGUAGE, AppLanguage.EN.code)
    val language = AppLanguage.entries.firstOrNull { it.code == langCode } ?: AppLanguage.EN
    return GameSettings(
      roundDurationSeconds = duration,
      language = language,
      soundEnabled = prefs.getBoolean(KEY_SOUND, true),
      hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true),
      tapControlsEnabled = prefs.getBoolean(KEY_TAP_CONTROLS, true),
      invertTilt = prefs.getBoolean(KEY_INVERT_TILT, false),
    )
  }

  override fun update(transform: (GameSettings) -> GameSettings) {
    val updated = transform(_settings.value)
    _settings.value = updated
    prefs.edit()
      .putInt(KEY_DURATION, updated.roundDurationSeconds)
      .putString(KEY_LANGUAGE, updated.language.code)
      .putBoolean(KEY_SOUND, updated.soundEnabled)
      .putBoolean(KEY_HAPTICS, updated.hapticsEnabled)
      .putBoolean(KEY_TAP_CONTROLS, updated.tapControlsEnabled)
      .putBoolean(KEY_INVERT_TILT, updated.invertTilt)
      .apply()
  }

  private companion object {
    const val KEY_DURATION = "round_duration_seconds"
    const val KEY_LANGUAGE = "language"
    const val KEY_SOUND = "sound_enabled"
    const val KEY_HAPTICS = "haptics_enabled"
    const val KEY_TAP_CONTROLS = "tap_controls_enabled"
    const val KEY_INVERT_TILT = "invert_tilt"
  }
}
