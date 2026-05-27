package com.example.myto_do.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.ui.graphics.Color
import com.example.myto_do.model.DateKey
import com.example.myto_do.model.Todo
import org.json.JSONArray
import org.json.JSONObject

class AppPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("mytodo_prefs", Context.MODE_PRIVATE)

    // ==================== 待办事项 ====================

    fun saveTodos(todos: Map<String, List<Todo>>) {
        val root = JSONObject()
        for ((key, list) in todos) {
            val arr = JSONArray()
            for (todo in list) {
                arr.put(JSONObject().apply {
                    put("id", todo.id)
                    put("text", todo.text)
                    put("time", todo.time)
                    put("tag", todo.tag)
                    put("isDone", todo.isDone)
                })
            }
            root.put(key, arr)
        }
        prefs.edit().putString("todos", root.toString()).apply()
    }

    fun loadTodos(): MutableMap<String, MutableList<Todo>> {
        val json = prefs.getString("todos", null) ?: return mutableMapOf()
        val root = JSONObject(json)
        val result = mutableMapOf<String, MutableList<Todo>>()
        for (key in root.keys()) {
            val arr = root.getJSONArray(key)
            val list = mutableListOf<Todo>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(Todo(
                    id = obj.getInt("id"),
                    text = obj.getString("text"),
                    time = obj.getString("time"),
                    tag = obj.getString("tag"),
                    isDone = obj.getBoolean("isDone")
                ))
            }
            result[key] = list
        }
        return result
    }

    fun getNextId(): Int = prefs.getInt("next_id", 100)

    fun saveNextId(id: Int) {
        prefs.edit().putInt("next_id", id).apply()
    }

    // ==================== 组件样式 ====================

    fun saveWidgetStyles(styles: List<WidgetStyleData>) {
        val arr = JSONArray()
        for (s in styles) {
            arr.put(JSONObject().apply {
                put("id", s.id)
                put("name", s.name)
                put("themeColor", s.themeColor)
                put("bgColor", s.bgColor)
                put("fontColor", s.fontColor)
                put("borderColor", s.borderColor)
                put("borderWidth", s.borderWidth)
                put("isDarkTheme", s.isDarkTheme)
                put("bgImageUri", s.bgImageUri ?: JSONObject.NULL)
                put("bgOpacity", s.bgOpacity.toDouble())
                val itemsArr = JSONArray()
                for (item in s.items) {
                    itemsArr.put(JSONObject().apply {
                        put("text", item.text)
                        put("isDone", item.isDone)
                        put("emoji", item.emoji)
                    })
                }
                put("items", itemsArr)
            })
        }
        prefs.edit().putString("widget_styles", arr.toString()).apply()
    }

    fun loadWidgetStyles(): List<WidgetStyleData> {
        val json = prefs.getString("widget_styles", null) ?: return emptyList()
        val arr = JSONArray(json)
        val result = mutableListOf<WidgetStyleData>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val itemsArr = obj.getJSONArray("items")
            val items = mutableListOf<WidgetItem>()
            for (j in 0 until itemsArr.length()) {
                val itemObj = itemsArr.getJSONObject(j)
                items.add(WidgetItem(
                    text = itemObj.getString("text"),
                    isDone = itemObj.getBoolean("isDone"),
                    emoji = itemObj.optString("emoji", "📋")
                ))
            }
            result.add(WidgetStyleData(
                id = obj.getString("id"),
                name = obj.getString("name"),
                themeColor = obj.getLong("themeColor"),
                bgColor = obj.getLong("bgColor"),
                fontColor = obj.getLong("fontColor"),
                borderColor = obj.getLong("borderColor"),
                borderWidth = obj.getInt("borderWidth"),
                isDarkTheme = obj.getBoolean("isDarkTheme"),
                bgImageUri = if (obj.isNull("bgImageUri")) null else obj.getString("bgImageUri"),
                bgOpacity = obj.getDouble("bgOpacity").toFloat(),
                items = items
            ))
        }
        return result
    }

    // 检查是否有保存的数据
    fun hasTodos(): Boolean = prefs.contains("todos")
    fun hasWidgetStyles(): Boolean = prefs.contains("widget_styles")

    // ==================== 当前编辑状态 ====================

    fun saveActiveStyleIndex(index: Int) {
        prefs.edit().putInt("active_style_index", index).apply()
    }

    fun loadActiveStyleIndex(): Int = prefs.getInt("active_style_index", 0)

    fun saveActiveStyleItems(items: List<WidgetItem>) {
        val arr = JSONArray()
        for (item in items) {
            arr.put(JSONObject().apply {
                put("text", item.text)
                put("isDone", item.isDone)
                put("emoji", item.emoji)
            })
        }
        prefs.edit().putString("active_style_items", arr.toString()).apply()
    }

    fun loadActiveStyleItems(): List<WidgetItem>? {
        val json = prefs.getString("active_style_items", null) ?: return null
        val arr = JSONArray(json)
        val result = mutableListOf<WidgetItem>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            result.add(WidgetItem(
                text = obj.getString("text"),
                isDone = obj.getBoolean("isDone"),
                emoji = obj.optString("emoji", "📋")
            ))
        }
        return result
    }

    // 用于序列化的中间数据类（Color 无法直接序列化，用 Long 表示）
    data class WidgetStyleData(
        val id: String,
        val name: String,
        val themeColor: Long,
        val bgColor: Long,
        val fontColor: Long,
        val borderColor: Long,
        val borderWidth: Int,
        val isDarkTheme: Boolean,
        val bgImageUri: String?,
        val bgOpacity: Float,
        val items: List<WidgetItem>
    )

    data class WidgetItem(
        val text: String,
        val isDone: Boolean,
        val emoji: String
    )
}
