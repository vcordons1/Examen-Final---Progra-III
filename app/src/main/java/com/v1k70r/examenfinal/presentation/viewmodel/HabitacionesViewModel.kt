package com.v1k70r.examenfinal.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.v1k70r.examenfinal.domain.model.Habitacion
import com.v1k70r.examenfinal.domain.model.UiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

enum class SortOrder { NONE, ASC, DESC }

class HabitacionesViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _selectedHabitacion = MutableStateFlow<Habitacion?>(null)
    val selectedHabitacion: StateFlow<Habitacion?> = _selectedHabitacion.asStateFlow()

    private val _favoritos = MutableStateFlow<Set<String>>(emptySet())
    val favoritos: StateFlow<Set<String>> = _favoritos.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.NONE)
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    private val _precioRange = MutableStateFlow(0f..500f)
    val precioRange: StateFlow<ClosedFloatingPointRange<Float>> = _precioRange.asStateFlow()

    private val _isGridView = MutableStateFlow(false)
    val isGridView: StateFlow<Boolean> = _isGridView.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _listaFiltrada = MutableStateFlow<List<Habitacion>>(emptyList())
    val listaFiltrada: StateFlow<List<Habitacion>> = _listaFiltrada.asStateFlow()

    init {
        cargarHabitaciones()
        observeFilters()
    }

    private fun cargarHabitaciones() {
        viewModelScope.launch {
            delay(500)
            _uiState.value = UiState.Success(listaHabitaciones)
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            delay(800)
            _uiState.value = UiState.Success(listaHabitaciones)
            _isRefreshing.value = false
        }
    }

    private fun observeFilters() {
        viewModelScope.launch {
            combine(_query, _uiState, _sortOrder, _precioRange) { q, state, sort, range ->
                val all = when (state) {
                    is UiState.Success -> state.habitaciones
                    else -> emptyList()
                }
                var filtered = all.filter {
                    (q.isBlank() || it.ciudad.lowercase().contains(q.lowercase())) &&
                    it.precioNum.toFloat() in range
                }
                when (sort) {
                    SortOrder.ASC -> filtered = filtered.sortedBy { it.precioNum }
                    SortOrder.DESC -> filtered = filtered.sortedByDescending { it.precioNum }
                    SortOrder.NONE -> {}
                }
                filtered
            }.collect { _listaFiltrada.value = it }
        }
    }

    fun toggleFavorito(id: String) {
        val current = _favoritos.value.toMutableSet()
        if (current.contains(id)) current.remove(id) else current.add(id)
        _favoritos.value = current
    }

    val mostrarSoloFavoritos: Boolean get() = _favoritos.value.isNotEmpty()

    fun toggleSort() {
        _sortOrder.value = when (_sortOrder.value) {
            SortOrder.NONE -> SortOrder.ASC
            SortOrder.ASC -> SortOrder.DESC
            SortOrder.DESC -> SortOrder.NONE
        }
    }

    fun actualizarPrecioRange(range: ClosedFloatingPointRange<Float>) {
        _precioRange.value = range
    }

    fun toggleViewMode() {
        _isGridView.value = !_isGridView.value
    }

    fun actualizarQuery(q: String) {
        _query.value = q
    }

    fun selectHabitacion(habitacion: Habitacion) {
        _selectedHabitacion.value = habitacion
    }

    fun clearSeleccion() {
        _selectedHabitacion.value = null
    }

    companion object {
        private val listaHabitaciones = listOf(
            Habitacion(
                id = "antigua_good",
                imagenes = listOf(
                    "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=600",
                    "https://images.unsplash.com/photo-1590490360182-c33d57733427?w=600",
                    "https://images.unsplash.com/photo-1611892440504-42a792e24d32?w=600"
                ),
                direccion = "Calle del Hermano Pedro #12",
                ciudad = "Antigua Guatemala",
                precio = "Q 450",
                referencia = "Good Hotel Antigua",
                descripcion = "Boutique hotel colonial con vistas al volc\u00E1n, piscina y restaurante",
                url = "https://www.booking.com/hotel/gt/good-hotel-antigua.html",
                latitud = 14.5586,
                longitud = -90.7331
            ),
            Habitacion(
                id = "panajachel_atitlan",
                imagenes = listOf(
                    "https://images.unsplash.com/photo-1578683010236-d716f9a3f461?w=600",
                    "https://images.unsplash.com/photo-1564078516393-cf1a8a5e0a1a?w=600",
                    "https://images.unsplash.com/photo-1561501900-3701fa6a0864?w=600"
                ),
                direccion = "Calle Santander",
                ciudad = "Panajachel",
                precio = "Q 380",
                referencia = "Hotel Atitlan",
                descripcion = "Frente al Lago de Atitl\u00E1n, jardines, piscina y vistas panor\u00E1micas",
                url = "https://www.booking.com/hotel/gt/atitlan.html",
                latitud = 14.7419,
                longitud = -91.1535
            ),
            Habitacion(
                id = "flores_isla",
                imagenes = listOf(
                    "https://images.unsplash.com/photo-1562778612-e1e0cda9915c?w=600",
                    "https://images.unsplash.com/photo-1560448075-02a7d1943202?w=600",
                    "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?w=600"
                ),
                direccion = "Isla de Flores",
                ciudad = "Flores",
                precio = "Q 420",
                referencia = "Hotel Isla de Flores",
                descripcion = "Vista al lago Pet\u00E9n Itz\u00E1, terraza con piscina y restaurante",
                url = "https://www.booking.com/hotel/gt/isla-de-flores.html",
                latitud = 16.9242,
                longitud = -89.8890
            ),
            Habitacion(
                id = "xela_centenario",
                imagenes = listOf(
                    "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?w=600",
                    "https://images.unsplash.com/photo-1611892440504-42a792e24d32?w=600",
                    "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=600"
                ),
                direccion = "13 Av. 4-34 Zona 1",
                ciudad = "Quetzaltenango",
                precio = "Q 280",
                referencia = "Centenario Hotel Boutique",
                descripcion = "Hotel boutique en el centro hist\u00F3rico, arquitectura republicana",
                url = "https://www.booking.com/hotel/gt/centenario-boutique.html",
                latitud = 14.8351,
                longitud = -91.5181
            ),
            Habitacion(
                id = "livingston_caribe",
                imagenes = listOf(
                    "https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?w=600",
                    "https://images.unsplash.com/photo-1578683010236-d716f9a3f461?w=600",
                    "https://images.unsplash.com/photo-1561501900-3701fa6a0864?w=600"
                ),
                direccion = "Barrio R\u00EDo Dulce",
                ciudad = "Livingston",
                precio = "Q 350",
                referencia = "Hotel Villa Caribe",
                descripcion = "Frente al mar Caribe, piscina, jardines y restaurante de mariscos",
                url = "https://www.booking.com/hotel/gt/villa-caribe.html",
                latitud = 15.8264,
                longitud = -88.7494
            )
        )
    }
}
