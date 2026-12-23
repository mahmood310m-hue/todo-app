package com.mahmood.todo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

data class Task(val title: String, val done: Boolean = false)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("todo", MODE_PRIVATE)
        val json = JSONArray(prefs.getString("tasks", "[]"))
        val saved = List(json.length()) {
            val o = json.getJSONObject(it)
            Task(o.getString("title"), o.getBoolean("done"))
        }
        setContent {
            var tasks by remember { mutableStateOf(saved) }
            fun update(list: List<Task>) {
                tasks = list
                val out = JSONArray()
                list.forEach { out.put(JSONObject().put("title", it.title).put("done", it.done)) }
                prefs.edit().putString("tasks", out.toString()).apply()
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme {
                    Surface(Modifier.fillMaxSize()) {
                        TodoScreen(tasks, ::update)
                    }
                }
            }
        }
    }
}

@Composable
fun TodoScreen(tasks: List<Task>, update: (List<Task>) -> Unit) {
    var text by remember { mutableStateOf("") }
    Column(Modifier.safeDrawingPadding().padding(16.dp)) {
        Text("مهامي", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("مهمة جديدة") },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                if (text.isNotBlank()) {
                    update(tasks + Task(text.trim()))
                    text = ""
                }
            }) { Text("إضافة") }
        }
        LazyColumn {
            itemsIndexed(tasks) { i, task ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(task.done, { checked ->
                        update(tasks.mapIndexed { j, t -> if (i == j) t.copy(done = checked) else t })
                    })
                    Text(
                        task.title,
                        modifier = Modifier.weight(1f),
                        textDecoration = if (task.done) TextDecoration.LineThrough else null
                    )
                    TextButton(onClick = { update(tasks.filterIndexed { j, _ -> j != i }) }) {
                        Text("حذف")
                    }
                }
            }
        }
    }
}
