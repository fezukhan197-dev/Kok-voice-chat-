package com.example.audio

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Real Android voice audio engine backed by AudioRecord, AudioTrack, and AudioManager.
 * Captures live microphone audio when unmuted to measure real-time voice activity levels
 * and routes room audio via speakerphone or earpiece.
 */
class LiveVoiceAudioEngine(private val context: Context) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private var recordJob: Job? = null
    private var gameMusicJob: Job? = null
    private var audioRecord: AudioRecord? = null

    private val _micLevel = MutableStateFlow(0f)
    val micLevel: StateFlow<Float> = _micLevel.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isSpeakerOn = MutableStateFlow(true)
    val isSpeakerOn: StateFlow<Boolean> = _isSpeakerOn.asStateFlow()

    private val _isCaptureActive = MutableStateFlow(false)
    val isCaptureActive: StateFlow<Boolean> = _isCaptureActive.asStateFlow()

    private val _isGameMusicEnabled = MutableStateFlow(true)
    val isGameMusicEnabled: StateFlow<Boolean> = _isGameMusicEnabled.asStateFlow()

    fun hasRecordPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun configureSession(speakerOn: Boolean) {
        _isSpeakerOn.value = speakerOn
        runCatching {
            audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
            applySpeakerRouting(speakerOn)
        }
    }

    fun setSpeakerOn(enabled: Boolean) {
        _isSpeakerOn.value = enabled
        runCatching {
            applySpeakerRouting(enabled)
        }
    }

    @Suppress("DEPRECATION")
    private fun applySpeakerRouting(enabled: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (enabled) {
                val speaker = audioManager.availableCommunicationDevices
                    .firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
                if (speaker != null) {
                    audioManager.setCommunicationDevice(speaker)
                }
            } else {
                audioManager.clearCommunicationDevice()
            }
        } else {
            audioManager.isSpeakerphoneOn = enabled
        }
    }

    fun startMicCapture(noiseGateEnabled: Boolean = true) {
        if (!hasRecordPermission()) {
            _isCaptureActive.value = false
            _micLevel.value = 0f
            _isSpeaking.value = false
            return
        }
        if (recordJob?.isActive == true) return

        recordJob = scope.launch {
            val sampleRate = 16000
            val minBuf = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val recorder = runCatching {
                AudioRecord(
                    MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBuf
                )
            }.getOrNull()

            if (recorder == null || recorder.state != AudioRecord.STATE_INITIALIZED) {
                recorder?.release()
                _isCaptureActive.value = false
                return@launch
            }

            audioRecord = recorder
            val buffer = ShortArray(minBuf / 2)
            var lastVoiceMs = 0L

            try {
                recorder.startRecording()
                _isCaptureActive.value = true
                val threshold = if (noiseGateEnabled) 0.045f else 0.02f

                while (isActive) {
                    val read = recorder.read(buffer, 0, buffer.size)
                    if (read > 0) {
                        var sumSquares = 0.0
                        for (i in 0 until read) {
                            val norm = buffer[i] / 32768.0
                            sumSquares += norm * norm
                        }
                        val rms = sqrt(sumSquares / read).toFloat()
                        val scaled = (rms * 4.2f).coerceIn(0f, 1f)
                        _micLevel.value = scaled
                        val now = System.currentTimeMillis()
                        if (scaled >= threshold) {
                            lastVoiceMs = now
                            _isSpeaking.value = true
                        } else if (now - lastVoiceMs > 420L) {
                            _isSpeaking.value = false
                        }
                    } else {
                        delay(40)
                    }
                }
            } catch (_: SecurityException) {
                _isCaptureActive.value = false
            } finally {
                runCatching {
                    if (recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                        recorder.stop()
                    }
                    recorder.release()
                }
                audioRecord = null
                _isCaptureActive.value = false
                _micLevel.value = 0f
                _isSpeaking.value = false
            }
        }
    }

    fun stopMicCapture() {
        recordJob?.cancel()
        recordJob = null
        _isCaptureActive.value = false
        _micLevel.value = 0f
        _isSpeaking.value = false
    }

    fun startGameMusic() {
        if (!_isGameMusicEnabled.value) return
        if (gameMusicJob?.isActive == true) return

        gameMusicJob = scope.launch {
            val sampleRate = 22050
            val loopSamples = buildArcadeLoopBuffer(sampleRate)
            val minBufBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBufBytes * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            try {
                if (track.state != AudioTrack.STATE_INITIALIZED) {
                    track.release()
                    return@launch
                }
                track.play()
                val chunkSize = 2048
                var offset = 0
                while (isActive && _isGameMusicEnabled.value) {
                    val count = minOf(chunkSize, loopSamples.size - offset)
                    val written = track.write(loopSamples, offset, count)
                    if (written < 0) break
                    offset += count
                    if (offset >= loopSamples.size) {
                        offset = 0
                    }
                }
            } finally {
                runCatching {
                    if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                        track.pause()
                        track.flush()
                        track.stop()
                    }
                    track.release()
                }
            }
        }
    }

    fun stopGameMusic() {
        gameMusicJob?.cancel()
        gameMusicJob = null
    }

    fun toggleGameMusic(playWhenEnabled: Boolean = true) {
        val next = !_isGameMusicEnabled.value
        _isGameMusicEnabled.value = next
        if (next && playWhenEnabled) {
            startGameMusic()
        } else {
            stopGameMusic()
        }
    }

    private fun buildArcadeLoopBuffer(sampleRate: Int): ShortArray {
        // 16-step upbeat synth-arcade progression (4 chords x 4 eighth-ish pulses = 4.0s seamless loop)
        val stepDurationSec = 0.25
        val steps = 16
        val samplesPerStep = (sampleRate * stepDurationSec).toInt()
        val totalSamples = steps * samplesPerStep
        val buffer = ShortArray(totalSamples)

        // Chords: Am -> F -> C -> G (warm pad + bass + bright pentatonic arpeggio)
        val bassRoots = doubleArrayOf(110.00, 87.31, 130.81, 98.00) // A2, F2, C3, G2
        val padTriads = arrayOf(
            doubleArrayOf(220.00, 261.63, 329.63), // Am
            doubleArrayOf(174.61, 220.00, 261.63), // F
            doubleArrayOf(261.63, 329.63, 392.00), // C
            doubleArrayOf(196.00, 246.94, 293.66)  // G
        )
        val leadNotes = doubleArrayOf(
            440.00, 523.25, 659.25, 523.25, // Am arp
            349.23, 440.00, 523.25, 659.25, // F arp
            523.25, 659.25, 783.99, 659.25, // C arp
            392.00, 493.88, 587.33, 783.99  // G arp
        )

        for (step in 0 until steps) {
            val chordIdx = step / 4
            val bassHz = bassRoots[chordIdx]
            val triad = padTriads[chordIdx]
            val leadHz = leadNotes[step]

            for (i in 0 until samplesPerStep) {
                val globalIdx = step * samplesPerStep + i
                val t = i.toDouble() / sampleRate
                val stepProgress = i.toDouble() / samplesPerStep

                // Smooth attack/release inside each pulse to prevent clicks
                val leadEnv = if (stepProgress < 0.08) {
                    stepProgress / 0.08
                } else {
                    (1.0 - (stepProgress - 0.08) / 0.92).coerceIn(0.0, 1.0)
                }
                val bassEnv = (1.0 - stepProgress * 0.65).coerceIn(0.25, 1.0)
                val padEnv = 0.82 + 0.18 * sin(2.0 * PI * 0.5 * (globalIdx.toDouble() / sampleRate))

                val bass = sin(2.0 * PI * bassHz * t) * 0.30 * bassEnv
                val pad = (
                    sin(2.0 * PI * triad[0] * t) +
                        sin(2.0 * PI * triad[1] * t) +
                        sin(2.0 * PI * triad[2] * t)
                    ) * 0.11 * padEnv
                val lead = (
                    sin(2.0 * PI * leadHz * t) +
                        0.28 * sin(2.0 * PI * leadHz * 2.0 * t)
                    ) * 0.20 * leadEnv

                val mixed = ((bass + pad + lead) * 0.18 * Short.MAX_VALUE)
                    .toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                buffer[globalIdx] = mixed.toShort()
            }
        }
        return buffer
    }

    fun playAcousticCue(frequencyHz: Double = 587.33, durationMs: Int = 90) {
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val count = (sampleRate * durationMs) / 1000
                val samples = ShortArray(count)
                for (i in 0 until count) {
                    val env = if (i < count / 5) i / (count / 5f)
                    else 1f - ((i - count / 5f) / (count * 0.8f)).coerceIn(0f, 1f)
                    val angle = 2.0 * PI * frequencyHz * i / sampleRate
                    samples[i] = (sin(angle) * env * 0.22 * Short.MAX_VALUE).toInt().toShort()
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(samples.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                delay(durationMs.toLong() + 60L)
                track.stop()
                track.release()
            }
        }
    }

    fun releaseSession() {
        stopGameMusic()
        stopMicCapture()
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                audioManager.clearCommunicationDevice()
            } else {
                @Suppress("DEPRECATION")
                audioManager.isSpeakerphoneOn = false
            }
            audioManager.mode = AudioManager.MODE_NORMAL
        }
    }
}
