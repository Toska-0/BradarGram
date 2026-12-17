package com.exteragram.messenger.plugins.ui

import android.content.Context
import android.view.View
import com.exteragram.messenger.preferences.BasePreferencesActivity
import com.exteragram.messenger.plugins.PluginsController
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.ActionBar
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PluginDiagnosticsActivity : BasePreferencesActivity() {
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    companion object {
        private const val MENU_COPY = 1
        private const val MENU_CLEAR = 2
    }

    override fun getTitle(): String = getString(R.string.BradarPluginsDiagnostics)

    override fun createView(context: Context): View {
        val view = super.createView(context)
        val menu = actionBar.createMenu()
        menu.addItem(MENU_COPY, R.drawable.msg_copy)
        menu.addItem(MENU_CLEAR, R.drawable.msg_delete)
        actionBar.setActionBarMenuOnItemClick(object : ActionBar.ActionBarMenuOnItemClick() {
            override fun onItemClick(id: Int) {
                if (id == -1) {
                    finishFragment()
                } else if (id == MENU_COPY) {
                    copyDiagnostics()
                } else if (id == MENU_CLEAR) {
                    PluginsController.getInstance().watchdog.clearLogs()
                    listView.adapter.update(true)
                }
            }
        })
        return view
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        val pc = PluginsController.getInstance()
        val snapshots = pc.watchdog.getDiagnosticsSnapshot()
        val logs = pc.watchdog.getEventLogs()

        items.add(UItem.asHeader(getString(R.string.BradarPluginsPerfHeader)))
        if (snapshots.isEmpty()) {
            items.add(UItem.asShadow(getString(R.string.BradarPluginsLogEmpty)))
        } else {
            for (s in snapshots) {
                val plugin = pc.plugins[s.pluginId]
                val name = plugin?.getName() ?: s.pluginId
                val state = when {
                    s.isNotResponding -> "NOT RESPONDING"
                    plugin?.hasError() == true -> "ERROR"
                    plugin?.isEnabled() == true -> "ON"
                    else -> "OFF"
                }
                val sub = "$state • UI: ${s.totalMainMs} ms • Slow: ${s.slowEvents}" +
                    if (s.lastSlowMs > 0) " (last ${s.lastSlowMs} ms)" else ""
                items.add(UItem.asButton(1000 + s.pluginId.hashCode(), name, sub).setIcon(R.drawable.msg_speed))
            }
            items.add(UItem.asShadow())
        }

        items.add(UItem.asHeader(getString(R.string.BradarPluginsLogHeader)))
        if (logs.isEmpty()) {
            items.add(UItem.asShadow(getString(R.string.BradarPluginsLogEmpty)))
        } else {
            for (log in logs) {
                val time = timeFormat.format(Date(log.timestampMs))
                items.add(UItem.asButton(2000 + log.hashCode(), "[${log.level}] ${log.pluginId} ($time)", log.message))
            }
            items.add(UItem.asShadow())
        }
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id == 0) return
        val text = "${item.text}\n${item.subtext ?: ""}".trim()
        if (text.isNotEmpty()) {
            AlertDialog.Builder(parentActivity, resourceProvider)
                .setTitle(item.text)
                .setMessage(item.subtext ?: "")
                .setPositiveButton(getString(R.string.OK), null)
                .show()
        }
    }

    private fun copyDiagnostics() {
        val pc = PluginsController.getInstance()
        val sb = StringBuilder("BradarGram Plugin Diagnostics\n\n")
        for (s in pc.watchdog.getDiagnosticsSnapshot()) {
            sb.append("${s.pluginId}: ui=${s.totalMainMs}ms, slow=${s.slowEvents}, last=${s.lastSlowMs}ms\n")
        }
        sb.append("\nLogs:\n")
        for (log in pc.watchdog.getEventLogs()) {
            sb.append("${timeFormat.format(Date(log.timestampMs))} [${log.level}] ${log.pluginId}: ${log.message}\n")
        }
        AndroidUtilities.addToClipboard(sb.toString())
        BulletinFactory.of(this).createCopyBulletin(getString(R.string.TextCopied)).show()
    }
}
