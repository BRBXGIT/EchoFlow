package com.brbx.design_system.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.DurationBasedAnimationSpec
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

internal val LocalMotion = staticCompositionLocalOf<EchoFlowMotion> { DefaultMotion() }

@Immutable
interface EchoFlowMotion : MotionScheme {

    // ==========================================
    // SPATIAL (Geometry: Size, Offset, Scale)
    // ==========================================

    /**
     * - Used for large spatial transitions (e.g., bottom sheets).
     * - Features a smooth start and a confident, almost bounce-free completion.
     */
    fun <T> slowSpatialSpec(visibilityThreshold: T? = null): SpringSpec<T>

    /**
     * - The default spatial animation for standard UI element resizing (e.g., expanding cards, dropdowns).
     * - Features a very subtle, organic micro-bounce at the end.
     */
    fun <T> mediumSpatialSpec(visibilityThreshold: T? = null): SpringSpec<T>

    /**
     * - Fast and crisp spatial animation for small elements (e.g., switches, small icons).
     */
    fun <T> fastSpatialSpec(visibilityThreshold: T? = null): SpringSpec<T>

    // ==========================================
    // EFFECTS (Accents, Notifications, Feedback)
    // ==========================================

    /**
     * - Playful animation with a noticeable bounce.
     * - Use for positive reinforcement (e.g., likes, badges, success states).
     */
    fun <T> bouncyEffectSpec(visibilityThreshold: T? = null): SpringSpec<T>

    /**
     * - Crisp and rigid animation.
     * - Best suited for sharp, immediate feedback (e.g., tooltips, error states).
     */
    fun <T> snappyEffectSpec(visibilityThreshold: T? = null): SpringSpec<T>

    /**
     * - Smooth, completely bounce-free animation.
     * - Used for gentle background shifts or skeleton loading appearances.
     */
    fun <T> softEffectSpec(visibilityThreshold: T? = null): SpringSpec<T>

    // ==========================================
    // STRUCTURAL (Lists, Enter/Exit)
    // ==========================================

    /**
     * - Animation for incoming content. Designed to attract attention without being disruptive.
     */
    fun <T> enterStructuralSpec(visibilityThreshold: T? = null): SpringSpec<T>

    /**
     * - Animation for outgoing content.
     * - Fast and with little bounce to free up the UI space immediately.
     */
    fun <T> exitStructuralSpec(visibilityThreshold: T? = null): SpringSpec<T>

    /**
     * - Specifically tuned for staggered list item appearances and cascading layouts.
     */
    fun <T> listChoreographySpec(visibilityThreshold: T? = null): SpringSpec<T>

    // ==========================================
    // GESTURES (Touch interactions)
    // ==========================================

    /**
     * - Immediate, sticky reaction to a touch-down event (e.g., pressing a button or card).
     */
    fun <T> pressGestureSpec(visibilityThreshold: T? = null): SpringSpec<T>

    /**
     * - Inertial settling animation after a gesture ends (e.g., swipe-to-dismiss release).
     */
    fun <T> settleGestureSpec(visibilityThreshold: T? = null): SpringSpec<T>

    // ==========================================
    // NON-SPATIAL (Alpha, Color)
    // ==========================================

    /**
     * - An exceptionally slow, duration-based animation specification for non-spatial properties.
     * - Ideal for almost imperceptible ambient changes, long-running atmospheric background shifts,
     *   or dramatic, thematic transitions where the change should feel extremely gradual.
     */
    fun <T> nonSpatialExtraSlowSpec(delay: Long = 0L): DurationBasedAnimationSpec<T>

    /**
     * - A slow, duration-based animation specification for non-spatial properties like alpha or color.
     * - Ideal for broad, ambient transitions such as full-screen crossfades, large background color shifts,
     *   or gradual state changes that shouldn't feel jarring.
     */
    fun <T> nonSpatialSlowSpec(delay: Long = 0L): DurationBasedAnimationSpec<T>

    /**
     * - The standard, medium-speed duration-based animation specification for non-spatial properties.
     * - Best suited for everyday color transitions (e.g., button hover, press, or focus states) and standard
     *   component opacity crossfades.
     */
    fun <T> nonSpatialMediumSpec(delay: Long = 0L): DurationBasedAnimationSpec<T>

    /**
     * - A fast, duration-based animation specification for non-spatial properties.
     * - Used for immediate, highly responsive visual feedback such as quick alpha toggles, rapid
     *   highlight pulses, or instantaneous color snaps.
     */
    fun <T> nonSpatialFastSpec(delay: Long = 0L): DurationBasedAnimationSpec<T>

    /**
     * - An exceptionally fast, almost instantaneous duration-based animation specification.
     * - Best suited for micro-interactions or immediate state toggles where a hard cut is slightly
     *   too jarring, but a standard fast transition feels sluggish.
     */
    fun <T> nonSpatialExtraFastSpec(delay: Long = 0L): DurationBasedAnimationSpec<T>
}

@Immutable
internal class DefaultMotion : EchoFlowMotion {

    // =========================================================================
    // MATERIAL 3 OVERRIDES
    // =========================================================================

    override fun <T> defaultSpatialSpec(): SpringSpec<T> = mediumSpatialSpec()
    override fun <T> fastSpatialSpec(): SpringSpec<T> = fastSpatialSpec(null)
    override fun <T> slowSpatialSpec(): SpringSpec<T> = slowSpatialSpec(null)

    override fun <T> defaultEffectsSpec(): SpringSpec<T> = softEffectSpec()
    override fun <T> fastEffectsSpec(): SpringSpec<T> = snappyEffectSpec()
    override fun <T> slowEffectsSpec(): SpringSpec<T> = bouncyEffectSpec()

    // =========================================================================
    // CUSTOM SPECIFICATIONS
    // =========================================================================

    // --- Spatial ---
    override fun <T> slowSpatialSpec(visibilityThreshold: T?): SpringSpec<T> = spring(
        dampingRatio = MotionTokens.Damping.Subtle,
        stiffness = MotionTokens.Stiffness.VeryLow,
        visibilityThreshold = visibilityThreshold,
    )

    override fun <T> mediumSpatialSpec(visibilityThreshold: T?): SpringSpec<T> = spring(
        dampingRatio = MotionTokens.Damping.Organic,
        stiffness = MotionTokens.Stiffness.MediumLow,
        visibilityThreshold = visibilityThreshold,
    )

    override fun <T> fastSpatialSpec(visibilityThreshold: T?): SpringSpec<T> = spring(
        dampingRatio = MotionTokens.Damping.MediumBouncy,
        stiffness = MotionTokens.Stiffness.High,
        visibilityThreshold = visibilityThreshold,
    )

    // --- Effects ---
    override fun <T> bouncyEffectSpec(visibilityThreshold: T?): SpringSpec<T> = spring(
        dampingRatio = MotionTokens.Damping.HighBouncy,
        stiffness = MotionTokens.Stiffness.Medium,
        visibilityThreshold = visibilityThreshold,
    )

    override fun <T> snappyEffectSpec(visibilityThreshold: T?): SpringSpec<T> = spring(
        dampingRatio = MotionTokens.Damping.Sticky,
        stiffness = MotionTokens.Stiffness.High,
        visibilityThreshold = visibilityThreshold,
    )

    override fun <T> softEffectSpec(visibilityThreshold: T?): SpringSpec<T> = spring(
        dampingRatio = MotionTokens.Damping.NoBounce,
        stiffness = MotionTokens.Stiffness.Low,
        visibilityThreshold = visibilityThreshold,
    )

    // --- Structural ---
    override fun <T> enterStructuralSpec(visibilityThreshold: T?): SpringSpec<T> = spring(
        dampingRatio = MotionTokens.Damping.Organic,
        stiffness = MotionTokens.Stiffness.Medium,
        visibilityThreshold = visibilityThreshold,
    )

    override fun <T> exitStructuralSpec(visibilityThreshold: T?): SpringSpec<T> = spring(
        dampingRatio = MotionTokens.Damping.NoBounce,
        stiffness = MotionTokens.Stiffness.VeryHigh,
        visibilityThreshold = visibilityThreshold,
    )

    override fun <T> listChoreographySpec(visibilityThreshold: T?): SpringSpec<T> = spring(
        dampingRatio = MotionTokens.Damping.Organic,
        stiffness = MotionTokens.Stiffness.Low,
        visibilityThreshold = visibilityThreshold,
    )

    // --- Gestures ---
    override fun <T> pressGestureSpec(visibilityThreshold: T?): SpringSpec<T> = spring(
        dampingRatio = MotionTokens.Damping.Rigid,
        stiffness = MotionTokens.Stiffness.VeryHigh,
        visibilityThreshold = visibilityThreshold,
    )

    override fun <T> settleGestureSpec(visibilityThreshold: T?): SpringSpec<T> = spring(
        dampingRatio = MotionTokens.Damping.SlightBouncy,
        stiffness = MotionTokens.Stiffness.MediumHigh,
        visibilityThreshold = visibilityThreshold,
    )

    // --- Non-Spatial ---
    override fun <T> nonSpatialExtraFastSpec(delay: Long): DurationBasedAnimationSpec<T> =
        tween(
            durationMillis = MotionTokens.NonSpatial.DurationExtraFastMillis,
            delayMillis = delay.toInt(),
            easing = MotionTokens.NonSpatial.EasingExtraFast,
        )

    override fun <T> nonSpatialFastSpec(delay: Long): DurationBasedAnimationSpec<T> = tween(
        durationMillis = MotionTokens.NonSpatial.DurationFastMillis,
        delayMillis = delay.toInt(),
        easing = MotionTokens.NonSpatial.EasingFast,
    )

    override fun <T> nonSpatialMediumSpec(delay: Long): DurationBasedAnimationSpec<T> = tween(
        durationMillis = MotionTokens.NonSpatial.DurationMediumMillis,
        delayMillis = delay.toInt(),
        easing = MotionTokens.NonSpatial.EasingMedium,
    )

    override fun <T> nonSpatialSlowSpec(delay: Long): DurationBasedAnimationSpec<T> = tween(
        durationMillis = MotionTokens.NonSpatial.DurationSlowMillis,
        delayMillis = delay.toInt(),
        easing = MotionTokens.NonSpatial.EasingSlow,
    )

    override fun <T> nonSpatialExtraSlowSpec(delay: Long): DurationBasedAnimationSpec<T> =
        tween(
            durationMillis = MotionTokens.NonSpatial.DurationExtraSlowMillis,
            delayMillis = delay.toInt(),
            easing = MotionTokens.NonSpatial.EasingExtraSlow,
        )
}

private object MotionTokens {

    /**
     * Calibrated for Material 3 Expressive physics.
     * Lower values create weight and smoothness; higher values create crisp immediacy.
     */
    object Stiffness {
        const val VeryLow = 300f     // Large sheets, full-screen transitions
        const val Low = 380f         // Cascading lists, ambient soft effects
        const val MediumLow = 500f   // Standard cards, dropdowns (M3 Expressive sweet spot)
        const val Medium = 650f      // Structural enter, playful badges/likes
        const val MediumHigh = 900f  // Gesture release & inertial settling
        const val High = 1400f       // Small toggles, switches, tooltips
        const val VeryHigh = 1800f   // Touch-down press, fast structural exit
    }

    /**
     * Ordered strictly from most bouncy (lowest value) to bounce-free (1.0f).
     */
    object Damping {
        const val HighBouncy = 0.48f               // Noticeable, joyful bounce without jitter
        const val MediumBouncy = 0.62f             // Crisp M3 Expressive bounce for small controls
        const val SlightBouncy = 0.70f             // Elastic inertial settle after swipe/fling
        const val Organic = 0.78f                  // Subtle, natural micro-bounce at rest
        const val Subtle = 0.84f                   // Confident finish with minimal overshoot
        const val Rigid = 0.90f                    // Crisp, controlled snap for tooltips/errors
        const val Sticky = 0.95f                   // Immediate finger-tracking press feel
        const val NoBounce = Spring.DampingRatioNoBouncy // 1.0f - Smooth, zero overshoot
    }

    object NonSpatial {
        const val DurationExtraFastMillis = 75
        const val DurationFastMillis = 150
        const val DurationMediumMillis = 220
        const val DurationSlowMillis = 450
        const val DurationExtraSlowMillis = 800

        // Material 3 standard & decelerate curves for non-spatial transitions
        private val M3StandardEasing: Easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
        private val M3DecelerateEasing: Easing = CubicBezierEasing(0.0f, 0.0f, 0.0f, 1.0f)
        private val M3GentleEasing: Easing = CubicBezierEasing(0.3f, 0.0f, 0.2f, 1.0f)

        val EasingExtraFast: Easing = LinearEasing
        val EasingFast: Easing = M3DecelerateEasing
        val EasingMedium: Easing = M3StandardEasing
        val EasingSlow: Easing = M3GentleEasing
        val EasingExtraSlow: Easing = LinearEasing
    }
}