package com.devcodex.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Extended semantic color tokens supplementing Material 3 [androidx.compose.material3.ColorScheme],
 * including Tokyo-Night-inspired syntax highlighting tokens.
 */
@Immutable
data class AppColors(
    val canvasBackground: Color,
    val cardSurface: Color,
    val cardBorder: Color,
    val elevatedSurface: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val accent: Color,
    val accentSoft: Color,
    val violetAccent: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val codeBackground: Color,
    val codeBorder: Color,
    val syntaxKeyword: Color,
    val syntaxType: Color,
    val syntaxString: Color,
    val syntaxComment: Color,
    val syntaxNumber: Color,
    val syntaxAnnotation: Color,
    val syntaxOperator: Color
)

/**
 * Predefined crisp light and cyber-IDE dark palette tokens.
 */
object AppPalette {
    val Light = AppColors(
        canvasBackground = Color(0xFFF6F8FC),
        cardSurface = Color(0xFFFFFFFF),
        cardBorder = Color(0xFFE2E8F0),
        elevatedSurface = Color(0xFFEDF2F7),
        inkPrimary = Color(0xFF0F172A),
        inkSecondary = Color(0xFF475569),
        inkMuted = Color(0xFF94A3B8),
        accent = Color(0xFF0284C7),
        accentSoft = Color(0xFFE0F2FE),
        violetAccent = Color(0xFF7C3AED),
        success = Color(0xFF059669),
        warning = Color(0xFFD97706),
        danger = Color(0xFFDC2626),
        codeBackground = Color(0xFF0F172A),
        codeBorder = Color(0xFF1E293B),
        syntaxKeyword = Color(0xFFC084FC),
        syntaxType = Color(0xFF38BDF8),
        syntaxString = Color(0xFF34D399),
        syntaxComment = Color(0xFF64748B),
        syntaxNumber = Color(0xFFFBBF24),
        syntaxAnnotation = Color(0xFFF472B6),
        syntaxOperator = Color(0xFF93C5FD)
    )

    val Dark = AppColors(
        canvasBackground = Color(0xFF090D16),
        cardSurface = Color(0xFF111827),
        cardBorder = Color(0xFF1F2A3E),
        elevatedSurface = Color(0xFF172133),
        inkPrimary = Color(0xFFF1F5F9),
        inkSecondary = Color(0xFF94A3B8),
        inkMuted = Color(0xFF64748B),
        accent = Color(0xFF38BDF8),
        accentSoft = Color(0xFF13263B),
        violetAccent = Color(0xFFA78BFA),
        success = Color(0xFF34D399),
        warning = Color(0xFFFBBF24),
        danger = Color(0xFFFB7185),
        codeBackground = Color(0xFF060A11),
        codeBorder = Color(0xFF1E293B),
        syntaxKeyword = Color(0xFFC084FC),
        syntaxType = Color(0xFF38BDF8),
        syntaxString = Color(0xFF34D399),
        syntaxComment = Color(0xFF64748B),
        syntaxNumber = Color(0xFFFBBF24),
        syntaxAnnotation = Color(0xFFF472B6),
        syntaxOperator = Color(0xFF7DD3FC)
    )
}
