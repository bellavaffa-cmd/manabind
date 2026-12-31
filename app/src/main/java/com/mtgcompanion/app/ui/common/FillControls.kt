package com.mtgcompanion.app.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import com.mtgcompanion.app.ui.theme.LocalAppColors

/*
 * Material's filled button, badge and switch, in colours that can be seen.
 *
 * The theme's body style carries the main text colour, and Material merges a control's label style onto
 * it — so a plain Text in a gold button came out in the pale text colour instead of its contentColor.
 * These take that colour off again. The switch: off, Material draws its knob in the theme's outline, which
 * here is the track's own colour, so it looked like a blank pill. Use these, not Material's own (FillControlsTest checks).
 */

/**
 * Its text in the control's content colour, unless a Text says otherwise. Provided outright:
 * ProvideTextStyle merges, and merging "no colour" keeps the old one.
 */
@Composable
private fun InContentColor(content: @Composable () -> Unit) =
    CompositionLocalProvider(LocalTextStyle provides LocalTextStyle.current.copy(color = Color.Unspecified), content = content)

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.shape,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    androidx.compose.material3.Button(onClick, modifier, enabled, shape, colors, border = border, contentPadding = contentPadding) {
        val row = this
        InContentColor { row.content() }
    }
}

@Composable
fun Badge(modifier: Modifier = Modifier, containerColor: Color, contentColor: Color, content: @Composable RowScope.() -> Unit) {
    androidx.compose.material3.Badge(modifier, containerColor, contentColor) {
        val row = this
        InContentColor { row.content() }
    }
}

@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: SwitchColors = SwitchDefaults.colors()
) {
    val app = LocalAppColors.current
    androidx.compose.material3.Switch(
        checked, onCheckedChange, modifier, enabled = enabled,
        colors = colors.copy(uncheckedThumbColor = app.textMuted, uncheckedBorderColor = app.textDim)
    )
}
