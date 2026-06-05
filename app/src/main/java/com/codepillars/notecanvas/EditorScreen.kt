package com.codepillars.notecanvas


import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import kotlin.math.roundToInt

@RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: NoteViewModel,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            context.contentResolver.takePersistableUriPermission(
                it,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )

            viewModel.addImage(it)
        }
    }

    var selectedItemId by remember {
        mutableStateOf<String?>(null)
    }

    var isScrollMode by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState(viewModel.scrollPosition)

    LaunchedEffect(scrollState.value) {
        viewModel.scrollPosition = scrollState.value
    }

    val colors = listOf(
        Color.Black,
        Color.DarkGray,
        Color.Gray,
        Color.LightGray,

        Color.Red,
        Color(0xFFFF5722),
        Color(0xFFFF9800),
        Color.Yellow,

        Color.Green,
        Color(0xFF4CAF50),
        Color(0xFF8BC34A),

        Color.Cyan,
        Color.Blue,
        Color(0xFF3F51B5),
        Color(0xFF2196F3),

        Color.Magenta,
        Color(0xFF9C27B0),
        Color(0xFF673AB7),

        Color(0xFF795548),
        Color.White
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    TextField(
                        value = viewModel.noteTitle,
                        onValueChange = { viewModel.updateTitle(it) },
                        singleLine = true,
                        placeholder = { Text("Note title") }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.saveNote()
                            onBackClick()
                        }
                    ) {
                        Icon(Icons.Default.Done, contentDescription = "Save")
                    }
                }
            )
        },
        bottomBar = {
            Column {

                selectedItemId?.let { id ->

                    val selectedItem =
                        viewModel.canvasItems.find { it.id == id }

                    if (selectedItem?.type == CanvasItemType.TEXT) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {

                                item {
                                    FilledTonalButton(
                                        onClick = {
                                            viewModel.changeWidth(id, 50f)
                                        }
                                    ) {
                                        Text("W+")
                                    }
                                }

                                item {
                                    FilledTonalButton(
                                        onClick = {
                                            viewModel.changeHeight(id, 50f)
                                        }
                                    ) {
                                        Text("H+")
                                    }
                                }

                                item {
                                    FilledTonalButton(
                                        onClick = {
                                            viewModel.changeTextSize(id, 2f)
                                        }
                                    ) {
                                        Text("A+")
                                    }
                                }

                                item {
                                    FilledTonalButton(
                                        onClick = {
                                            viewModel.changeTextSize(id, -2f)
                                        }
                                    ) {
                                        Text("A-")
                                    }
                                }

                                item {
                                    FilledTonalButton(
                                        onClick = {
                                            viewModel.toggleBold(id)
                                        }
                                    ) {
                                        Text(
                                            "B",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp
                                        )
                                    }
                                }

                                items(colors.size) { index ->

                                    val color = colors[index]

                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(
                                                color,
                                                CircleShape
                                            )
                                            .border(
                                                1.dp,
                                                Color.Black,
                                                CircleShape
                                            )
                                            .clickable {
                                                viewModel.updateTextColor(
                                                    id,
                                                    color.toArgb().toLong()
                                                )
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            BottomAppBar {
                IconButton(onClick = { viewModel.addText() }) {
                    Icon(
                        painter = painterResource(R.drawable.outline_text_fields_24),
                        contentDescription = "Add Text"
                    )
                }

                IconButton(onClick = { imagePicker.launch(arrayOf("image/*")) }) {
                    Icon(
                        painter = painterResource(R.drawable.baseline_image_24),
                        contentDescription = "Add Image"
                    )
                }

                IconButton(onClick = { isScrollMode = !isScrollMode }) {
                    Icon(
                        painter = if (isScrollMode) painterResource(R.drawable.baseline_lock_24)
                        else painterResource(R.drawable.outline_lock_open_right_24),
                        contentDescription = "Lock"
                    )
                }

                var showDeleteDialog by remember {
                    mutableStateOf(false)
                }

                selectedItemId?.let {

                    IconButton(
                        onClick = {
                            showDeleteDialog = true
                        }
                    ) {
                        Icon(
                            painter = painterResource(
                                R.drawable.baseline_delete_24
                            ),
                            contentDescription = "Delete"
                        )
                    }

                    if (showDeleteDialog) {

                        AlertDialog(
                            onDismissRequest = {
                                showDeleteDialog = false
                            },
                            title = {
                                Text("Delete Item")
                            },
                            text = {
                                Text("Delete selected text/image?")
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        viewModel.deleteItem(it)
                                        selectedItemId = null
                                        showDeleteDialog = false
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
            }
        }
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF5F5F5))
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2500.dp) // Large canvas
                ) {

                    viewModel.canvasItems
                        .filter { it.page == viewModel.currentPage }
                        .forEach { item ->

                        var offset by remember(item.id) {
                            mutableStateOf(Offset(item.x, item.y))
                        }

                        var scale by remember(item.id) {
                            mutableStateOf(item.scale)
                        }

                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        offset.x.roundToInt(),
                                        offset.y.roundToInt()
                                    )
                                }
                                .width(item.width.dp)
                                .height(item.height.dp)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                }
                                .border(
                                    width = if (selectedItemId == item.id) 2.dp else 0.dp,
                                    color = if (selectedItemId == item.id)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        Color.Transparent
                                )
                                .pointerInput(item.id, isScrollMode) {
                                    if (!isScrollMode) {

                                        detectTransformGestures { _, pan, zoom, _ ->

                                            selectedItemId = item.id

                                            offset += pan
                                            scale = (scale * zoom).coerceIn(0.5f, 5f)

                                            viewModel.updateItemPosition(
                                                item.id,
                                                offset.x,
                                                offset.y
                                            )

                                            viewModel.updateScale(
                                                item.id,
                                                scale
                                            )
                                        }

                                    } else {

                                        detectTapGestures(
                                            onTap = {
                                                selectedItemId = item.id
                                            }
                                        )
                                    }
                                }
                        ) {
                            when (item.type) {

                                CanvasItemType.TEXT -> {
                                    var text by remember(item.id) {
                                        mutableStateOf(item.text ?: "")
                                    }

                                    BasicTextField(
                                        value = text,
                                        onValueChange = {
                                            text = it
                                            viewModel.updateText(item.id, it)
                                        },
                                        textStyle = LocalTextStyle.current.copy(
                                            color = Color(item.color),
                                            fontSize = item.textSize.sp,
                                            fontWeight = if (item.isBold)
                                                FontWeight.Bold
                                            else
                                                FontWeight.Normal
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .wrapContentHeight()
                                    )
                                }

                                CanvasItemType.IMAGE -> {
                                    Image(
                                        painter = rememberAsyncImagePainter(item.imageUri),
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





