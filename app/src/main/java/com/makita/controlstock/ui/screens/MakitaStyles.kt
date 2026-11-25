package com.makita.controlstock.ui.screens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable


// COLORES MAKITA
object MakitaColors {
    val Teal = Color(0xFF00695C)
    val Red = Color.Red
    val FieldBackground = Color(0xFFFFF9C4)
    val White = Color.White
    val ButtonBlue = Color(0xFF4FC3F7)
}

// ESTILOS DE TEXTO
object MakitaTextStyles {
    val FieldValue = TextStyle(
        color = MakitaColors.Red,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold
    )

    val FieldLabel = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal
    )

    val FieldValueSerif = TextStyle(
        color = MakitaColors.Red,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = androidx.compose.ui.text.font.FontFamily.Serif
    )


}

object MakitaFieldColors {

    @Composable
    fun Standard() = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MakitaColors.FieldBackground,
        unfocusedContainerColor = MakitaColors.FieldBackground,
        focusedTextColor = MakitaColors.Red,
        unfocusedTextColor = MakitaColors.Red,
        focusedLabelColor = MakitaColors.Teal,
        unfocusedLabelColor = Color.Gray
    )
}

