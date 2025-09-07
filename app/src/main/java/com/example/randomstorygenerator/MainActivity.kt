
package com.example.randomstorygenerator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RandomStoryApp()
        }
    }
}

@Composable
fun RandomStoryApp() {
    val viewModel = remember { StoryViewModel() }
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Random Story Generator") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Press 'Generate Story' to create a random short story using Gemini (or any configured endpoint).",
                style = MaterialTheme.typography.body1)

            Spacer(Modifier.height(12.dp))

            Button(onClick = { viewModel.generateStory() }, enabled = !state.loading) {
                Text("Generate Story")
            }

            Spacer(Modifier.height(12.dp))

            if (state.loading) {
                CircularProgressIndicator()
            }

            Spacer(Modifier.height(12.dp))

            Text(state.storyText)
        }
    }
}
