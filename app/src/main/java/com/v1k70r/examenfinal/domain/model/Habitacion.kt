package com.v1k70r.examenfinal.domain.model

data class Habitacion(
    val id: String,
    val imagenes: List<String>,
    val direccion: String,
    val ciudad: String,
    val precio: String,
    val referencia: String,
    val descripcion: String,
    val url: String,
    val latitud: Double,
    val longitud: Double
) {
    val precioNum: Int get() = precio.filter { it.isDigit() }.takeWhile { it.isDigit() }.let {
        if (it.isEmpty()) 0 else it.toInt()
    }
}
