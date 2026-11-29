package com.space.fandroid.data.db

import androidx.room.TypeConverter

enum class ReadingStatus {
    UNREAD,
    READING,
    MASTERED,
}

class Converters {
    @TypeConverter
    fun fromReadingStatus(value: ReadingStatus): String = value.name

    @TypeConverter
    fun toReadingStatus(value: String): ReadingStatus =
        runCatching { ReadingStatus.valueOf(value) }.getOrDefault(ReadingStatus.UNREAD)
}
