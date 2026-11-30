package com.example.roomie.ui.components.notes

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.roomie.R
import com.example.roomie.viewmodel.notes.NoteItem

/** The author's first name, or "Someone". */
@Composable
fun NoteItem.author(): String = authorName ?: stringResource(R.string.someone)
