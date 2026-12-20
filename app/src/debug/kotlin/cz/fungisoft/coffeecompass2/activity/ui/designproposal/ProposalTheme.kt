package cz.fungisoft.coffeecompass2.activity.ui.designproposal

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import cz.fungisoft.coffeecompass2.R

/** Proposal only: every displayed role reads the same resources as the XML theme. */
@Composable
internal fun ProposalTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = colorResource(R.color.modern_primary),
            onPrimary = colorResource(R.color.modern_on_primary),
            primaryContainer = colorResource(R.color.modern_primary_container),
            onPrimaryContainer = colorResource(R.color.modern_on_primary_container),
            secondary = colorResource(R.color.modern_secondary),
            onSecondary = colorResource(R.color.modern_on_secondary),
            secondaryContainer = colorResource(R.color.modern_secondary_container),
            onSecondaryContainer = colorResource(R.color.modern_on_secondary_container),
            tertiary = colorResource(R.color.modern_tertiary),
            onTertiary = colorResource(R.color.modern_on_tertiary),
            tertiaryContainer = colorResource(R.color.modern_tertiary_container),
            onTertiaryContainer = colorResource(R.color.modern_on_tertiary_container),
            background = colorResource(R.color.modern_surface),
            onBackground = colorResource(R.color.modern_on_surface),
            surface = colorResource(R.color.modern_surface),
            onSurface = colorResource(R.color.modern_on_surface),
            surfaceVariant = colorResource(R.color.modern_surface_highest),
            onSurfaceVariant = colorResource(R.color.modern_on_surface_variant),
            surfaceContainerLowest = colorResource(R.color.modern_surface_lowest),
            surfaceContainerLow = colorResource(R.color.modern_surface_low),
            surfaceContainer = colorResource(R.color.modern_surface_container),
            surfaceContainerHigh = colorResource(R.color.modern_surface_high),
            surfaceContainerHighest = colorResource(R.color.modern_surface_highest),
            surfaceBright = colorResource(R.color.modern_surface),
            surfaceDim = colorResource(R.color.modern_surface_dim),
            surfaceTint = colorResource(R.color.modern_primary),
            outline = colorResource(R.color.modern_outline),
            outlineVariant = colorResource(R.color.modern_outline_variant),
            error = colorResource(R.color.modern_error),
            onError = colorResource(R.color.modern_on_error),
            errorContainer = colorResource(R.color.modern_error_container),
            onErrorContainer = colorResource(R.color.modern_on_error_container),
            inverseSurface = colorResource(R.color.modern_inverse_surface),
            inverseOnSurface = colorResource(R.color.modern_inverse_on_surface),
            inversePrimary = colorResource(R.color.modern_inverse_primary)
        ),
        typography = Typography(labelLarge = TextStyle(
            fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
            fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.sp
        )),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(4.dp), small = RoundedCornerShape(8.dp),
            medium = RoundedCornerShape(12.dp), large = RoundedCornerShape(16.dp),
            extraLarge = RoundedCornerShape(28.dp)
        ),
        content = content
    )
}
