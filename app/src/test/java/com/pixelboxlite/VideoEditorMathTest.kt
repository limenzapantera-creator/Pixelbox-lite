package com.pixelboxlite

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class VideoEditorMathTest {
    @Test
    fun resampleMaskPointsReturnsRequestedPointCount() {
        val points = listOf(Offset(0f, 0f), Offset(1f, 0f), Offset(1f, 1f), Offset(0f, 1f))
        val result = resampleMaskPoints(points, 32)
        assertEquals(32, result.size)
        assertEquals(points.first().x, result.first().x, 0.0001f)
        assertEquals(points.first().y, result.first().y, 0.0001f)
    }

    @Test
    fun resampleMaskPointsKeepsShortPathsUnchanged() {
        val points = listOf(Offset(2f, 3f))
        assertEquals(points, resampleMaskPoints(points, 64))
    }

    @Test
    fun overlayKeyframesInterpolateBetweenValues() {
        val first = OverlayKeyframe(0L, 0f, 0f, 20f, 0f, 0f, 0f, 1f, 0f)
        val second = OverlayKeyframe(1000L, 1f, 1f, 40f, 1f, 1f, 1f, 2f, 1f)
        val result = interpolateOverlayKeyframe(500L, listOf(first, second))
        assertNotNull(result)
        assertEquals(0.5f, result!!.textX, 0.0001f)
        assertEquals(30f, result.textSize, 0.0001f)
        assertEquals(0.5f, result.imageAlpha, 0.0001f)
    }

    @Test
    fun overlayKeyframeBeforeFirstUsesFirstKeyframe() {
        val first = OverlayKeyframe(500L, 0.4f, -0.2f, 30f, 1f, 0.6f, 0.7f, 0.5f, 1f)
        val result = interpolateOverlayKeyframe(0L, listOf(first))
        assertNotNull(result)
        assertEquals(first.textX, result!!.textX, 0.0001f)
        assertEquals(first.imageScale, result.imageScale, 0.0001f)
    }
}