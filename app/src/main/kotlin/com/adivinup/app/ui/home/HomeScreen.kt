package com.adivinup.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adivinup.app.data.DeckRepository
import com.adivinup.app.model.AppLanguage
import com.adivinup.app.model.GameSettings
import com.adivinup.app.model.WordDeck
import com.adivinup.app.ui.strings.AppStrings
import com.adivinup.app.ui.theme.AdivinUpTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  decks: List<WordDeck>,
  settings: GameSettings,
  onSelectDeck: (WordDeck) -> Unit,
  onLanguageChange: (AppLanguage) -> Unit,
  onDurationChange: (Int) -> Unit,
  onSoundChange: (Boolean) -> Unit,
  onHapticsChange: (Boolean) -> Unit,
  onTapControlsChange: (Boolean) -> Unit,
  onInvertTiltChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = AppStrings.of(settings.language)
  var showSettings by remember { mutableStateOf(false) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .statusBarsPadding()
      .navigationBarsPadding(),
  ) {
    LazyVerticalGrid(
      columns = GridCells.Adaptive(minSize = 164.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.fillMaxSize(),
    ) {
      item(span = { GridItemSpan(maxLineSpan) }) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = strings.appTitle,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = strings.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              LanguagePill(
                selected = settings.language,
                onSelect = onLanguageChange,
              )
              IconButton(
                onClick = { showSettings = true },
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.surfaceVariant),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Settings,
                  contentDescription = strings.settingsTitle,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Quick status + timer bar
          Surface(
            onClick = { showSettings = true },
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Rounded.Timer,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "${strings.roundDuration}: ${strings.secondsShort(settings.roundDurationSeconds)}",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Text(
                text = if (settings.invertTilt) {
                  "${strings.tiltUpCorrect}  •  ${strings.tiltDownPass}"
                } else {
                  "${strings.tiltDownCorrect}  •  ${strings.tiltUpPass}"
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          Text(
            text = strings.chooseTheme,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Spacer(modifier = Modifier.height(4.dp))
        }
      }

      items(decks, key = { it.id }) { deck ->
        DeckCard(
          deck = deck,
          language = settings.language,
          wordsCountLabel = strings.wordsCount(deck.words(settings.language).size),
          onClick = { onSelectDeck(deck) },
        )
      }

      item(span = { GridItemSpan(maxLineSpan) }) {
        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }

  if (showSettings) {
    SettingsSheet(
      settings = settings,
      onDismiss = { showSettings = false },
      onLanguageChange = onLanguageChange,
      onDurationChange = onDurationChange,
      onSoundChange = onSoundChange,
      onHapticsChange = onHapticsChange,
      onTapControlsChange = onTapControlsChange,
      onInvertTiltChange = onInvertTiltChange,
    )
  }
}

@Composable
private fun LanguagePill(
  selected: AppLanguage,
  onSelect: (AppLanguage) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(999.dp),
    color = MaterialTheme.colorScheme.surfaceVariant,
  ) {
    Row(modifier = Modifier.padding(3.dp)) {
      AppLanguage.entries.forEach { lang ->
        val isSelected = lang == selected
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
            .clickable { onSelect(lang) }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
          Text(
            text = lang.label,
            style = MaterialTheme.typography.labelLarge,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun DeckCard(
  deck: WordDeck,
  language: AppLanguage,
  wordsCountLabel: String,
  onClick: () -> Unit,
) {
  val primary = Color(deck.accentColor)
  val secondary = Color(deck.secondaryColor)

  Card(
    onClick = onClick,
    shape = RoundedCornerShape(22.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    modifier = Modifier
      .fillMaxWidth()
      .height(182.dp),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.linearGradient(
            colors = listOf(primary, primary.copy(alpha = 0.85f), secondary.copy(alpha = 0.9f)),
          ),
        )
        .padding(14.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(46.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(Color.White.copy(alpha = 0.22f)),
          ) {
            Text(text = deck.emoji, fontSize = 24.sp)
          }

          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(30.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.22f)),
          ) {
            Icon(
              imageVector = Icons.Rounded.PlayArrow,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(18.dp),
            )
          }
        }

        Column {
          Text(
            text = deck.name(language),
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = deck.description(language),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.88f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(8.dp))
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = Color.Black.copy(alpha = 0.20f),
          ) {
            Text(
              text = wordsCountLabel,
              style = MaterialTheme.typography.labelLarge,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsSheet(
  settings: GameSettings,
  onDismiss: () -> Unit,
  onLanguageChange: (AppLanguage) -> Unit,
  onDurationChange: (Int) -> Unit,
  onSoundChange: (Boolean) -> Unit,
  onHapticsChange: (Boolean) -> Unit,
  onTapControlsChange: (Boolean) -> Unit,
  onInvertTiltChange: (Boolean) -> Unit,
) {
  val strings = AppStrings.of(settings.language)
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
    ) {
      Text(
        text = strings.settingsTitle,
        style = MaterialTheme.typography.headlineMedium,
      )
      Spacer(modifier = Modifier.height(16.dp))

      // Round Duration
      Text(
        text = strings.roundDuration,
        style = MaterialTheme.typography.titleMedium,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        GameSettings.DURATION_OPTIONS.forEach { seconds ->
          FilterChip(
            selected = settings.roundDurationSeconds == seconds,
            onClick = { onDurationChange(seconds) },
            label = { Text(strings.secondsShort(seconds)) },
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Language
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = strings.languageLabel,
          style = MaterialTheme.typography.titleMedium,
        )
        LanguagePill(
          selected = settings.language,
          onSelect = onLanguageChange,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))
      HorizontalDivider()
      Spacer(modifier = Modifier.height(8.dp))

      SettingToggleRow(
        title = strings.soundEffects,
        checked = settings.soundEnabled,
        onCheckedChange = onSoundChange,
      )
      SettingToggleRow(
        title = strings.hapticsLabel,
        checked = settings.hapticsEnabled,
        onCheckedChange = onHapticsChange,
      )
      SettingToggleRow(
        title = strings.tapFallbackLabel,
        subtitle = strings.tapFallbackDesc,
        checked = settings.tapControlsEnabled,
        onCheckedChange = onTapControlsChange,
      )
      SettingToggleRow(
        title = strings.invertTiltLabel,
        subtitle = strings.invertTiltDesc,
        checked = settings.invertTilt,
        onCheckedChange = onInvertTiltChange,
      )

      Spacer(modifier = Modifier.height(12.dp))
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Text(
            text = strings.howToPlayTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(text = strings.howToPlayStep1, style = MaterialTheme.typography.bodyMedium)
          Spacer(modifier = Modifier.height(3.dp))
          Text(text = strings.howToPlayStep2, style = MaterialTheme.typography.bodyMedium)
          Spacer(modifier = Modifier.height(3.dp))
          Text(text = strings.howToPlayStep3, style = MaterialTheme.typography.bodyMedium)
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
      Button(
        onClick = onDismiss,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp),
      ) {
        Text(text = strings.close, style = MaterialTheme.typography.titleMedium)
      }
    }
  }
}

@Composable
private fun SettingToggleRow(
  title: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  subtitle: String? = null,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(text = title, style = MaterialTheme.typography.titleMedium)
      if (subtitle != null) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun HomeScreenPreview() {
  AdivinUpTheme(darkTheme = true) {
    HomeScreen(
      decks = DeckRepository.decks,
      settings = GameSettings(roundDurationSeconds = 60, language = AppLanguage.EN),
      onSelectDeck = {},
      onLanguageChange = {},
      onDurationChange = {},
      onSoundChange = {},
      onHapticsChange = {},
      onTapControlsChange = {},
      onInvertTiltChange = {},
    )
  }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun HomeScreenSpanishPreview() {
  AdivinUpTheme(darkTheme = false) {
    HomeScreen(
      decks = DeckRepository.decks,
      settings = GameSettings(roundDurationSeconds = 90, language = AppLanguage.ES),
      onSelectDeck = {},
      onLanguageChange = {},
      onDurationChange = {},
      onSoundChange = {},
      onHapticsChange = {},
      onTapControlsChange = {},
      onInvertTiltChange = {},
    )
  }
}
