package ma7moud3ly.fast.compose.bindings.material3

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.ScrollIndicatorState
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.NonInteractiveScrollbarDefaults
import androidx.compose.material3.SearchBarScrollState
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TimePickerDialogDefaults
import androidx.compose.material3.VibrantTimePickerDialog
import androidx.compose.material3.nonInteractiveScrollbar
import androidx.compose.material3.rememberSearchBarScrollState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.window.DialogProperties
import ma7moud3ly.fast.compose.interpreter.Registry

/**
 * Material 3 1.13 extras: `rememberSearchBarScrollState`, `TimePickerDialog` and `VibrantTimePickerDialog`,
 * and `Modifier.nonInteractiveScrollbar` with a scrollable state's `scrollIndicatorState`.
 */
internal fun Registry.material313Extras() {
    type<SearchBarScrollState>("SearchBarScrollState")
    composable("rememberSearchBarScrollState(initialScrollOffsetLimit, initialScrollOffset, initialContentOffset)") { a ->
        rememberSearchBarScrollState(
            initialScrollOffsetLimit = a.float("initialScrollOffsetLimit", -Float.MAX_VALUE),
            initialScrollOffset = a.float("initialScrollOffset", 0f),
            initialContentOffset = a.float("initialContentOffset", 0f),
        )
    }
    properties<SearchBarScrollState>(
        "scrollOffsetLimit" to { it.scrollOffsetLimit },
        "scrollOffset" to { it.scrollOffset },
        "contentOffset" to { it.contentOffset },
    )

    composable(
        "TimePickerDialog(onDismissRequest, confirmButton, title, modifier, properties, modeToggleButton, dismissButton, " +
            "shape, containerColor, content)",
    ) { a ->
        TimePickerDialog(
            onDismissRequest = a.action("onDismissRequest"),
            confirmButton = a.content("confirmButton"),
            title = a.content("title"),
            modifier = a.modifier(),
            properties = a.typed("properties", DialogProperties(usePlatformDefaultWidth = false)),
            modeToggleButton = a.contentOrNull("modeToggleButton"),
            dismissButton = a.contentOrNull("dismissButton"),
            shape = a.typed<Shape>("shape", TimePickerDialogDefaults.shape),
            containerColor = a.color("containerColor", TimePickerDialogDefaults.containerColor),
            content = a.scopedContent(),
        )
    }
    composable(
        "VibrantTimePickerDialog(onDismissRequest, confirmButton, modifier, properties, modeToggleButton, dismissButton, " +
            "shape, containerColor, content)",
    ) { a ->
        VibrantTimePickerDialog(
            onDismissRequest = a.action("onDismissRequest"),
            confirmButton = a.content("confirmButton"),
            modifier = a.modifier(),
            properties = a.typed("properties", DialogProperties(usePlatformDefaultWidth = false)),
            modeToggleButton = a.contentOrNull("modeToggleButton"),
            dismissButton = a.contentOrNull("dismissButton"),
            shape = a.typed<Shape>("shape", TimePickerDialogDefaults.vibrantShape),
            containerColor = a.color("containerColor", TimePickerDialogDefaults.vibrantContainerColor),
            content = a.scopedContent(),
        )
    }

    type<ScrollIndicatorState>("ScrollIndicatorState")
    properties<ScrollableState>("scrollIndicatorState" to { it.scrollIndicatorState })
    composableMember<Modifier>(
        "nonInteractiveScrollbar(state, orientation, thumbColor, trackColor, thickness, thumbMinLength, " +
            "thumbMaxLengthFraction, isFadeEnabled, fadeDurationMillis, fadeDelayMillis, mainAxisTrackInset, crossAxisTrackInset)",
    ) { m, a ->
        val state = a.typedOrNull<ScrollIndicatorState>("state")
        if (state == null) {
            m
        } else {
            m.nonInteractiveScrollbar(
                state = state,
                orientation = a.typed("orientation", Orientation.Vertical),
                thumbColor = a.color("thumbColor", NonInteractiveScrollbarDefaults.thumbColor),
                trackColor = a.color("trackColor", Color.Transparent),
                thickness = a.dp("thickness", NonInteractiveScrollbarDefaults.Thickness),
                thumbMinLength = a.dp("thumbMinLength", NonInteractiveScrollbarDefaults.ThumbMinLength),
                thumbMaxLengthFraction = a.float("thumbMaxLengthFraction", NonInteractiveScrollbarDefaults.ThumbMaxLengthFraction),
                isFadeEnabled = a.boolean("isFadeEnabled", true),
                fadeDurationMillis = a.int("fadeDurationMillis", NonInteractiveScrollbarDefaults.ThumbFadeDurationMillis),
                fadeDelayMillis = a.int("fadeDelayMillis", NonInteractiveScrollbarDefaults.ThumbFadeDelayMillis),
                mainAxisTrackInset = a.dp("mainAxisTrackInset", NonInteractiveScrollbarDefaults.MainAxisTrackInset),
                crossAxisTrackInset = a.dp("crossAxisTrackInset", NonInteractiveScrollbarDefaults.CrossAxisTrackInset),
            )
        }
    }

}
