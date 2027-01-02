package com.pixelboxlite

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class AudioEngineTest {
    private fun sampleAudio() = PcmAudio(8_000, 1, shortArrayOf(1, 2, 3, 4, 5, 6, 7, 8))

    @Test fun trimsUsingSecondsAndKeepsTheChosenRange() {
        val trimmed = AudioEngine.trim(sampleAudio(), 0.00025, 0.00075)
        assertArrayEquals(shortArrayOf(3, 4, 5, 6), trimmed.samples)
    }

    @Test fun splitsIntoTwoNonEmptyParts() {
        val (first, second) = AudioEngine.split(sampleAudio(), 0.0005)
        assertArrayEquals(shortArrayOf(1, 2, 3, 4), first.samples)
        assertArrayEquals(shortArrayOf(5, 6, 7, 8), second.samples)
    }

    @Test fun reversesFramesWithoutSwappingStereoChannels() {
        val stereo = PcmAudio(8_000, 2, shortArrayOf(1, 10, 2, 20, 3, 30))
        assertArrayEquals(shortArrayOf(3, 30, 2, 20, 1, 10), AudioEngine.reverse(stereo).samples)
    }

    @Test fun gainClipsInsteadOfOverflowing() {
        val gained = AudioEngine.gain(PcmAudio(8_000, 1, shortArrayOf(20_000, -20_000)), 2.0)
        assertArrayEquals(shortArrayOf(Short.MAX_VALUE, Short.MIN_VALUE), gained.samples)
    }

    @Test fun fadeInStartsAtSilenceAndRaisesTheNextFrame() {
        val faded = AudioEngine.fade(PcmAudio(8_000, 1, shortArrayOf(100, 100, 100)), 0.00025, true)
        assertArrayEquals(shortArrayOf(0, 50, 100), faded.samples)
    }

    @Test fun joinsTracksAfterConvertingRateAndChannels() {
        val first = PcmAudio(8_000, 1, shortArrayOf(100, 200))
        val second = PcmAudio(16_000, 2, shortArrayOf(1_000, 3_000, 2_000, 4_000, 3_000, 5_000, 4_000, 6_000))
        val joined = AudioEngine.join(first, second)
        assertEquals(8_000, joined.sampleRate)
        assertEquals(1, joined.channels)
        assertArrayEquals(shortArrayOf(100, 200, 2_000, 4_000), joined.samples)
    }

    @Test fun normalizesQuietAudioWithoutApplyingTheGainSliderLimit() {
        val quiet = PcmAudio(8_000, 1, shortArrayOf(10, -20, 5))
        val normalized = AudioEngine.normalize(quiet)
        org.junit.Assert.assertTrue("La muestra negativa debe normalizarse cerca del pico objetivo", normalized.samples[1] < -30_000)
        assertEquals(0.98, normalized.samples.maxOf { kotlin.math.abs(it.toInt()) } / 32767.0, 0.001)
    }

    @Test fun mixesTracksAndClipsTheCombinedSignal() {
        val first = PcmAudio(8_000, 1, shortArrayOf(20_000, 1_000, -20_000))
        val second = PcmAudio(8_000, 1, shortArrayOf(20_000, 2_000))
        assertArrayEquals(
            shortArrayOf(Short.MAX_VALUE, 3_000, -20_000),
            AudioEngine.mix(first, second).samples
        )
    }

    @Test fun lowPassReducesAHighAmplitudeTransientOverTime() {
        val filtered = AudioEngine.lowPass(PcmAudio(8_000, 1, shortArrayOf(10_000, 0, 0)), 200.0)
        org.junit.Assert.assertTrue(filtered.samples[0] in 0..10_000)
        org.junit.Assert.assertTrue(filtered.samples[1] in 0..filtered.samples[0])
        org.junit.Assert.assertTrue(filtered.samples[2] in 0..filtered.samples[1])
    }

    @Test fun highPassRejectsAConstantSignalAfterItsInitialTransient() {
        val filtered = AudioEngine.highPass(PcmAudio(8_000, 1, shortArrayOf(1_000, 1_000, 1_000, 1_000)), 200.0)
        org.junit.Assert.assertTrue(kotlin.math.abs(filtered.samples.last().toInt()) < kotlin.math.abs(filtered.samples.first().toInt()))
    }

    @Test fun echoAddsAQuietDelayedCopy() {
        val echoed = AudioEngine.echo(PcmAudio(8_000, 1, shortArrayOf(10_000, 0, 0)), 0.000125, 0.5)
        assertArrayEquals(shortArrayOf(10_000, 5_000, 2_500), echoed.samples)
    }
}
