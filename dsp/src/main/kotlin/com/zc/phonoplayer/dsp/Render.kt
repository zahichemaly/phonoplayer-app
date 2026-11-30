package com.zc.phonoplayer.dsp

import java.io.File
import kotlin.system.exitProcess

private const val USAGE = """
Renders WAV files through the gramophone effect, for listening tests on a computer.

Usage:
  ./gradlew :dsp:run --args="<input.wav|input-dir> <output.wav|output-dir> [key=value ...]"

Relative paths are resolved from the repository root. A directory renders every .wav
in it. Output is 16-bit WAV, time-aligned with the input.

Keys (0..1 unless noted, defaults in brackets):
  intensity [1]  mono [1]  tone [0.8]  horn [0.6]  drive [0.35]  wow [0.4]
  hiss [0.45]  crackle [0.4]  rpm [78]  loudness=true|false [true]

Convert other formats to WAV first, for example on macOS:
  afconvert -f WAVE -d LEI16 song.m4a song.wav
"""

fun main(args: Array<String>) {
    if (args.size < 2 || args[0] in setOf("-h", "--help")) {
        println(USAGE.trimIndent())
        exitProcess(if (args.isEmpty()) 1 else 0)
    }
    val input = File(args[0])
    val output = File(args[1])
    val params = try {
        parseParams(args.drop(2))
    } catch (e: IllegalArgumentException) {
        System.err.println(e.message)
        exitProcess(1)
    }

    if (input.isDirectory) {
        val files = input.listFiles { f -> f.isFile && f.extension.equals("wav", ignoreCase = true) }
            ?.sortedBy { it.name }.orEmpty()
        require(files.isNotEmpty()) { "No .wav files in $input" }
        files.forEach { render(it, File(output, "${it.nameWithoutExtension}-gramophone.wav"), params) }
    } else {
        render(input, output, params)
    }
}

private fun render(input: File, output: File, params: GramophoneParams) {
    val audio = Wav.read(input)
    val dsp = GramophoneDsp(audio.sampleRate, audio.channels).apply { this.params = params }
    val lag = dsp.latencyFrames
    val c = audio.channels

    // Pad with the effect's latency so the output lines up with the input.
    val buf = audio.samples.copyOf(audio.samples.size + lag * c)
    val totalFrames = buf.size / c
    val started = System.nanoTime()
    var frame = 0
    while (frame < totalFrames) { // feed in chunks, like a player does
        val n = minOf(4_096, totalFrames - frame)
        dsp.process(buf, n, frame)
        frame += n
    }
    val elapsedMs = (System.nanoTime() - started) / 1e6
    val aligned = buf.copyOfRange(lag * c, buf.size)
    Wav.write16(output, Wav.Audio(audio.sampleRate, c, aligned))

    val seconds = audio.frames.toDouble() / audio.sampleRate
    println(
        "%s → %s  (%.1f s, %d Hz, %d ch, rendered in %.0f ms = %.0f× real time)"
            .format(input.name, output.path, seconds, audio.sampleRate, c, elapsedMs, seconds * 1000 / elapsedMs)
    )
}

private fun parseParams(pairs: List<String>): GramophoneParams {
    var p = GramophoneParams()
    for (pair in pairs) {
        val (key, raw) = pair.split('=', limit = 2).takeIf { it.size == 2 }
            ?: throw IllegalArgumentException("Expected key=value, got '$pair'")
        fun number() = raw.toFloatOrNull() ?: throw IllegalArgumentException("'$key' needs a number, got '$raw'")
        p = when (key.lowercase()) {
            "intensity" -> p.copy(intensity = number())
            "mono" -> p.copy(mono = number())
            "tone" -> p.copy(tone = number())
            "horn" -> p.copy(horn = number())
            "drive" -> p.copy(drive = number())
            "wow" -> p.copy(wow = number())
            "hiss" -> p.copy(hiss = number())
            "crackle" -> p.copy(crackle = number())
            "rpm" -> p.copy(rpm = number())
            "loudness" -> p.copy(loudnessMatch = raw.toBooleanStrictOrNull()
                ?: throw IllegalArgumentException("'loudness' needs true or false, got '$raw'"))
            else -> throw IllegalArgumentException("Unknown key '$key'")
        }
    }
    return p
}
