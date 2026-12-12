package ma7moud3ly.fast.compose.bindings.material3

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import ma7moud3ly.fast.compose.interpreter.Args
import ma7moud3ly.fast.compose.interpreter.Registry

/**
 * Theme builders: `lightColorScheme`, `darkColorScheme`, `ColorScheme.copy`, `Typography` and `Shapes`. Values that are not passed keep
 * their Material defaults.
 */
internal fun Registry.themes() {
    type<ColorScheme>("ColorScheme")
    type<Typography>("Typography")
    type<Shapes>("Shapes")
    function("lightColorScheme(" + SCHEME_BUILDER_PARAMS + ")") { a -> a.colorScheme(lightColorScheme()) }
    function("darkColorScheme(" + SCHEME_BUILDER_PARAMS + ")") { a -> a.colorScheme(darkColorScheme()) }
    member<ColorScheme>("copy(" + SCHEME_COPY_PARAMS + ")") { scheme, a -> a.colorScheme(scheme) }
    function(
        "Typography(displayLarge, displayMedium, displaySmall, headlineLarge, headlineMedium, headlineSmall, " +
            "titleLarge, titleMedium, titleSmall, bodyLarge, bodyMedium, bodySmall, labelLarge, labelMedium, " +
            "labelSmall, displayLargeEmphasized, displayMediumEmphasized, displaySmallEmphasized, headlineLargeEmphasized, headlineMediumEmphasized, " +
            "headlineSmallEmphasized, titleLargeEmphasized, titleMediumEmphasized, titleSmallEmphasized, bodyLargeEmphasized, " +
            "bodyMediumEmphasized, bodySmallEmphasized, labelLargeEmphasized, labelMediumEmphasized, labelSmallEmphasized)",
    ) { a -> a.typography(Typography()) }
    function("Shapes(extraSmall, small, medium, large, extraLarge, largeIncreased, extraLargeIncreased, extraExtraLarge)") { a -> a.shapes(Shapes()) }
}

/** Parameters of `lightColorScheme` and `darkColorScheme`, in Material's order. */
private const val SCHEME_BUILDER_PARAMS =
    "primary, onPrimary, primaryContainer, onPrimaryContainer, inversePrimary, secondary, onSecondary, " +
        "secondaryContainer, onSecondaryContainer, tertiary, onTertiary, tertiaryContainer, onTertiaryContainer, " +
        "background, onBackground, surface, onSurface, surfaceVariant, onSurfaceVariant, surfaceTint, inverseSurface, " +
        "inverseOnSurface, error, onError, errorContainer, onErrorContainer, outline, outlineVariant, scrim, " +
        "surfaceBright, surfaceContainer, surfaceContainerHigh, surfaceContainerHighest, surfaceContainerLow, " +
        "surfaceContainerLowest, surfaceDim, " +
        "primaryFixed, primaryFixedDim, onPrimaryFixed, onPrimaryFixedVariant, secondaryFixed, secondaryFixedDim, " +
        "onSecondaryFixed, onSecondaryFixedVariant, tertiaryFixed, tertiaryFixedDim, onTertiaryFixed, " +
        "onTertiaryFixedVariant"

/** Parameters of `ColorScheme.copy`, in Material's order: `surfaceDim` comes before the containers. */
private const val SCHEME_COPY_PARAMS =
    "primary, onPrimary, primaryContainer, onPrimaryContainer, inversePrimary, secondary, onSecondary, " +
        "secondaryContainer, onSecondaryContainer, tertiary, onTertiary, tertiaryContainer, onTertiaryContainer, " +
        "background, onBackground, surface, onSurface, surfaceVariant, onSurfaceVariant, surfaceTint, inverseSurface, " +
        "inverseOnSurface, error, onError, errorContainer, onErrorContainer, outline, outlineVariant, scrim, " +
        "surfaceBright, surfaceDim, surfaceContainer, surfaceContainerHigh, surfaceContainerHighest, " +
        "surfaceContainerLow, surfaceContainerLowest, " +
        "primaryFixed, primaryFixedDim, onPrimaryFixed, onPrimaryFixedVariant, secondaryFixed, secondaryFixedDim, " +
        "onSecondaryFixed, onSecondaryFixedVariant, tertiaryFixed, tertiaryFixedDim, onTertiaryFixed, " +
        "onTertiaryFixedVariant"

private fun Args.colorScheme(base: ColorScheme): ColorScheme = base.copy(
        primary = color("primary", base.primary),
        onPrimary = color("onPrimary", base.onPrimary),
        primaryContainer = color("primaryContainer", base.primaryContainer),
        onPrimaryContainer = color("onPrimaryContainer", base.onPrimaryContainer),
        inversePrimary = color("inversePrimary", base.inversePrimary),
        secondary = color("secondary", base.secondary),
        onSecondary = color("onSecondary", base.onSecondary),
        secondaryContainer = color("secondaryContainer", base.secondaryContainer),
        onSecondaryContainer = color("onSecondaryContainer", base.onSecondaryContainer),
        tertiary = color("tertiary", base.tertiary),
        onTertiary = color("onTertiary", base.onTertiary),
        tertiaryContainer = color("tertiaryContainer", base.tertiaryContainer),
        onTertiaryContainer = color("onTertiaryContainer", base.onTertiaryContainer),
        background = color("background", base.background),
        onBackground = color("onBackground", base.onBackground),
        surface = color("surface", base.surface),
        onSurface = color("onSurface", base.onSurface),
        surfaceVariant = color("surfaceVariant", base.surfaceVariant),
        onSurfaceVariant = color("onSurfaceVariant", base.onSurfaceVariant),
        surfaceTint = color("surfaceTint", base.surfaceTint),
        inverseSurface = color("inverseSurface", base.inverseSurface),
        inverseOnSurface = color("inverseOnSurface", base.inverseOnSurface),
        error = color("error", base.error),
        onError = color("onError", base.onError),
        errorContainer = color("errorContainer", base.errorContainer),
        onErrorContainer = color("onErrorContainer", base.onErrorContainer),
        outline = color("outline", base.outline),
        outlineVariant = color("outlineVariant", base.outlineVariant),
        scrim = color("scrim", base.scrim),
        surfaceBright = color("surfaceBright", base.surfaceBright),
        surfaceContainer = color("surfaceContainer", base.surfaceContainer),
        surfaceContainerHigh = color("surfaceContainerHigh", base.surfaceContainerHigh),
        surfaceContainerHighest = color("surfaceContainerHighest", base.surfaceContainerHighest),
        surfaceContainerLow = color("surfaceContainerLow", base.surfaceContainerLow),
        surfaceContainerLowest = color("surfaceContainerLowest", base.surfaceContainerLowest),
        surfaceDim = color("surfaceDim", base.surfaceDim),
        primaryFixed = color("primaryFixed", base.primaryFixed),
        primaryFixedDim = color("primaryFixedDim", base.primaryFixedDim),
        onPrimaryFixed = color("onPrimaryFixed", base.onPrimaryFixed),
        onPrimaryFixedVariant = color("onPrimaryFixedVariant", base.onPrimaryFixedVariant),
        secondaryFixed = color("secondaryFixed", base.secondaryFixed),
        secondaryFixedDim = color("secondaryFixedDim", base.secondaryFixedDim),
        onSecondaryFixed = color("onSecondaryFixed", base.onSecondaryFixed),
        onSecondaryFixedVariant = color("onSecondaryFixedVariant", base.onSecondaryFixedVariant),
        tertiaryFixed = color("tertiaryFixed", base.tertiaryFixed),
        tertiaryFixedDim = color("tertiaryFixedDim", base.tertiaryFixedDim),
        onTertiaryFixed = color("onTertiaryFixed", base.onTertiaryFixed),
        onTertiaryFixedVariant = color("onTertiaryFixedVariant", base.onTertiaryFixedVariant),
)

private fun Args.typography(base: Typography): Typography = base.copy(
        displayLarge = typed("displayLarge", base.displayLarge),
        displayMedium = typed("displayMedium", base.displayMedium),
        displaySmall = typed("displaySmall", base.displaySmall),
        headlineLarge = typed("headlineLarge", base.headlineLarge),
        headlineMedium = typed("headlineMedium", base.headlineMedium),
        headlineSmall = typed("headlineSmall", base.headlineSmall),
        titleLarge = typed("titleLarge", base.titleLarge),
        titleMedium = typed("titleMedium", base.titleMedium),
        titleSmall = typed("titleSmall", base.titleSmall),
        bodyLarge = typed("bodyLarge", base.bodyLarge),
        bodyMedium = typed("bodyMedium", base.bodyMedium),
        bodySmall = typed("bodySmall", base.bodySmall),
        labelLarge = typed("labelLarge", base.labelLarge),
        labelMedium = typed("labelMedium", base.labelMedium),
        labelSmall = typed("labelSmall", base.labelSmall),
        displayLargeEmphasized = typed("displayLargeEmphasized", base.displayLargeEmphasized),
        displayMediumEmphasized = typed("displayMediumEmphasized", base.displayMediumEmphasized),
        displaySmallEmphasized = typed("displaySmallEmphasized", base.displaySmallEmphasized),
        headlineLargeEmphasized = typed("headlineLargeEmphasized", base.headlineLargeEmphasized),
        headlineMediumEmphasized = typed("headlineMediumEmphasized", base.headlineMediumEmphasized),
        headlineSmallEmphasized = typed("headlineSmallEmphasized", base.headlineSmallEmphasized),
        titleLargeEmphasized = typed("titleLargeEmphasized", base.titleLargeEmphasized),
        titleMediumEmphasized = typed("titleMediumEmphasized", base.titleMediumEmphasized),
        titleSmallEmphasized = typed("titleSmallEmphasized", base.titleSmallEmphasized),
        bodyLargeEmphasized = typed("bodyLargeEmphasized", base.bodyLargeEmphasized),
        bodyMediumEmphasized = typed("bodyMediumEmphasized", base.bodyMediumEmphasized),
        bodySmallEmphasized = typed("bodySmallEmphasized", base.bodySmallEmphasized),
        labelLargeEmphasized = typed("labelLargeEmphasized", base.labelLargeEmphasized),
        labelMediumEmphasized = typed("labelMediumEmphasized", base.labelMediumEmphasized),
        labelSmallEmphasized = typed("labelSmallEmphasized", base.labelSmallEmphasized),
)

private fun Args.shapes(base: Shapes): Shapes = base.copy(
        extraSmall = typed<CornerBasedShape>("extraSmall", base.extraSmall),
        small = typed<CornerBasedShape>("small", base.small),
        medium = typed<CornerBasedShape>("medium", base.medium),
        large = typed<CornerBasedShape>("large", base.large),
        extraLarge = typed<CornerBasedShape>("extraLarge", base.extraLarge),
        largeIncreased = typed<CornerBasedShape>("largeIncreased", base.largeIncreased),
        extraLargeIncreased = typed<CornerBasedShape>("extraLargeIncreased", base.extraLargeIncreased),
        extraExtraLarge = typed<CornerBasedShape>("extraExtraLarge", base.extraExtraLarge),
)
