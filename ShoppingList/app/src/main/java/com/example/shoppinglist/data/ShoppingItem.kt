package com.example.shoppinglist.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.shoppinglist.R

@Entity(tableName = "shoppingitems")
data class ShoppingItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "name") val name : String,
    @ColumnInfo(name = "description") val description : String,
    @ColumnInfo(name = "price") val price : Double,
    @ColumnInfo(name = "date") val date : String,
    @ColumnInfo(name = "category") var category : ShoppingCategory,
    @ColumnInfo(name = "bought") var bought : Boolean)

enum class ShoppingCategory {
    ELECTRONICS, BOOK, FOOD, OTHER;
    fun getIcon(): Int {
        return when(this) {
            ELECTRONICS -> R.drawable.electronics
            BOOK -> R.drawable.book
            FOOD -> R.drawable.food
            OTHER -> R.drawable.other
        }
    }
}