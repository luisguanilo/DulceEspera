package com.dulceespera.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val DulceEsperaShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small      = RoundedCornerShape(8.dp),
    medium     = RoundedCornerShape(8.dp),
    large      = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

val ShapeBoton  = RoundedCornerShape(8.dp)
val ShapeCard   = RoundedCornerShape(12.dp)
val ShapePill   = RoundedCornerShape(50.dp)
val ShapeInput  = RoundedCornerShape(8.dp)

object DulceEsperaElevation {
    val None       = 0.dp
    val Card       = 2.dp
    val Dialog     = 6.dp
}

object DulceEsperaSize {
    val BotonAltura    = 48.dp
    val IconoNav       = 24.dp
    val IconoDestacado = 32.dp
    val IconoAlerta    = 28.dp
    val AreaTactil     = 48.dp
    val SemaforoDot    = 12.dp
}
