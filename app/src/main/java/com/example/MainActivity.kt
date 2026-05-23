package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.TodoDatabase
import com.example.data.TodoRepository
import com.example.ui.TodoApp
import com.example.ui.TodoViewModel
import com.example.ui.TodoViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = TodoDatabase.getDatabase(this)
        val repository = TodoRepository(database.todoDao())
        val viewModel: TodoViewModel by viewModels {
            TodoViewModelFactory(repository)
        }

        setContent {
            MyApplicationTheme {
                TodoApp(viewModel = viewModel)
            }
        }
    }
}
