package com.example.missiontwo

data class Task(
    val id: Long = System.currentTimeMillis(),
    var name: String,
    var deadline: Long // Timestamp in milliseconds
)
