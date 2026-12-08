package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object SecurityHelper {
    private val random = SecureRandom()

    fun generateSalt(): String {
        val bytes = ByteArray(16)
        random.nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hashPassword(password: String, saltHex: String): String {
        return try {
            val saltBytes = saltHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
            val spec = PBEKeySpec(password.toCharArray(), saltBytes, 12_000, 256)
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            factory.generateSecret(spec).encoded.joinToString("") { "%02x".format(it) }
        } catch (_: Exception) {
            val digest = MessageDigest.getInstance("SHA-256")
            val combined = "$saltHex:$password".toByteArray(Charsets.UTF_8)
            digest.digest(combined).joinToString("") { "%02x".format(it) }
        }
    }

    fun verifyPassword(password: String, saltHex: String, expectedHash: String): Boolean {
        val candidate = hashPassword(password, saltHex)
        if (candidate.length != expectedHash.length) return false
        var diff = 0
        for (i in candidate.indices) {
            diff = diff or (candidate[i].code xor expectedHash[i].code)
        }
        return diff == 0
    }

    fun generateUniqueUserId(): String {
        val num = 10_000_000 + random.nextInt(89_999_999)
        return num.toString()
    }

    fun generateRoomId(): String {
        val num = 100_000 + random.nextInt(899_999)
        return "RM-$num"
    }

    fun generateSixDigitOtp(): String {
        val code = 100_000 + random.nextInt(900_000)
        return code.toString()
    }

    fun normalizePhoneNumber(countryCode: String, rawNumber: String): String? {
        val ccDigits = countryCode.filter { it.isDigit() }
        val localDigits = rawNumber.filter { it.isDigit() }
        if (ccDigits.isEmpty() || ccDigits.length > 4) return null
        if (localDigits.length !in 7..12) return null
        return "+$ccDigits$localDigits"
    }

    fun conversationIdFor(userA: String, userB: String): String {
        return if (userA <= userB) "${userA}_$userB" else "${userB}_$userA"
    }
}

object MediaStorageHelper {
    fun persistPickedImage(context: Context, uri: Uri, prefix: String = "img"): String? {
        return runCatching {
            val resolver = context.contentResolver
            val decoded = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return null

            val maxDim = 960
            val scale = minOf(
                1f,
                maxDim.toFloat() / decoded.width.coerceAtLeast(1),
                maxDim.toFloat() / decoded.height.coerceAtLeast(1)
            )
            val targetW = (decoded.width * scale).toInt().coerceAtLeast(1)
            val targetH = (decoded.height * scale).toInt().coerceAtLeast(1)
            val resized = if (scale < 1f) {
                Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
                    if (it !== decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            val dir = File(context.filesDir, "media").apply { mkdirs() }
            val outFile = File(dir, "${prefix}_${UUID.randomUUID()}.jpg")
            FileOutputStream(outFile).use { fos ->
                resized.compress(Bitmap.CompressFormat.JPEG, 82, fos)
            }
            resized.recycle()
            Uri.fromFile(outFile).toString()
        }.getOrNull()
    }
}
