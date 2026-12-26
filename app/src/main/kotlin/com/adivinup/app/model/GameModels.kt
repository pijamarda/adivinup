package com.adivinup.app.model

enum class AppLanguage(val code: String, val label: String) {
  EN("en", "EN"),
  ES("es", "ES"),
}

data class WordDeck(
  val id: String,
  val emoji: String,
  val accentColor: Long,
  val secondaryColor: Long,
  val nameEn: String,
  val nameEs: String,
  val descriptionEn: String,
  val descriptionEs: String,
  val wordsEn: List<String>,
  val wordsEs: List<String>,
) {
  fun name(language: AppLanguage): String = when (language) {
    AppLanguage.EN -> nameEn
    AppLanguage.ES -> nameEs
  }

  fun description(language: AppLanguage): String = when (language) {
    AppLanguage.EN -> descriptionEn
    AppLanguage.ES -> descriptionEs
  }

  fun words(language: AppLanguage): List<String> = when (language) {
    AppLanguage.EN -> wordsEn
    AppLanguage.ES -> wordsEs
  }
}

enum class WordOutcome {
  CORRECT,
  PASS,
}

data class RoundResultItem(
  val word: String,
  val outcome: WordOutcome,
)

data class GameSettings(
  val roundDurationSeconds: Int = 60,
  val language: AppLanguage = AppLanguage.EN,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
  val tapControlsEnabled: Boolean = true,
  val invertTilt: Boolean = false,
) {
  companion object {
    val DURATION_OPTIONS = listOf(30, 45, 60, 90, 120)
  }
}

enum class RoundPhase {
  COUNTDOWN,
  PLAYING,
  FEEDBACK,
  FINISHED,
}
