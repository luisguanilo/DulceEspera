package com.dulceespera.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dulceespera.app.domain.model.CumplimientoControl
import com.dulceespera.app.domain.model.RiesgoClinico
import com.dulceespera.app.ui.theme.*

// ── Colores por estado ───────────────────────────────────────────────

fun colorDeRiesgo(r: RiesgoClinico) = when (r) {
    RiesgoClinico.BAJO     -> VerdeRiesgo
    RiesgoClinico.MODERADO -> NaranjaRiesgo
    RiesgoClinico.ALTO     -> RojoRiesgo
}

fun fondoDeRiesgo(r: RiesgoClinico) = when (r) {
    RiesgoClinico.BAJO     -> VerdeFondo
    RiesgoClinico.MODERADO -> NaranjaFondo
    RiesgoClinico.ALTO     -> RojoFondo
}

fun textoDeRiesgo(r: RiesgoClinico) = when (r) {
    RiesgoClinico.BAJO     -> VerdeRiesgoTexto
    RiesgoClinico.MODERADO -> NaranjaRiesgoTexto
    RiesgoClinico.ALTO     -> RojoRiesgoTexto
}

fun colorDeCumplimiento(c: CumplimientoControl) = when (c) {
    CumplimientoControl.AL_DIA   -> VerdeRiesgo
    CumplimientoControl.PENDIENTE-> AmarilloRiesgo
    CumplimientoControl.VENCIDO  -> RojoRiesgo
}

// ── Punto semáforo ───────────────────────────────────────────────────

@Composable
fun SemaforoPunto(
    color: Color,
    descripcion: String = "",
    size: Dp = DulceEsperaSize.SemaforoDot
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
            .semantics { if (descripcion.isNotEmpty()) contentDescription = descripcion }
    )
}

// ── Badge de riesgo clínico ─────────────────────────────────────────

@Composable
fun RiesgoClinicoBadge(riesgo: RiesgoClinico, modifier: Modifier = Modifier) {
    Surface(
        color    = fondoDeRiesgo(riesgo),
        shape    = ShapePill,
        modifier = modifier.semantics { contentDescription = riesgo.label }
    ) {
        Row(
            modifier            = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment   = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SemaforoPunto(color = colorDeRiesgo(riesgo), size = 8.dp)
            Text(
                text  = riesgo.label,
                color = textoDeRiesgo(riesgo),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Medium, fontSize = 12.sp
                )
            )
        }
    }
}

// ── Indicador doble (lista de gestantes) ────────────────────────────

@Composable
fun SemaforoDoble(
    riesgo: RiesgoClinico,
    cumplimiento: CumplimientoControl,
    modifier: Modifier = Modifier
) {
    Row(
        modifier              = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            SemaforoPunto(
                color       = colorDeRiesgo(riesgo),
                descripcion = "Riesgo: ${riesgo.label}"
            )
            Spacer(Modifier.height(2.dp))
            Text("R", style = MaterialTheme.typography.labelSmall,
                color = GrisNeutro, fontSize = 9.sp)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            SemaforoPunto(
                color       = colorDeCumplimiento(cumplimiento),
                descripcion = "Controles: ${cumplimiento.label}"
            )
            Spacer(Modifier.height(2.dp))
            Text("C", style = MaterialTheme.typography.labelSmall,
                color = GrisNeutro, fontSize = 9.sp)
        }
    }
}
