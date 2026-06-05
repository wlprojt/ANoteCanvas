package com.codepillars.notecanvas

import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class NoteViewModel(
    private val noteDao: NoteDao
) : ViewModel() {

    val notes = noteDao.getAllNotes()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val canvasItems = mutableStateListOf<CanvasItem>()

    private val gson = Gson()
    var scrollPosition by mutableStateOf(0)

    var editingNoteId by mutableStateOf<Int?>(null)
        private set

    var noteTitle by mutableStateOf("Untitled Note")
        private set

    private val undoStack = mutableListOf<List<CanvasItem>>()
    private val redoStack = mutableListOf<List<CanvasItem>>()

    var currentPage by mutableStateOf(0)
        private set

    var totalPages by mutableStateOf(1)
        private set

    fun addPage() {
        totalPages++
        currentPage = totalPages - 1
    }

    fun nextPage() {
        if (currentPage < totalPages - 1) {
            currentPage++
        }
    }

    fun previousPage() {
        if (currentPage > 0) {
            currentPage--
        }
    }

    fun changeTextSize(id: String, delta: Float) {
        val index = canvasItems.indexOfFirst { it.id == id }

        if (index != -1) {
            val item = canvasItems[index]

            canvasItems[index] = item.copy(
                textSize = (item.textSize + delta)
                    .coerceIn(10f, 100f)
            )
        }
    }

    fun changeWidth(id: String, delta: Float) {
        val index = canvasItems.indexOfFirst { it.id == id }

        if (index != -1) {
            val item = canvasItems[index]

            canvasItems[index] = item.copy(
                width = (item.width + delta)
                    .coerceIn(100f, 1000f)
            )
        }
    }

    fun changeHeight(id: String, delta: Float) {
        val index = canvasItems.indexOfFirst { it.id == id }

        if (index != -1) {
            val item = canvasItems[index]

            canvasItems[index] = item.copy(
                height = (item.height + delta)
                    .coerceIn(50f, 2000f)
            )
        }
    }


    fun startNewNote() {
        editingNoteId = null
        noteTitle = "Untitled Note"

        currentPage = 0
        totalPages = 1

        canvasItems.clear()

        undoStack.clear()
        redoStack.clear()
    }

    fun updateTitle(title: String) {
        noteTitle = title
    }

    fun addText() {

        canvasItems.add(
            CanvasItem(
                id = UUID.randomUUID().toString(),
                type = CanvasItemType.TEXT,
                text = "New Text",
                x = 100f,
                y = 100f,
                width = 250f,
                height = 80f,
                scale = 1f,
                textSize = 24f,
                page = currentPage
            )
        )
    }

    fun addImage(uri: Uri) {
        canvasItems.add(
            CanvasItem(
                id = UUID.randomUUID().toString(),
                type = CanvasItemType.IMAGE,
                imageUri = uri.toString(),
                x = 80f,
                y = 150f,
                width = 300f,
                height = 300f,
                scale = 1f,
                page = currentPage
            )
        )
    }

    fun updateItemPosition(id: String, x: Float, y: Float) {
        val index = canvasItems.indexOfFirst { it.id == id }
        if (index != -1) {
            canvasItems[index] = canvasItems[index].copy(x = x, y = y)
        }
    }

    fun updateText(id: String, newText: String) {
        val index = canvasItems.indexOfFirst { it.id == id }
        if (index != -1) {
            canvasItems[index] = canvasItems[index].copy(text = newText)
        }
    }

    fun updateScale(id: String, scale: Float) {
        val index = canvasItems.indexOfFirst { it.id == id }

        if (index != -1) {
            canvasItems[index] = canvasItems[index].copy(
                scale = scale.coerceIn(0.5f, 5f)
            )
        }
    }

    fun deleteItem(id: String) {
        canvasItems.removeAll { it.id == id }
    }

    fun updateTextColor(id: String, color: Long) {
        val index = canvasItems.indexOfFirst { it.id == id }

        if (index != -1) {
            canvasItems[index] = canvasItems[index].copy(
                color = color
            )
        }
    }

    fun toggleBold(id: String) {
        val index = canvasItems.indexOfFirst { it.id == id }

        if (index != -1) {
            canvasItems[index] = canvasItems[index].copy(
                isBold = !canvasItems[index].isBold
            )
        }
    }

    fun saveNote() {
        viewModelScope.launch {
            val json = gson.toJson(canvasItems.toList())

            noteDao.insertNote(
                NoteEntity(
                    id = editingNoteId ?: 0,
                    title = noteTitle,
                    canvasJson = json,
                    previewImagePath = null
                )
            )
        }
    }

    fun goToPage(pageIndex: Int) {
        if (pageIndex in 0 until totalPages) {
            currentPage = pageIndex
        }
    }

    fun loadNote(note: NoteEntity) {
        editingNoteId = note.id
        noteTitle = note.title
        canvasItems.clear()

        val type = object : TypeToken<List<CanvasItem>>() {}.type
        val items: List<CanvasItem> = gson.fromJson(note.canvasJson, type)

        canvasItems.addAll(items)

        totalPages = (items.maxOfOrNull { it.page } ?: 0) + 1
        currentPage = 0
    }

    fun deleteNote(id: Int) {
        viewModelScope.launch {
            noteDao.deleteNote(id)
        }
    }

    fun deletePage(pageIndex: Int) {
        if (totalPages <= 1) return

        canvasItems.removeAll { it.page == pageIndex }

        val updatedItems = canvasItems.map { item ->
            if (item.page > pageIndex) {
                item.copy(page = item.page - 1)
            } else {
                item
            }
        }

        canvasItems.clear()
        canvasItems.addAll(updatedItems)

        totalPages--

        if (currentPage >= totalPages) {
            currentPage = totalPages - 1
        }

        saveNote()
    }

    fun clearCanvas() {
        startNewNote()
    }
}