package com.example.roomie.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.roomie.data.NoteColor

// Design tokens from the Roomie Figma file ("MVP Design", color/* variables).
val BrandBrown = Color(0xFF8A6846)
val Tan = Color(0xFFB5926F)
val Background = Color(0xFFFEF7EC)
val Surface = Color(0xFFFFFFFF)
val CorkInner = Color(0xFFFFFCF8)
val TextPrimary = Color(0xFF1F1D1A)
val TextSecondary = Color(0xFF605D59)
val Placeholder = Color(0xFF757575)
val Border = Color(0xFFD0BAA4)
val Divider = Color(0xFFDDD5CA)
val PeachPill = Color(0xFFFBE7D4)
val Danger = Color(0xFFB4441F)
val DangerPill = Color(0xFFFBE3DA)
val SuccessText = Color(0xFF2F5A3A)
val TabIcon = Color(0xFF767676)
val TabIconActive = Color(0xFF2E2E2E)
val Scrim = Color(0xFF1F1D1A)
val SnackbarAction = Color(0xFFFFD89A)
val StickyText = Color(0xFF4A3B2C)

val NotePeach = Color(0xFFFCECD1)
val NoteYellow = Color(0xFFFDF2B1)
val NotePurple = Color(0xFFEDE0F2)
val NoteGreen = Color(0xFFCBE2D0)
val NotePink = Color(0xFFFADFDE)
val NoteBlue = Color(0xFFCBE5F2)

val TackGreen = Color(0xFF5E9C6E)
val TackRed = Color(0xFFD8605F)
val TackBlue = Color(0xFF5F8FE0)

// Warm brown used for sticky-note and sheet shadows (rgba(60,40,20,…) in the design).
val ShadowBrown = Color(0xFF3C2814)

// "Design for tech talk" refresh (onboarding): gradient buttons and warm glass cards.
val ButtonGradientStart = Color(0xFF8A6846)
val ButtonGradientMid = Color(0xFF8A633C)
val ButtonGradientEnd = Color(0xFF7D4914)
val ButtonBorder = Color(0x808A6846)

val GlassBorder = Color(0xD9FFFFFF)
val GlassButtonBorder = Color(0x59B5926F)

// rgba(87,64,43,…) drop shadows in the refresh.
val ShadowWarm = Color(0xFF57402B)

// Home & profile refresh.
val IdentityFill = Color(0x1AC18346)
val BrownOutline = Color(0x618A6846)
val BrownOutlineSoft = Color(0x388A6846)
val TanOutline = Color(0x4DB5926F)
val DoneCardStart = Color(0xFFF5FBF5)
val CalendarDayStart = Color(0x9FF1E0C2)
val CalendarDayEnd = Color(0x83DABF93)
val CalendarSelectedStart = Color(0xFFA17852)
val CalendarSelectedEnd = Color(0xFF6E451F)
val GlassFaintStart = Color(0x29F1E0C2)
val GlassFaintEnd = Color(0x21DABF93)
val SectionBorder = Color(0xD9FFFCF7)
val SectionGlassStart = Color(0x30FFFFFF)
val SectionGlassEnd = Color(0x2EFCF7EF)
val TanButtonStart = Color(0xFFF6EDDD)
val TanButtonEnd = Color(0xFFDAC3A1)
val TanButtonText = Color(0xFF614024)
val HeaderCardBorder = Color(0xFF804306)

// Bottom navigation glass, over the cream background.
val NavGlassStart = Color(0x29FFFCF7)
val NavGlassEnd = Color(0x1CF0E0C7)

// Note board: the dimmed backdrop behind the hold menu, and the inline editor's buttons.
val HoldScrim = Color(0xD60A0908)
val EditButtonFill = Color(0xFFFFFAF2)

/** The brand brown gradient used by primary buttons and the rotation header cards. */
val BrandGradient = Brush.horizontalGradient(
    0f to ButtonGradientStart,
    0.375f to ButtonGradientMid,
    0.908f to ButtonGradientEnd,
)

/** Faint tan glass fill shared by the translucent controls (dropdowns, switches, glass buttons). */
val GlassFaint = Brush.horizontalGradient(listOf(GlassFaintStart, GlassFaintEnd))

/** Near-clear fill of the chores form sections. */
val SectionGlass = Brush.horizontalGradient(listOf(SectionGlassStart, SectionGlassEnd))

/** Paper colour for a sticky note. */
fun NoteColor.color(): Color = when (this) {
    NoteColor.Yellow -> NoteYellow
    NoteColor.Peach -> NotePeach
    NoteColor.Green -> NoteGreen
    NoteColor.Pink -> NotePink
    NoteColor.Purple -> NotePurple
    NoteColor.Blue -> NoteBlue
}
