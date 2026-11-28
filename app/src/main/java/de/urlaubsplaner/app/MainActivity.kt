package de.urlaubsplaner.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import de.urlaubsplaner.app.ui.App
import de.urlaubsplaner.app.ui.UrlaubsplanerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            UrlaubsplanerTheme {
                App()
            }
        }
    }
}
