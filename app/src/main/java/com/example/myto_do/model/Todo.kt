package com.example.myto_do.model

data class Todo(
    val id: Int,
    val text: String,
    val time: String,
    val tag: String,  // work, personal, health
    val isDone: Boolean
)

data class DateKey(
    val year: Int,
    val month: Int,
    val day: Int
) {
    fun toKeyString(): String = "$year-${month + 1}-$day"

    companion object {
        fun fromKeyString(key: String): DateKey {
            val parts = key.split("-")
            return DateKey(
                year = parts[0].toInt(),
                month = parts[1].toInt() - 1,
                day = parts[2].toInt()
            )
        }

        fun fromDate(date: java.util.Date): DateKey {
            val calendar = java.util.Calendar.getInstance().apply { time = date }
            return DateKey(
                year = calendar.get(java.util.Calendar.YEAR),
                month = calendar.get(java.util.Calendar.MONTH),
                day = calendar.get(java.util.Calendar.DAY_OF_MONTH)
            )
        }
    }
}