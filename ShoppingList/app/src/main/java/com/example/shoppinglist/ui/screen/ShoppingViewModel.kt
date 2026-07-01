package com.example.shoppinglist.ui.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shoppinglist.data.ShoppingCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import com.example.shoppinglist.data.ShoppingDAO
import com.example.shoppinglist.data.ShoppingItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShoppingViewModel @Inject constructor(val shopping: ShoppingDAO) : ViewModel() {

    private val theSelectedCategory = MutableStateFlow <ShoppingCategory?>(null)
    val selectedCategory = theSelectedCategory.asStateFlow()

    val items = theSelectedCategory.flatMapLatest { category ->
        if (category == null) shopping.getAllItems()
        else shopping.getItemsByCategory(category) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setFilter(category: ShoppingCategory?) {
        theSelectedCategory.value = category
    }

    fun insertItem(item: ShoppingItem) = viewModelScope.launch {
        shopping.insert(item)
    }

    fun updateItem(item : ShoppingItem) = viewModelScope.launch {
        shopping.update(item)
    }

    fun deleteItem(item: ShoppingItem) = viewModelScope.launch {
        shopping.delete(item)
    }

    fun deleteAll() = viewModelScope.launch {
        shopping.deleteAll()
    }

}