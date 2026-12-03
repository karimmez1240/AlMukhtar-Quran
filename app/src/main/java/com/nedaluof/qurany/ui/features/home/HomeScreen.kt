package com.nedaluof.qurany.ui.features.home

import android.app.LocaleManager
import android.content.Intent
import android.os.Build
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.core.os.LocaleListCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nedaluof.data.model.LastPlaybackState
import com.nedaluof.qurany.R
import com.nedaluof.qurany.ui.common.tvFocusHighlight
import com.nedaluof.qurany.ui.navigation.HomeBottomNavHost
import com.nedaluof.qurany.ui.navigation.HomeBottomNavScreens
import com.nedaluof.qurany.ui.theme.QuranyTheme
import java.util.Locale

/**
 * Created By NedaluOf - 5/31/2024.
 */
@Composable
fun HomeScreen(
  modifier: Modifier = Modifier,
  viewModel: HomeViewModel = hiltViewModel(),
  onContinueListening: (reciterId: Int) -> Unit = {},
  onReciterClicked: (reciterId: Int) -> Unit = {},
  onExitApp: () -> Unit = {}
) {
  val navController = rememberNavController()
  val isCurrentLanguageEnglish by viewModel.isCurrentLanguageEnglish.collectAsStateWithLifecycle()
  val isNightModeEnabled by viewModel.isNightModeEnabled.collectAsStateWithLifecycle()
  val lastPlaybackState by viewModel.lastPlaybackState.collectAsStateWithLifecycle()
  val showDedicationDialog by viewModel.showDedicationDialog.collectAsStateWithLifecycle()
  val availableUpdate by viewModel.availableUpdate.collectAsStateWithLifecycle()
  val homeContext = LocalContext.current

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      QuranyTobBar(
        isNightModeEnabled = isNightModeEnabled,
        isCurrentLanguageEnglish = isCurrentLanguageEnglish,
        onChangeDayNightMode = viewModel::changeDayNightMode,
        onChangeAppLanguage = viewModel::changeAppLanguage,
        onExitApp = onExitApp
      )
    },
    bottomBar = {
      BottomNavigationBar(navController = navController)
    }
  ) { paddingValues ->
    Column(
      modifier = Modifier
        .padding(paddingValues)
        .fillMaxSize()
    ) {
      lastPlaybackState?.let { state ->
        ContinueListeningBanner(
          state = state,
          onClick = { onContinueListening(state.reciterId) }
        )
      }
      Box(modifier = Modifier.weight(1f)) {
        HomeBottomNavHost(
          navController = navController,
          onReciterClicked = onReciterClicked
        )
      }
    }

    if (showDedicationDialog) {
      AlertDialog(
        onDismissRequest = viewModel::dismissDedicationDialog,
        icon = {
          Icon(
            painter = painterResource(id = R.drawable.ic_opened_quran),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(36.dp)
          )
        },
        title = {
          Text(
            text = stringResource(id = R.string.dedication_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
          )
        },
        text = {
          Text(
            text = stringResource(id = R.string.dedication_message),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
          )
        },
        confirmButton = {
          Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
          ) {
            Button(onClick = viewModel::dismissDedicationDialog) {
              Text(text = stringResource(id = R.string.dedication_confirm_button))
            }
          }
        }
      )
    } else if (availableUpdate != null) {
      val updateInfo = availableUpdate!!
      AlertDialog(
        onDismissRequest = viewModel::dismissUpdateDialog,
        icon = {
          Icon(
            imageVector = Icons.Rounded.SystemUpdate,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(36.dp)
          )
        },
        title = {
          Text(
            text = stringResource(id = R.string.update_available_title, updateInfo.versionName),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
          )
        },
        text = {
          Text(
            text = stringResource(id = R.string.update_available_message),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
          )
        },
        confirmButton = {
          Button(onClick = {
            runCatching {
              homeContext.startActivity(
                Intent(Intent.ACTION_VIEW, updateInfo.downloadUrl.toUri())
              )
            }
            viewModel.dismissUpdateDialog()
          }) {
            Text(text = stringResource(id = R.string.update_now_button))
          }
        },
        dismissButton = {
          TextButton(onClick = viewModel::dismissUpdateDialog) {
            Text(text = stringResource(id = R.string.update_later_button))
          }
        }
      )
    }
  }
}

@Composable
private fun ContinueListeningBanner(
  state: LastPlaybackState,
  onClick: () -> Unit
) {
  Card(
    onClick = onClick,
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 8.dp)
      .tvFocusHighlight(RoundedCornerShape(12.dp)),
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
    )
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        imageVector = Icons.Rounded.PlayCircleFilled,
        contentDescription = stringResource(id = R.string.continue_listening_label),
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(36.dp)
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(id = R.string.continue_listening_label),
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary
        )
        Text(
          text = stringResource(
            id = R.string.continue_listening_subtitle,
            state.suraName.trim(),
            state.reciterName.trim()
          ),
          style = MaterialTheme.typography.bodyMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
      if (state.positionMs > 0L) {
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = formatTimeMs(state.positionMs),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.SemiBold
        )
      }
    }
  }
}

private fun formatTimeMs(ms: Long): String {
  val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
  val hours = totalSeconds / 3600L
  val minutes = (totalSeconds % 3600L) / 60L
  val seconds = totalSeconds % 60L
  return if (hours > 0) {
    String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
  } else {
    String.format(Locale.US, "%02d:%02d", minutes, seconds)
  }
}

@Composable
fun QuranyTobBar(
  modifier: Modifier = Modifier,
  isCurrentLanguageEnglish: Boolean = true,
  isNightModeEnabled: Boolean = false,
  onChangeDayNightMode: () -> Unit = {},
  onChangeAppLanguage: () -> Unit = {},
  onExitApp: () -> Unit = {},
) {
  val context = LocalContext.current
  Box(
    modifier = modifier
      .background(MaterialTheme.colorScheme.primary)
  ) {
    Row(
      modifier = Modifier
        .padding(horizontal = 16.dp)
        .displayCutoutPadding()
        .fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically
    ) {
      TextButton(
        modifier = Modifier.tvFocusHighlight(RoundedCornerShape(12.dp)),
        onClick = {
          val languageCode = if (isCurrentLanguageEnglish) "ar" else "en"
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java)
              .applicationLocales = LocaleList.forLanguageTags(languageCode)
          } else {
            AppCompatDelegate.setApplicationLocales(
              LocaleListCompat.forLanguageTags(languageCode)
            )
          }
          onChangeAppLanguage()
        }
      ) {
        Text(
          if (isCurrentLanguageEnglish) "العربية" else "EN", color = Color.White
        )
      }
      IconButton(
        modifier = Modifier.tvFocusHighlight(CircleShape),
        onClick = onChangeDayNightMode,
      ) {
        Icon(
          painter = painterResource(id = if (isNightModeEnabled) R.drawable.ic_light_mode else R.drawable.ic_night_mode),
          contentDescription = "change app theme between light and night",
          tint = Color.Unspecified
        )
      }
      Spacer(modifier = Modifier.weight(1f))
      IconButton(
        modifier = Modifier.tvFocusHighlight(CircleShape),
        onClick = onExitApp,
      ) {
        Icon(
          imageVector = Icons.Rounded.PowerSettingsNew,
          contentDescription = "Exit App",
          tint = Color.White
        )
      }
    }
  }
}

@Composable
private fun BottomNavigationBar(
  modifier: Modifier = Modifier,
  navController: NavHostController
) {
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination?.route ?: "reciters"
  NavigationBar(
    modifier = modifier
      .clip(RoundedCornerShape(topEnd = 20.dp, topStart = 20.dp))
      .border(
        width = 1.5.dp,
        color = MaterialTheme.colorScheme.primary,
        shape = RoundedCornerShape(topEnd = 20.dp, topStart = 20.dp)
      )
      .navigationBarsPadding(),
    containerColor = MaterialTheme.colorScheme.background
  ) {
    listOf(
      HomeBottomNavScreens.Reciters,
      HomeBottomNavScreens.MyReciters
    ).forEach { navigationItem ->
      NavigationBarItem(
        selected = currentDestination == navigationItem.route, label = {
          Text(stringResource(id = navigationItem.resourceId))
        },
        icon = {
          Icon(
            painterResource(id = navigationItem.icon),
            contentDescription = stringResource(id = navigationItem.resourceId),
            modifier = Modifier.size(24.dp)
          )
        }, alwaysShowLabel = false, colors = NavigationBarItemColors(
          selectedIconColor = MaterialTheme.colorScheme.primary,
          selectedTextColor = MaterialTheme.colorScheme.primary,
          selectedIndicatorColor = Color.Transparent,
          disabledIconColor = Color.Gray,
          disabledTextColor = Color.Gray,
          unselectedIconColor = Color.Gray,
          unselectedTextColor = Color.Gray,
        ), onClick = {
          if (currentDestination != navigationItem.route) {
            navController.navigate(navigationItem.route) {
              popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
              }
              launchSingleTop = true
              restoreState = true
            }
          }
        })
    }
  }
}

@Preview
@Composable
fun MainScreenPreview() {
  QuranyTheme { HomeScreen(viewModel = hiltViewModel()) }
}
