package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AstravaColorScheme = darkColorScheme(
    primary = AstravaGold,
    onPrimary = AstravaObsidian,
    secondary = AstravaCyan,
    onSecondary = AstravaObsidian,
    tertiary = AstravaViolet,
    onTertiary = AstravaTextPrimary,
    background = AstravaObsidian,
    onBackground = AstravaTextPrimary,
    surface = AstravaPanelSolid,
    onSurface = AstravaTextPrimary,
    surfaceVariant = AstravaPanelBg,
    onSurfaceVariant = AstravaTextMuted,
    outline = AstravaPanelBorder,
    error = AstravaCrimson
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AstravaColorScheme,
        typography = Typography,
        content = content
    )
}
