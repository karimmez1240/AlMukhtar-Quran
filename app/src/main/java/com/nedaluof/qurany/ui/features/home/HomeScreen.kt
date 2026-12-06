package com.nedaluof.qurany.ui.features.home

import android.app.LocaleManager
import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import android.content.Intent
import android.os.Build
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.core.os.LocaleListCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nedaluof.data.model.LastPlaybackState
import com.nedaluof.qurany.BuildConfig
import com.nedaluof.qurany.R
import com.nedaluof.qurany.util.appVersionName
import com.nedaluof.qurany.util.toast
import com.nedaluof.qurany.ui.common.rememberIsTv
import com.nedaluof.qurany.ui.common.tvFocusHighlight
import kotlinx.coroutines.delay
import com.nedaluof.qurany.ui.features.more.MoreSection
import com.nedaluof.qurany.ui.navigation.HomeBottomNavHost
import com.nedaluof.qurany.ui.navigation.HomeBottomNavScreens
import com.nedaluof.qurany.ui.theme.QuranyTheme
import java.text.NumberFormat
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
  val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
  val drawerScope = rememberCoroutineScope()
  val isCurrentLanguageEnglish by viewModel.isCurrentLanguageEnglish.collectAsStateWithLifecycle()
  val isNightModeEnabled by viewModel.isNightModeEnabled.collectAsStateWithLifecycle()
  val lastPlaybackState by viewModel.lastPlaybackState.collectAsStateWithLifecycle()
  val showDedicationDialog by viewModel.showDedicationDialog.collectAsStateWithLifecycle()
  val availableUpdate by viewModel.availableUpdate.collectAsStateWithLifecycle()
  val totalLetters by viewModel.totalLettersListened.collectAsStateWithLifecycle()
  var showResetHasanaatDialog by remember { mutableStateOf(false) }
  var showAboutDialog by remember { mutableStateOf(false) }
  var showDeveloperDialog by remember { mutableStateOf(false) }
  var aboutTapCount by remember { mutableIntStateOf(0) }
  var targetMoreSection by remember { mutableStateOf<MoreSection?>(null) }
  val homeContext = LocalContext.current
  val config = LocalConfiguration.current
  val isTvOrWide = remember(config.screenWidthDp) {
    val uiMode = homeContext.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    uiMode?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION || config.screenWidthDp >= 720
  }

  val isRealTv = rememberIsTv()
  val railEntryFocus = remember { FocusRequester() }
  val drawerEntryFocus = remember { FocusRequester() }

  // التلفاز: ضع التركيز على الشريط الجانبي عند فتح التطبيق
  LaunchedEffect(isRealTv) {
    if (isRealTv) {
      delay(500L)
      runCatching { railEntryFocus.requestFocus() }
    }
  }
  // عند فتح القائمة الجانبية انقل التركيز لأول عنصر فيها (وإلا يبقى خلف الستارة)
  LaunchedEffect(drawerState.currentValue) {
    if (drawerState.currentValue == DrawerValue.Open) {
      delay(150L)
      runCatching { drawerEntryFocus.requestFocus() }
    }
  }
  BackHandler(enabled = drawerState.currentValue == DrawerValue.Open) {
    drawerScope.launch { drawerState.close() }
  }

  fun navigateToTab(route: String, moreSection: MoreSection? = null) {
    targetMoreSection = moreSection
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = (moreSection == null)
    }
    drawerScope.launch { drawerState.close() }
  }

  ModalNavigationDrawer(
    modifier = Modifier.onPreviewKeyEvent { ev ->
      if (ev.type == KeyEventType.KeyDown && ev.key == Key.Menu) {
        drawerScope.launch {
          if (drawerState.isOpen) drawerState.close() else drawerState.open()
        }
        true
      } else false
    },
    drawerState = drawerState,
    drawerContent = {
      ModalDrawerSheet(
        modifier = Modifier.width(290.dp),
        drawerContainerColor = MaterialTheme.colorScheme.surface
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 16.dp, vertical = 20.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Image(
            painter = painterResource(id = R.drawable.ic_splash_logo),
            contentDescription = null,
            modifier = Modifier
              .size(64.dp)
              .clip(RoundedCornerShape(14.dp))
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = stringResource(id = R.string.app_name),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
          )
          Text(
            text = stringResource(id = R.string.about_dedication_short),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            textAlign = TextAlign.Center
          )
        }
        HorizontalDivider()
        Column(
          modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp, horizontal = 8.dp)
        ) {
          val drawerEntries = listOf(
            Triple("القُراء", Icons.Rounded.Home) { navigateToTab(HomeBottomNavScreens.Reciters.route) },
            Triple("المفضلة", Icons.Rounded.Favorite) { navigateToTab(HomeBottomNavScreens.MyReciters.route) },
            Triple("المصحف الشريف", Icons.Rounded.MenuBook) { navigateToTab(HomeBottomNavScreens.Mushaf.route) },
            Triple("مواقيت الصلاة والأذان", Icons.Rounded.AccessTime) { navigateToTab(HomeBottomNavScreens.More.route, MoreSection.PRAYER_TIMES) },
            Triple("بوصلة القبلة", Icons.Rounded.Explore) { navigateToTab(HomeBottomNavScreens.More.route, MoreSection.QIBLA) },
            Triple("أناشيد إسلامية", Icons.Rounded.MusicNote) { navigateToTab(HomeBottomNavScreens.More.route, MoreSection.ANASHEED) },
            Triple("المكافآت الإيمانية", Icons.Rounded.AutoAwesome) { navigateToTab(HomeBottomNavScreens.More.route, MoreSection.REWARDS) },
            Triple("التحميلات أوفلاين", Icons.Rounded.DownloadDone) { navigateToTab(HomeBottomNavScreens.More.route, MoreSection.DOWNLOADS) },
            Triple("الإعدادات المتقدمة", Icons.Rounded.Settings) { navigateToTab(HomeBottomNavScreens.More.route, MoreSection.SETTINGS) }
          )
          drawerEntries.forEachIndexed { index, (label, icon, action) ->
            NavigationDrawerItem(
              label = { Text(text = label, fontWeight = FontWeight.SemiBold) },
              icon = { Icon(imageVector = icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary) },
              selected = false,
              onClick = action,
              modifier = Modifier
                .padding(vertical = 2.dp)
                .then(if (index == 0) Modifier.focusRequester(drawerEntryFocus) else Modifier)
                .tvFocusHighlight(RoundedCornerShape(12.dp))
            )
          }
          NavigationDrawerItem(
            label = { Text(text = "مواقع المساجد", fontWeight = FontWeight.SemiBold) },
            icon = { Icon(imageVector = Icons.Rounded.Place, contentDescription = "مواقع المساجد", tint = MaterialTheme.colorScheme.secondary) },
            selected = false,
            onClick = {
              drawerScope.launch { drawerState.close() }
              val geoUri = "geo:0,0?q=مسجد".toUri()
              runCatching { homeContext.startActivity(Intent(Intent.ACTION_VIEW, geoUri)) }
            },
            modifier = Modifier
              .padding(vertical = 2.dp)
              .tvFocusHighlight(RoundedCornerShape(12.dp))
          )
        }
      }
    }
  ) {
  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      QuranyTobBar(
        isNightModeEnabled = isNightModeEnabled,
        isCurrentLanguageEnglish = isCurrentLanguageEnglish,
        onChangeDayNightMode = viewModel::changeDayNightMode,
        onChangeAppLanguage = viewModel::changeAppLanguage,
        onMenuClick = { drawerScope.launch { drawerState.open() } },
        onAboutClick = { aboutTapCount = 0; showAboutDialog = true },
        onExitApp = onExitApp
      )
    },
    bottomBar = {
      // على التلفاز/الشاشات العريضة نستخدم شريطاً جانبياً: الوصول للشريط السفلي بالأسهم
      // يتطلب المرور على كل عناصر القائمة الطويلة أولاً.
      if (!isTvOrWide) BottomNavigationBar(navController = navController)
    }
  ) { paddingValues ->
    Row(
      modifier = Modifier
        .padding(paddingValues)
        .fillMaxSize()
    ) {
    if (isTvOrWide) {
      HomeNavigationRail(
        navController = navController,
        entryFocusRequester = railEntryFocus
      )
    }
    Column(
      modifier = Modifier
        .weight(1f)
        .fillMaxSize()
    ) {
      if (isTvOrWide) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(modifier = Modifier.weight(1f)) {
            HasanaatCounterCard(
              totalLetters = totalLetters,
              compact = true,
              onCardClick = {
                targetMoreSection = MoreSection.REWARDS
                navController.navigate(HomeBottomNavScreens.More.route) {
                  popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                  launchSingleTop = true
                  restoreState = false
                }
              },
              onResetClick = { showResetHasanaatDialog = true }
            )
          }
          lastPlaybackState?.let { state ->
            Box(modifier = Modifier.weight(1f)) {
              ContinueListeningBanner(
                state = state,
                compact = true,
                onClick = { onContinueListening(state.reciterId) }
              )
            }
          }
        }
      } else {
        HasanaatCounterCard(
          totalLetters = totalLetters,
          compact = false,
          onCardClick = {
            targetMoreSection = MoreSection.REWARDS
            navController.navigate(HomeBottomNavScreens.More.route) {
              popUpTo(navController.graph.findStartDestination().id) { saveState = true }
              launchSingleTop = true
              restoreState = false
            }
          },
          onResetClick = { showResetHasanaatDialog = true }
        )
        lastPlaybackState?.let { state ->
          ContinueListeningBanner(
            state = state,
            compact = false,
            onClick = { onContinueListening(state.reciterId) }
          )
        }
      }
      Box(modifier = Modifier.weight(1f)) {
        HomeBottomNavHost(
          navController = navController,
          onReciterClicked = onReciterClicked,
          openMoreSection = targetMoreSection
        )
      }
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
    if (showResetHasanaatDialog) {
      AlertDialog(
        onDismissRequest = { showResetHasanaatDialog = false },
        title = { Text(text = stringResource(id = R.string.hasanaat_reset_title), fontWeight = FontWeight.Bold) },
        text = { Text(text = stringResource(id = R.string.hasanaat_reset_message)) },
        confirmButton = {
          Button(onClick = {
            viewModel.resetHasanaatCounter()
            showResetHasanaatDialog = false
          }) {
            Text(text = stringResource(id = R.string.hasanaat_reset_confirm))
          }
        },
        dismissButton = {
          TextButton(onClick = { showResetHasanaatDialog = false }) {
            Text(text = stringResource(id = R.string.cancel_label))
          }
        }
      )
    }
    if (showAboutDialog) {
      val versionLabel = stringResource(R.string.app_version, homeContext.appVersionName())
      AlertDialog(
        onDismissRequest = { showAboutDialog = false },
        icon = {
          Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(34.dp)
          )
        },
        title = {
          Text(
            text = stringResource(id = R.string.about_app_title),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
          )
        },
        text = {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = stringResource(id = R.string.app_name),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = stringResource(id = R.string.about_developer_name),
              style = MaterialTheme.typography.bodyLarge,
              fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = stringResource(id = R.string.about_dedication_short),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = versionLabel,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.secondary,
              fontWeight = FontWeight.Bold,
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                  aboutTapCount++
                  if (aboutTapCount >= 10) {
                    aboutTapCount = 0
                    showAboutDialog = false
                    showDeveloperDialog = true
                    homeContext.toast(R.string.dev_mode_unlocked_toast)
                  }
                }
                .padding(horizontal = 12.dp, vertical = 4.dp)
            )
          }
        },
        confirmButton = {
          TextButton(onClick = { showAboutDialog = false }) {
            Text(text = stringResource(id = R.string.dedication_confirm_button))
          }
        }
      )
    }
    if (showDeveloperDialog) {
      AlertDialog(
        onDismissRequest = { showDeveloperDialog = false },
        icon = {
          Icon(
            imageVector = Icons.Rounded.DeveloperMode,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(34.dp)
          )
        },
        title = {
          Text(
            text = stringResource(id = R.string.dev_mode_title),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
          )
        },
        text = {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = "${BuildConfig.APPLICATION_ID} • v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
              onClick = { viewModel.addTestLetters(1000L) },
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(text = stringResource(id = R.string.dev_add_letters))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Button(
              onClick = { viewModel.addTestLetters(5400L) },
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(text = stringResource(id = R.string.dev_unlock_all_rewards))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Button(
              onClick = {
                showDeveloperDialog = false
                viewModel.checkUpdatesManually {
                  homeContext.toast(R.string.dev_no_updates)
                }
              },
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(text = stringResource(id = R.string.dev_check_updates))
            }
            Spacer(modifier = Modifier.height(6.dp))
            TextButton(
              onClick = { viewModel.resetAllCounters() },
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(
                text = stringResource(id = R.string.dev_reset_all),
                color = MaterialTheme.colorScheme.error
              )
            }
          }
        },
        confirmButton = {
          TextButton(onClick = { showDeveloperDialog = false }) {
            Text(text = stringResource(id = R.string.cancel_label))
          }
        }
      )
    }
  }
  }
}

@Composable
private fun HasanaatCounterCard(
  totalLetters: Long,
  compact: Boolean = false,
  onCardClick: () -> Unit,
  onResetClick: () -> Unit
) {
  val numberFormat = NumberFormat.getInstance(Locale.US)
  val totalHasanaat = totalLetters * 10L
  val ringProgress = if (totalLetters == 0L) 0f else {
    val mod = (totalLetters % 1000L).toFloat() / 1000f
    if (mod == 0f) 1f else mod.coerceAtLeast(0.08f)
  }

  Card(
    onClick = onCardClick,
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = if (compact) 4.dp else 12.dp, vertical = if (compact) 2.dp else 4.dp)
      .tvFocusHighlight(RoundedCornerShape(16.dp)),
    shape = RoundedCornerShape(16.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = if (compact) 10.dp else 14.dp, vertical = if (compact) 6.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier.size(if (compact) 48.dp else 64.dp),
          contentAlignment = Alignment.Center
        ) {
          CircularProgressIndicator(
            progress = { ringProgress },
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.secondary,
            trackColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f),
            strokeWidth = 6.dp,
            strokeCap = StrokeCap.Round
          )
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = numberFormat.format(totalLetters),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = stringResource(id = R.string.hasanaat_letters_unit),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = numberFormat.format(totalHasanaat),
            fontSize = if (compact) 18.sp else 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
          )
          Text(
            text = stringResource(id = R.string.hasanaat_estimated_label),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = stringResource(id = R.string.hasanaat_formula_caption),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )
        }
      }

      if (totalLetters > 0L) {
        IconButton(
          onClick = onResetClick,
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(2.dp)
            .size(32.dp)
            .tvFocusHighlight(CircleShape)
        ) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = stringResource(id = R.string.hasanaat_reset_title),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun ContinueListeningBanner(
  state: LastPlaybackState,
  compact: Boolean = false,
  onClick: () -> Unit
) {
  Card(
    onClick = onClick,
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = if (compact) 4.dp else 12.dp, vertical = if (compact) 2.dp else 4.dp)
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
        .padding(horizontal = 12.dp, vertical = if (compact) 8.dp else 10.dp),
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
  onMenuClick: () -> Unit = {},
  onAboutClick: () -> Unit = {},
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
      IconButton(
        modifier = Modifier.tvFocusHighlight(CircleShape),
        onClick = onMenuClick
      ) {
        Icon(
          imageVector = Icons.Rounded.Menu,
          contentDescription = "القائمة",
          tint = Color.White
        )
      }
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
        onClick = onAboutClick,
      ) {
        Icon(
          imageVector = Icons.Rounded.Info,
          contentDescription = stringResource(id = R.string.about_app_title),
          tint = Color.White
        )
      }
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
private fun HomeNavigationRail(
  navController: NavHostController,
  entryFocusRequester: FocusRequester,
  modifier: Modifier = Modifier
) {
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route
  val items = listOf(
    HomeBottomNavScreens.Reciters,
    HomeBottomNavScreens.MyReciters,
    HomeBottomNavScreens.Mushaf,
    HomeBottomNavScreens.More
  )
  NavigationRail(
    modifier = modifier
      .border(
        width = 1.dp,
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
      )
      .focusGroup(),
    containerColor = MaterialTheme.colorScheme.background
  ) {
    Spacer(modifier = Modifier.weight(1f))
    items.forEachIndexed { index, item ->
      NavigationRailItem(
        modifier = Modifier
          .padding(vertical = 4.dp)
          .then(if (index == 0) Modifier.focusRequester(entryFocusRequester) else Modifier)
          .tvFocusHighlight(RoundedCornerShape(12.dp)),
        selected = currentRoute == item.route,
        onClick = {
          if (currentRoute != item.route) {
            navController.navigate(item.route) {
              popUpTo(navController.graph.findStartDestination().id) { saveState = true }
              launchSingleTop = true
              restoreState = true
            }
          }
        },
        icon = {
          Icon(
            painterResource(id = item.icon),
            contentDescription = stringResource(id = item.resourceId),
            modifier = Modifier.size(26.dp)
          )
        },
        label = { Text(stringResource(id = item.resourceId)) },
        alwaysShowLabel = true,
        colors = NavigationRailItemDefaults.colors(
          selectedIconColor = MaterialTheme.colorScheme.primary,
          selectedTextColor = MaterialTheme.colorScheme.primary,
          indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
          unselectedIconColor = Color.Gray,
          unselectedTextColor = Color.Gray
        )
      )
    }
    Spacer(modifier = Modifier.weight(1f))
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
      HomeBottomNavScreens.MyReciters,
      HomeBottomNavScreens.Mushaf,
      HomeBottomNavScreens.More
    ).forEach { navigationItem ->
      NavigationBarItem(
        modifier = Modifier.tvFocusHighlight(RoundedCornerShape(12.dp)),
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
