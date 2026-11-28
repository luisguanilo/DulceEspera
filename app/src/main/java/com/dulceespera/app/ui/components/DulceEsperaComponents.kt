package com.dulceespera.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dulceespera.app.ui.theme.*

@Composable
fun BotonPrimario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    cargando: Boolean = false,
    icono: ImageVector? = null
) {
    Button(
        onClick   = onClick,
        enabled   = habilitado && !cargando,
        modifier  = modifier.height(DulceEsperaSize.BotonAltura).fillMaxWidth(),
        shape     = ShapeBoton,
        colors    = ButtonDefaults.buttonColors(
            containerColor         = AzulMedio,
            contentColor           = Blanco,
            disabledContainerColor = GrisNeutro.copy(alpha = 0.3f),
            disabledContentColor   = GrisNeutro
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = DulceEsperaElevation.Card)
    ) {
        if (cargando) {
            CircularProgressIndicator(
                modifier  = Modifier.size(20.dp),
                color     = Blanco,
                strokeWidth = 2.dp
            )
        } else {
            if (icono != null) {
                Icon(icono, contentDescription = null,
                    modifier = Modifier.size(DulceEsperaSize.IconoNav))
                Spacer(Modifier.width(8.dp))
            }
            Text(texto, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun BotonSecundario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    icono: ImageVector? = null
) {
    OutlinedButton(
        onClick  = onClick,
        enabled  = habilitado,
        modifier = modifier.height(DulceEsperaSize.BotonAltura).fillMaxWidth(),
        shape    = ShapeBoton,
        colors   = ButtonDefaults.outlinedButtonColors(contentColor = AzulMedio)
    ) {
        if (icono != null) {
            Icon(icono, contentDescription = null,
                modifier = Modifier.size(DulceEsperaSize.IconoNav))
            Spacer(Modifier.width(8.dp))
        }
        Text(texto, style = MaterialTheme.typography.labelLarge.copy(
            color = AzulMedio, fontWeight = FontWeight.Medium))
    }
}

@Composable
fun DulceEsperaCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    if (onClick != null) {
        Card(
            onClick    = onClick,
            modifier   = modifier.fillMaxWidth(),
            shape      = ShapeCard,
            colors     = CardDefaults.cardColors(containerColor = Blanco),
            elevation  = CardDefaults.cardElevation(defaultElevation = DulceEsperaElevation.Card)
        ) { Column(Modifier.padding(16.dp), content = contenido) }
    } else {
        Card(
            modifier  = modifier.fillMaxWidth(),
            shape     = ShapeCard,
            colors    = CardDefaults.cardColors(containerColor = Blanco),
            elevation = CardDefaults.cardElevation(defaultElevation = DulceEsperaElevation.Card)
        ) { Column(Modifier.padding(16.dp), content = contenido) }
    }
}

@Composable
fun CampoClinico(
    valor: String,
    etiqueta: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    esObligatorio: Boolean = false,
    tieneError: Boolean = false,
    mensajeError: String = "",
    leadingIcon: ImageVector? = null,
    soloLectura: Boolean = false
) {
    OutlinedTextField(
        value         = valor,
        onValueChange = onValueChange,
        modifier      = modifier.fillMaxWidth(),
        readOnly      = soloLectura,
        label         = {
            Text(if (esObligatorio) "$etiqueta *" else etiqueta,
                style = MaterialTheme.typography.bodyMedium)
        },
        placeholder   = if (placeholder.isNotEmpty()) ({
            Text(placeholder, color = GrisNeutro,
                style = MaterialTheme.typography.bodyMedium)
        }) else null,
        leadingIcon   = if (leadingIcon != null) ({
            Icon(leadingIcon, contentDescription = null,
                tint = if (tieneError) RojoRiesgo else GrisNeutro)
        }) else null,
        isError       = tieneError,
        supportingText = if (tieneError && mensajeError.isNotEmpty()) ({
            Text(mensajeError, color = RojoRiesgo,
                style = MaterialTheme.typography.labelSmall)
        }) else null,
        shape  = ShapeInput,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor   = AzulMedio,
            unfocusedBorderColor = GrisNeutro.copy(alpha = 0.5f),
            errorBorderColor     = RojoRiesgo,
            focusedLabelColor    = AzulMedio,
            unfocusedLabelColor  = GrisNeutro,
            cursorColor          = AzulMedio
        )
    )
}

@Composable
fun SeccionHeader(
    titulo: String,
    modifier: Modifier = Modifier,
    accion: (@Composable () -> Unit)? = null
) {
    Row(
        modifier              = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Text(titulo, style = MaterialTheme.typography.displaySmall, color = AzulOscuro)
        accion?.invoke()
    }
}

@Composable
fun DividerSutil(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier  = modifier.padding(vertical = 8.dp),
        thickness = 0.5.dp,
        color     = GrisNeutro.copy(alpha = 0.2f)
    )
}

@Composable
fun EstadoVacio(
    icono: ImageVector,
    titulo: String,
    descripcion: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier              = modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment   = Alignment.CenterHorizontally,
        verticalArrangement   = Arrangement.Center
    ) {
        Icon(icono, contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint     = GrisNeutro.copy(alpha = 0.5f))
        Spacer(Modifier.height(16.dp))
        Text(titulo, style = MaterialTheme.typography.displaySmall,
            color = GrisNeutro)
        Spacer(Modifier.height(8.dp))
        Text(descripcion, style = MaterialTheme.typography.bodyMedium,
            color = GrisNeutro.copy(alpha = 0.7f),
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}
