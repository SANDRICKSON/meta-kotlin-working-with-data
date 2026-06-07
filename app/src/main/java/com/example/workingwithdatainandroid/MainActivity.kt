package com.example.workingwithdatainandroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import com.example.workingwithdatainandroid.ui.theme.WorkingWithDataInAndroidTheme
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType.Application.Json
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json


@Serializable
data class MenuCategory(
    val menu: List<String>
)

class MainActivity : ComponentActivity() {
    private var menuItems by mutableStateOf<List<String>>(emptyList())
    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(
                contentType = io.ktor.http.ContentType.Any
            )
        }
    }

    private val url =
        "https://raw.githubusercontent.com/Meta-Mobile-Developer-PC/Working-With-Data-API/main/littleLemonMenu.json"
    private val menuItemsLiveData = MutableLiveData<List<String>>()

    private suspend fun getMenuItems(category: String): List<String> {
        val responseText = client.get(url).bodyAsText()

        val response = Json { ignoreUnknownKeys = true }
            .decodeFromString<Map<String, MenuCategory>>(responseText)

        return response[category]?.menu ?: emptyList()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkingWithDataInAndroidTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                    Column(modifier = Modifier.padding(innerPadding)) {

                        Greeting(
                            name = "Android",
                            modifier = Modifier.padding(16.dp)
                        )

                        Button(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            onClick = {
                                lifecycleScope.launch {
                                    menuItems = getMenuItems("Salads")
                                }
                            }
                        ) {
                            Text("Download")
                        }

                        LazyColumn {
                            items(menuItems) { item ->
                                Text(
                                    text = item,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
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