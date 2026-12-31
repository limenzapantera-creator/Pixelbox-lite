package com.pixelboxlite

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VideoEditorLogicTest {
    @Test
    fun rectangleMaskCreatesFourCorners() {
        val points = buildMaskShape("Rectángulo", Offset(0.1f, 0.2f), Offset(0.8f, 0.9f))
        assertEquals(4, points.size)
        assertEquals(0.1f, points.first().x, 0.0001f)
        assertEquals(0.2f, points.first().y, 0.0001f)
    }

    @Test
    fun ellipseMaskCreatesSmoothPolygon() {
        val points = buildMaskShape("Elipse", Offset(0.1f, 0.2f), Offset(0.8f, 0.9f))
        assertEquals(48, points.size)
        assertTrue(points.all { it.x in 0.1f..0.8f && it.y in 0.2f..0.9f })
    }

    @Test
    fun resamplerProducesConsistentPointCount() {
        val source = listOf(Offset(0f, 0f), Offset(1f, 0f), Offset(1f, 1f), Offset(0f, 1f))
        val result = resampleMaskPoints(source)
        assertEquals(64, result.size)
        assertEquals(source.first(), result.first())
    }

    @Test
    fun maskKeyframesInterpolateEvenWhenShapesHaveDifferentPointCounts() {
        val start = MaskKeyframe(0L, listOf(Offset(0f, 0f), Offset(1f, 0f), Offset(1f, 1f), Offset(0f, 1f)))
        val end = MaskKeyframe(1000L, listOf(Offset(0.2f, 0f), Offset(1.2f, 0f), Offset(0.7f, 1f)))
        val middle = interpolateMaskKeyframe(500L, listOf(start, end))
        assertEquals(64, middle.size)
        assertEquals(0.1f, middle.first().x, 0.0001f)
    }

    @Test
    fun overlayKeyframesInterpolatePositionOpacityScaleAndRotation() {
        val start = OverlayKeyframe(0L, 0f, 0f, 20f, 0.2f, 0f, 0f, 0.5f, 0.4f, 0f, 0f)
        val end = OverlayKeyframe(1000L, 1f, 1f, 40f, 1f, 1f, 1f, 1f, 1f, 90f, 180f)
        val middle = interpolateOverlayKeyframe(500L, listOf(start, end))
        assertNotNull(middle)
        assertEquals(0.5f, middle!!.textX, 0.0001f)
        assertEquals(30f, middle.textSize, 0.0001f)
        assertEquals(0.6f, middle.textAlpha, 0.0001f)
        assertEquals(0.75f, middle.imageScale, 0.0001f)
        assertEquals(45f, middle.textRotation, 0.0001f)
        assertEquals(90f, middle.imageRotation, 0.0001f)
    }
}
