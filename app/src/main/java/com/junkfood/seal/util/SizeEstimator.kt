package com.junkfood.seal.util

import androidx.compose.runtime.Immutable
import java.util.Locale

/**
 * Cheap, allocation-light size estimates used before a video's real format list is known (for
 * example in a playlist that was fetched with `--flat-playlist`, which only knows durations).
 *
 * The numbers are typical YouTube bitrates, so they are shown as "≈" values.
 */
object SizeEstimator {
    private const val KIB = 1024.0
    private const val MIB = KIB * 1024.0
    private const val GIB = MIB * 1024.0

    /** Typical combined (video + audio) bitrate in kbit/s for an H.264 stream of this height */
    fun videoKbps(height: Int): Int =
        when {
            height >= 2160 -> 20000
            height >= 1440 -> 9000
            height >= 1080 -> 4500
            height >= 720 -> 2500
            height >= 480 -> 1000
            height >= 360 -> 600
            height >= 240 -> 300
            else -> 150
        }

    fun bytes(durationSeconds: Double, kbps: Int): Double =
        if (durationSeconds <= 0.0) 0.0 else durationSeconds * kbps * 125.0

    /** `"415.7 MB"`, `"2.15 GB"`, or an empty string for unknown (<= 0) sizes */
    fun format(bytes: Double): String =
        when {
            bytes <= 0.0 -> ""
            bytes >= GIB -> String.format(Locale.US, "%.2f GB", bytes / GIB)
            else -> String.format(Locale.US, "%.1f MB", bytes / MIB)
        }
}

/** One selectable quality in the "download playlist" sheet, e.g. `360P (MP4)` or `128K (MP3)` */
@Immutable
data class QualityOption(
    val id: String,
    val label: String,
    val container: String,
    val kbps: Int,
    val isAudio: Boolean,
    val transform: (DownloadUtil.DownloadPreferences) -> DownloadUtil.DownloadPreferences,
)

object QualityOptions {
    const val DEFAULT_ID = "v360"

    private fun video(height: Int, resolution: Int) =
        QualityOption(
            id = "v$height",
            label = "${height}P",
            container = "MP4",
            kbps = SizeEstimator.videoKbps(height),
            isAudio = false,
            transform = {
                it.copy(
                    extractAudio = false,
                    videoResolution = resolution,
                    // H.264 + AAC so every phone and TV can play the file
                    videoFormat = FORMAT_COMPATIBILITY,
                )
            },
        )

    private fun audio(
        id: String,
        label: String,
        container: String,
        kbps: Int,
        format: Int,
        quality: Int,
        convertToMp3: Boolean,
    ) =
        QualityOption(
            id = id,
            label = label,
            container = container,
            kbps = kbps,
            isAudio = true,
            transform = {
                it.copy(
                    extractAudio = true,
                    useCustomAudioPreset = true,
                    audioFormat = format,
                    audioQuality = quality,
                    convertAudio = convertToMp3,
                    audioConvertFormat = CONVERT_MP3,
                )
            },
        )

    val audio: List<QualityOption> =
        listOf(
            audio("a_m4a_128", "128K", "M4A", 128, M4A, MEDIUM, convertToMp3 = false),
            audio("a_mp3_128", "128K", "MP3", 128, M4A, MEDIUM, convertToMp3 = true),
            audio("a_opus_160", "160K", "OPUS", 160, OPUS, HIGH, convertToMp3 = false),
            audio("a_m4a_48", "48K", "M4A", 48, M4A, LOW, convertToMp3 = false),
        )

    val video: List<QualityOption> =
        listOf(
            video(144, RES_144P),
            video(240, RES_240P),
            video(360, RES_360P),
            video(480, RES_480P),
            video(720, RES_720P),
            video(1080, RES_1080P),
        )

    fun find(id: String): QualityOption =
        (video + audio).firstOrNull { it.id == id } ?: video.first { it.id == DEFAULT_ID }
}
