package app.rork.p2dsiheyji1b9by4wsgetk.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object Sanad {
    val Canvas = Color(0xFFFFFFFF)
    val Surface = Color(0xFFF5F7FA)
    val Text = Color(0xFF0B1220)
    val Secondary = Color(0xFF6B7686)
    val Blue = Color(0xFF0A64F0)
    val Deep = Color(0xFF0B2E6B)
    val Line = Color(0xFFE3E8EF)
    val BlueSoft = Color(0xFFE8F0FE)
    val Green = Color(0xFF138A4B)
    val GreenSoft = Color(0xFFE6F4EC)
    val Amber = Color(0xFFB26A00)
    val AmberSoft = Color(0xFFFFF4E0)
    val Red = Color(0xFFC62828)
    val RedSoft = Color(0xFFFDECEC)
    val Radius = 14.dp
}

private val colors = lightColorScheme(
    primary = Sanad.Blue,
    onPrimary = Color.White,
    primaryContainer = Sanad.BlueSoft,
    onPrimaryContainer = Sanad.Deep,
    secondary = Sanad.Deep,
    onSecondary = Color.White,
    background = Sanad.Canvas,
    onBackground = Sanad.Text,
    surface = Sanad.Canvas,
    onSurface = Sanad.Text,
    surfaceVariant = Sanad.Surface,
    onSurfaceVariant = Sanad.Secondary,
    surfaceContainer = Sanad.Surface,
    surfaceContainerLow = Sanad.Canvas,
    surfaceContainerHigh = Sanad.Canvas,
    surfaceContainerHighest = Sanad.Surface,
    outline = Sanad.Line,
    outlineVariant = Sanad.Line,
    error = Sanad.Red,
)

private val type = Typography(
    headlineLarge = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 38.sp, color = Sanad.Text),
    headlineMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 32.sp, color = Sanad.Text),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, lineHeight = 28.sp),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
)

@Composable
fun SanadTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = colors,
        typography = type,
        shapes = Shapes(
            small = RoundedCornerShape(10.dp),
            medium = RoundedCornerShape(Sanad.Radius),
            large = RoundedCornerShape(20.dp),
        ),
        content = content,
    )
}
