package com.mtgcompanion.app.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.mtgcompanion.app.ui.common.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mtgcompanion.app.R
import com.mtgcompanion.app.ui.theme.LocalAppColors

/**
 * The pictures empty states can show: candle-lit objects painted on the dark background (made with
 * Gemini to match the welcome banner). Each is named for what it shows, not for one screen, so a
 * screen picks the one that fits its meaning.
 */
object EmptyArt {
    @DrawableRes val binder = R.drawable.empty_binder
    @DrawableRes val storage = R.drawable.empty_storage
    @DrawableRes val wishlist = R.drawable.empty_wishlist
    @DrawableRes val sorted = R.drawable.empty_sorted
    @DrawableRes val lend = R.drawable.empty_lend
    @DrawableRes val search = R.drawable.empty_search
    @DrawableRes val offline = R.drawable.empty_offline
    @DrawableRes val parcel = R.drawable.empty_parcel
    @DrawableRes val graded = R.drawable.empty_graded
    @DrawableRes val value = R.drawable.empty_value
    @DrawableRes val trophy = R.drawable.empty_trophy
    @DrawableRes val deckbox = R.drawable.empty_deckbox
    @DrawableRes val letter = R.drawable.empty_letter
    @DrawableRes val noticeboard = R.drawable.empty_noticeboard
    @DrawableRes val dice = R.drawable.empty_dice
    @DrawableRes val hourglass = R.drawable.empty_hourglass
}

/** One of an empty state's buttons. */
data class EmptyAction(val label: String, val icon: ImageVector? = null, val onClick: () -> Unit)

/**
 * What a list says when there's nothing in it yet: an icon, one plain sentence, and a button or two
 * for the obvious next step ("No decks yet" → Paste a list · Browse precons). The first action is the
 * main one. Every empty list in the app uses this, so they all look and read alike. Mirrors the web
 * app's src/components/EmptyState.tsx.
 *
 * With [art] (one of [EmptyArt]), the dark theme shows that picture instead of the icon, its edges
 * faded out so it sits on any surface; the light theme keeps the icon, since the pictures are night
 * scenes.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EmptyPrompt(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier,
    actions: List<EmptyAction> = emptyList(),
    @DrawableRes art: Int? = null
) {
    val colors = LocalAppColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth().padding(vertical = 36.dp, horizontal = 24.dp)
    ) {
        if (art != null && colors.isDark) {
            Image(
                painterResource(art),
                contentDescription = null,
                modifier = Modifier
                    .size(128.dp)
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            Brush.radialGradient(0.6f to Color.Black, 1f to Color.Transparent, radius = size.minDimension / 2),
                            blendMode = BlendMode.DstIn
                        )
                    }
            )
        } else {
            Icon(icon, contentDescription = null, tint = colors.textDim, modifier = Modifier.size(40.dp))
        }
        Text(text, style = MaterialTheme.typography.bodyMedium, color = colors.textMuted, textAlign = TextAlign.Center)
        if (actions.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                actions.take(2).forEachIndexed { i, action ->
                    val content: @Composable () -> Unit = {
                        action.icon?.let {
                            Icon(it, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                        }
                        Text(action.label)
                    }
                    if (i == 0) {
                        Button(
                            onClick = action.onClick,
                            colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.onAccent)
                        ) { content() }
                    } else {
                        OutlinedButton(
                            onClick = action.onClick,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textPrimary)
                        ) { content() }
                    }
                }
            }
        }
    }
}
