package com.example.marioneduapp

import android.R.attr.type
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.room.Room
import com.example.marioneduapp.database.AppDatabase
import com.example.marioneduapp.screen.GameScreen
import com.example.marioneduapp.screen.LandingScreen
import com.example.marioneduapp.screen.ScoreScreen
import com.example.marioneduapp.screen.SettingScreen
import com.example.marioneduapp.ui.theme.MarionEduAppTheme
import com.example.marioneduapp.viewModel.AppViewModel
import com.example.marioneduapp.viewModel.AppViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val currentContext = applicationContext
        setContent {
            MarionEduAppTheme {
                AppNav(currentContext, modifier = Modifier)
            }
        }
    }
}


@Composable
fun AppNav(
    currentContext: Context,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "landing",
        modifier = modifier
    ) {

        // The application now starts on Landing.
        composable("landing") {
            LandingScreen(navController)
        }

        composable("setting") {
            SettingScreen(navController)
        }

        // Receive the validated username.
        composable(
            route = "game/{username}",
            arguments = listOf(
                navArgument("username") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val username = backStackEntry.arguments
                ?.getString("username")
                .orEmpty()

            GameScreen(
                currentContext = currentContext,
                navController = navController,
                username = username
            )
        }

        composable("score") {
            ScoreScreen(navController)
        }

        // Keep the Room testing screen for now.
        composable("testDB") {
            TestDBScreen(currentContext)
        }
    }
}


@Composable
fun TestDBScreen(currentContext: Context, modifier: Modifier = Modifier) {
    //steps to work with DB
    val db = Room.databaseBuilder(
        currentContext,
        AppDatabase::class.java,
        "app_db"
    ).build()
    val factory = AppViewModelFactory(db.appDao())
    val viewModel: AppViewModel = viewModel(factory = factory)
    val users by viewModel.users.collectAsStateWithLifecycle(initialValue = emptyList())

    var name by remember { mutableStateOf("") }
    Column(
        modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row {
            Button(onClick = {
                viewModel.addUser(name)
                name = ""
            }) {
                Text("Add User")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(onClick = {
                viewModel.clearUsers()
            }) {
                Text("Clear")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn {
            items(users) { user ->
                Text(
                    text = "ID: ${user.id}, ${user.username}, score=${user.score}, level=${user.level}"
                )
            }
        }
    }

}