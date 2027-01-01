package pl.ur.wspinaczka.ui.theme

import androidx.compose.ui.graphics.Color

// System inspirowany wytycznymi Apple DESIGN.md (awesome-design-md/apple)
// z subtelnym akcentem alpejskim:
// Action Blue (#0066CC) / Sky Link Blue (#2997FF), Parchment (#F5F5F7), Pure White (#FFFFFF),
// Near-Black Ink (#1D1D1F) oraz neutralne kafelki dark mode (#272729 / #2A2A2C / #252527).

val AppleActionBlue = Color(0xFF0066CC)
val AppleFocusBlue = Color(0xFF0071E3)
val AppleSkyLinkBlue = Color(0xFF2997FF)

val AppleInk = Color(0xFF1D1D1F)
val AppleInkMuted80 = Color(0xFF333333)
val AppleInkMuted48 = Color(0xFF6E6E73)
val AppleHairlineLight = Color(0xFFE0E0E0)
val AppleDividerSoftLight = Color(0xFFF0F0F0)
val AppleParchment = Color(0xFFF5F5F7)
val ApplePearl = Color(0xFFFAFAFC)
val AppleChipTranslucent = Color(0xFFD2D2D7)

val AppleSurfaceBlack = Color(0xFF000000)
val AppleTile1 = Color(0xFF272729)
val AppleTile2 = Color(0xFF2A2A2C)
val AppleTile3 = Color(0xFF252527)
val AppleHairlineDark = Color(0xFF38383A)
val AppleBodyMutedDark = Color(0xFFCCCCCC)

// Light Colors — Pure White cards na tle Parchment (#F5F5F7) + pojedynczy Action Blue (#0066CC)
val PrimaryLight = AppleActionBlue
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFFE6F0FA)
val OnPrimaryContainerLight = Color(0xFF004080)

val SecondaryLight = AppleInk
val OnSecondaryLight = Color(0xFFFFFFFF)
val SecondaryContainerLight = Color(0xFFEBEBF0)
val OnSecondaryContainerLight = AppleInk

// Stonowany alpejski akcent pomocniczy (np. boulder vs lina na wykresach)
val TertiaryLight = Color(0xFF3A6B7C)
val OnTertiaryLight = Color(0xFFFFFFFF)
val TertiaryContainerLight = Color(0xFFE6EFF2)
val OnTertiaryContainerLight = Color(0xFF1D3B46)

val ErrorLight = Color(0xFFC9342B)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFFCEAE8)
val OnErrorContainerLight = Color(0xFF6B1410)

val BackgroundLight = AppleParchment
val OnBackgroundLight = AppleInk
val SurfaceLight = AppleParchment
val OnSurfaceLight = AppleInk
val SurfaceVariantLight = Color(0xFFECECF0)
val OnSurfaceVariantLight = AppleInkMuted48

val SurfaceContainerLowestLight = Color(0xFFFFFFFF)
val SurfaceContainerLowLight = ApplePearl
val SurfaceContainerLight = Color(0xFFEEEEF1)
val SurfaceContainerHighLight = Color(0xFFE6E6EA)
val SurfaceContainerHighestLight = Color(0xFFDCDCE2)

val OutlineLight = Color(0xFF8E8E93)
val OutlineVariantLight = AppleHairlineLight
val ScrimLight = Color(0xFF000000)

val InverseSurfaceLight = AppleInk
val InverseOnSurfaceLight = Color(0xFFFFFFFF)
val InversePrimaryLight = AppleSkyLinkBlue

val WarningContainerLight = Color(0xFFFFF4E0)
val OnWarningContainerLight = Color(0xFF6E4700)

// Dark Colors — True Black canvas + Near-Black Tiles (#1C1C1E / #272729) + Sky Link Blue (#2997FF)
val PrimaryDark = AppleSkyLinkBlue
val OnPrimaryDark = Color(0xFF001C36)
val PrimaryContainerDark = Color(0xFF102A43)
val OnPrimaryContainerDark = Color(0xFFA8D4FF)

val SecondaryDark = Color(0xFFE5E5EA)
val OnSecondaryDark = Color(0xFF1D1D1F)
val SecondaryContainerDark = Color(0xFF333336)
val OnSecondaryContainerDark = Color(0xFFF5F5F7)

val TertiaryDark = Color(0xFF7CB7C9)
val OnTertiaryDark = Color(0xFF0B2730)
val TertiaryContainerDark = Color(0xFF1E3740)
val OnTertiaryContainerDark = Color(0xFFC5E5EF)

val ErrorDark = Color(0xFFFF6961)
val OnErrorDark = Color(0xFF3B0907)
val ErrorContainerDark = Color(0xFF4A1816)
val OnErrorContainerDark = Color(0xFFFFD1CD)

val BackgroundDark = AppleSurfaceBlack
val OnBackgroundDark = Color(0xFFFFFFFF)
val SurfaceDark = AppleSurfaceBlack
val OnSurfaceDark = Color(0xFFFFFFFF)
val SurfaceVariantDark = AppleTile2
val OnSurfaceVariantDark = AppleBodyMutedDark

val SurfaceContainerLowestDark = Color(0xFF1C1C1E)
val SurfaceContainerLowDark = AppleTile3
val SurfaceContainerDark = AppleTile1
val SurfaceContainerHighDark = AppleTile2
val SurfaceContainerHighestDark = Color(0xFF363638)

val OutlineDark = Color(0xFF6E6E73)
val OutlineVariantDark = AppleHairlineDark
val ScrimDark = Color(0xFF000000)

val InverseSurfaceDark = Color(0xFFF5F5F7)
val InverseOnSurfaceDark = AppleInk
val InversePrimaryDark = AppleActionBlue

val WarningContainerDark = Color(0xFF332611)
val OnWarningContainerDark = Color(0xFFFFD280)
