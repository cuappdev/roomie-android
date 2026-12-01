package com.example.roomie.ui.components.chores

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.roomie.ui.theme.RoomiePreview
import com.example.roomie.ui.theme.RoomieType

/** 12sp label above a chores form control. */
@Composable
fun ChoreField(label: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = RoomieType.onboardingLabel)
        content()
    }
}

@Preview
@Composable
private fun ChoreFieldPreview() = RoomiePreview(padding = 16.dp) {
    ChoreField("Chore Name") { Text("Take out recycling", style = RoomieType.choreMeta) }
}
