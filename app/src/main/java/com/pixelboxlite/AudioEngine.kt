package com.pixelboxlite

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

internal data class PcmAudio(
    val sampleRate: Int,
    val channels: Int,
    val samples: ShortArray
) {
    init {
        require(sampleRate in 8_000..192_000) { "Frecuencia de muestreo no compatible" }
        require(channels in 1..2) { "Solo se admiten archivos mono o estéreo" }
        require(samples.isNotEmpty() && samples.size % channels == 0) { "Audio vacío o incompleto" }
    }

    val frameCount: Int get() = samples.size / channels
    val durationSeconds: Double get() = frameCount.toDouble() / sampleRate
}

internal object AudioEngine {
    fun trim(audio: PcmAudio, startSeconds: Double, endSeconds: Double): PcmAudio {
        require(startSeconds.isFinite() && endSeconds.isFinite())
        val start = (startSeconds.coerceIn(0.0, audio.durationSeconds) * audio.sampleRate)
            .toInt().coerceIn(0, audio.frameCount)
        val end = (endSeconds.coerceIn(0.0, audio.durationSeconds) * audio.sampleRate)
            .toInt().coerceIn(0, audio.frameCount)
        require(end > start) { "El final debe estar después del inicio" }
        return PcmAudio(audio.sampleRate, audio.channels,
            audio.samples.copyOfRange(start * audio.channels, end * audio.channels))
    }

    fun split(audio: PcmAudio, atSeconds: Double): Pair<PcmAudio, PcmAudio> {
        val point = (atSeconds.coerceIn(0.0, audio.durationSeconds) * audio.sampleRate)
            .toInt().coerceIn(1, audio.frameCount - 1)
        val samplePoint = point * audio.channels
        return PcmAudio(audio.sampleRate, audio.channels, audio.samples.copyOfRange(0, samplePoint)) to
            PcmAudio(audio.sampleRate, audio.channels, audio.samples.copyOfRange(samplePoint, audio.samples.size))
    }

    fun join(first: PcmAudio, second: PcmAudio): PcmAudio {
        val normalized = convertFormat(second, first.sampleRate, first.channels)
        val totalSamples = first.samples.size.toLong() + normalized.samples.size.toLong()
        require(totalSamples * 2L <= 24L * 1024L * 1024L) { "La unión supera el límite de memoria del editor." }
        val joined = ShortArray(totalSamples.toInt())
        first.samples.copyInto(joined)
        normalized.samples.copyInto(joined, first.samples.size)
        return PcmAudio(first.sampleRate, first.channels, joined)
    }

    fun mix(first: PcmAudio, second: PcmAudio, secondGain: Double = 1.0): PcmAudio {
        require(secondGain.isFinite() && secondGain in 0.0..3.0)
        val normalized = convertFormat(second, first.sampleRate, first.channels)
        val frames = max(first.frameCount, normalized.frameCount)
        require(frames.toLong() * first.channels * 2L <= 24L * 1024L * 1024L) {
            "La mezcla supera el límite de memoria del editor."
        }
        val output = ShortArray(frames * first.channels)
        for (index in output.indices) {
            val a = if (index < first.samples.size) first.samples[index].toDouble() else 0.0
            val b = if (index < normalized.samples.size) normalized.samples[index] * secondGain else 0.0
            output[index] = (a + b).roundToInt().coerceIn(-32768, 32767).toShort()
        }
        return PcmAudio(first.sampleRate, first.channels, output)
    }

    fun lowPass(audio: PcmAudio, cutoffHz: Double): PcmAudio {
        require(cutoffHz.isFinite() && cutoffHz in 20.0..(audio.sampleRate / 2.0))
        val alpha = 1.0 - kotlin.math.exp(-2.0 * Math.PI * cutoffHz / audio.sampleRate)
        val previous = DoubleArray(audio.channels)
        val output = ShortArray(audio.samples.size)
        for (frame in 0 until audio.frameCount) {
            for (channel in 0 until audio.channels) {
                val index = frame * audio.channels + channel
                previous[channel] += alpha * (audio.samples[index] - previous[channel])
                output[index] = previous[channel].roundToInt()
                    .coerceIn(-32768, 32767).toShort()
            }
        }
        return audio.copy(samples = output)
    }

    fun highPass(audio: PcmAudio, cutoffHz: Double): PcmAudio {
        require(cutoffHz.isFinite() && cutoffHz in 20.0..(audio.sampleRate / 2.0))
        val alpha = kotlin.math.exp(-2.0 * Math.PI * cutoffHz / audio.sampleRate)
        val previousInput = DoubleArray(audio.channels)
        val previousOutput = DoubleArray(audio.channels)
        val output = ShortArray(audio.samples.size)
        for (frame in 0 until audio.frameCount) {
            for (channel in 0 until audio.channels) {
                val index = frame * audio.channels + channel
                val input = audio.samples[index].toDouble()
                val filtered = alpha * (previousOutput[channel] + input - previousInput[channel])
                previousInput[channel] = input
                previousOutput[channel] = filtered
                output[index] = filtered.roundToInt().coerceIn(-32768, 32767).toShort()
            }
        }
        return audio.copy(samples = output)
    }

    fun gain(audio: PcmAudio, multiplier: Double): PcmAudio {
        require(multiplier.isFinite() && multiplier in 0.0..8.0)
        return audio.copy(samples = ShortArray(audio.samples.size) { i ->
            (audio.samples[i] * multiplier).roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        })
    }

    fun fade(audio: PcmAudio, seconds: Double, fadeIn: Boolean): PcmAudio {
        require(seconds.isFinite() && seconds > 0.0)
        val fadeFrames = (seconds * audio.sampleRate).toInt().coerceAtLeast(1).coerceAtMost(audio.frameCount)
        val result = audio.samples.copyOf()
        for (frame in 0 until fadeFrames) {
            val progress = if (fadeIn) frame.toDouble() / fadeFrames else (fadeFrames - 1 - frame).toDouble() / fadeFrames
            val frameIndex = if (fadeIn) frame else audio.frameCount - fadeFrames + frame
            val factor = progress.coerceIn(0.0, 1.0)
            for (channel in 0 until audio.channels) {
                val i = frameIndex * audio.channels + channel
                result[i] = (result[i] * factor).roundToInt().coerceIn(-32768, 32767).toShort()
            }
        }
        return audio.copy(samples = result)
    }

    fun reverse(audio: PcmAudio): PcmAudio {
        val output = ShortArray(audio.samples.size)
        for (frame in 0 until audio.frameCount) {
            val source = (audio.frameCount - frame - 1) * audio.channels
            val target = frame * audio.channels
            for (channel in 0 until audio.channels) output[target + channel] = audio.samples[source + channel]
        }
        return audio.copy(samples = output)
    }

    fun normalize(audio: PcmAudio, targetPeak: Double = 0.98): PcmAudio {
        require(targetPeak.isFinite() && targetPeak in 0.1..1.0)
        val peak = audio.samples.maxOf { abs(it.toInt()).toDouble() }
        if (peak == 0.0) return audio
        val multiplier = targetPeak * 32767.0 / peak
        return audio.copy(samples = ShortArray(audio.samples.size) { index ->
            (audio.samples[index] * multiplier).roundToInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        })
    }

    fun speed(audio: PcmAudio, factor: Double): PcmAudio {
        require(factor.isFinite() && factor in 0.5..2.0)
        val outputFrames = (audio.frameCount / factor).roundToInt().coerceAtLeast(1)
        require(outputFrames.toLong() * audio.channels * 2L <= 24L * 1024L * 1024L) {
            "El cambio de velocidad supera el límite de memoria del editor."
        }
        val output = ShortArray(outputFrames * audio.channels)
        for (frame in 0 until outputFrames) {
            val sourcePosition = frame * factor
            val left = sourcePosition.toInt().coerceAtMost(audio.frameCount - 1)
            val right = (left + 1).coerceAtMost(audio.frameCount - 1)
            val fraction = sourcePosition - left
            for (channel in 0 until audio.channels) {
                val a = audio.samples[left * audio.channels + channel].toDouble()
                val b = audio.samples[right * audio.channels + channel].toDouble()
                output[frame * audio.channels + channel] =
                    (a + (b - a) * fraction).roundToInt().coerceIn(-32768, 32767).toShort()
            }
        }
        return PcmAudio(audio.sampleRate, audio.channels, output)
    }

    fun echo(audio: PcmAudio, delaySeconds: Double = 0.25, decay: Double = 0.35): PcmAudio {
        require(delaySeconds.isFinite() && delaySeconds > 0.0 && delaySeconds <= 2.0)
        require(decay.isFinite() && decay in 0.0..0.9)
        val delayFrames = (delaySeconds * audio.sampleRate).toInt().coerceAtLeast(1)
        val output = audio.samples.copyOf()
        for (frame in delayFrames until audio.frameCount) {
            for (channel in 0 until audio.channels) {
                val index = frame * audio.channels + channel
                val delayed = output[(frame - delayFrames) * audio.channels + channel]
                output[index] = (audio.samples[index] + delayed * decay)
                    .roundToInt().coerceIn(-32768, 32767).toShort()
            }
        }
        return audio.copy(samples = output)
    }

    fun convertFormat(audio: PcmAudio, sampleRate: Int, channels: Int): PcmAudio {
        require(sampleRate in 8_000..192_000 && channels in 1..2)
        if (sampleRate == audio.sampleRate && channels == audio.channels) return audio
        val outputFrames = (audio.frameCount.toDouble() * sampleRate / audio.sampleRate)
            .roundToInt().coerceAtLeast(1)
        require(outputFrames.toLong() * channels * 2L <= 24L * 1024L * 1024L) {
            "La conversión de formato supera el límite de memoria del editor."
        }
        val output = ShortArray(outputFrames * channels)
        for (frame in 0 until outputFrames) {
            val position = frame.toDouble() * audio.sampleRate / sampleRate
            val left = position.toInt().coerceIn(0, audio.frameCount - 1)
            val right = (left + 1).coerceAtMost(audio.frameCount - 1)
            val fraction = position - left
            for (channel in 0 until channels) {
                fun sourceValue(sourceFrame: Int): Double {
                    return if (audio.channels == channels) {
                        audio.samples[sourceFrame * audio.channels + channel].toDouble()
                    } else if (audio.channels == 1) {
                        audio.samples[sourceFrame].toDouble()
                    } else {
                        (audio.samples[sourceFrame * audio.channels] + audio.samples[sourceFrame * audio.channels + 1]) / 2.0
                    }
                }
                val a = sourceValue(left)
                val b = sourceValue(right)
                output[frame * channels + channel] =
                    (a + (b - a) * fraction).roundToInt().coerceIn(-32768, 32767).toShort()
            }
        }
        return PcmAudio(sampleRate, channels, output)
    }
}
