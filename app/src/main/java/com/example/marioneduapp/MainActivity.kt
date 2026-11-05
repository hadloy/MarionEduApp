package com.example.marioneduapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.marioneduapp.screen.GameScreen
import com.example.marioneduapp.screen.LandingScreen
import com.example.marioneduapp.screen.ScoreScreen
import com.example.marioneduapp.screen.SettingScreen
import com.example.marioneduapp.ui.theme.MarionEduAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MarionEduAppTheme {
                AppNav()
            }
        }
    }
}

@Composable
fun AppNav(modifier: Modifier = Modifier){
    //obtain navControler
    val navController = rememberNavController()
    //set navHost and routes
    NavHost(
        navController = navController,
        startDestination = "landing")
    {
            // define home route (landing)
            composable("landing"){LandingScreen(navController)}
            // define setting route
            composable("setting"){SettingScreen(navController)}
            // define game route
            composable("game"){GameScreen(navController)}
            // define score route
            composable("score"){ScoreScreen(navController)}
    }
}




