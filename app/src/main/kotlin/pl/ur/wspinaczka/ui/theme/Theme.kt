package pl.ur.wspinaczka.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Immutable
data class SemanticColors(
    val warningContainer: Color,
    val onWarningContainer: Color,
    val styleOsContainer: Color,
    val onStyleOsContainer: Color,
    val styleFlashContainer: Color,
    val onStyleFlashContainer: Color,
    val styleRpContainer: Color,
    val onStyleRpContainer: Color,
    val ropeAccent: Color,
    val boulderAccent: Color,
    val dockContainer: Color,
    val dockBorder: Color,
    val onDockActive: Color,
    val onDockMuted: Color,
    val hairline: Color,
)

private val LightSemanticColors = SemanticColors(
    warningContainer = WarningContainerLight,
    onWarningContainer = OnWarningContainerLight,
    // Spokojne, stonowane odcienie pigułek stylów przejść (zamiast krzykliwych neonów)
    styleOsContainer = Color(0xFFE6F4EA),
    onStyleOsContainer = Color(0xFF1A5E31),
    styleFlashContainer = PrimaryContainerLight,
    onStyleFlashContainer = OnPrimaryContainerLight,
    styleRpContainer = Color(0xFFF0F0F3),
    onStyleRpContainer = Color(0xFF3A3A3C),
    ropeAccent = AppleActionBlue,
    boulderAccent = Color(0xFF8C5A00),
    // Frosted parchment floating bottom bar
    dockContainer = AppleParchment.copy(alpha = 0.94f),
    dockBorder = AppleHairlineLight,
    onDockActive = AppleActionBlue,
    onDockMuted = AppleInkMuted48,
    hairline = AppleHairlineLight,
)

private val DarkSemanticColors = SemanticColors(
    warningContainer = WarningContainerDark,
    onWarningContainer = OnWarningContainerDark,
    styleOsContainer = Color(0xFF142E1E),
    onStyleOsContainer = Color(0xFF6AD991),
    styleFlashContainer = PrimaryContainerDark,
    onStyleFlashContainer = OnPrimaryContainerDark,
    styleRpContainer = Color(0xFF323236),
    onStyleRpContainer = Color(0xFFE5E5EA),
    ropeAccent = AppleSkyLinkBlue,
    boulderAccent = Color(0xFFFFB340),
    // Near-black translucent floating bottom bar
    dockContainer = AppleTile1.copy(alpha = 0.94f),
    dockBorder = AppleHairlineDark,
    onDockActive = AppleSkyLinkBlue,
    onDockMuted = Color(0xFFA1A1A6),
    hairline = AppleHairlineDark,
)

// Apple border radius scale: xs=5dp, sm=8dp, md=11dp, lg=18dp, pill/full=9999dp
private val AppleShapes = Shapes(
    extraSmall = RoundedCornerShape(5.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(11.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = SecondaryDark,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = OnSecondaryContainerDark,
    tertiary = TertiaryDark,
    onTertiary = OnTertiaryDark,
    tertiaryContainer = TertiaryContainerDark,
    onTertiaryContainer = OnTertiaryContainerDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighestDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    scrim = ScrimDark,
    inverseSurface = InverseSurfaceDark,
    inverseOnSurface = InverseOnSurfaceDark,
    inversePrimary = InversePrimaryDark,
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = OnPrimaryLight,
    primaryContainer = PrimaryContainerLight,
    onPrimaryContainer = OnPrimaryContainerLight,
    secondary = SecondaryLight,
    onSecondary = OnSecondaryLight,
    secondaryContainer = SecondaryContainerLight,
    onSecondaryContainer = OnSecondaryContainerLight,
    tertiary = TertiaryLight,
    onTertiary = OnTertiaryLight,
    tertiaryContainer = TertiaryContainerLight,
    onTertiaryContainer = OnTertiaryContainerLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    surfaceContainerHighest = SurfaceContainerHighestLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    scrim = ScrimLight,
    inverseSurface = InverseSurfaceLight,
    inverseOnSurface = InverseOnSurfaceLight,
    inversePrimary = InversePrimaryLight,
)

object WspinaczkaThemeTokens {
    val semantic: SemanticColors
        @Composable get() = LocalSemanticColors.current
}

@Composable
fun WspinaczkaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalSemanticColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppleShapes,
            content = content,
        )
    }
}
