package com.nedaluof.qurany.ui.common

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/** هل الجهاز تلفاز (Android TV / Google TV)؟ */
@Composable
fun rememberIsTv(): Boolean {
  val context = LocalContext.current
  return remember {
    val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
  }
}

/**
 * تمييز بصري واضح للعنصر الذي عليه التركيز عند التنقل بالريموت.
 * يعتمد على hasFocus حتى يظهر التمييز أيضاً عندما يكون التركيز على عنصر داخلي.
 */
@Composable
fun Modifier.tvFocusHighlight(
  shape: Shape = RoundedCornerShape(16.dp)
): Modifier {
  var isFocused by remember { mutableStateOf(false) }
  val scale by animateFloatAsState(if (isFocused) 1.03f else 1f, label = "tvFocusScale")
  return this
    .onFocusChanged { isFocused = it.isFocused }
    .scale(scale)
    .then(
      if (isFocused) {
        Modifier.border(
          width = 3.dp,
          color = MaterialTheme.colorScheme.secondary,
          shape = shape
        )
      } else {
        Modifier
      }
    )
}
