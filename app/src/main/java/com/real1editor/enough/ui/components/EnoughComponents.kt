package com.real1editor.enough.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.real1editor.enough.ui.theme.Accent
import com.real1editor.enough.ui.theme.AccentSoft
import com.real1editor.enough.ui.theme.AccentStrong
import com.real1editor.enough.ui.theme.Amber
import com.real1editor.enough.ui.theme.AmberSoft
import com.real1editor.enough.ui.theme.Background
import com.real1editor.enough.ui.theme.Border
import com.real1editor.enough.ui.theme.Coral
import com.real1editor.enough.ui.theme.CoralSoft
import com.real1editor.enough.ui.theme.Emerald
import com.real1editor.enough.ui.theme.EmeraldSoft
import com.real1editor.enough.ui.theme.EnoughShapes
import com.real1editor.enough.ui.theme.EnoughTheme
import com.real1editor.enough.ui.theme.Muted
import com.real1editor.enough.ui.theme.OnBackground
import com.real1editor.enough.ui.theme.Surface
import com.real1editor.enough.ui.theme.SurfaceElevated
import com.real1editor.enough.ui.theme.TabularNumberStyle

enum class StatusTone {
    Accent,
    Active,
    Pending,
    Blocked,
    Neutral,
}

private data class ToneColors(val foreground: Color, val background: Color)

private fun toneColors(tone: StatusTone): ToneColors = when (tone) {
    StatusTone.Accent -> ToneColors(AccentStrong, AccentSoft)
    StatusTone.Active -> ToneColors(Emerald, EmeraldSoft)
    StatusTone.Pending -> ToneColors(Amber, AmberSoft)
    StatusTone.Blocked -> ToneColors(Coral, CoralSoft)
    StatusTone.Neutral -> ToneColors(Muted, SurfaceElevated)
}

fun statusColor(tone: StatusTone): Color = toneColors(tone).foreground

@Composable
fun EnoughCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    contentPadding: Dp = 18.dp,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(12.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(EnoughShapes.Card)
            .background(if (elevated) SurfaceElevated else Surface)
            .border(1.dp, Border, EnoughShapes.Card)
            .padding(contentPadding),
        verticalArrangement = verticalArrangement,
        content = content,
    )
}

@Composable
fun SectionHeading(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = OnBackground,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Muted,
            )
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    tone: StatusTone,
    modifier: Modifier = Modifier,
) {
    val colors = toneColors(tone)
    Row(
        modifier = modifier
            .clip(EnoughShapes.Pill)
            .background(colors.background)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(colors.foreground),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = colors.foreground,
        )
    }
}

@Composable
fun GlyphAvatar(
    glyph: String,
    tone: StatusTone = StatusTone.Accent,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    val colors = toneColors(tone)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(colors.background),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = glyph,
            style = MaterialTheme.typography.titleMedium,
            color = colors.foreground,
        )
    }
}

@Composable
fun EnoughPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    glyph: String? = null,
    enabled: Boolean = true,
    containerColor: Color = Accent,
    contentColor: Color = OnBackground,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        shape = EnoughShapes.Button,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = SurfaceElevated,
            disabledContentColor = Muted,
        ),
    ) {
        if (glyph != null) {
            Text(text = glyph, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.width(10.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun EnoughSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = EnoughShapes.Button,
        border = BorderStroke(1.dp, Border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SurfaceElevated,
            contentColor = OnBackground,
            disabledContainerColor = Surface,
            disabledContentColor = Muted,
        ),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun TabularText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    textAlign: TextAlign? = null,
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        style = style.merge(TabularNumberStyle),
        textAlign = textAlign,
    )
}

@Composable
fun UsageProgress(
    progress: Float,
    tone: StatusTone,
    modifier: Modifier = Modifier,
) {
    // A hand-rolled track keeps the 0% and 100% states pixel-exact: no zero-width
    // indicator sliver, no dot, and no clipped rounded ends at full width.
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 300),
        label = "usage-progress",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(EnoughShapes.Pill)
            .background(SurfaceElevated),
    ) {
        if (animated > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = animated)
                    .clip(EnoughShapes.Pill)
                    .background(statusColor(tone)),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DesignSystemPreview() {
    EnoughTheme {
        Column(
            modifier = Modifier
                .background(Background)
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionHeading(
                title = "Enough.",
                subtitle = "Know when to stop. Feel good about it.",
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill("Guard active", StatusTone.Active)
                StatusPill("Action needed", StatusTone.Pending)
            }
            EnoughPrimaryButton("Add an app to track", onClick = {}, glyph = "＋")
            EnoughSecondaryButton("Grant", onClick = {})
            UsageProgress(0.62f, StatusTone.Active)
        }
    }
}
