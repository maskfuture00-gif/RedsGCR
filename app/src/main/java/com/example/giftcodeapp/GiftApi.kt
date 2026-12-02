package com.example.giftcodeapp

import org.json.JSONException
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest

/** Talks to the Century Games gift-code API (same logic as the laptop bot). */
object GiftApi {

    private const val REDEEM_URL = "https://wos-giftcode-api.centurygame.com/api/gift_code"
    private const val SECRET_SALT = "tB87#kPtkxqOS2"
    private const val RETRIES = 8
    private const val TIMEOUT_RETRIES = 3

    data class Result(val playerId: String, val status: String, val msg: String)

    // A 429 usually means the whole connection is throttled, so everyone waits together.
    @Volatile
    private var rateLimitUntil = 0L

    @Synchronized
    private fun triggerCooldown(seconds: Int) {
        val candidate = System.currentTimeMillis() + seconds * 1000L
        if (candidate > rateLimitUntil) rateLimitUntil = candidate
    }

    /** Sleeps in small steps so the Stop button works instantly. */
    fun sleepInterruptibly(ms: Long, shouldStop: () -> Boolean) {
        var left = ms
        while (left > 0 && !shouldStop()) {
            val step = minOf(left, 250L)
            Thread.sleep(step)
            left -= step
        }
    }

    private fun waitForRateLimit(shouldStop: () -> Boolean) {
        val left = rateLimitUntil - System.currentTimeMillis()
        if (left > 0) sleepInterruptibly(left, shouldStop)
    }

    private fun md5(s: String): String =
        MessageDigest.getInstance("MD5").digest(s.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    /** Sort keys A-Z, join as key=value&..., add the salt, MD5 it. */
    private fun sign(params: Map<String, String>): String {
        val raw = params.toSortedMap().entries.joinToString("&") { "${it.key}=${it.value}" } + SECRET_SALT
        return md5(raw)
    }

    private fun post(form: Map<String, String>): Pair<Int, String> {
        val conn = URL(REDEEM_URL).openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            conn.setRequestProperty("Accept", "application/json, text/plain, */*")
            conn.setRequestProperty(
                "User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
            )
            conn.setRequestProperty("Origin", "https://wos-giftcode.centurygame.com")
            conn.setRequestProperty("Referer", "https://wos-giftcode.centurygame.com/")
            conn.setRequestProperty("Accept-Language", "en-US,en;q=0.9")

            val body = form.entries.joinToString("&") {
                "${URLEncoder.encode(it.key, "UTF-8")}=${URLEncoder.encode(it.value, "UTF-8")}"
            }
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }

            val status = conn.responseCode
            val stream = if (status in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
            return Pair(status, text)
        } finally {
            conn.disconnect()
        }
    }

    /** Redeems one code for one account. Call this from a background thread only. */
    fun redeem(playerId: String, kid: String, code: String, shouldStop: () -> Boolean): Result {
        var timeoutAttempts = 0

        for (attempt in 0 until RETRIES) {
            if (shouldStop()) return Result(playerId, "STOPPED", "Stopped.")
            waitForRateLimit(shouldStop)

            val params = mapOf(
                "cdk" to code.trim(),
                "fid" to playerId,
                "kid" to kid,
                "time" to (System.currentTimeMillis() / 1000).toString()   // seconds, not milliseconds
            )
            val form = params + ("sign" to sign(params))

            try {
                val (httpStatus, body) = post(form)

                if (httpStatus == 429) {
                    triggerCooldown(minOf(5 * (attempt + 1), 30))
                    continue
                }
                if (httpStatus != 200) return Result(playerId, "ERROR", "HTTP $httpStatus")

                val res = try {
                    JSONObject(body)
                } catch (e: JSONException) {
                    return Result(playerId, "ERROR", "Non-JSON response from server.")
                }

                val statusCode = if (res.has("code")) res.optInt("code", -1) else -1
                val raw = res.optString("msg", res.optString("message", "Unknown response"))
                val msg = raw.uppercase()

                when {
                    statusCode == 0 && (msg.contains("SUCCESS") || msg.isEmpty()) ->
                        return Result(playerId, "SUCCESS", "Reward sent to in-game mail.")

                    msg.contains("RECEIVED") || msg.contains("CLAIMED") ->
                        return Result(playerId, "CLAIMED", "Already claimed.")

                    msg.contains("SAME TYPE") ->
                        return Result(playerId, "CLAIMED", "Already redeemed this reward type via another source.")

                    msg.contains("TOO FREQUENT") -> {
                        // Only this account needs to slow down.
                        sleepInterruptibly(minOf(3 * (attempt + 1), 15) * 1000L, shouldStop)
                        continue
                    }

                    msg == "TIME ERROR." || msg == "TIME ERROR" ->
                        return Result(playerId, "EXPIRED", "Code has expired.")

                    msg == "TIME EXPIRED" || msg.contains("TIMESTAMP") ->
                        return Result(playerId, "TIMESTAMP_ERROR", "Request timestamp rejected: $raw (check your phone's clock)")

                    msg.contains("NOT EXIST") || msg.contains("NOT FOUND") ->
                        return Result(playerId, "INVALID", "Invalid code.")

                    msg.contains("EXPIRED") ->
                        return Result(playerId, "EXPIRED", "Code has expired.")

                    msg.contains("CAPTCHA") ->
                        return Result(playerId, "CAPTCHA_REQUIRED", raw)

                    else -> return Result(playerId, "FAILED", raw)
                }
            } catch (e: SocketTimeoutException) {
                timeoutAttempts++
                if (timeoutAttempts < TIMEOUT_RETRIES) {
                    sleepInterruptibly(3000L * timeoutAttempts, shouldStop)
                    continue
                }
                return Result(playerId, "TIMEOUT", "Server timed out after $TIMEOUT_RETRIES attempts.")
            } catch (e: Exception) {
                return Result(playerId, "ERROR", "Request error: ${e.message}")
            }
        }

        return Result(playerId, "ERROR", "Still throttled after multiple retries - try again later.")
    }
}
