package com.example.roomie.ui.components.global

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.roomie.ui.theme.GlassBorder
import com.example.roomie.ui.theme.GlassFaint
import com.example.roomie.ui.theme.ShadowWarm
import com.example.roomie.ui.theme.WhiteBorderWidth

/**
 * A Figma drop shadow (x 0, [y], [blur], [color] at [alpha]). Unlike elevation, it is drawn under
 * the whole shape, so it shows through translucent fills and tints them the way Figma renders them.
 * Put it before `clip` and the fill.
 */
fun Modifier.designShadow(shape: Shape, alpha: Float, y: Dp, blur: Dp, color: Color = ShadowWarm): Modifier =
    dropShadow(shape, Shadow(radius = blur, color = color.copy(alpha = alpha), offset = DpOffset(0.dp, y)))

/** Warm translucent card from the onboarding refresh: faint tan glass, light border, soft shadow. */
fun Modifier.glassSurface(
    shape: Shape,
    borderWidth: Dp = WhiteBorderWidth,
    borderColor: Color = GlassBorder,
): Modifier = this
    .designShadow(shape, alpha = 0.06f, y = 3.dp, blur = 4.dp)
    .clip(shape)
    .background(GlassFaint)
    .border(borderWidth, borderColor, shape)
