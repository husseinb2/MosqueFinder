package com.example.mosquefinder.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun schoolToString(value: SchoolOfThought): String = value.name

    @TypeConverter
    fun stringToSchool(value: String): SchoolOfThought =
        runCatching { SchoolOfThought.valueOf(value) }.getOrDefault(SchoolOfThought.OTHER)

    @TypeConverter
    fun methodToString(value: CalculationMethod): String = value.name

    @TypeConverter
    fun stringToMethod(value: String): CalculationMethod =
        runCatching { CalculationMethod.valueOf(value) }.getOrDefault(CalculationMethod.MWL)
}
