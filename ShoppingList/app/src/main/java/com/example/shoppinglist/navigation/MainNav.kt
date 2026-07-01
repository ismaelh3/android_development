package com.example.shoppinglist.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.shoppinglist.ui.screen.IntroScreen
import com.example.shoppinglist.ui.screen.ShoppingScreen
import kotlinx.serialization.Serializable

@Serializable
data object IntroRoute : NavKey

@Serializable
data object ListRoute : NavKey

@Composable
fun MainNav() {

    val backStack = rememberNavBackStack(IntroRoute)
    NavDisplay(backStack = backStack,
        onBack = { backStack.removeAt(backStack.lastIndex) },
        entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator(), rememberViewModelStoreNavEntryDecorator()),
        entryProvider = entryProvider { entry <IntroRoute> {
            IntroScreen(onNavigateToList = { backStack.removeAt(backStack.lastIndex); backStack.add(ListRoute) }) }
            entry <ListRoute> { ShoppingScreen() }
        }
    )

}