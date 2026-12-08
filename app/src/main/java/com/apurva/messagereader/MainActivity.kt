package com.apurva.messagereader

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.provider.Telephony
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private val money = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    private val dateFmt = SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
    }

    override fun onResume() {
        super.onResume()
        if (checkSelfPermission(Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED) {
            load()
        } else {
            findViewById<TextView>(R.id.summary).text = "Allow SMS access to see your transactions."
            requestPermissions(arrayOf(Manifest.permission.READ_SMS), 1)
        }
    }

    override fun onRequestPermissionsResult(code: Int, perms: Array<out String>, results: IntArray) {
        super.onRequestPermissionsResult(code, perms, results)
        if (results.firstOrNull() == PackageManager.PERMISSION_GRANTED) load()
    }

    private fun load() {
        val items = mutableListOf<Transaction>()
        contentResolver.query(
            Telephony.Sms.Inbox.CONTENT_URI,
            arrayOf(Telephony.Sms.ADDRESS, Telephony.Sms.BODY, Telephony.Sms.DATE),
            null, null, Telephony.Sms.DEFAULT_SORT_ORDER, // newest first
        )?.use { c ->
            while (c.moveToNext()) {
                val t = TransactionParser.parse(c.getString(0) ?: "", c.getString(1) ?: "", c.getLong(2))
                if (t != null) items.add(t)
            }
        }

        val monthStart = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val thisMonth = items.filter { it.date >= monthStart }
        val spent = thisMonth.filter { it.isDebit }.sumOf { it.amount }
        val received = thisMonth.filter { !it.isDebit }.sumOf { it.amount }
        findViewById<TextView>(R.id.summary).text =
            "This month\nSpent ${money.format(spent)}   ·   Received ${money.format(received)}\n" +
                "${items.size} transactions found"

        findViewById<ListView>(R.id.list).adapter = Adapter(items)
    }

    private inner class Adapter(val items: List<Transaction>) : BaseAdapter() {
        override fun getCount() = items.size
        override fun getItem(i: Int) = items[i]
        override fun getItemId(i: Int) = i.toLong()
        override fun getView(i: Int, convert: View?, parent: ViewGroup): View {
            val v = convert ?: layoutInflater.inflate(R.layout.item_transaction, parent, false)
            val t = items[i]
            v.findViewById<TextView>(R.id.amount).apply {
                text = (if (t.isDebit) "− " else "+ ") + money.format(t.amount)
                setTextColor(if (t.isDebit) Color.parseColor("#C62828") else Color.parseColor("#2E7D32"))
            }
            v.findViewById<TextView>(R.id.meta).text = listOfNotNull(
                t.sender.substringAfter('-'),
                t.account?.let { "A/c ••$it" },
                dateFmt.format(Date(t.date)),
            ).joinToString("  ·  ")
            v.findViewById<TextView>(R.id.body).text = t.body
            return v
        }
    }
}
