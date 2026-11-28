package com.dulceespera.app.domain.model

import java.time.LocalDate

// ── Enums clínicos ──────────────────────────────────────────────────

enum class RiesgoClinico(val label: String) {
    BAJO("Bajo riesgo"),
    MODERADO("Riesgo moderado"),
    ALTO("Alto riesgo")
}

enum class CumplimientoControl(val label: String) {
    AL_DIA("Al día"),
    PENDIENTE("Controles pendientes"),
    VENCIDO("Procedimientos vencidos")
}

// ── Modelos de dominio ──────────────────────────────────────────────

data class Gestante(
    val id: String = "",
    val dni: String,
    val nombres: String,
    val apellidos: String,
    val fechaNacimiento: String = "",
    val telefono: String = "",
    val direccion: String = "",
    val fur: String,                          // Fecha Última Regla
    val edadGestacional: Int,                 // semanas
    val fechaProbableParto: String = "",
    val riesgoClinico: RiesgoClinico = RiesgoClinico.BAJO,
    val cumplimientoControl: CumplimientoControl = CumplimientoControl.AL_DIA,
    val establecimiento: String = "",
    val numeroControles: Int = 0,
    val ultimoControl: String = "",
    val proximoControl: String = "",
    val activa: Boolean = true
) {
    val nombreCompleto get() = "$apellidos, $nombres"
    val iniciales get() = "${nombres.firstOrNull() ?: ""}${apellidos.firstOrNull() ?: ""}"
        .uppercase()
}

data class Alerta(
    val id: String = "",
    val gestanteId: String,
    val gestanteNombre: String,
    val tipo: TipoAlerta,
    val descripcion: String,
    val fechaCreacion: String,
    val leida: Boolean = false,
    val urgente: Boolean = false
)

enum class TipoAlerta(val label: String) {
    CONTROL_VENCIDO("Control vencido"),
    LABORATORIO_PENDIENTE("Laboratorio pendiente"),
    SUPLEMENTO_PENDIENTE("Suplemento pendiente"),
    ALTO_RIESGO("Gestante de alto riesgo"),
    PARTO_PROXIMO("Parto próximo")
}

data class Usuario(
    val id: String = "",
    val nombres: String = "",
    val apellidos: String = "",
    val correo: String = "",
    val cargo: String = "",
    val establecimiento: String = "",
    val token: String = ""
)
