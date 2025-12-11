package com.wahyu.myapplication

data class Task(
    var id: String? = null,
    var title: String? = null,
    var description: String? = null,
    var deadline: String? = null,
    var isDone: Boolean = false
)