package com.wexec.sempati.ui.theme

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Dimensions(
    val paddingSmall: Dp,
    val paddingMedium: Dp,
    val paddingLarge: Dp,
    val paddingExtraLarge: Dp,

    val buttonHeight: Dp,
    val textFieldHeight: Dp,

    val fontSizeSmall: TextUnit,
    val fontSizeMedium: TextUnit,
    val fontSizeLarge: TextUnit,
    val fontSizeExtraLarge: TextUnit,
    val fontSizeExtraExtraLarge: TextUnit,

    val cornerRadius: Dp,
    val iconSize: Dp
)

val CompactDimensions = Dimensions(
    paddingSmall = 8.dp,
    paddingMedium = 12.dp,
    paddingLarge = 16.dp,
    paddingExtraLarge = 20.dp,

    buttonHeight = 48.dp,
    textFieldHeight = 48.dp,

    fontSizeSmall = 12.sp,
    fontSizeMedium = 14.sp,
    fontSizeLarge = 16.sp,
    fontSizeExtraLarge = 20.sp,
    fontSizeExtraExtraLarge = 30.sp,

    cornerRadius = 8.dp,
    iconSize = 20.dp
)

val MediumDimensions = Dimensions(
    paddingSmall = 12.dp,
    paddingMedium = 16.dp,
    paddingLarge = 20.dp,
    paddingExtraLarge = 24.dp,

    buttonHeight = 56.dp,
    textFieldHeight = 56.dp,

    fontSizeSmall = 14.sp,
    fontSizeMedium = 16.sp,
    fontSizeLarge = 18.sp,
    fontSizeExtraLarge = 24.sp,
    fontSizeExtraExtraLarge = 32.sp,

    cornerRadius = 10.dp,
    iconSize = 24.dp
)

val ExpandedDimensions = Dimensions(
    paddingSmall = 16.dp,
    paddingMedium = 20.dp,
    paddingLarge = 24.dp,
    paddingExtraLarge = 32.dp,

    buttonHeight = 64.dp,
    textFieldHeight = 64.dp,

    fontSizeSmall = 16.sp,
    fontSizeMedium = 18.sp,
    fontSizeLarge = 22.sp,
    fontSizeExtraLarge = 28.sp,
    fontSizeExtraExtraLarge = 36.sp,

    cornerRadius = 12.dp,
    iconSize = 28.dp
)

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
@ReadOnlyComposable
fun getDimensions(): Dimensions {
    val screenWidth = LocalConfiguration.current.screenWidthDp

    return when {
        screenWidth < 360 -> CompactDimensions
        screenWidth < 600 -> MediumDimensions
        else -> ExpandedDimensions
    }
}

val LocalDimensions = staticCompositionLocalOf { MediumDimensions }