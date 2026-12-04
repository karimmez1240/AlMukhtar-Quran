package com.nedaluof.qurany.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.nedaluof.qurany.R
import com.nedaluof.qurany.ui.features.more.MoreHubScreen
import com.nedaluof.qurany.ui.features.more.MoreSection
import com.nedaluof.qurany.ui.features.mushaf.MushafScreen
import com.nedaluof.qurany.ui.features.reciters.RecitersScreen

@Composable
fun HomeBottomNavHost(
  navController: NavHostController,
  onReciterClicked: (reciterId: Int) -> Unit,
  openMoreSection: MoreSection? = null
) {
  NavHost(
    navController = navController,
    startDestination = HomeBottomNavScreens.Reciters.route,
  ) {
    composable(HomeBottomNavScreens.Reciters.route) {
      RecitersScreen(onReciterClicked = onReciterClicked)
    }
    composable(HomeBottomNavScreens.MyReciters.route) {
      RecitersScreen(isForFavorites = true, onReciterClicked = onReciterClicked)
    }
    composable(HomeBottomNavScreens.Mushaf.route) {
      MushafScreen()
    }
    composable(HomeBottomNavScreens.More.route) {
      MoreHubScreen(initialSection = openMoreSection)
    }
  }
}

sealed class HomeBottomNavScreens(
  val route: String,
  @StringRes val resourceId: Int,
  @DrawableRes val icon: Int
) {
  data object Reciters : HomeBottomNavScreens(
    "reciters_screen", R.string.reciters_nav_label, R.drawable.ic_home_navigation
  )

  data object MyReciters : HomeBottomNavScreens(
    "favorites_screen", R.string.favorites_nav_label, R.drawable.ic_favorite_navigation
  )

  data object Mushaf : HomeBottomNavScreens(
    "mushaf_screen", R.string.mushaf_nav_label, R.drawable.ic_opened_quran
  )

  data object More : HomeBottomNavScreens(
    "more_screen", R.string.more_nav_label, R.drawable.ic_qurany
  )
}
