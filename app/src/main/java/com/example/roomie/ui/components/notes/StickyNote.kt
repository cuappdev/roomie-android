package com.example.roomie.ui.components.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roomie.R
import com.example.roomie.data.FakeRoomieRepository
import com.example.roomie.data.Note
import com.example.roomie.data.Tack
import com.example.roomie.ui.theme.Poppins
import com.example.roomie.ui.theme.RoomiePreview
import com.example.roomie.ui.theme.RoomieType
import com.example.roomie.ui.theme.ShadowBrown
import com.example.roomie.ui.theme.StickyText
import com.example.roomie.ui.theme.TackBlue
import com.example.roomie.ui.theme.TackGreen
import com.example.roomie.ui.theme.TackRed
import com.example.roomie.ui.theme.color
import com.example.roomie.util.monthDayLabel
import com.example.roomie.util.shortLabel

/** The three sticky sizes in the design: Home preview, dense board (3 columns) and roomy board (2 columns). */
enum class StickySize(
    val width: Dp,
    val height: Dp,
    val fontSize: TextUnit,
    val lineHeight: TextUnit,
    val authorLineHeight: TextUnit,
) {
    Small(96.dp, 84.dp, 11.sp, 14.sp, 13.2.sp),
    Medium(96.dp, 106.dp, 11.5.sp, 14.72.sp, 13.8.sp),
    Large(140.dp, 120.dp, 14.sp, 17.92.sp, 16.8.sp),
}

// Slight hand-placed tilts, cycled through so the board looks pinned up by people.

private val SMALL_TILTS = listOf(-4f, 5f, -3f, 4f, -5f)

private val MEDIUM_TILTS = listOf(-3f, 5f, -2f, 3f, -4f, 4f, -3f, 5f, -2f, 3f, -4f, 4f)

private val LARGE_TILTS = listOf(-3f, 4f, 3f, -3f, -4f, 4f)

fun tiltFor(size: StickySize, index: Int): Float = when (size) {
    StickySize.Small -> SMALL_TILTS[index % SMALL_TILTS.size]
    StickySize.Medium -> MEDIUM_TILTS[index % MEDIUM_TILTS.size]
    StickySize.Large -> LARGE_TILTS[index % LARGE_TILTS.size]
}

@Composable
fun StickyNote(
    note: Note,
    authorName: String,
    pinned: Boolean,
    size: StickySize,
    tilt: Float,
    /** Null when the caller handles taps itself (the board pairs taps with press-and-hold). */
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    showDueDate: Boolean = true,
    removable: Boolean = false,
    onRemove: () -> Unit = {},
) {
    val text =
        TextStyle(
            fontFamily = Poppins,
            fontSize = size.fontSize,
            lineHeight = size.lineHeight,
            color = StickyText,
        )
    val description = listOfNotNull(
        note.text,
        stringResource(R.string.cd_note_by, authorName),
        if (pinned) stringResource(R.string.cd_note_pinned) else null,
        note.dueDate?.let { stringResource(R.string.cd_note_due, it.shortLabel()) },
    ).joinToString(stringResource(R.string.names_separator))
    Box(
        modifier
            .rotate(tilt)
            .size(size.width, size.height)
            .shadow(3.dp, RectangleShape, clip = false, ambientColor = ShadowBrown, spotColor = ShadowBrown)
            .background(note.color.color())
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        role = Role.Button,
                        onClickLabel = stringResource(R.string.cd_note_read),
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            )
            .semantics(mergeDescendants = true) { contentDescription = description },
    ) {
        Column(Modifier.fillMaxSize().padding(start = 9.dp, end = 9.dp, top = 13.dp, bottom = 7.dp)) {
            Text(note.text, style = text, maxLines = 3, overflow = TextOverflow.Ellipsis)
            val due = note.dueDate
            if (showDueDate && due != null) {
                Spacer(Modifier.size(5.dp))
                DueChip(if (size == StickySize.Large) due.shortLabel() else due.monthDayLabel())
            }
            Spacer(Modifier.weight(1f))
            Text(
                stringResource(R.string.note_author, authorName),
                style = text.copy(lineHeight = size.authorLineHeight),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End,
                maxLines = 1,
            )
        }
        TackView(note.tack, Modifier.align(Alignment.TopCenter))
        if (pinned) PinnedBadge(Modifier.align(Alignment.TopEnd).padding(top = 5.dp, end = 5.dp))
        if (removable) {
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(4.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.85f))
                    .clickable(
                        role = Role.Button,
                        onClickLabel = stringResource(R.string.cd_note_remove),
                        onClick = onRemove,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(R.drawable.ic_trash),
                    stringResource(R.string.cd_note_remove),
                    Modifier.size(14.dp),
                    tint = Color.Unspecified,
                )
            }
        }
    }
}

@Composable
internal fun DueChip(label: String) {
    Row(
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.75f))
            .padding(horizontal = 6.dp, vertical = 1.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ic_calendar_tiny), null, Modifier.size(10.dp), tint = Color.Unspecified)
        Text(label, style = RoomieType.dueChip)
    }
}

@Composable
private fun PinnedBadge(modifier: Modifier) {
    Box(
        modifier.size(18.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.8f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(R.drawable.ic_pinned_badge),
            stringResource(R.string.cd_note_pinned),
            Modifier.size(11.dp),
            tint = Color.Unspecified,
        )
    }
}

@Composable
fun TackView(tack: Tack, modifier: Modifier = Modifier) {
    when (tack) {
        Tack.StarOrange, Tack.StarPink -> Icon(
            painterResource(
                if (tack == Tack.StarOrange) {
                    R.drawable.ic_tack_star_orange
                } else {
                    R.drawable.ic_tack_star_pink
                },
            ),
            null,
            modifier.offset(y = (-7).dp).size(15.dp),
            tint = Color.Unspecified,
        )
        else -> Box(
            modifier
                .offset(y = (-5).dp)
                .size(12.dp)
                .shadow(1.dp, CircleShape)
                .background(
                    when (tack) {
                        Tack.DotGreen -> TackGreen
                        Tack.DotRed -> TackRed
                        else -> TackBlue
                    },
                    CircleShape,
                ),
        )
    }
}

@Preview(widthDp = 390)
@Composable
private fun StickyNotePreview() = RoomiePreview(padding = 24.dp) {
    val notes = FakeRoomieRepository.demoState().notes
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        StickySize.entries.forEachIndexed { i, size ->
            StickyNote(
                note = notes[i % notes.size],
                authorName = "Leah",
                pinned = i == 0,
                size = size,
                tilt = tiltFor(size, i),
                onClick = {},
            )
        }
    }
}

@Preview
@Composable
private fun TackViewPreview() = RoomiePreview(padding = 16.dp) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Tack.entries.forEach { TackView(it) }
        DueChip("Due Fri")
    }
}
