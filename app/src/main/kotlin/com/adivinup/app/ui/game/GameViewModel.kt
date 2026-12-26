package com.adivinup.app.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.adivinup.app.data.DeckRepository
import com.adivinup.app.data.SettingsRepository
import com.adivinup.app.model.AppLanguage
import com.adivinup.app.model.GameSettings
import com.adivinup.app.model.RoundPhase
import com.adivinup.app.model.RoundResultItem
import com.adivinup.app.model.WordDeck
import com.adivinup.app.model.WordOutcome
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class GameCue {
  COUNTDOWN_TICK,
  ROUND_START,
  CORRECT,
  PASS,
  TIME_WARNING,
  ROUND_OVER,
}

data class RoundUiState(
  val deck: WordDeck,
  val phase: RoundPhase = RoundPhase.COUNTDOWN,
  val countdownSeconds: Int = DEFAULT_COUNTDOWN_SECONDS,
  val remainingSeconds: Int = 60,
  val totalSeconds: Int = 60,
  val currentWord: String = "",
  val lastFeedback: WordOutcome? = null,
  val lastResolvedWord: String = "",
  val results: List<RoundResultItem> = emptyList(),
) {
  val score: Int get() = results.count { it.outcome == WordOutcome.CORRECT }
  val passedCount: Int get() = results.count { it.outcome == WordOutcome.PASS }

  companion object {
    const val DEFAULT_COUNTDOWN_SECONDS = 5
  }
}

class GameViewModel(
  private val settingsRepository: SettingsRepository,
  private val wordShuffler: (List<String>) -> List<String> = { it.shuffled() },
  private val feedbackDurationMs: Long = 650L,
) : ViewModel() {

  val decks: List<WordDeck> = DeckRepository.decks
  val settings: StateFlow<GameSettings> = settingsRepository.settings

  private val _roundState = MutableStateFlow<RoundUiState?>(null)
  val roundState: StateFlow<RoundUiState?> = _roundState.asStateFlow()

  private val _cues = MutableSharedFlow<GameCue>(extraBufferCapacity = 8)
  val cues: SharedFlow<GameCue> = _cues.asSharedFlow()

  private var wordQueue: MutableList<String> = mutableListOf()
  private var allDeckWords: List<String> = emptyList()
  private var countdownJob: Job? = null
  private var timerJob: Job? = null
  private var feedbackJob: Job? = null

  fun setLanguage(language: AppLanguage) {
    settingsRepository.update { it.copy(language = language) }
  }

  fun setRoundDuration(seconds: Int) {
    settingsRepository.update { it.copy(roundDurationSeconds = seconds) }
  }

  fun setSoundEnabled(enabled: Boolean) {
    settingsRepository.update { it.copy(soundEnabled = enabled) }
  }

  fun setHapticsEnabled(enabled: Boolean) {
    settingsRepository.update { it.copy(hapticsEnabled = enabled) }
  }

  fun setTapControlsEnabled(enabled: Boolean) {
    settingsRepository.update { it.copy(tapControlsEnabled = enabled) }
  }

  fun setInvertTilt(inverted: Boolean) {
    settingsRepository.update { it.copy(invertTilt = inverted) }
  }

  fun startRound(deckId: String) {
    cancelJobs()
    val deck = DeckRepository.findById(deckId)
    val currentSettings = settings.value
    allDeckWords = deck.words(currentSettings.language)
    wordQueue = wordShuffler(allDeckWords).toMutableList()

    val firstWord = nextWordFromQueue()
    _roundState.value = RoundUiState(
      deck = deck,
      phase = RoundPhase.COUNTDOWN,
      countdownSeconds = RoundUiState.DEFAULT_COUNTDOWN_SECONDS,
      remainingSeconds = currentSettings.roundDurationSeconds,
      totalSeconds = currentSettings.roundDurationSeconds,
      currentWord = firstWord,
      results = emptyList(),
    )

    countdownJob = viewModelScope.launch {
      var remaining = RoundUiState.DEFAULT_COUNTDOWN_SECONDS
      while (remaining > 0) {
        _roundState.value = _roundState.value?.copy(countdownSeconds = remaining)
        if (remaining <= 3) {
          _cues.tryEmit(GameCue.COUNTDOWN_TICK)
        }
        delay(1000L)
        remaining--
      }
      beginActivePlay()
    }
  }

  fun skipCountdown() {
    val current = _roundState.value ?: return
    if (current.phase != RoundPhase.COUNTDOWN) return
    countdownJob?.cancel()
    beginActivePlay()
  }

  fun markWord(outcome: WordOutcome) {
    val current = _roundState.value ?: return
    if (current.phase != RoundPhase.PLAYING) return

    val resolvedWord = current.currentWord
    val updatedResults = current.results + RoundResultItem(resolvedWord, outcome)
    _cues.tryEmit(if (outcome == WordOutcome.CORRECT) GameCue.CORRECT else GameCue.PASS)

    _roundState.value = current.copy(
      phase = RoundPhase.FEEDBACK,
      lastFeedback = outcome,
      lastResolvedWord = resolvedWord,
      results = updatedResults,
    )

    feedbackJob?.cancel()
    feedbackJob = viewModelScope.launch {
      delay(feedbackDurationMs)
      val latest = _roundState.value ?: return@launch
      if (latest.phase == RoundPhase.FEEDBACK) {
        _roundState.value = latest.copy(
          phase = RoundPhase.PLAYING,
          currentWord = nextWordFromQueue(),
          lastFeedback = null,
        )
      }
    }
  }

  fun playAgain() {
    val deckId = _roundState.value?.deck?.id ?: return
    startRound(deckId)
  }

  fun exitRound() {
    cancelJobs()
    _roundState.value = null
  }

  private fun beginActivePlay() {
    val current = _roundState.value ?: return
    _cues.tryEmit(GameCue.ROUND_START)
    _roundState.value = current.copy(
      phase = RoundPhase.PLAYING,
      countdownSeconds = 0,
    )

    timerJob?.cancel()
    timerJob = viewModelScope.launch {
      var secondsLeft = current.totalSeconds
      while (secondsLeft > 0) {
        delay(1000L)
        secondsLeft--
        val latest = _roundState.value ?: return@launch
        if (latest.phase == RoundPhase.FINISHED) return@launch
        _roundState.value = latest.copy(remainingSeconds = secondsLeft)
        if (secondsLeft in 1..5) {
          _cues.tryEmit(GameCue.TIME_WARNING)
        }
      }
      finishRound()
    }
  }

  private fun finishRound() {
    feedbackJob?.cancel()
    timerJob?.cancel()
    val current = _roundState.value ?: return
    _cues.tryEmit(GameCue.ROUND_OVER)
    _roundState.value = current.copy(
      phase = RoundPhase.FINISHED,
      remainingSeconds = 0,
      lastFeedback = null,
    )
  }

  private fun nextWordFromQueue(): String {
    if (wordQueue.isEmpty()) {
      wordQueue = wordShuffler(allDeckWords).toMutableList()
    }
    return wordQueue.removeAt(0)
  }

  private fun cancelJobs() {
    countdownJob?.cancel()
    timerJob?.cancel()
    feedbackJob?.cancel()
  }

  override fun onCleared() {
    cancelJobs()
    super.onCleared()
  }

  companion object {
    fun factory(settingsRepository: SettingsRepository): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return GameViewModel(settingsRepository) as T
        }
      }
  }
}
