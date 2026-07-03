package com.wilboor.listacompras.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Cores tiradas do layout de referência
val AppBackground = Color(0xFF5B6EA5)   // fundo azul acinzentado
val TitleSlate = Color(0xFF2E3A45)      // texto de título escuro
val NameFieldBlue = Color(0xFF1F3BC4)   // campo "Seu nome"
val ListFieldBlue = Color(0xFF2B44C7)   // campo "Nome da nova lista"
val CriarRed = Color(0xFFD0121B)        // botão "Criar"
val CardIndigo = Color(0xFF4A4FC4)      // caixas/cards de lista

private val AppColors = lightColorScheme(
    primary = NameFieldBlue,
    onPrimary = Color.White,
    background = AppBackground,
    onBackground = TitleSlate,
    surface = AppBackground,
    onSurface = Color.White,
)

@Composable
fun ListaComprasTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColors,
        content = content
    )
}
