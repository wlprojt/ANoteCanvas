package com.codepillars.notecanvas

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewScreen(
    viewModel: NoteViewModel,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit
) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(viewModel.noteTitle)
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.addPage()
                }
            ) {
                Icon(
                    painter = painterResource(R.drawable.outline_add_notes_24),
                    contentDescription = "Add Page"
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF5F5F5))
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            repeat(viewModel.totalPages) { pageIndex ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(700.dp)
                        .padding(top = 6.dp)
                        .padding(horizontal = 12.dp),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {

                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {

                        PageHeader(
                            pageNumber = pageIndex + 1,
                            totalPages = viewModel.totalPages,
                            onEditClick = {
                                viewModel.goToPage(pageIndex)
                                onEditClick()
                            },
                            onDeleteClick = {
                                viewModel.deletePage(pageIndex)
                            }
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.White)
                        ) {

                            viewModel.canvasItems
                                .filter { it.page == pageIndex }
                                .forEach { item ->

                                    Box(
                                        modifier = Modifier
                                            .offset {
                                                IntOffset(
                                                    item.x.roundToInt(),
                                                    item.y.roundToInt()
                                                )
                                            }
                                            .width(item.width.dp)
                                            .height(item.height.dp)
                                            .graphicsLayer {
                                                scaleX = item.scale
                                                scaleY = item.scale
                                            }
                                    ) {

                                        when (item.type) {

                                            CanvasItemType.TEXT -> {
                                                BasicText(
                                                    text = item.text ?: "",
                                                    style = LocalTextStyle.current.copy(
                                                        color = Color(item.color),
                                                        fontSize = item.textSize.sp,
                                                        fontWeight =
                                                            if (item.isBold)
                                                                FontWeight.Bold
                                                            else
                                                                FontWeight.Normal
                                                    )
                                                )
                                            }

                                            CanvasItemType.IMAGE -> {
                                                Image(
                                                    painter = rememberAsyncImagePainter(
                                                        item.imageUri
                                                    ),
                                                    contentDescription = null,
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            }
                                        }
                                    }
                                }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PageHeader(
    pageNumber: Int,
    totalPages: Int,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {

    var expanded by remember { mutableStateOf(false) }

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = "Page $pageNumber / $totalPages",
            fontWeight = FontWeight.Bold
        )

        Box {

            IconButton(
                onClick = {
                    expanded = true
                }
            ) {
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = "Menu"
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                }
            ) {

                DropdownMenuItem(
                    text = { Text("Edit") },
                    onClick = {
                        expanded = false
                        onEditClick()
                    }
                )

                DropdownMenuItem(
                    text = { Text("Delete Page") },
                    onClick = {
                        expanded = false
                        showDeleteDialog = true
                    }
                )
            }
        }
    }

    if (showDeleteDialog) {

        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            title = {
                Text("Delete Page")
            },
            text = {
                Text(
                    "Are you sure you want to delete Page $pageNumber?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteClick()
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}