package com.nedaluof.qurany.ui.common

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
import androidx.compose.ui.unit.dp

@Composable
fun Modifier.tvFocusHighlight(
  shape: Shape = RoundedCornerShape(16.dp)
): Modifier {
  var isFocused by remember { mutableStateOf(false) }
  return this
    .onFocusChanged { isFocused = it.isFocused }
    .scale(if (isFocused) 1.02f else 1f)
    .then(
      if (isFocused) {
        Modifier.border(
          width = 2.5.dp,
          color = MaterialTheme.colorScheme.secondary,
          shape = shape
        )
      } else {
        Modifier
      }
    )
}
