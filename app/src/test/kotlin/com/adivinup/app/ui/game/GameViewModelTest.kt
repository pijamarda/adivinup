package com.adivinup.app.ui.game

import com.adivinup.app.data.DeckRepository
import com.adivinup.app.data.SettingsRepository
import com.adivinup.app.model.AppLanguage
import com.adivinup.app.model.GameSettings
import com.adivinup.app.model.RoundPhase
import com.adivinup.app.model.WordOutcome
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {
  private val testDispatcher = StandardTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun roundLifecycleCountdownPlayFeedbackAndFinish() = runTest(testDispatcher) {
    val repo = FakeSettingsRepository(GameSettings(roundDurationSeconds = 10, language = AppLanguage.EN))
    val vm = GameViewModel(
      settingsRepository = repo,
      wordShuffler = { it },
      feedbackDurationMs = 500L,
    )

    vm.startRound("videogames")
    val initial = vm.roundState.value
    assertNotNull(initial)
    assertEquals(RoundPhase.COUNTDOWN, initial!!.phase)
    assertEquals("Super Mario", initial.currentWord)

    // Skip countdown into active play
    vm.skipCountdown()
    assertEquals(RoundPhase.PLAYING, vm.roundState.value!!.phase)

    // Guess first word right
    vm.markWord(WordOutcome.CORRECT)
    assertEquals(RoundPhase.FEEDBACK, vm.roundState.value!!.phase)
    assertEquals(1, vm.roundState.value!!.score)

    // Feedback ends -> next word appears
    advanceTimeBy(500L)
    runCurrent()
    assertEquals(RoundPhase.PLAYING, vm.roundState.value!!.phase)
    assertEquals("The Legend of Zelda", vm.roundState.value!!.currentWord)

    // Pass second word
    vm.markWord(WordOutcome.PASS)
    assertEquals(1, vm.roundState.value!!.score)
    assertEquals(1, vm.roundState.value!!.passedCount)

    // Advance remaining round time -> finishes round
    advanceTimeBy(10_500L)
    runCurrent()
    assertEquals(RoundPhase.FINISHED, vm.roundState.value!!.phase)
    assertEquals(0, vm.roundState.value!!.remainingSeconds)
    assertEquals(2, vm.roundState.value!!.results.size)
  }

  @Test
  fun switchingLanguageUsesSpanishDeckWords() = runTest(testDispatcher) {
    val repo = FakeSettingsRepository(GameSettings(language = AppLanguage.ES))
    val vm = GameViewModel(settingsRepository = repo, wordShuffler = { it })

    vm.startRound("animals")
    assertEquals("Elefante", vm.roundState.value!!.currentWord)
  }

  @Test
  fun allDecksHaveValidBilingualWordLists() {
    val ids = DeckRepository.decks.map { it.id }
    assertEquals(ids.size, ids.distinct().size)
    assertTrue(DeckRepository.decks.size >= 8)
    DeckRepository.decks.forEach { deck ->
      assertTrue("EN words missing for ${deck.id}", deck.wordsEn.size >= 30)
      assertTrue("ES words missing for ${deck.id}", deck.wordsEs.size >= 30)
      assertEquals("Duplicate EN words in ${deck.id}", deck.wordsEn.size, deck.wordsEn.distinct().size)
      assertEquals("Duplicate ES words in ${deck.id}", deck.wordsEs.size, deck.wordsEs.distinct().size)
    }
  }
}

private class FakeSettingsRepository(initial: GameSettings = GameSettings()) : SettingsRepository {
  private val _settings = MutableStateFlow(initial)
  override val settings: StateFlow<GameSettings> = _settings
  override fun update(transform: (GameSettings) -> GameSettings) {
    _settings.value = transform(_settings.value)
  }
}
