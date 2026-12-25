package com.cineaura.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.cineaura.ui.theme.AppTypography
import com.cineaura.ui.theme.Background
import com.cineaura.ui.theme.Dimens
import com.cineaura.ui.theme.CineAuraMotionTokens
import com.cineaura.ui.theme.HairlineWidth
import com.cineaura.ui.theme.Outline
import com.cineaura.ui.theme.ShapeFull
import com.cineaura.ui.theme.SurfaceMid
import com.cineaura.ui.theme.TextPrimary
import com.cineaura.ui.theme.TextSecondary

/**
 * Standard streaming category filter chip (36dp min pill height inside 48dp minimum interactive touch target).
 */
@Composable
fun AppFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .sizeIn(minWidth = Dimens.minTouchTarget, minHeight = Dimens.minTouchTarget)
            .tvClickable(
                shape = ShapeFull,
                focusedScale = CineAuraMotionTokens.ControlFocusScale,
                pressScale = CineAuraMotionTokens.KeyPressRecoilScale,
                role = Role.Checkbox,
                onClickLabel = text,
                onClick = onClick
            )
            .semantics {
                this.selected = selected
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .heightIn(min = Dimens.chipHeight)
                .clip(ShapeFull)
                .background(if (selected) TextPrimary else SurfaceMid)
                .then(
                    if (!selected) Modifier.border(HairlineWidth, Outline, ShapeFull) else Modifier
                )
                .padding(horizontal = Dimens.spacing16),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = AppTypography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) Background else TextSecondary,
                maxLines = 1
            )
        }
    }
}
