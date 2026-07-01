package com.example.shoppinglist.ui.screen

import androidx.compose.material.icons.filled.Add
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.shoppinglist.data.ShoppingCategory
import com.example.shoppinglist.data.ShoppingItem
import java.util.Date
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable

fun ShoppingScreen(viewModel: ShoppingViewModel = hiltViewModel()) {

    val items by viewModel.items.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<ShoppingItem?>(null) }

    Scaffold(topBar = {

            TopAppBar(title = { Text("Shopping List \uD83D\uDECD\uD83D\uDED2") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer, titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer),
                actions = {

                    IconButton(onClick = { itemToEdit = null ; showDialog = true}) {
                        Icon(Icons.Filled.Add, contentDescription = "New item")
                    }

                    IconButton(onClick = { viewModel.deleteAll() }) {
                        Icon(Icons.Filled.Delete, "Delete All")
                    }

                }
            )
    }) { paddingValues ->

        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {

            LazyRow(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                item { FilterChip(selected = selectedCategory == null, onClick = { viewModel.setFilter(null) }, label = { Text("All") }) }
                items(ShoppingCategory.entries) { category ->
                    FilterChip(selected = selectedCategory == category, onClick = { viewModel.setFilter(category) },
                        label = { Text(category.name.lowercase().replaceFirstChar { it.uppercase() }) })
                }

            }

            if (items.isEmpty()) {

                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No Items to Shop For!! \uD83D\uDC85")
                }

            } else {

                LazyColumn { items(items, key = { it.id }) { item ->
                        ItemVisual(shoppingItem = item,
                            onDeleteClicked = { viewModel.deleteItem(it) },
                            onCheckClicked = { viewModel.updateItem(item.copy(bought = it)) },
                            shoppingItemEdit = { itemToEdit = it; showDialog = true }) }
                }
            }

        }
    }

    if (showDialog)
        ShoppingDialog(viewModel = viewModel, itemToEdit = itemToEdit, onCancel = { showDialog = false })

}

@Composable
fun ItemVisual(shoppingItem: ShoppingItem, onDeleteClicked: (ShoppingItem) -> Unit = {}, onCheckClicked: (Boolean) -> Unit = {}, shoppingItemEdit: (ShoppingItem) -> Unit = {}) {

    var expanded by remember { mutableStateOf(false) }

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
        modifier = Modifier.padding(5.dp)) {

        Column(modifier = Modifier.padding(20.dp).animateContentSize(
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))) {

            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically) {

                Image(painter = painterResource(id = shoppingItem.category.getIcon()),
                    contentDescription = "Category",
                    modifier = Modifier.size(36.dp))

                Spacer(modifier = Modifier.width(10.dp))

                Text(shoppingItem.name, modifier = Modifier.weight(1f),
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    style = if (shoppingItem.bought) TextStyle(textDecoration = TextDecoration.LineThrough,
                        color = MaterialTheme.colorScheme.outline) else MaterialTheme.typography.bodyLarge)

                Checkbox(checked = shoppingItem.bought, onCheckedChange = { onCheckClicked(it) })

                IconButton(onClick = { shoppingItemEdit(shoppingItem) }) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary) }

                IconButton(onClick = { onDeleteClicked(shoppingItem) }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error) }

                IconButton(onClick = { expanded = !expanded }) {
                    Icon(imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, contentDescription = if (expanded) "Less" else "More")

                }

            }

            if (expanded) {

                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top) {

                    Column { Text("Description", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                        Text(shoppingItem.description.ifBlank { "—" }, style = MaterialTheme.typography.bodyMedium) }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("Price", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)

                        Text("${"%.2f".format(shoppingItem.price)} $",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold)

                    }

                }
            }

        }
    }
}

@Composable
fun ShoppingDialog(viewModel: ShoppingViewModel, itemToEdit: ShoppingItem? = null, onCancel: () -> Unit) {

    var itemBought by remember { mutableStateOf(itemToEdit?.bought ?: false) }
    var errorMsg by remember { mutableStateOf("") }
    var itemName by remember { mutableStateOf(itemToEdit?.name ?: "") }
    var itemDetail by remember { mutableStateOf(itemToEdit?.description ?: "") }
    var itemPrice by remember { mutableStateOf(itemToEdit?.price?.toString() ?: "") }
    var itemCategory by remember { mutableStateOf(itemToEdit?.category ?: ShoppingCategory.OTHER) }

    Dialog(onDismissRequest = { onCancel() }) {

        Surface(modifier = Modifier.fillMaxWidth().wrapContentHeight(), shape = RoundedCornerShape(size = 6.dp)) {

            Column(modifier = Modifier.padding(15.dp)) {

                Text(if (itemToEdit == null) "New Item" else "Edit Item", style = MaterialTheme.typography.titleMedium)

                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Item title") },
                    value = itemName,
                    onValueChange = { itemName = it })

                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Item description") },
                    value = itemDetail,
                    onValueChange = { itemDetail = it })

                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Price") },
                    value = itemPrice,
                    onValueChange = { itemPrice = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))

                Text("Category", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(top = 8.dp))

                SpinnerSample(
                    list = ShoppingCategory.values().map { it.name },
                    preselected = itemCategory.name,
                    onSelectionChanged = { selectedName -> itemCategory = ShoppingCategory.valueOf(selectedName) },
                    modifier = Modifier.fillMaxWidth())

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                    Checkbox(checked = itemBought, onCheckedChange = { itemBought = it })
                    Text("Item bought? \uD83D\uDE01")
                }

                if (errorMsg.isNotEmpty()) {
                    Text(text = errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = {

                            if (itemName.isBlank()) {
                                errorMsg = "Name cannot be empty"

                            } else if (itemPrice.isBlank()) {
                                errorMsg = "Price cannot be empty" }

                            else if (itemDetail.isBlank()) {
                                errorMsg = "Description cannot be empty"

                            } else {

                                errorMsg = ""
                                val priceValue = itemPrice.toDoubleOrNull() ?: 0.0

                                if (itemToEdit == null) {
                                    viewModel.insertItem(ShoppingItem(
                                        name = itemName, description = itemDetail,
                                        price = priceValue, date = Date().toString(),
                                        category = itemCategory, bought = itemBought))

                                } else {
                                    viewModel.updateItem(itemToEdit.copy(
                                        name = itemName, description = itemDetail,
                                        price = priceValue, category = itemCategory, bought = itemBought))

                                }

                                onCancel()

                            }
                    }) { Text("Save") }
                }

            }
        }
    }
}

@Composable
fun SpinnerSample(list: List<String>, preselected: String, onSelectionChanged: (myData: String) -> Unit, modifier: Modifier = Modifier) {

    var selected by remember(preselected) { mutableStateOf(preselected) }
    var expanded by remember { mutableStateOf(false) } // initial value

    OutlinedCard(modifier = modifier.clickable { expanded = !expanded }) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = selected,
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp, vertical = 12.dp)
            )
            Icon(Icons.Outlined.ArrowDropDown, null, modifier = Modifier.padding(end = 8.dp))

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth()
            ) {

                list.forEach { listEntry ->
                    DropdownMenuItem(
                        onClick = {
                            selected = listEntry
                            expanded = false
                            onSelectionChanged(selected)
                        },

                        text = { Text(text = listEntry, modifier = Modifier.fillMaxWidth().align(Alignment.Start)) },)
                }
            }

        }
    }
}
