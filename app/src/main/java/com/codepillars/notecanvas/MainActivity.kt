package com.codepillars.notecanvas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.room.Room
import com.codepillars.notecanvas.ui.theme.NoteCanvasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            val context = LocalContext.current

            val db = remember {
                Room.databaseBuilder(
                    context,
                    AppDatabase::class.java,
                    "notes_db"
                ).build()
            }

            val noteDao = db.noteDao()

            val noteViewModel = remember {
                NoteViewModel(noteDao)
            }

            NoteCanvasTheme {
                NavScreen(
                    viewModel = noteViewModel
                )
            }
        }
    }
}

