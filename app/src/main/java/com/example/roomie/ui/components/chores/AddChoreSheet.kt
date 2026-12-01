package com.example.roomie.ui.components.chores

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roomie.R
import com.example.roomie.data.FakeRoomieRepository
import com.example.roomie.ui.components.global.IconAction
import com.example.roomie.ui.components.global.PrimaryButton
import com.example.roomie.ui.components.global.RoomieInlineCalendar
import com.example.roomie.ui.components.global.RoomieTextField
import com.example.roomie.ui.theme.Background
import com.example.roomie.ui.theme.Divider
import com.example.roomie.ui.theme.HeaderCardBorder
import com.example.roomie.ui.theme.RoomiePreview
import com.example.roomie.ui.theme.RoomieType
import com.example.roomie.ui.theme.TextPrimary
import com.example.roomie.ui.theme.TextSecondary
import com.example.roomie.util.fullLabel
import com.example.roomie.util.weekOfLabel
import com.example.roomie.viewmodel.chores.AddChoreEvent
import com.example.roomie.viewmodel.chores.AddChoreForm
import com.example.roomie.viewmodel.chores.AddChoreUiState
import com.example.roomie.viewmodel.chores.addChoreUiState
import com.example.roomie.viewmodel.chores.newAddChoreForm
import java.time.LocalDate
import kotlinx.coroutines.launch

/**
 * "Add chore sheet": a modal bottom sheet over the Chores page. Assign Once makes a single chore for
 * the chosen people; Rotate Weekly makes a rotation due on the chosen date's weekday, starting from
 * the chosen week. The form lives in [com.example.roomie.viewmodel.chores.ChoresViewModel]; this only
 * draws it and reports what the user does.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddChoreSheet(ui: AddChoreUiState, onEvent: (AddChoreEvent) -> Unit) {
    // Only fully open or hidden: no half-height stop.
    val state = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val scope = rememberCoroutineScope()
    // Slide the sheet down first, then tell the ViewModel, so it doesn't just vanish.
    val closeThen: (AddChoreEvent) -> Unit = { event ->
        scope.launch { state.hide() }.invokeOnCompletion { onEvent(event) }
    }

    ModalBottomSheet(
        onDismissRequest = { onEvent(AddChoreEvent.Dismiss) },
        sheetState = state,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        containerColor = Background,
        scrimColor = TextPrimary.copy(alpha = 0.14f),
        dragHandle = { DragHandle() },
    ) {
        Column(Modifier.fillMaxHeight(0.88f)) {
            AddChoreHeader(onClose = { closeThen(AddChoreEvent.Dismiss) })
            Column(
                Modifier
                    .weight(1f)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 9.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ChoreDetailsSection(ui.form, ui.today, onEvent)
                AssignmentSection(ui, onEvent)
                if (ui.preview.isNotEmpty()) RotationPreview(ui.preview)
                PrimaryButton(
                    stringResource(R.string.add_chore_create),
                    { closeThen(AddChoreEvent.Create) },
                    modifier = Modifier.padding(vertical = 8.dp),
                    enabled = ui.canCreate,
                    height = 44.dp,
                    gradient = true,
                    corner = 10.dp,
                    borderColor = HeaderCardBorder,
                    borderWidth = 0.7.dp,
                    disabledAlpha = 0.45f,
                )
            }
        }
    }
}

@Composable
private fun DragHandle() {
    Box(
        Modifier
            .padding(top = 10.dp)
            .size(width = 36.dp, height = 4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Divider),
    )
}

/** "Add Chore" title and the close button. */
@Composable
private fun AddChoreHeader(onClose: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 6.dp, top = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.chores_add),
            style = RoomieType.sheetTitle.copy(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold),
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        IconAction(R.drawable.ic_close_small, stringResource(R.string.close), onClose, iconSize = 16.dp)
    }
}

/** "Chore Details": the name and the due date, with an inline calendar under the date. */
@Composable
private fun ChoreDetailsSection(form: AddChoreForm, today: LocalDate, onEvent: (AddChoreEvent) -> Unit) {
    var calendarOpen by rememberSaveable { mutableStateOf(false) }
    GlassSection(stringResource(R.string.add_chore_details)) {
        ChoreField(stringResource(R.string.add_chore_name)) {
            RoomieTextField(
                value = form.title,
                onValueChange = { onEvent(AddChoreEvent.TitleChanged(it)) },
                placeholder = stringResource(R.string.add_chore_name_placeholder),
                height = 38.dp,
                textStyle = RoomieType.choreMeta.copy(color = TextPrimary),
                placeholderColor = TextSecondary,
                horizontalPadding = 12.dp,
                borderWidth = 0.7.dp,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                contentDescription = stringResource(R.string.cd_add_chore_name),
            )
        }
        ChoreField(stringResource(R.string.add_chore_due_date)) {
            GlassDropdownTrigger(
                expanded = calendarOpen,
                onClick = { calendarOpen = !calendarOpen },
                contentDescription = stringResource(R.string.cd_add_chore_pick_due_date),
            ) {
                Text(
                    form.due?.fullLabel() ?: stringResource(R.string.add_chore_pick_date),
                    style = RoomieType.choreMeta.copy(color = if (form.due == null) TextSecondary else TextPrimary),
                )
            }
            if (calendarOpen) {
                RoomieInlineCalendar(
                    selected = form.due,
                    today = today,
                    onPick = {
                        onEvent(AddChoreEvent.DuePicked(it))
                        calendarOpen = false
                    },
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
}

/** "Assignment": once vs. weekly rotation, who's on it, and for rotations how many per week and from when. */
@Composable
private fun AssignmentSection(ui: AddChoreUiState, onEvent: (AddChoreEvent) -> Unit) {
    val form = ui.form
    GlassSection(stringResource(R.string.add_chore_assignment)) {
        if (ui.showModeSwitch) {
            SegmentedControl(
                listOf(
                    stringResource(R.string.add_chore_assign_once),
                    stringResource(R.string.add_chore_rotate_weekly),
                ),
                if (form.rotate) 1 else 0,
                { onEvent(AddChoreEvent.RotateChanged(it == 1)) },
                height = 44.dp,
                corner = 10.dp,
                innerCorner = 7.dp,
                unselectedWeight = FontWeight.SemiBold,
                shadow = false,
            )
        }
        Text(
            stringResource(if (form.rotate) R.string.add_chore_rotate_hint else R.string.add_chore_once_hint),
            style = RoomieType.choreMeta,
        )
        if (ui.showPerWeek) {
            ChoreField(stringResource(R.string.rotation_people_per_week)) {
                ChoiceDropdown(
                    value = form.perWeek,
                    options = ui.perWeekOptions,
                    label = { peopleLabel(it) },
                    onSelect = { onEvent(AddChoreEvent.PerWeekPicked(it)) },
                    placeholder = stringResource(R.string.choose),
                    contentDescription = stringResource(R.string.cd_rotation_people_per_week),
                )
            }
        }
        ChoreField(
            stringResource(if (form.rotate) R.string.rotation_people_to_rotate else R.string.add_chore_people_assigned),
        ) {
            PeoplePicker(
                members = ui.members,
                selectedIds = form.people,
                onToggle = { id, selected -> onEvent(AddChoreEvent.PersonToggled(id, selected)) },
                onToggleEveryone = { onEvent(AddChoreEvent.EveryoneToggled(it)) },
                contentDescription = stringResource(
                    if (form.rotate) R.string.cd_rotation_people_to_rotate else R.string.cd_add_chore_people_assigned,
                ),
            )
        }
        if (form.rotate) {
            ChoreField(stringResource(R.string.rotation_starting_week)) {
                ChoiceDropdown(
                    value = form.startWeek,
                    options = ui.weekOptions,
                    label = { it.weekOfLabel() },
                    onSelect = { onEvent(AddChoreEvent.StartWeekPicked(it)) },
                    placeholder = stringResource(R.string.choose_a_week),
                    contentDescription = stringResource(R.string.cd_rotation_starting_week),
                )
            }
        }
    }
}

private fun previewUi(edit: AddChoreForm.() -> AddChoreForm): AddChoreUiState {
    val state = FakeRoomieRepository.demoState()
    val today = LocalDate.now()
    return addChoreUiState(newAddChoreForm(state, today).edit(), state, state.house!!.members, today)
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun AddChoreSheetEmptyPreview() = RoomiePreview {
    AddChoreSheet(previewUi { this }) {}
}

@Preview(widthDp = 390, heightDp = 1100)
@Composable
private fun AddChoreSheetRotationPreview() = RoomiePreview {
    val members = FakeRoomieRepository.demoState().house!!.members.map { it.id }
    AddChoreSheet(
        previewUi {
            copy(
                title = "Take out recycling",
                due = LocalDate.now().plusDays(2),
                rotate = true,
                rotatePeople = members.take(3),
            )
        },
    ) {}
}
