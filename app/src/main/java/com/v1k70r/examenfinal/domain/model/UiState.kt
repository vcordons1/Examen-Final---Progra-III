package com.v1k70r.examenfinal.domain.model

sealed class UiState {
    data object Loading : UiState()
    data class Success(val habitaciones: List<Habitacion>) : UiState()
}
