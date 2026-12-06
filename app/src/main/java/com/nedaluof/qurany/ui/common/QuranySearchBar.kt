package com.nedaluof.qurany.ui.common

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nedaluof.qurany.R
import com.nedaluof.qurany.ui.theme.QuranyTheme

@Composable
fun QuranySearchBar(
  modifier: Modifier = Modifier,
  searchQuery: String,
  placeHolder: String,
  onTextChange: (String) -> Unit,
  onSearch: (() -> Unit)? = null
) {
  val context = LocalContext.current
  val isTv = remember {
    val uiMode = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    uiMode?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
  }
  var isTvEditing by remember { mutableStateOf(false) }
  var wasTvEditing by remember { mutableStateOf(false) }
  val fieldFocusRequester = remember { FocusRequester() }
  val cardFocusRequester = remember { FocusRequester() }

  // بعد الخروج من وضع الكتابة يختفي الحقل الذي عليه التركيز؛ أعد التركيز للبطاقة
  // حتى لا يقفز التركيز إلى أعلى الشاشة عند الضغطة التالية.
  LaunchedEffect(isTvEditing) {
    if (isTv && wasTvEditing && !isTvEditing) {
      kotlinx.coroutines.delay(80L)
      runCatching { cardFocusRequester.requestFocus() }
    }
    wasTvEditing = isTvEditing
  }

  if (isTv && !isTvEditing) {
    Card(
      onClick = { isTvEditing = true },
      modifier = modifier
        .fillMaxWidth()
        .focusRequester(cardFocusRequester)
        .tvFocusHighlight(RoundedCornerShape(12.dp)),
      shape = RoundedCornerShape(12.dp),
      border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = Icons.Default.Search,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = searchQuery.ifBlank { placeHolder },
          color = if (searchQuery.isBlank()) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
          } else {
            MaterialTheme.colorScheme.onSurface
          },
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
        if (searchQuery.isNotEmpty()) {
          IconButton(
            onClick = { onTextChange("") },
            modifier = Modifier
              .size(28.dp)
              .tvFocusHighlight(CircleShape)
          ) {
            Icon(
              imageVector = Icons.Default.Clear,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }
    }
    return
  }

  if (isTv && isTvEditing) {
    BackHandler { isTvEditing = false }
    LaunchedEffect(Unit) {
      runCatching { fieldFocusRequester.requestFocus() }
    }
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .border(
        width = 1.5.dp, color = MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(12.dp)
      )
      .clip(RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center
  ) {
    OutlinedTextField(
      modifier = Modifier
        .fillMaxWidth()
        .then(if (isTv) Modifier.focusRequester(fieldFocusRequester) else Modifier),
      value = searchQuery,
      onValueChange = onTextChange,
      placeholder = {
        Text(
          text = placeHolder,
          color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold,
        )
      },
      leadingIcon = {
        // أيقونة زخرفية: لا نريدها محطة تركيز إضافية عند التنقل بالريموت
        IconButton(onClick = {}, modifier = Modifier.focusProperties { canFocus = false }) {
          Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
          )
        }
      },
      trailingIcon = {
        IconButton(onClick = {
          onTextChange("")
          if (isTv) isTvEditing = false
        }) {
          Icon(
            imageVector = Icons.Default.Clear,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
          )
        }
      },
      keyboardOptions = KeyboardOptions(
        imeAction = ImeAction.Search
      ),
      keyboardActions = KeyboardActions(onSearch = {
        onTextChange(searchQuery)
        onSearch?.invoke()
        if (isTv) isTvEditing = false
      }),
      singleLine = true,
      textStyle = TextStyle(
        color = MaterialTheme.colorScheme.primary, fontSize = 13.sp, fontWeight = FontWeight.Normal
      ),
      colors = OutlinedTextFieldDefaults.colors().copy(
        unfocusedContainerColor = MaterialTheme.colorScheme.background,
        focusedContainerColor = MaterialTheme.colorScheme.background,
        cursorColor = MaterialTheme.colorScheme.primary
      )
    )
    HorizontalDivider(
      modifier = Modifier
        .align(Alignment.CenterEnd)
        .padding(horizontal = 50.dp)
        .width(1.dp),
      color = MaterialTheme.colorScheme.primary,
      thickness = 20.dp
    )
  }
}

@Composable
@Preview
fun SearchPreview() {
  QuranyTheme(true) {
    Box(
      modifier = Modifier
        .background(Color.White)
        .padding(40.dp)
        .fillMaxWidth()
        .height(100.dp),
      contentAlignment = Alignment.Center
    ) {
      QuranySearchBar(
        searchQuery = "",
        onTextChange = {},
        placeHolder = stringResource(id = R.string.reciters_search_hint_label)
      )
    }
  }
}
