package com.codepillars.notecanvas

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController


object Routes {
    const val HOME = "home"
    const val EDITOR = "editor"
    const val VIEW = "view"
}

@Composable
fun NavScreen(
    viewModel: NoteViewModel
) {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                viewModel = viewModel,
                onCreateClick = {
                    viewModel.clearCanvas()
                    navController.navigate(Routes.EDITOR)
                },
                onNoteClick = { note ->
                    viewModel.loadNote(note)
                    navController.navigate(Routes.VIEW)
                }
            )
        }

        composable(Routes.EDITOR) {
            EditorScreen(
                viewModel = viewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.VIEW) {
            ViewScreen(
                viewModel = viewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onEditClick = {
                    navController.navigate(Routes.EDITOR)
                }
            )
        }
    }
}