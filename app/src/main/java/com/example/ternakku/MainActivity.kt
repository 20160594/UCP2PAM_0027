package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.navigation.compose.rememberNavController
import com.example.ternakku.ui.navigation.AppNavGraph
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as TernakApp).container
        // Baca token sekali di awal untuk menentukan start destination
        val loggedIn = runBlocking { container.tokenManager.token.first() }.isNullOrBlank().not()

        setContent {
            MaterialTheme {
                Surface {
                    AppNavGraph(rememberNavController(), startLoggedIn = loggedIn)
                }
            }
        }
    }
}
