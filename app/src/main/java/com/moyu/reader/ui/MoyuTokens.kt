package com.moyu.reader.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The app's drawing scales.
 *
 * Every card, control and cover used to pick its own corner radius, its own border alpha and its own
 * padding. No single one of those was wrong, but eight radii and five border alphas side by side read
 * as assembled rather than designed. These scales are the whole vocabulary: three radii, five gaps,
 * one stroke. A new component picks from here instead of inventing a value.
 *
 * Radius follows the size of the thing: a big card gets [MoyuRadius.card], anything you press gets
 * [MoyuRadius.control], and an image or a badge gets [MoyuRadius.inset]. When a radius feels wrong,
 * the container is probably the wrong size, not the radius.
 */
internal object MoyuRadius {
    /** Large surfaces: shelf cards, group cards, settings sections, bottom sheets. */
    val card: Dp = 20.dp

    /** Things you press: buttons, segmented highlights, icon actions, text fields, tiles. */
    val control: Dp = 12.dp

    /** Things that sit inside something else: covers, badges, progress bars, inner segments. */
    val inset: Dp = 8.dp
}

/** Gaps, all multiples of 4dp. Nothing in the app is spaced by a value outside this list. */
internal object MoyuSpace {
    /** Between two lines of the same block. */
    val hair: Dp = 4.dp

    /** Between a label and the thing it labels, or between tightly related rows. */
    val tight: Dp = 8.dp

    /** Inside a small card, and between tiles of a dense grid. */
    val snug: Dp = 12.dp

    /** Inside a large card, and between stacked cards. */
    val roomy: Dp = 16.dp

    /** The page margin. Every block's left edge, including section titles, starts here. */
    val gutter: Dp = 20.dp
}

/**
 * The app's one hairline.
 *
 * The paper look is built on an outline rather than a shadow, so the outline has to be the same
 * everywhere: a card, a cover, a segmented control and a text field all draw exactly this. The
 * alphas that used to vary from 0.45 to 0.75 made neighbouring cards look like different materials.
 */
internal val MoyuStroke: BorderStroke
    @Composable @ReadOnlyComposable
    get() = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)

/** The same hairline for a shape drawn with [androidx.compose.foundation.border] or a raw draw. */
internal val MoyuStrokeColor: Color
    @Composable @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.outlineVariant
