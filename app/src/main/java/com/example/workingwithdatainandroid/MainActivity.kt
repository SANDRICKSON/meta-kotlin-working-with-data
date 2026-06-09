package com.example.workingwithdatainandroid

import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment

import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.edit
import androidx.lifecycle.MutableLiveData

import com.example.workingwithdatainandroid.ui.theme.WorkingWithDataInAndroidTheme


class MainActivity : ComponentActivity() {
    private val sharedPreferences by lazy {
        getSharedPreferences("LittleLemon",MODE_PRIVATE)
    }
    private val showLunchMenuLiveData = MutableLiveData<Boolean>()
    private val sharedPreferencesListener = SharedPreferences.OnSharedPreferenceChangeListener{
        sharedPreferences, key->
        if(key == "LunchMenu"){
            showLunchMenuLiveData.value = sharedPreferences.getBoolean(key,false)
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showLunchMenuLiveData.value = sharedPreferences.getBoolean("LunchMenu",false)
        sharedPreferences.registerOnSharedPreferenceChangeListener(sharedPreferencesListener)
        enableEdgeToEdge()
        setContent {
            WorkingWithDataInAndroidTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center

                    ) {
                        val selected = showLunchMenuLiveData.observeAsState(false)
                        Switch(checked = selected.value, onCheckedChange = {
                            sharedPreferences.edit(commit=true){
                                putBoolean("LunchMenu",it)
                            }
                        })
                        Title(showLunchMenu=selected.value)
                    }
                }
            }
        }
    }


}

@Composable
fun Title(showLunchMenu: Boolean) {
    val text = if(showLunchMenu){
        "Lunch Menu"
    } else{
        "Breakfast Menu"
    }

    Text(text=text)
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


