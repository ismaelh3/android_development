package com.example.todolist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import dagger.hilt.android.AndroidEntryPoint
import com.example.todolist.Navigation.SummaryScreenRoute
import com.example.todolist.Navigation.TodoScreenRoute
import com.example.todolist.ui.screen.SummaryScreen
import com.example.todolist.ui.screen.TodoScreen
import com.example.todolist.ui.theme.TodoListTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TodoListTheme {
                MainNav(
                    modifier = Modifier
                )
            }
        }
    }
}

@Composable
fun MainNav(modifier: Modifier = Modifier) {
    // this is why the navigation starts with the HomeScreen
    val backStack = rememberNavBackStack(TodoScreenRoute)

    // NavDisplay can actually display the current screen from those listed in the entryProvider
    NavDisplay(
        modifier = modifier,
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<TodoScreenRoute> {
                TodoScreen(
                    onSummaryClicked = { allTodo, importantTodo ->
                        backStack.add(
                            SummaryScreenRoute(
                                allTodo,
                                importantTodo
                            )
                        )
                    }
                )
            }
            entry<SummaryScreenRoute> {
                SummaryScreen(
                    it.allTodoNum,
                    it.importantTodoNum
                )
            }
        }
    )
}