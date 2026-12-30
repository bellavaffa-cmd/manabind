package com.mtgcompanion.app.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape

/*
 * Material's filled button and badge, with their label in the colour they're given.
 *
 * The theme's body style carries the main text colour, and Material merges a control's label style onto
 * it — so a plain Text in a gold button came out in the pale text colour instead of its contentColor.
 * These take that colour off again. Use them, not Material's own (FillControlsTest checks).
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
