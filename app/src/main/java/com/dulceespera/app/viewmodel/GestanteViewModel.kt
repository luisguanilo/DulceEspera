package com.dulceespera.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dulceespera.app.data.repository.GestanteRepository
import com.dulceespera.app.data.repository.ResultadoRegistroGestante
import com.dulceespera.app.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.Normalizer
import javax.inject.Inject

// ── UI State ─────────────────────────────────────────────────────────

data class GestantesUiState(
    val gestantes: List<Gestante>    = emptyList(),
    val gestantesFiltradas: List<Gestante> = emptyList(),  // ← precalculadas
    val cargando: Boolean            = true,
    val error: String?               = null,
    val filtroRiesgo: RiesgoClinico? = null,
    val busqueda: String             = ""
)

data class DashboardUiState(
    val totalGestantes: Int = 0,
    val altoRiesgo: Int     = 0,
    val controlVencido: Int = 0,
    val cargando: Boolean   = true
)

data class RegistroUiState(
    val guardando: Boolean  = false,
    val guardadoOk: Boolean = false,
    val error: String?      = null
)

// ── Helper: quitar acentos para búsqueda robusta ─────────────────────
private fun String.sinAcentos(): String {
    val normalizado = Normalizer.normalize(this, Normalizer.Form.NFD)
    return normalizado.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
}

// ── ViewModel ────────────────────────────────────────────────────────

@HiltViewModel
class GestanteViewModel @Inject constructor(
    private val repository: GestanteRepository
) : ViewModel() {

    private val _gestantesState = MutableStateFlow(GestantesUiState())
    val gestantesState: StateFlow<GestantesUiState> = _gestantesState.asStateFlow()

    private val _dashboardState = MutableStateFlow(DashboardUiState())
    val dashboardState: StateFlow<DashboardUiState> = _dashboardState.asStateFlow()

    private val _registroState = MutableStateFlow(RegistroUiState())
    val registroState: StateFlow<RegistroUiState> = _registroState.asStateFlow()

    private val _gestanteDetalle = MutableStateFlow<Gestante?>(null)
    val gestanteDetalle: StateFlow<Gestante?> = _gestanteDetalle.asStateFlow()

    init {
        cargarGestantes()
        cargarDashboard()
    }

    // ── Lista de gestantes ───────────────────────────────────────────
    private fun cargarGestantes() {
        viewModelScope.launch {
            repository.getAllGestantes()
                .catch { e ->
                    _gestantesState.update { it.copy(cargando = false, error = e.message) }
                }
                .collect { lista ->
                    _gestantesState.update { state ->
                        state.copy(
                            gestantes          = lista,
                            gestantesFiltradas = aplicarFiltros(lista, state.busqueda, state.filtroRiesgo),
                            cargando           = false
                        )
                    }
                }
        }
    }

    fun setBusqueda(query: String) {
        _gestantesState.update { state ->
            state.copy(
                busqueda           = query,
                gestantesFiltradas = aplicarFiltros(state.gestantes, query, state.filtroRiesgo)
            )
        }
    }

    fun setFiltroRiesgo(riesgo: RiesgoClinico?) {
        _gestantesState.update { state ->
            state.copy(
                filtroRiesgo       = riesgo,
                gestantesFiltradas = aplicarFiltros(state.gestantes, state.busqueda, riesgo)
            )
        }
    }

    // ── Filtrado con normalización de acentos ────────────────────────
    private fun aplicarFiltros(
        lista: List<Gestante>,
        busqueda: String,
        filtroRiesgo: RiesgoClinico?
    ): List<Gestante> {
        val terminoBusqueda = busqueda.trim().sinAcentos().lowercase()
        return lista.filter { g ->
            val matchBusqueda = terminoBusqueda.isBlank() ||
                    g.nombreCompleto.sinAcentos().lowercase().contains(terminoBusqueda) ||
                    g.nombres.sinAcentos().lowercase().contains(terminoBusqueda) ||
                    g.apellidos.sinAcentos().lowercase().contains(terminoBusqueda) ||
                    g.dni.contains(terminoBusqueda) ||
                    g.establecimiento.sinAcentos().lowercase().contains(terminoBusqueda)
            val matchFiltro = filtroRiesgo == null || g.riesgoClinico == filtroRiesgo
            matchBusqueda && matchFiltro
        }
    }

    // ── Mantener compatibilidad con la pantalla ──────────────────────
    fun gestantesFiltradas(): List<Gestante> = _gestantesState.value.gestantesFiltradas

    // ── Dashboard ────────────────────────────────────────────────────
    private fun cargarDashboard() {
        viewModelScope.launch {
            combine(
                repository.getTotalGestantes(),
                repository.getTotalAltoRiesgo(),
                repository.getTotalVencidos()
            ) { total, altoRiesgo, vencidos ->
                DashboardUiState(
                    totalGestantes = total,
                    altoRiesgo     = altoRiesgo,
                    controlVencido = vencidos,
                    cargando       = false
                )
            }.collect { state -> _dashboardState.value = state }
        }
    }

    // ── Detalle ──────────────────────────────────────────────────────
    fun cargarGestanteDetalle(dni: String) {
        viewModelScope.launch {
            _gestanteDetalle.value = repository.getGestanteByDni(dni)
        }
    }

    // ── Registro ─────────────────────────────────────────────────────
    fun guardarGestante(gestante: Gestante) {
        viewModelScope.launch {
            _registroState.update { it.copy(guardando = true, error = null) }
            val resultado = runCatching { repository.registrarGestante(gestante) }
            _registroState.update {
                when (resultado.getOrNull()) {
                    ResultadoRegistroGestante.Exito ->
                        it.copy(guardando = false, guardadoOk = true)
                    ResultadoRegistroGestante.Duplicado ->
                        it.copy(guardando = false, error = "Ya existe una gestante registrada con ese DNI. " +
                            "Búscala en la lista para actualizar su ficha.")
                    ResultadoRegistroGestante.SinPermiso ->
                        it.copy(guardando = false, error = "Tu sesión expiró o no tienes permiso para registrar gestantes.")
                    null -> it.copy(guardando = false, error = "No se pudo guardar el registro. Intenta nuevamente.")
                }
            }
        }
    }

    fun resetRegistroState() {
        _registroState.value = RegistroUiState()
    }
}