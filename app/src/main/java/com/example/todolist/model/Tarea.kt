package com.example.todolist.model

data class Tarea(
    val id: String = "",
    val titulo: String = "",
    val descripcion: String = "",
    val completada: Boolean = false,
    val fechaCreacion: String = ""
) {
    constructor() : this("", "", "", false, "")
}