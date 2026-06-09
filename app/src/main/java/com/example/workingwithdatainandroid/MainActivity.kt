package com.example.workingwithdatainandroid

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface


import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment

import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update

import com.example.workingwithdatainandroid.ui.theme.WorkingWithDataInAndroidTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


class MainActivity : ComponentActivity() {

    val inventoryRepository by lazy { InventoryRepository(this) }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkingWithDataInAndroidTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val scope = rememberCoroutineScope()

                    val onUpdateItem: (Item) -> Unit = { item ->
                        scope.launch(Dispatchers.IO) {
                            inventoryRepository.updateItem(item)
                        }
                    }


                    val items = inventoryRepository.getAllItems().observeAsState(emptyList())
                    InventoryList(items=items.value,onUpdateItem=onUpdateItem)
                }
            }
        }
    }


}


@Composable
fun InventoryList(modifier: Modifier = Modifier,items: List<Item>,
                  onUpdateItem: (Item) -> Unit,) {
    Row(
        modifier= Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            items(items) { item ->
                InventoryItem(
                    item = item,
                    onUpdateItem = onUpdateItem
                )
            }
        }
    }
}

@Composable
fun InventoryItem(
    item: Item,
    onUpdateItem: (Item) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = item.name)

        TextButton(
            onClick = {
                onUpdateItem(item.copy(quantity = item.quantity - 1))
            }
        ) {
            Text("-")
        }

        Text(
            text = item.quantity.toString(),
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        TextButton(
            onClick = {
                onUpdateItem(item.copy(quantity = item.quantity + 1))
            }
        ) {
            Text("+")
        }
    }
}
@Entity
data class Item(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name:String,
    val quantity: Int
)

@Dao
interface InventoryDao{
    @Query("SELECT * FROM Item ORDER BY name")
    fun getAllItems(): LiveData<List<Item>>

    @Update
    fun updateItem(item: Item)

}



@Database(entities = [Item::class], version = 2)
abstract class InventoryDatabase: RoomDatabase(){
    abstract fun inventoryDao(): InventoryDao
}


class InventoryRepository(context: Context){
    private val database = Room.databaseBuilder(
        context.applicationContext,
        InventoryDatabase::class.java,
        name="inventory.db"
    ).createFromAsset(
        "inventory.db"
    ).build()


    fun getAllItems() = database.inventoryDao().getAllItems()
    fun updateItem(item: Item) = database.inventoryDao().updateItem(item)
}
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    WorkingWithDataInAndroidTheme {
        Greeting("Android")
    }
}


