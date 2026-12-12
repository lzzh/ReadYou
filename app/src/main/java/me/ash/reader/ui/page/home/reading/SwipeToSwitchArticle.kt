package me.ash.reader.ui.page.home.reading

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import kotlin.math.abs

private const val SWIPE_THRESHOLD_FRACTION = 0.15f

/**
 * Adds horizontal article switching to the reader.
 *
 * Swiping left (drag towards the left edge) opens the next article, swiping right opens the
 * previous article. The gesture is only consumed horizontally, so it coexists with the existing
 * vertical pull-to-load gesture and with vertical scrolling.
 *
 * The action fires on release once the accumulated horizontal drag passes [thresholdFraction] of
 * the screen width (clamped between 72dp and 180dp). Crossing the threshold gives a short haptic
 * tick, so the trigger point is discoverable without visual feedback.
 */
@Composable
fun Modifier.swipeToSwitchArticle(
    enabled: Boolean = true,
    thresholdFraction: Float = SWIPE_THRESHOLD_FRACTION,
    onSwipeToNext: () -> Unit,
    onSwipeToPrevious: () -> Unit,
): Modifier {
    val onNext by rememberUpdatedState(onSwipeToNext)
    val onPrevious by rememberUpdatedState(onSwipeToPrevious)
    val hapticFeedback = LocalHapticFeedback.current
    val thresholdPx =
        with(LocalDensity.current) {
            (LocalWindowInfo.current.containerSize.width * thresholdFraction).coerceIn(
                minimumValue = 72.dp.toPx(),
                maximumValue = 180.dp.toPx(),
            )
        }

    return if (enabled) {
        pointerInput(thresholdPx) {
            var totalDrag = 0f
            var thresholdReached = false

            detectHorizontalDragGestures(
                onDragStart = {
                    totalDrag = 0f
                    thresholdReached = false
                },
                onHorizontalDrag = { _, dragAmount ->
                    totalDrag += dragAmount
                    if (!thresholdReached && abs(totalDrag) >= thresholdPx) {
                        thresholdReached = true
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                },
                onDragEnd = {
                    when {
                        totalDrag <= -thresholdPx -> onNext()
                        totalDrag >= thresholdPx -> onPrevious()
                    }
                    totalDrag = 0f
                    thresholdReached = false
                },
                onDragCancel = {
                    totalDrag = 0f
                    thresholdReached = false
                },
            )
        }
    } else {
        this
    }
}
