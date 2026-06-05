package com.codepillars.notecanvas


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,

    val canvasJson: String,

    val previewImagePath: String? = null,

    val createdAt: Long = System.currentTimeMillis()
)