package com.adivinup.app.ui.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adivinup.app.data.DeckRepository
import com.adivinup.app.model.AppLanguage
import com.adivinup.app.model.RoundPhase
import com.adivinup.app.model.RoundResultItem
import com.adivinup.app.model.WordOutcome
import com.adivinup.app.ui.game.RoundUiState
import com.adivinup.app.ui.strings.AppStrings
import com.adivinup.app.ui.theme.CorrectGreen
import com.adivinup.app.ui.theme.AdivinUpTheme
import com.adivinup.app.ui.theme.PassOrange

@Composable
fun SummaryScreen(
  state: RoundUiState,
  language: AppLanguage,
  onPlayAgain: () -> Unit,
  onChooseTheme: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = AppStrings.of(language)
  val deckPrimary = Color(state.deck.accentColor)
  val deckSecondary = Color(state.deck.secondaryColor)

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .statusBarsPadding()
      .navigationBarsPadding(),
  ) {
    // Celebratory Header Card
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
        .background(
          brush = Brush.linearGradient(listOf(deckPrimary, deckSecondary)),
          shape = RoundedCornerShape(26.dp),
        )
        .padding(vertical = 24.dp, horizontal = 20.dp),
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = Color.Black.copy(alpha = 0.2f),
        ) {
          Text(
            text = "${state.deck.emoji}  ${state.deck.name(language)}",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = strings.roundOver,
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White.copy(alpha = 0.92f),
        )
        Text(
          text = state.score.toString(),
          fontSize = 80.sp,
          fontWeight = FontWeight.Black,
          color = Color.White,
        )
        Text(
          text = strings.pointsSuffix(state.score),
          style = MaterialTheme.typography.titleLarge,
          color = Color.White,
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          StatPill(
            text = strings.guessedCount(state.score),
            color = CorrectGreen,
          )
          StatPill(
            text = strings.passedCount(state.passedCount),
            color = PassOrange,
          )
        }
      }
    }

    // Word List
    if (state.results.isEmpty()) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .padding(horizontal = 24.dp),
      ) {
        Text(
          text = strings.noWordsPlayed,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    } else {
      LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
      ) {
        items(state.results) { item ->
          ResultWordRow(item = item, language = language)
        }
      }
    }

    // Bottom Actions
    Row(
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
    ) {
      OutlinedButton(
        onClick = onChooseTheme,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
          .weight(1f)
          .height(54.dp),
      ) {
        Icon(imageVector = Icons.Rounded.GridView, contentDescription = null)
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = strings.changeTheme, style = MaterialTheme.typography.labelLarge)
      }

      Button(
        onClick = onPlayAgain,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
          .weight(1f)
          .height(54.dp),
      ) {
        Icon(imageVector = Icons.Rounded.Replay, contentDescription = null)
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = strings.playAgain, style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}

@Composable
private fun StatPill(text: String, color: Color) {
  Surface(
    shape = RoundedCornerShape(999.dp),
    color = color.copy(alpha = 0.92f),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      color = Color.White,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
    )
  }
}

@Composable
private fun ResultWordRow(item: RoundResultItem, language: AppLanguage) {
  val strings = AppStrings.of(language)
  val isCorrect = item.outcome == WordOutcome.CORRECT
  val badgeColor = if (isCorrect) CorrectGreen else PassOrange

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = item.word,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = if (isCorrect) strings.correctButton else strings.passButton,
          style = MaterialTheme.typography.labelLarge,
          color = badgeColor,
        )
        Icon(
          imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.FastForward,
          contentDescription = null,
          tint = badgeColor,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun SummaryScreenPreview() {
  AdivinUpTheme(darkTheme = true) {
    SummaryScreen(
      state = RoundUiState(
        deck = DeckRepository.decks[1],
        phase = RoundPhase.FINISHED,
        remainingSeconds = 0,
        results = listOf(
          RoundResultItem("Ferrari", WordOutcome.CORRECT),
          RoundResultItem("Porsche 911", WordOutcome.CORRECT),
          RoundResultItem("DeLorean", WordOutcome.PASS),
          RoundResultItem("Batmobile", WordOutcome.CORRECT),
          RoundResultItem("Mini Cooper", WordOutcome.CORRECT),
        ),
      ),
      language = AppLanguage.EN,
      onPlayAgain = {},
      onChooseTheme = {},
    )
  }
}
