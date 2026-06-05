package com.codepillars.notecanvas

enum class CanvasItemType {
    TEXT,
    IMAGE
}

data class CanvasItem(
    val id: String,
    val type: CanvasItemType,
    val text: String? = null,
    val imageUri: String? = null,
    val x: Float = 0f,
    val y: Float = 0f,
    val width: Float = 200f,
    val height: Float = 100f,
    val scale: Float = 1f,
    val color: Long = 0xFF000000,
    val textSize: Float = 20f,
    val isBold: Boolean = false,

    // NEW
    val page: Int = 0
)