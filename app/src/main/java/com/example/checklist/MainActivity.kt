package com.example.checklist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.checklist.ui.theme.ChecklistTheme

// Data class for a Task
data class Task(val text: String, var isCompleted: Boolean = false)

// ViewModel to manage tasks
class TaskViewModel : ViewModel() {
    var tasks by mutableStateOf(listOf<Task>())
        private set

    fun addTask(taskText: String) {
        if (taskText.isNotBlank()) {
            tasks = tasks + Task(taskText)
        }
    }

    fun toggleTaskCompletion(index: Int) {
        tasks = tasks.toMutableList().apply {
            this[index] = this[index].copy(isCompleted = !this[index].isCompleted)
        }
    }

    fun deleteTask(index: Int) {
        tasks = tasks.toMutableList().apply { removeAt(index) }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ChecklistTheme {
                ChecklistApp()
            }
        }
    }
}

@Composable
fun ChecklistApp(viewModel: TaskViewModel = viewModel()) {
    var newTaskText by remember { mutableStateOf(TextFieldValue("")) }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Input field and Add button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newTaskText,
                    onValueChange = { newTaskText = it },
                    label = { Text("New Task") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = {
                    viewModel.addTask(newTaskText.text)
                    newTaskText = TextFieldValue("") // Clear input
                }) {
                    Text("Add")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Task list
            LazyColumn {
                itemsIndexed(viewModel.tasks) { index, task ->
                    TaskItem(
                        task = task,
                        onToggleComplete = { viewModel.toggleTaskCompletion(index) },
                        onDelete = { viewModel.deleteTask(index) }
                    )
                }
            }
        }
    }
}

@Composable
fun TaskItem(task: Task, onToggleComplete: () -> Unit, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = task.isCompleted,
            onCheckedChange = { onToggleComplete() }
        )
        Text(
            text = task.text,
            modifier = Modifier.weight(1f),
            style = if (task.isCompleted) MaterialTheme.typography.bodyLarge.copy(
                textDecoration = TextDecoration.LineThrough
            ) else MaterialTheme.typography.bodyLarge
        )
        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = "Delete Task"
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ChecklistPreview() {
    ChecklistTheme {
        ChecklistApp()
    }
}
