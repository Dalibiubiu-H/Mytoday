package com.example.myto_do.data

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshots.SnapshotStateMap
import com.example.myto_do.model.DateKey
import com.example.myto_do.model.Todo
import java.util.*

class TodoRepository(private val prefs: AppPreferences) {
    private val todos: SnapshotStateMap<String, MutableList<Todo>> = mutableStateMapOf()
    private var nextId = 100

    init {
        if (prefs.hasTodos()) {
            // 从本地加载
            val loaded = prefs.loadTodos()
            for ((key, list) in loaded) {
                todos[key] = list
            }
            nextId = prefs.getNextId()
        } else {
            // 首次运行，插入示例数据
            insertSampleData()
        }
    }

    private fun insertSampleData() {
        val today = Date()
        val todayKey = DateKey.fromDate(today)
        val calendar = Calendar.getInstance()

        addTodo(todayKey, Todo(1, "完成 Q2 项目进度报告", "09:00", "work", false))
        addTodo(todayKey, Todo(2, "与设计团队对接新版 UI 方案", "11:00", "work", false))
        addTodo(todayKey, Todo(3, "午间健身 - 胸部训练", "12:30", "health", true))
        addTodo(todayKey, Todo(4, "阅读《系统设计面试》第5章", "19:00", "personal", false))
        addTodo(todayKey, Todo(5, "回复客户邮件并确认需求", "20:00", "work", false))

        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val tomorrowKey = DateKey.fromDate(calendar.time)
        addTodo(tomorrowKey, Todo(6, "团队周会", "10:00", "work", false))
        addTodo(tomorrowKey, Todo(7, "提交代码审查", "14:00", "work", false))

        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val dayAfterKey = DateKey.fromDate(calendar.time)
        addTodo(dayAfterKey, Todo(8, "看牙医", "10:00", "health", false))

        calendar.add(Calendar.DAY_OF_MONTH, -5)
        val agoKey = DateKey.fromDate(calendar.time)
        addTodo(agoKey, Todo(9, "提交项目报告", "17:00", "work", true))
        addTodo(agoKey, Todo(10, "整理报销单据", "19:00", "personal", true))
    }

    private fun persist() {
        prefs.saveTodos(todos)
        prefs.saveNextId(nextId)
    }

    fun getTodos(key: DateKey): List<Todo> {
        return todos[key.toKeyString()] ?: emptyList()
    }

    fun addTodo(key: DateKey, todo: Todo) {
        val keyString = key.toKeyString()
        val current = todos[keyString] ?: mutableListOf()
        todos[keyString] = (current + todo).toMutableList()
        persist()
    }

    fun addTodo(text: String, time: String, tag: String, dateKey: DateKey) {
        val todo = Todo(nextId++, text, time, tag, false)
        addTodo(dateKey, todo)
    }

    fun toggleTodo(dateKey: DateKey, todoId: Int) {
        val keyString = dateKey.toKeyString()
        val todoList = todos[keyString] ?: return
        todos[keyString] = todoList.map {
            if (it.id == todoId) it.copy(isDone = !it.isDone) else it
        }.toMutableList()
        persist()
    }

    fun deleteTodo(dateKey: DateKey, todoId: Int) {
        val keyString = dateKey.toKeyString()
        val filtered = todos[keyString]?.filter { it.id != todoId }?.toMutableList()
        if (filtered.isNullOrEmpty()) {
            todos.remove(keyString)
        } else {
            todos[keyString] = filtered
        }
        persist()
    }

    fun hasTodos(key: DateKey): Boolean {
        return !getTodos(key).isNullOrEmpty()
    }

    fun getStatistics(key: DateKey): Stats {
        val items = getTodos(key)
        val total = items.size
        val done = items.count { it.isDone }
        return Stats(total, total - done, done)
    }

    data class Stats(val total: Int, val pending: Int, val done: Int)
}
