package cz.fungisoft.coffeecompass2.activity.ui.compose

import android.util.TypedValue

import androidx.annotation.DimenRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

import cz.fungisoft.coffeecompass2.R

/** Current light appearance, shared by Compose screens alongside the XML theme. */
@Composable
internal fun CoffeeCompassTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = colorResource(R.color.colorAccent),
            onPrimary = colorResource(android.R.color.white),
            secondary = colorResource(R.color.colorPrimary),
            tertiary = colorResource(R.color.colorPrimary2),
            onTertiary = colorResource(android.R.color.white),
            secondaryContainer = colorResource(R.color.gray_light),
            onSecondaryContainer = colorResource(R.color.colorPrimaryDark),
            background = colorResource(R.color.activityBackround),
            onBackground = colorResource(R.color.colorPrimaryDark),
            surface = colorResource(R.color.activityBackround),
            onSurface = colorResource(R.color.colorPrimaryDark),
            onSurfaceVariant = colorResource(R.color.colorPrimary2)
        ),
        typography = Typography(
            titleLarge = TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = textSizeResource(R.dimen.toolbar_title_text_size),
                lineHeight = 28.sp,
                letterSpacing = 0.sp,
                fontFamily = FontFamily.SansSerif
            ),
            titleSmall = TextStyle(
                fontWeight = FontWeight.Bold,
                fontSize = textSizeResource(R.dimen.toolbar_subtitle_text_size),
                lineHeight = 20.sp,
                letterSpacing = 0.sp,
                fontFamily = FontFamily.SansSerif
            ),
            titleMedium = TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = textSizeResource(R.dimen.section_title_text_size),
                lineHeight = 24.sp,
                letterSpacing = 0.sp,
                fontFamily = FontFamily.SansSerif
            ),
            bodyMedium = TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = textSizeResource(R.dimen.body_text_size),
                lineHeight = 24.sp,
                letterSpacing = 0.sp,
                fontFamily = FontFamily.SansSerif
            ),
            labelLarge = TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = textSizeResource(R.dimen.button_text_size),
                lineHeight = 20.sp,
                letterSpacing = 1.25.sp,
                fontFamily = FontFamily.SansSerif
            )
        ),
        content = content
    )
}

/** Read the SP value without baking in the resource density's font scale. */
@Composable
private fun textSizeResource(@DimenRes id: Int): TextUnit {
    val value = TypedValue()
    LocalResources.current.getValue(id, value, true)
    check(value.type == TypedValue.TYPE_DIMENSION && value.complexUnit == TypedValue.COMPLEX_UNIT_SP)
    return TypedValue.complexToFloat(value.data).sp
}
