package com.adivinup.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adivinup.app.data.SharedPrefsSettingsRepository
import com.adivinup.app.feedback.GameFeedbackController
import com.adivinup.app.model.RoundPhase
import com.adivinup.app.ui.game.GameCue
import com.adivinup.app.ui.game.GameViewModel
import com.adivinup.app.ui.home.HomeScreen
import com.adivinup.app.ui.play.PlayScreen
import com.adivinup.app.ui.summary.SummaryScreen
import com.adivinup.app.ui.theme.AdivinUpTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    enableEdgeToEdge()
    setContent {
      AdivinUpTheme {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background,
        ) {
          AdivinUpApp()
        }
      }
    }
  }
}

@Composable
fun AdivinUpApp() {
  val context = LocalContext.current
  val settingsRepo = remember(context) { SharedPrefsSettingsRepository(context) }
  val viewModel: GameViewModel = viewModel(factory = GameViewModel.factory(settingsRepo))
  val settings by viewModel.settings.collectAsStateWithLifecycle()
  val roundState by viewModel.roundState.collectAsStateWithLifecycle()

  val feedbackController = remember(context) { GameFeedbackController(context) }
  DisposableEffect(feedbackController) {
    onDispose { feedbackController.release() }
  }

  LaunchedEffect(viewModel, feedbackController) {
    viewModel.cues.collect { cue ->
      val currentSettings = viewModel.settings.value
      val sound = currentSettings.soundEnabled
      val haptics = currentSettings.hapticsEnabled
      when (cue) {
        GameCue.COUNTDOWN_TICK -> feedbackController.playCountdownTick(sound, haptics)
        GameCue.ROUND_START -> feedbackController.playRoundStart(sound, haptics)
        GameCue.CORRECT -> feedbackController.playCorrect(sound, haptics)
        GameCue.PASS -> feedbackController.playPass(sound, haptics)
        GameCue.TIME_WARNING -> feedbackController.playTimeWarningTick(sound, haptics)
        GameCue.ROUND_OVER -> feedbackController.playRoundOver(sound, haptics)
      }
    }
  }

  val activeRound = roundState
  when {
    activeRound == null -> {
      HomeScreen(
        decks = viewModel.decks,
        settings = settings,
        onSelectDeck = { deck -> viewModel.startRound(deck.id) },
        onLanguageChange = viewModel::setLanguage,
        onDurationChange = viewModel::setRoundDuration,
        onSoundChange = viewModel::setSoundEnabled,
        onHapticsChange = viewModel::setHapticsEnabled,
        onTapControlsChange = viewModel::setTapControlsEnabled,
        onInvertTiltChange = viewModel::setInvertTilt,
      )
    }

    activeRound.phase == RoundPhase.FINISHED -> {
      SummaryScreen(
        state = activeRound,
        language = settings.language,
        onPlayAgain = viewModel::playAgain,
        onChooseTheme = viewModel::exitRound,
      )
    }

    else -> {
      PlayScreen(
        state = activeRound,
        settings = settings,
        onSkipCountdown = viewModel::skipCountdown,
        onMarkWord = viewModel::markWord,
        onExit = viewModel::exitRound,
      )
    }
  }
}
