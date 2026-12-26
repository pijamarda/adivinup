package com.adivinup.app.ui.play

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.view.WindowManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.adivinup.app.data.DeckRepository
import com.adivinup.app.model.AppLanguage
import com.adivinup.app.model.GameSettings
import com.adivinup.app.model.RoundPhase
import com.adivinup.app.model.WordOutcome
import com.adivinup.app.sensor.ForeheadTiltSensor
import com.adivinup.app.sensor.TiltAction
import com.adivinup.app.ui.game.RoundUiState
import com.adivinup.app.ui.strings.AppStrings
import com.adivinup.app.ui.theme.CorrectGreen
import com.adivinup.app.ui.theme.CorrectGreenDark
import com.adivinup.app.ui.theme.AdivinUpTheme
import com.adivinup.app.ui.theme.PassOrange
import com.adivinup.app.ui.theme.PassOrangeDark
import com.adivinup.app.ui.theme.UrgentRed
import com.adivinup.app.ui.theme.WarningAmber

@Composable
fun PlayScreen(
  state: RoundUiState,
  settings: GameSettings,
  onSkipCountdown: () -> Unit,
  onMarkWord: (WordOutcome) -> Unit,
  onExit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val currentInvertTilt by rememberUpdatedState(settings.invertTilt)
  val currentPhase by rememberUpdatedState(state.phase)
  val currentOnMarkWord by rememberUpdatedState(onMarkWord)

  // Lock landscape + keep screen on + hide system bars during gameplay
  DisposableEffect(Unit) {
    val activity = context.findActivity()
    val previousOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    val controller = activity?.window?.let { WindowCompat.getInsetsController(it, it.decorView) }
    controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    controller?.hide(WindowInsetsCompat.Type.systemBars())

    onDispose {
      activity?.requestedOrientation = previousOrientation
      activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
      controller?.show(WindowInsetsCompat.Type.systemBars())
    }
  }

  // Register forehead tilt sensor during active round
  DisposableEffect(Unit) {
    val sensor = ForeheadTiltSensor(
      context = context,
      invertTiltProvider = { currentInvertTilt },
      onTiltAction = { action ->
        if (currentPhase == RoundPhase.PLAYING) {
          val outcome = if (action == TiltAction.CORRECT) WordOutcome.CORRECT else WordOutcome.PASS
          currentOnMarkWord(outcome)
        }
      },
    )
    sensor.start()
    onDispose { sensor.stop() }
  }

  PlayScreenContent(
    state = state,
    settings = settings,
    onSkipCountdown = onSkipCountdown,
    onMarkWord = onMarkWord,
    onExit = onExit,
    modifier = modifier,
  )
}

@Composable
fun PlayScreenContent(
  state: RoundUiState,
  settings: GameSettings,
  onSkipCountdown: () -> Unit,
  onMarkWord: (WordOutcome) -> Unit,
  onExit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = AppStrings.of(settings.language)
  val deckPrimary = Color(state.deck.accentColor)
  val deckSecondary = Color(state.deck.secondaryColor)

  val backgroundBrush = when {
    state.phase == RoundPhase.FEEDBACK && state.lastFeedback == WordOutcome.CORRECT ->
      Brush.linearGradient(listOf(CorrectGreenDark, CorrectGreen))
    state.phase == RoundPhase.FEEDBACK && state.lastFeedback == WordOutcome.PASS ->
      Brush.linearGradient(listOf(PassOrangeDark, PassOrange))
    else ->
      Brush.linearGradient(listOf(deckPrimary, deckPrimary.copy(alpha = 0.9f), deckSecondary.copy(alpha = 0.85f)))
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(backgroundBrush)
      .safeDrawingPadding()
      .padding(horizontal = 24.dp, vertical = 16.dp),
  ) {
    when (state.phase) {
      RoundPhase.COUNTDOWN -> {
        CountdownOverlay(
          state = state,
          language = settings.language,
          onSkip = onSkipCountdown,
          onExit = onExit,
        )
      }

      RoundPhase.FEEDBACK -> {
        FeedbackOverlay(
          outcome = state.lastFeedback ?: WordOutcome.CORRECT,
          word = state.lastResolvedWord,
          language = settings.language,
        )
      }

      RoundPhase.PLAYING, RoundPhase.FINISHED -> {
        ActiveWordOverlay(
          state = state,
          settings = settings,
          onMarkWord = onMarkWord,
          onExit = onExit,
        )
      }
    }
  }
}

@Composable
private fun CountdownOverlay(
  state: RoundUiState,
  language: AppLanguage,
  onSkip: () -> Unit,
  onExit: () -> Unit,
) {
  val strings = AppStrings.of(language)

  Box(modifier = Modifier.fillMaxSize()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.TopCenter),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = Color.Black.copy(alpha = 0.22f),
      ) {
        Text(
          text = "${state.deck.emoji}  ${state.deck.name(language)}",
          style = MaterialTheme.typography.titleMedium,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
      }

      IconButton(
        onClick = onExit,
        modifier = Modifier
          .size(42.dp)
          .clip(CircleShape)
          .background(Color.Black.copy(alpha = 0.22f)),
      ) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = strings.quitRound,
          tint = Color.White,
        )
      }
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.align(Alignment.Center),
    ) {
      Text(
        text = strings.placeOnForehead,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Black,
        color = Color.White,
        letterSpacing = 1.5.sp,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = strings.pointScreenOut,
        style = MaterialTheme.typography.titleMedium,
        color = Color.White.copy(alpha = 0.9f),
      )
      Spacer(modifier = Modifier.height(12.dp))

      AnimatedContent(
        targetState = state.countdownSeconds,
        transitionSpec = {
          (fadeIn(tween(180)) + scaleIn(initialScale = 0.7f, animationSpec = tween(220)))
            .togetherWith(fadeOut(tween(120)))
        },
        label = "countdownNumber",
      ) { count ->
        Text(
          text = count.toString(),
          fontSize = 104.sp,
          fontWeight = FontWeight.Black,
          color = Color.White,
        )
      }

      Spacer(modifier = Modifier.height(8.dp))
      Button(
        onClick = onSkip,
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = Color.White,
          contentColor = Color(state.deck.accentColor),
        ),
      ) {
        Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = strings.startNow, style = MaterialTheme.typography.titleMedium)
      }
    }
  }
}

@Composable
private fun ActiveWordOverlay(
  state: RoundUiState,
  settings: GameSettings,
  onMarkWord: (WordOutcome) -> Unit,
  onExit: () -> Unit,
) {
  val strings = AppStrings.of(settings.language)
  val timerColor by animateColorAsState(
    targetValue = when {
      state.remainingSeconds <= 5 -> UrgentRed
      state.remainingSeconds <= 10 -> WarningAmber
      else -> Color.Black.copy(alpha = 0.28f)
    },
    label = "timerColor",
  )

  val wordFontSize = when {
    state.currentWord.length <= 10 -> 76.sp
    state.currentWord.length <= 16 -> 62.sp
    state.currentWord.length <= 22 -> 50.sp
    else -> 42.sp
  }

  Box(modifier = Modifier.fillMaxSize()) {
    // Top HUD
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.TopCenter),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        IconButton(
          onClick = onExit,
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.22f)),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = strings.quitRound,
            tint = Color.White,
          )
        }
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = Color.Black.copy(alpha = 0.22f),
        ) {
          Text(
            text = "${state.deck.emoji} ${state.deck.name(settings.language)}",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
          )
        }
      }

      // Prominent Timer Pill
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = timerColor,
      ) {
        Text(
          text = formatTimer(state.remainingSeconds),
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Black,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
        )
      }

      // Score Pill
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = Color.Black.copy(alpha = 0.22f),
      ) {
        Text(
          text = "${strings.scoreLabel}: ${state.score}",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.ExtraBold,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
        )
      }
    }

    // Main Word Display
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.Center)
        .padding(horizontal = 24.dp),
    ) {
      Text(
        text = state.currentWord,
        fontSize = wordFontSize,
        lineHeight = (wordFontSize.value + 8f).sp,
        fontWeight = FontWeight.Black,
        color = Color.White,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }

    // Bottom Controls / Tilt Hints
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.BottomCenter),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val passHint = if (settings.invertTilt) strings.tiltDownPass else strings.tiltUpPass
      val correctHint = if (settings.invertTilt) strings.tiltUpCorrect else strings.tiltDownCorrect

      if (settings.tapControlsEnabled) {
        Button(
          onClick = { onMarkWord(WordOutcome.PASS) },
          shape = RoundedCornerShape(16.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = PassOrange.copy(alpha = 0.92f),
            contentColor = Color.White,
          ),
        ) {
          Icon(imageVector = Icons.Rounded.FastForward, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = "${strings.passButton}  ($passHint)", style = MaterialTheme.typography.labelLarge)
        }

        Button(
          onClick = { onMarkWord(WordOutcome.CORRECT) },
          shape = RoundedCornerShape(16.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = CorrectGreen.copy(alpha = 0.92f),
            contentColor = Color.White,
          ),
        ) {
          Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = "${strings.correctButton}  ($correctHint)", style = MaterialTheme.typography.labelLarge)
        }
      } else {
        Text(
          text = passHint,
          style = MaterialTheme.typography.titleMedium,
          color = Color.White.copy(alpha = 0.78f),
        )
        Text(
          text = correctHint,
          style = MaterialTheme.typography.titleMedium,
          color = Color.White.copy(alpha = 0.78f),
        )
      }
    }
  }
}

@Composable
private fun FeedbackOverlay(
  outcome: WordOutcome,
  word: String,
  language: AppLanguage,
) {
  val strings = AppStrings.of(language)
  val isCorrect = outcome == WordOutcome.CORRECT

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
    modifier = Modifier.fillMaxSize(),
  ) {
    Icon(
      imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.FastForward,
      contentDescription = null,
      tint = Color.White,
      modifier = Modifier.size(72.dp),
    )
    Spacer(modifier = Modifier.height(10.dp))
    Text(
      text = if (isCorrect) strings.correctBanner else strings.passBanner,
      fontSize = 68.sp,
      fontWeight = FontWeight.Black,
      color = Color.White,
      letterSpacing = 2.sp,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = word,
      style = MaterialTheme.typography.headlineMedium,
      color = Color.White.copy(alpha = 0.92f),
    )
  }
}

private fun formatTimer(seconds: Int): String {
  val mins = seconds / 60
  val secs = seconds % 60
  return if (mins > 0) {
    "%d:%02d".format(mins, secs)
  } else {
    "${secs}s"
  }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}

@Preview(showBackground = true, widthDp = 892, heightDp = 412)
@Composable
fun PlayScreenCountdownPreview() {
  AdivinUpTheme {
    PlayScreenContent(
      state = RoundUiState(
        deck = DeckRepository.decks[0],
        phase = RoundPhase.COUNTDOWN,
        countdownSeconds = 3,
      ),
      settings = GameSettings(language = AppLanguage.EN),
      onSkipCountdown = {},
      onMarkWord = {},
      onExit = {},
    )
  }
}

@Preview(showBackground = true, widthDp = 892, heightDp = 412)
@Composable
fun PlayScreenPlayingPreview() {
  AdivinUpTheme {
    PlayScreenContent(
      state = RoundUiState(
        deck = DeckRepository.decks[0],
        phase = RoundPhase.PLAYING,
        remainingSeconds = 42,
        totalSeconds = 60,
        currentWord = "The Legend of Zelda",
      ),
      settings = GameSettings(language = AppLanguage.EN, tapControlsEnabled = true),
      onSkipCountdown = {},
      onMarkWord = {},
      onExit = {},
    )
  }
}

@Preview(showBackground = true, widthDp = 892, heightDp = 412)
@Composable
fun PlayScreenCorrectPreview() {
  AdivinUpTheme {
    PlayScreenContent(
      state = RoundUiState(
        deck = DeckRepository.decks[2],
        phase = RoundPhase.FEEDBACK,
        lastFeedback = WordOutcome.CORRECT,
        lastResolvedWord = "Capybara",
      ),
      settings = GameSettings(language = AppLanguage.EN),
      onSkipCountdown = {},
      onMarkWord = {},
      onExit = {},
    )
  }
}
