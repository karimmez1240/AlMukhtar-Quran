package com.nedaluof.qurany.ui.navigation

import android.app.UiModeManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nedaluof.qurany.R
import com.nedaluof.qurany.service.QuranyPlayerService
import com.nedaluof.qurany.ui.features.home.HomeScreen
import com.nedaluof.qurany.ui.features.splash.SplashScreen
import com.nedaluof.qurany.ui.features.suras.SurasScreen
import com.nedaluof.qurany.util.getActivity
import com.nedaluof.qurany.util.toast
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun QuranyNavHost(
  modifier: Modifier = Modifier
) {
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var isBackPressedCounter by remember { mutableIntStateOf(0) }
  val isTv = remember {
    val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
  }

  NavHost(
    modifier = modifier,
    navController = navController,
    startDestination = QuranyScreens.SPLASH.route
  ) {
    composable(QuranyScreens.SPLASH.route) {
      SplashScreen(navController = navController)
      BackHandler {}
    }
    composable(QuranyScreens.HOME.route) {
      HomeScreen(
        onContinueListening = { reciterId ->
          navController.navigate("${QuranyScreens.SURAS.route}/$reciterId?auto_resume=true")
        },
        onReciterClicked = { reciterId ->
          navController.navigate("${QuranyScreens.SURAS.route}/$reciterId?auto_resume=false")
        },
        onExitApp = {
          context.stopService(Intent(context, QuranyPlayerService::class.java))
          context.getActivity()?.finishAffinity()
        }
      )
    }
    composable(
      route = "${QuranyScreens.SURAS.route}/{reciter_id}?auto_resume={auto_resume}",
      arguments = listOf(
        navArgument("reciter_id") { type = NavType.IntType },
        navArgument("auto_resume") {
          type = NavType.BoolType
          defaultValue = false
        }
      )
    ) { backStackEntry ->
      val reciterId = backStackEntry.arguments?.getInt("reciter_id")
      val autoResume = backStackEntry.arguments?.getBoolean("auto_resume") ?: false
      reciterId?.let { id ->
        SurasScreen(
          reciterId = id,
          autoResume = autoResume,
          onBackPressed = { navController.popBackStack() }
        )
      }
    }
  }

  BackHandler(enabled = navBackStackEntry?.destination?.route != QuranyScreens.SPLASH.route) {
    when (navBackStackEntry?.destination?.route) {
      QuranyScreens.HOME.route -> {
        if (isTv) {
          context.stopService(Intent(context, QuranyPlayerService::class.java))
          context.getActivity()?.finishAffinity()
        } else {
          isBackPressedCounter++
          if (isBackPressedCounter >= 2) {
            context.stopService(Intent(context, QuranyPlayerService::class.java))
            context.getActivity()?.finishAffinity()
          } else {
            context.toast(R.string.alert_exit_app_message)
            scope.launch {
              delay(2000L)
              isBackPressedCounter = 0
            }
          }
        }
      }

      else -> navController.popBackStack()
    }
  }
}
