package com.example.giftcodeapp

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class Account(val playerId: String, val kid: String)

/**
 * Saves everything as JSON files inside the app's private storage.
 * Same file names and format as the laptop bot, so your
 * registered_players.json can be imported directly.
 */
class Store(context: Context) {

    private val dir: File = context.filesDir

    companion object {
        private const val PLAYERS = "registered_players.json"
        private const val REDEEMED = "redeemed_codes.json"
        private const val ERRORS = "error_codes.json"
        private const val LATEST_CODE = "latest_code.txt"
        private const val ACTIVE = "active_codes.json"
        private const val EXPIRED = "expired_codes.json"
        private const val LOCAL_USER = "app"          // key used for IDs added inside the app
        private const val ACTIVE_WINDOW_DAYS = 14
    }

    init {
        seedFromAssets(context)
    }

    private fun seedFromAssets(context: Context) {
        val f = File(dir, PLAYERS)
        // Only seed from assets on very first launch when PLAYERS file does not exist yet!
        if (f.exists()) return

        try {
            context.assets.open(PLAYERS).bufferedReader().use { reader ->
                val text = reader.readText()
                importPlayers(text)
            }
        } catch (e: Exception) {
            // Assets file optional
        }
    }

    // ---------- tiny file helpers ----------
    private fun readObject(name: String): JSONObject = try {
        val f = File(dir, name)
        if (f.exists()) JSONObject(f.readText()) else JSONObject()
    } catch (e: Exception) {
        JSONObject()
    }

    private fun write(name: String, text: String) {
        val tmp = File(dir, "$name.tmp")
        tmp.writeText(text)
        tmp.renameTo(File(dir, name))
    }

    private fun nowSec(): Double = System.currentTimeMillis() / 1000.0

    // ---------- Governor IDs ----------
    /** Every usable account (needs both an ID and a state), no duplicates. */
    @Synchronized
    fun accounts(): List<Account> {
        val players = readObject(PLAYERS)
        val seen = HashSet<String>()
        val out = ArrayList<Account>()
        for (user in players.keys()) {
            val arr = players.optJSONArray(user) ?: continue
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val pid = o.optString("player_id").trim()
                val kid = o.optString("kid").trim()
                if (pid.isNotEmpty() && kid.isNotEmpty() && seen.add(pid)) out.add(Account(pid, kid))
            }
        }
        return out
    }

    /** Adds (or updates) an ID. Returns true if it was already registered. */
    @Synchronized
    fun addAccount(pid: String, kid: String): Boolean {
        val players = readObject(PLAYERS)
        var existed = false
        for (user in players.keys().asSequence().toList()) {
            val arr = players.optJSONArray(user) ?: continue
            val kept = JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.opt(i)
                if (o is JSONObject && o.optString("player_id") == pid) existed = true else kept.put(o)
            }
            players.put(user, kept)
        }
        val mine = players.optJSONArray(LOCAL_USER) ?: JSONArray()
        mine.put(JSONObject().put("player_id", pid).put("kid", kid))
        players.put(LOCAL_USER, mine)
        write(PLAYERS, players.toString(2))
        return existed
    }

    @Synchronized
    fun removeAccount(pid: String): Boolean {
        val players = readObject(PLAYERS)
        var removed = false
        for (user in players.keys().asSequence().toList()) {
            val arr = players.optJSONArray(user) ?: continue
            val kept = JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.opt(i)
                if (o is JSONObject && o.optString("player_id") == pid) removed = true else kept.put(o)
            }
            players.put(user, kept)
        }
        if (removed) write(PLAYERS, players.toString(2))
        return removed
    }

    @Synchronized
    fun updateAccount(oldPid: String, newPid: String, newKid: String) {
        removeAccount(oldPid)
        addAccount(newPid, newKid)
    }

    /** Import a registered_players.json from the laptop bot. Returns (added, skipped). */
    @Synchronized
    fun importPlayers(text: String): Pair<Int, Int> {
        val src = JSONObject(text)
        val seen = accounts().map { it.playerId }.toMutableSet()
        var added = 0
        var skipped = 0
        for (user in src.keys()) {
            val arr = src.optJSONArray(user) ?: continue
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i)
                val pid = o?.optString("player_id")?.trim().orEmpty()
                val kid = o?.optString("kid")?.trim().orEmpty()
                if (pid.isEmpty() || kid.isEmpty()) { skipped++; continue }   // old entries without a state
                if (!seen.add(pid)) continue
                addAccount(pid, kid)
                added++
            }
        }
        return Pair(added, skipped)
    }

    @Synchronized
    fun exportPlayers(): String {
        val f = File(dir, PLAYERS)
        return if (f.exists()) f.readText() else "{}"
    }

    // ---------- latest run code ----------
    @Synchronized
    fun latestCode(): String {
        val f = File(dir, LATEST_CODE)
        return if (f.exists()) f.readText().trim() else ""
    }

    @Synchronized
    fun setLatestCode(code: String) {
        write(LATEST_CODE, code.trim())
    }

    // ---------- already-redeemed log ----------
    @Synchronized
    fun redeemedIds(code: String): Set<String> {
        val arr = readObject(REDEEMED).optJSONArray(code.trim()) ?: return emptySet()
        return (0 until arr.length()).map { arr.optString(it) }.toSet()
    }

    @Synchronized
    fun markRedeemed(code: String, pid: String) {
        val log = readObject(REDEEMED)
        val c = code.trim()
        val arr = log.optJSONArray(c) ?: JSONArray()
        val ids = (0 until arr.length()).map { arr.optString(it) }.toMutableSet()
        ids.add(pid)
        log.put(c, JSONArray(ids.sorted()))
        write(REDEEMED, log.toString(2))
    }

    // ---------- error log per code ----------
    @Synchronized
    fun errorIds(code: String): Set<String> {
        val arr = readObject(ERRORS).optJSONArray(code.trim()) ?: return emptySet()
        return (0 until arr.length()).map { arr.optString(it) }.toSet()
    }

    @Synchronized
    fun markError(code: String, pid: String) {
        val log = readObject(ERRORS)
        val c = code.trim()
        val arr = log.optJSONArray(c) ?: JSONArray()
        val ids = (0 until arr.length()).map { arr.optString(it) }.toMutableSet()
        ids.add(pid)
        log.put(c, JSONArray(ids.sorted()))
        write(ERRORS, log.toString(2))
    }

    // ---------- recently seen codes (last 14 days) ----------
    @Synchronized
    fun activeCodes(): Map<String, Double> {
        val data = readObject(ACTIVE)
        val cutoff = nowSec() - ACTIVE_WINDOW_DAYS * 86400
        val kept = LinkedHashMap<String, Double>()
        for (c in data.keys()) {
            val ts = data.optDouble(c, 0.0)
            if (ts >= cutoff) kept[c] = ts
        }
        if (kept.size != data.length()) saveActive(kept)
        return kept
    }

    private fun saveActive(map: Map<String, Double>) {
        val o = JSONObject()
        for ((k, v) in map) o.put(k, v)
        write(ACTIVE, o.toString(2))
    }

    @Synchronized
    fun recordActive(code: String) {
        val c = code.trim()
        val map = LinkedHashMap(activeCodes())
        if (!map.containsKey(c)) {
            map[c] = nowSec()
            saveActive(map)
        }
    }

    // ---------- expired codes ----------
    private fun expiredSet(): MutableSet<String> = try {
        val f = File(dir, EXPIRED)
        if (!f.exists()) mutableSetOf() else {
            val a = JSONArray(f.readText())
            (0 until a.length()).map { a.optString(it) }.toMutableSet()
        }
    } catch (e: Exception) {
        mutableSetOf()
    }

    @Synchronized
    fun isExpired(code: String): Boolean = expiredSet().contains(code.trim())

    @Synchronized
    fun markExpired(code: String) {
        val set = expiredSet()
        set.add(code.trim())
        write(EXPIRED, JSONArray(set.sorted()).toString(2))
    }
}
