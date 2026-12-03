package com.nedaluof.qurany.ui.features.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.nedaluof.qurany.R
import com.nedaluof.qurany.ui.navigation.QuranyScreens
import com.nedaluof.qurany.ui.theme.QuranyTheme
import com.nedaluof.qurany.util.appVersionName
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
  modifier: Modifier = Modifier,
  navController: NavController
) {
  val versionLabel = stringResource(R.string.app_version, LocalContext.current.appVersionName())

  LaunchedEffect(Unit) {
    delay(1800L)
    navController.navigate(route = QuranyScreens.HOME.route) {
      popUpTo(QuranyScreens.SPLASH.route) { inclusive = true }
    }
  }

  Surface(
    modifier = modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.background
  ) {
    Box {
      Image(
        painter = painterResource(id = R.drawable.ic_splash_logo),
        contentDescription = stringResource(id = R.string.app_name),
        modifier = Modifier
          .size(190.dp)
          .align(Alignment.Center)
      )
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(end = 20.dp)
          .clip(RoundedCornerShape(topEnd = 50.dp))
          .background(color = MaterialTheme.colorScheme.primary)
          .align(Alignment.BottomCenter)
          .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
          text = stringResource(id = R.string.app_name),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = Color.White,
          modifier = Modifier.padding(top = 14.dp)
        )
        Text(
          text = versionLabel,
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White.copy(alpha = 0.85f),
          modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)
        )
      }
    }
  }
}

@Preview
@Composable
fun SplashScreenPreview() {
  QuranyTheme { SplashScreen(navController = rememberNavController()) }
}
