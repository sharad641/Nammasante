package com.example.nimmaguru123

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.example.nimmaguru123.navigation.AppNavigation
import com.example.nimmaguru123.ui.theme.NimmaGuru123Theme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContent {

            var darkMode by remember {

                mutableStateOf(false)
            }

            NimmaGuru123Theme(

                darkTheme = darkMode
            ) {

                AppNavigation(

                    darkMode = darkMode,

                    onToggleTheme = {

                        darkMode = !darkMode
                    }
                )
            }
        }
    }
}