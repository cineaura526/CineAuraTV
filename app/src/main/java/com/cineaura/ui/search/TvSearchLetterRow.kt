package com.cineaura.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.cineaura.ui.components.tvClickable
import com.cineaura.ui.theme.AppTypography

/** Single-line on-screen keyboard in the style of tvOS search. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun TvSearchLetterRow(
    query: String,
    onQueryTyped: (String) -> Unit,
    firstKeyRequester: FocusRequester,
    upRequester: FocusRequester,
    downRequester: FocusRequester,
    leftRequester: FocusRequester?,
    modifier: Modifier = Modifier
) {
    var digits by remember { mutableStateOf(false) }
    val characters = if (digits) "1234567890" else "abcdefghijklmnopqrstuvwxyz"

    Row(
        modifier = modifier.fillMaxWidth().height(40.dp).focusGroup().testTag("tv_search_letter_row"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        @Composable
        fun RowScope.LetterKey(label: String, weight: Float, first: Boolean = false, onPress: () -> Unit) {
            var focused by remember { mutableStateOf(false) }
            val shape = RoundedCornerShape(8.dp)
            Box(
                modifier = Modifier
                    .weight(weight)
                    .fillMaxHeight()
                    .then(if (first) Modifier.focusRequester(firstKeyRequester) else Modifier)
                    .focusProperties {
                        up = upRequester
                        down = downRequester
                        if (first && leftRequester != null) left = leftRequester
                    }
                    .tvClickable(
                        shape = shape,
                        focusedScale = 1.18f,
                        focusedBorderWidth = 0.dp,
                        onFocusChange = { focused = it },
                        onClickLabel = label,
                        onClick = onPress
                    )
                    .background(if (focused) Color.White else Color.Transparent, shape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = AppTypography.bodyMedium,
                    color = if (focused) Color.Black else Color.White.copy(alpha = 0.7f),
                    maxLines = 1
                )
            }
        }

        LetterKey(if (digits) "abc" else "123", 2f, first = true) { digits = !digits }
        LetterKey("space", 2.5f) {
            if (query.isNotEmpty() && !query.endsWith(" ")) onQueryTyped("$query ")
        }
        characters.forEach { c ->
            key(c) { LetterKey(c.toString(), 1f) { onQueryTyped((query + c).take(80)) } }
        }
        LetterKey("delete", 2.5f) { onQueryTyped(query.dropLast(1)) }
    }
}
