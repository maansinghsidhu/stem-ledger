package com.northfield.stemledger.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val AlabasterVellum = Color(0xFFFBF9F5)
val VellumContainer = Color(0xFFF2EDE3)
val VellumContainerHigh = Color(0xFFE8E1D3)
val VellumInk = Color(0xFF1D211E)
val VellumMutedInk = Color(0xFF4A524C)
val VellumOutline = Color(0xFF8C857B)
val VellumOutlineVariant = Color(0xFFD5CEC2)

val CoolerSlate = Color(0xFF141915)
val CoolerSlateContainer = Color(0xFF1C231D)
val CoolerSlateContainerHigh = Color(0xFF252E27)
val CoolerInk = Color(0xFFF2EFE9)
val CoolerMutedInk = Color(0xFFBFC7C0)
val CoolerOutline = Color(0xFF7C857E)
val CoolerOutlineVariant = Color(0xFF343E36)

val TerracottaPrimaryLight = Color(0xFF8C3B4A)
val TerracottaOnPrimaryLight = Color(0xFFFFFFFF)
val TerracottaContainerLight = Color(0xFFF6DCE0)
val TerracottaOnContainerLight = Color(0xFF4E1622)

val TerracottaPrimaryDark = Color(0xFFE8A3AE)
val TerracottaOnPrimaryDark = Color(0xFF4B1320)
val TerracottaContainerDark = Color(0xFF6D2937)
val TerracottaOnContainerDark = Color(0xFFFDE8EB)

val EucalyptusSecondaryLight = Color(0xFF3E6B48)
val EucalyptusOnSecondaryLight = Color(0xFFFFFFFF)
val EucalyptusContainerLight = Color(0xFFDCEADC)
val EucalyptusOnContainerLight = Color(0xFF193821)

val EucalyptusSecondaryDark = Color(0xFF9FD1A8)
val EucalyptusOnSecondaryDark = Color(0xFF11351B)
val EucalyptusContainerDark = Color(0xFF275031)
val EucalyptusOnContainerDark = Color(0xFFDFF2E2)

val BrassTertiaryLight = Color(0xFF7A5424)
val BrassOnTertiaryLight = Color(0xFFFFFFFF)
val BrassContainerLight = Color(0xFFF4E3CC)
val BrassOnContainerLight = Color(0xFF3F280A)

val BrassTertiaryDark = Color(0xFFE4BD8A)
val BrassOnTertiaryDark = Color(0xFF422A0B)
val BrassContainerDark = Color(0xFF5F4019)
val BrassOnContainerDark = Color(0xFFFCEFD9)

val StudioLightColorScheme = lightColorScheme(
    primary = TerracottaPrimaryLight,
    onPrimary = TerracottaOnPrimaryLight,
    primaryContainer = TerracottaContainerLight,
    onPrimaryContainer = TerracottaOnContainerLight,
    secondary = EucalyptusSecondaryLight,
    onSecondary = EucalyptusOnSecondaryLight,
    secondaryContainer = EucalyptusContainerLight,
    onSecondaryContainer = EucalyptusOnContainerLight,
    tertiary = BrassTertiaryLight,
    onTertiary = BrassOnTertiaryLight,
    tertiaryContainer = BrassContainerLight,
    onTertiaryContainer = BrassOnContainerLight,
    background = AlabasterVellum,
    onBackground = VellumInk,
    surface = AlabasterVellum,
    onSurface = VellumInk,
    surfaceVariant = VellumContainer,
    onSurfaceVariant = VellumMutedInk,
    surfaceContainerLow = AlabasterVellum,
    surfaceContainer = VellumContainer,
    surfaceContainerHigh = VellumContainerHigh,
    outline = VellumOutline,
    outlineVariant = VellumOutlineVariant,
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
)

val StudioDarkColorScheme = darkColorScheme(
    primary = TerracottaPrimaryDark,
    onPrimary = TerracottaOnPrimaryDark,
    primaryContainer = TerracottaContainerDark,
    onPrimaryContainer = TerracottaOnContainerDark,
    secondary = EucalyptusSecondaryDark,
    onSecondary = EucalyptusOnSecondaryDark,
    secondaryContainer = EucalyptusContainerDark,
    onSecondaryContainer = EucalyptusOnContainerDark,
    tertiary = BrassTertiaryDark,
    onTertiary = BrassOnTertiaryDark,
    tertiaryContainer = BrassContainerDark,
    onTertiaryContainer = BrassOnContainerDark,
    background = CoolerSlate,
    onBackground = CoolerInk,
    surface = CoolerSlate,
    onSurface = CoolerInk,
    surfaceVariant = CoolerSlateContainer,
    onSurfaceVariant = CoolerMutedInk,
    surfaceContainerLow = CoolerSlate,
    surfaceContainer = CoolerSlateContainer,
    surfaceContainerHigh = CoolerSlateContainerHigh,
    outline = CoolerOutline,
    outlineVariant = CoolerOutlineVariant,
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
)
