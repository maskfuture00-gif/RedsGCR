package com.example.giftcodeapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private lateinit var store: Store

    @Volatile private var running = false
    @Volatile private var stopRequested = false

    // Views
    private lateinit var nav: BottomNavigationView
    private lateinit var panelRedeem: View
    private lateinit var panelIds: View
    private lateinit var panelStatus: View
    private lateinit var etCodes: TextInputEditText
    private lateinit var btnExtract: Button
    private lateinit var btnRedeem: Button
    private lateinit var btnStop: Button
    private lateinit var progress: ProgressBar
    private lateinit var tvProgress: TextView
    private lateinit var scrollLog: ScrollView
    private lateinit var tvLog: TextView
    private lateinit var btnClearLog: ImageButton
    private lateinit var cardFailedAccounts: LinearLayout
    private lateinit var tvFailedHeader: TextView
    private lateinit var btnDismissFailed: ImageButton
    private lateinit var containerFailedList: LinearLayout
    private lateinit var etPid: TextInputEditText
    private lateinit var etKid: TextInputEditText
    private lateinit var btnAdd: Button
    private lateinit var btnImport: Button
    private lateinit var btnExport: Button
    private lateinit var tvIdsHeader: TextView
    private lateinit var lvIds: ListView

    // Status Tab Views
    private lateinit var tvStatGovernorsCount: TextView
    private lateinit var tvStatCodesCount: TextView
    private lateinit var lvCodesStatus: ListView

    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    // File pickers (import / export of registered_players.json)
    private val importPicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                val text = contentResolver.openInputStream(uri)!!.bufferedReader().use { it.readText() }
                val (added, skipped) = store.importPlayers(text)
                toast("Imported $added ID(s)" + if (skipped > 0) ", skipped $skipped without a state" else "")
                refreshIds()
            } catch (e: Exception) {
                toast("Could not read that file: ${e.message}")
            }
        }
    }

    private val exportPicker = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            try {
                contentResolver.openOutputStream(uri)!!.use { it.write(store.exportPlayers().toByteArray()) }
                toast("Exported")
            } catch (e: Exception) {
                toast("Export failed: ${e.message}")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        store = Store(this)

        nav = findViewById(R.id.nav)
        panelRedeem = findViewById(R.id.panelRedeem)
        panelIds = findViewById(R.id.panelIds)
        panelStatus = findViewById(R.id.panelStatus)
        etCodes = findViewById(R.id.etCodes)
        btnExtract = findViewById(R.id.btnExtract)
        btnRedeem = findViewById(R.id.btnRedeem)
        btnStop = findViewById(R.id.btnStop)
        progress = findViewById(R.id.progress)
        tvProgress = findViewById(R.id.tvProgress)
        scrollLog = findViewById(R.id.scrollLog)
        tvLog = findViewById(R.id.tvLog)
        btnClearLog = findViewById(R.id.btnClearLog)
        cardFailedAccounts = findViewById(R.id.cardFailedAccounts)
        tvFailedHeader = findViewById(R.id.tvFailedHeader)
        btnDismissFailed = findViewById(R.id.btnDismissFailed)
        containerFailedList = findViewById(R.id.containerFailedList)
        etPid = findViewById(R.id.etPid)
        etKid = findViewById(R.id.etKid)
        btnAdd = findViewById(R.id.btnAdd)
        btnImport = findViewById(R.id.btnImport)
        btnExport = findViewById(R.id.btnExport)
        tvIdsHeader = findViewById(R.id.tvIdsHeader)
        lvIds = findViewById(R.id.lvIds)

        // Status tab views
        tvStatGovernorsCount = findViewById(R.id.tvStatGovernorsCount)
        tvStatCodesCount = findViewById(R.id.tvStatCodesCount)
        lvCodesStatus = findViewById(R.id.lvCodesStatus)

        nav.setOnItemSelectedListener { item ->
            showTab(item.itemId)
            true
        }

        btnExtract.setOnClickListener { extractCodes() }
        btnRedeem.setOnClickListener { startRedeem() }
        btnStop.setOnClickListener {
            stopRequested = true
            toast("Stopping...")
        }
        btnClearLog.setOnClickListener {
            tvLog.text = ""
            tvProgress.text = ""
            progress.progress = 0
        }
        btnDismissFailed.setOnClickListener {
            cardFailedAccounts.visibility = View.GONE
        }
        btnAdd.setOnClickListener { addId() }
        btnImport.setOnClickListener { importPicker.launch(arrayOf("application/json", "text/plain", "*/*")) }
        btnExport.setOnClickListener { exportPicker.launch("registered_players.json") }

        showTab(R.id.nav_redeem)
    }

    // ------------------------------------------------------------------
    // Tabs
    // ------------------------------------------------------------------
    private fun showTab(id: Int) {
        panelRedeem.visibility = if (id == R.id.nav_redeem) View.VISIBLE else View.GONE
        panelIds.visibility = if (id == R.id.nav_ids) View.VISIBLE else View.GONE
        panelStatus.visibility = if (id == R.id.nav_status) View.VISIBLE else View.GONE
        if (id == R.id.nav_ids) refreshIds()
        if (id == R.id.nav_status) refreshStatus()
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_LONG).show()

    // ------------------------------------------------------------------
    // IDs tab
    // ------------------------------------------------------------------
    private fun refreshIds() {
        val accounts = store.accounts()
        val latestCode = store.latestCode()
        val erroredSet = if (latestCode.isNotEmpty()) store.errorIds(latestCode) else emptySet()

        tvIdsHeader.text = if (accounts.isEmpty()) "No Governor IDs registered yet"
        else if (latestCode.isNotEmpty()) "Registered Governor IDs (${accounts.size}) — Last Code Run: $latestCode"
        else "Registered Governor IDs (${accounts.size})"

        lvIds.adapter = object : ArrayAdapter<Account>(this, R.layout.item_account, accounts) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_account, parent, false)
                val acc = getItem(position) ?: return view

                val ivAvatar = view.findViewById<ImageView>(R.id.ivAvatar)
                val tvPlayerId = view.findViewById<TextView>(R.id.tvPlayerId)
                val tvErrorBadge = view.findViewById<TextView>(R.id.tvErrorBadge)
                val tvStateId = view.findViewById<TextView>(R.id.tvStateId)
                val btnEdit = view.findViewById<ImageButton>(R.id.btnEdit)
                val btnDelete = view.findViewById<ImageButton>(R.id.btnDelete)

                tvPlayerId.text = "Governor ID: ${acc.playerId}"
                tvStateId.text = "State: #${acc.kid}"

                val hasError = acc.playerId in erroredSet
                if (hasError) {
                    tvPlayerId.setTextColor(resources.getColor(R.color.status_error, null))
                    tvErrorBadge.text = "✖ FAILED ($latestCode)"
                    tvErrorBadge.visibility = View.VISIBLE
                    ivAvatar.setColorFilter(resources.getColor(R.color.status_error, null))
                } else {
                    tvPlayerId.setTextColor(resources.getColor(R.color.text_primary, null))
                    tvErrorBadge.visibility = View.GONE
                    ivAvatar.setColorFilter(resources.getColor(R.color.red_primary, null))
                }

                btnEdit.setOnClickListener { showEditDialog(acc) }
                btnDelete.setOnClickListener { confirmRemove(acc) }
                return view
            }
        }
    }

    private fun showEditDialog(acc: Account) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_account, null)
        val etEditPid = dialogView.findViewById<TextInputEditText>(R.id.etEditPid)
        val etEditKid = dialogView.findViewById<TextInputEditText>(R.id.etEditKid)

        etEditPid.setText(acc.playerId)
        etEditKid.setText(acc.kid)

        AlertDialog.Builder(this)
            .setTitle("Edit Governor Account")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val newPid = etEditPid.text.toString().trim()
                val newKid = etEditKid.text.toString().trim()
                if (newPid.isEmpty() || !newPid.all { it.isDigit() }) {
                    toast("Enter a valid Governor ID (numbers only)")
                    return@setPositiveButton
                }
                if (newKid.isEmpty() || !newKid.all { it.isDigit() }) {
                    toast("Enter a valid State # (numbers only)")
                    return@setPositiveButton
                }
                store.updateAccount(acc.playerId, newPid, newKid)
                refreshIds()
                toast("Updated Governor ID $newPid (State #$newKid)")
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun addId() {
        val pid = etPid.text.toString().trim()
        val kid = etKid.text.toString().trim()
        if (pid.isEmpty() || !pid.all { it.isDigit() }) {
            toast("Enter the Governor ID (numbers only)")
            return
        }
        if (kid.isEmpty() || !kid.all { it.isDigit() }) {
            toast("Enter the state number (numbers only)")
            return
        }

        val wasAlready = store.addAccount(pid, kid)
        etPid.setText("")
        etKid.setText("")
        refreshIds()
        toast(if (wasAlready) "ID $pid was already registered - state updated to $kid" else "Registered ID $pid (state $kid)")

        catchUp(Account(pid, kid))
    }

    private fun confirmRemove(acc: Account) {
        AlertDialog.Builder(this)
            .setTitle("Remove Governor ID?")
            .setMessage("Remove Governor ID ${acc.playerId} (state #${acc.kid})?")
            .setPositiveButton("Remove") { _, _ ->
                store.removeAccount(acc.playerId)
                refreshIds()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /** A brand-new ID is automatically tried against every recent code it hasn't claimed yet. */
    private fun catchUp(acc: Account) {
        val todo = store.activeCodes().keys.filter {
            !store.isExpired(it) && acc.playerId !in store.redeemedIds(it)
        }
        if (todo.isEmpty()) return
        if (running) {
            toast("A redeem is running, so the new ID was not auto-checked.")
            return
        }
        nav.selectedItemId = R.id.nav_redeem
        runJob { erroredMap ->
            log("Checking ${todo.size} recent code(s) for ${acc.playerId}...")
            for (code in todo) {
                if (stopRequested) break
                processCode(code, listOf(acc), erroredMap)
            }
        }
    }

    // ------------------------------------------------------------------
    // Redeem tab
    // ------------------------------------------------------------------
    private fun extractCodes() {
        val found = CodeExtractor.extract(etCodes.text.toString())
        if (found.isEmpty()) {
            toast("No codes found in that text")
        } else {
            etCodes.setText(found.joinToString(" "))
            toast("Found ${found.size} code(s)")
        }
    }

    private fun startRedeem() {
        if (running) return
        val codes = etCodes.text.toString().split(Regex("[,\\s]+")).filter { it.isNotBlank() }.distinct()
        if (codes.isEmpty()) {
            toast("Enter at least one gift code")
            return
        }
        val accounts = store.accounts()
        if (accounts.isEmpty()) {
            toast("Add a Governor ID first (IDs tab)")
            return
        }
        runJob { erroredMap ->
            for (code in codes) {
                if (stopRequested) break
                store.recordActive(code)
                processCode(code, accounts, erroredMap)
            }
        }
    }

    /** Runs work on a background thread, keeps the screen on, and handles the buttons. */
    private fun runJob(block: (MutableMap<Account, String>) -> Unit) {
        running = true
        stopRequested = false
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        btnRedeem.isEnabled = false
        btnStop.isEnabled = true
        tvLog.text = ""
        progress.progress = 0
        tvProgress.text = ""

        runOnUiThread {
            cardFailedAccounts.visibility = View.GONE
            containerFailedList.removeAllViews()
        }

        thread {
            val erroredMap = mutableMapOf<Account, String>()
            try {
                block(erroredMap)
            } catch (e: Exception) {
                log("Error: ${e.message}")
            } finally {
                if (erroredMap.isNotEmpty()) {
                    log("\n=========================================")
                    log("   FAILED / USER INFO ERROR ACCOUNTS")
                    log("=========================================")
                    for ((acc, errMsg) in erroredMap) {
                        log("  ✖ ID: ${acc.playerId} (State #${acc.kid}) -> $errMsg")
                    }
                    log("Total Failed: ${erroredMap.size} account(s)")
                    log("=========================================\n")
                } else {
                    log("\nAll accounts processed successfully with zero errors!\n")
                }
                log(if (stopRequested) "--- Stopped ---" else "--- Finished ---")
                runOnUiThread {
                    running = false
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    btnRedeem.isEnabled = true
                    btnStop.isEnabled = false
                    if (erroredMap.isNotEmpty()) {
                        showInteractiveFailedAccounts(erroredMap)
                    }
                }
            }
        }
    }

    private fun showInteractiveFailedAccounts(erroredMap: Map<Account, String>) {
        cardFailedAccounts.visibility = View.VISIBLE
        tvFailedHeader.text = "Failed / Errored Accounts (${erroredMap.size})"
        containerFailedList.removeAllViews()

        for ((acc, errMsg) in erroredMap) {
            val row = LayoutInflater.from(this).inflate(R.layout.item_failed_account_row, containerFailedList, false)
            val tvFailedPid = row.findViewById<TextView>(R.id.tvFailedPid)
            val tvFailedReason = row.findViewById<TextView>(R.id.tvFailedReason)
            val btnFailedEdit = row.findViewById<ImageButton>(R.id.btnFailedEdit)
            val btnFailedDelete = row.findViewById<ImageButton>(R.id.btnFailedDelete)

            tvFailedPid.text = "ID: ${acc.playerId} (State #${acc.kid})"
            tvFailedReason.text = errMsg

            btnFailedEdit.setOnClickListener {
                showEditDialog(acc)
            }

            btnFailedDelete.setOnClickListener {
                store.removeAccount(acc.playerId)
                containerFailedList.removeView(row)
                refreshIds()
                toast("Removed Governor ID ${acc.playerId}")
                if (containerFailedList.childCount == 0) {
                    cardFailedAccounts.visibility = View.GONE
                }
            }

            containerFailedList.addView(row)
        }
    }

    /** Port of process_code_redemption(). Runs on the background thread. */
    private fun processCode(code: String, accounts: List<Account>, erroredMap: MutableMap<Account, String>) {
        store.setLatestCode(code)
        if (store.isExpired(code)) {
            log("Code $code is already known to be expired. Nothing to do.")
            return
        }

        val done = store.redeemedIds(code)
        val todo = accounts.filter { it.playerId !in done }
        val skipped = accounts.size - todo.size

        if (todo.isEmpty()) {
            log("Code $code: all ${accounts.size} ID(s) already redeemed. Nothing to do.")
            return
        }

        log("")
        log("Code $code -> ${todo.size} ID(s)" + if (skipped > 0) " ($skipped already redeemed, skipped)" else "")

        var success = 0
        var claimed = 0
        var other = 0

        for ((i, acc) in todo.withIndex()) {
            if (stopRequested) break

            val r = GiftApi.redeem(acc.playerId, acc.kid, code) { stopRequested }
            if (r.status == "STOPPED") break

            when (r.status) {
                "SUCCESS" -> { success++; store.markRedeemed(code, r.playerId) }
                "CLAIMED" -> { claimed++; store.markRedeemed(code, r.playerId) }
                else -> {
                    other++
                    store.markError(code, r.playerId)
                    erroredMap[acc] = r.msg
                }
            }

            log("  ${r.playerId}  ${r.status}: ${r.msg}")
            setProgress(i + 1, todo.size)

            if (r.status == "EXPIRED") {
                store.markExpired(code)
                log("Code $code has expired - stopping it.")
                break
            }
            GiftApi.sleepInterruptibly(1000L) { stopRequested }
        }

        log("Summary for $code: $success success, $claimed already claimed, $other other")
    }

    private fun log(line: String) {
        runOnUiThread {
            tvLog.append(line + "\n")
            scrollLog.post { scrollLog.fullScroll(View.FOCUS_DOWN) }
        }
    }

    private fun setProgress(done: Int, total: Int) {
        runOnUiThread {
            progress.max = total
            progress.progress = done
            tvProgress.text = "$done / $total"
        }
    }

    // ------------------------------------------------------------------
    // Status tab
    // ------------------------------------------------------------------
    private data class CodeStatusItem(
        val code: String,
        val dateStr: String,
        val claimedText: String,
        val errorText: String,
        val isExpired: Boolean
    )

    private fun refreshStatus() {
        val totalAccounts = store.accounts().size
        val active = store.activeCodes()

        tvStatGovernorsCount.text = totalAccounts.toString()
        tvStatCodesCount.text = active.size.toString()

        val items = active.entries.sortedByDescending { it.value }.map { (code, ts) ->
            val dateStr = dateFormat.format(Date((ts * 1000).toLong()))
            val claimed = store.redeemedIds(code).size
            val errors = store.errorIds(code).size
            val expired = store.isExpired(code)
            CodeStatusItem(code, dateStr, "$claimed / $totalAccounts", errors.toString(), expired)
        }

        lvCodesStatus.adapter = object : ArrayAdapter<CodeStatusItem>(this, R.layout.item_status_code, items) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_status_code, parent, false)
                val item = getItem(position) ?: return view

                val tvCodeName = view.findViewById<TextView>(R.id.tvCodeName)
                val tvCodeStatus = view.findViewById<TextView>(R.id.tvCodeStatus)
                val tvFirstSeen = view.findViewById<TextView>(R.id.tvFirstSeen)
                val tvClaimedCount = view.findViewById<TextView>(R.id.tvClaimedCount)
                val tvErrorCount = view.findViewById<TextView>(R.id.tvErrorCount)

                tvCodeName.text = item.code
                tvFirstSeen.text = item.dateStr
                tvClaimedCount.text = item.claimedText
                tvErrorCount.text = item.errorText

                if (item.isExpired) {
                    tvCodeStatus.text = "EXPIRED"
                    tvCodeStatus.setBackgroundResource(R.drawable.bg_badge_expired)
                    tvCodeStatus.setTextColor(resources.getColor(R.color.status_error, null))
                } else {
                    tvCodeStatus.text = "ACTIVE"
                    tvCodeStatus.setBackgroundResource(R.drawable.bg_badge_active)
                    tvCodeStatus.setTextColor(resources.getColor(R.color.status_success, null))
                }

                return view
            }
        }
    }
}
