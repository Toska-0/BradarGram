/*

 This is the source code of exteraGram for Android.

 We do not and cannot prevent the use of our code,
 but be respectful and credit the original author.

 Copyright @exteraGram, 2022-2026

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.exteragram.messenger.plugins.utils

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Looper
import androidx.core.content.edit
import com.exteragram.messenger.plugins.Plugin
import com.exteragram.messenger.plugins.PluginsController
import com.exteragram.messenger.plugins.pip.PipController
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.FileLog
import org.telegram.messenger.LocaleController
import org.telegram.messenger.NotificationCenter
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.LaunchActivity
import java.io.File
import java.util.ArrayDeque
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.ScheduledThreadPoolExecutor
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlin.system.exitProcess

class PluginsWatchdog(private val controller: PluginsController) {
    data class PerfSnapshot(
        val pluginId: String,
        val totalMainMs: Long,
        val slowEvents: Int,
        val lastSlowMs: Long,
        val isNotResponding: Boolean
    )

    data class WatchdogEvent(
        val timestampMs: Long,
        val pluginId: String,
        val level: String,
        val message: String
    )

    private data class ExecutionInfo(val pluginId: String, val startNanos: Long)
    private data class Frame(val pluginId: String, val mainEnterNanos: Long)

    private val executingPlugins = ConcurrentHashMap<Thread, ExecutionInfo>()
    private val frozenExecutions = ConcurrentHashMap<Thread, ExecutionInfo>()
    private val frames = ThreadLocal.withInitial { ArrayDeque<Frame>() }
    private val mainThreadNanos = ConcurrentHashMap<String, AtomicLong>()
    private val totalMainNanos = ConcurrentHashMap<String, AtomicLong>()
    private val overBudgetWindows = ConcurrentHashMap<String, AtomicInteger>()
    private val slowEventCounts = ConcurrentHashMap<String, AtomicInteger>()
    private val lastSlowMillis = ConcurrentHashMap<String, Long>()
    private val loggedSlow = ConcurrentHashMap.newKeySet<String>()
    private val alertedSlow = ConcurrentHashMap.newKeySet<String>()
    private val eventLog = ArrayDeque<WatchdogEvent>()
    private val mainThread = Looper.getMainLooper().thread
    private var scheduler: ScheduledExecutorService? = null
    private var budgetSweep: ScheduledFuture<*>? = null
    private var executionSweep: ScheduledFuture<*>? = null
    @Volatile
    private var lastActivityNanos = 0L

    fun start() {
        val currentScheduler = scheduler
        if (currentScheduler == null || currentScheduler.isShutdown) {
            scheduler = ScheduledThreadPoolExecutor(1).apply {
                removeOnCancelPolicy = true
            }
        }
        lastActivityNanos = System.nanoTime()
        ensureSweeping()
    }

    @Synchronized
    private fun ensureSweeping() {
        val active = scheduler ?: return
        if (budgetSweep == null) {
            try {
                budgetSweep = active.scheduleWithFixedDelay(::sweepMainThreadBudget, 1000L, 1000L, TimeUnit.MILLISECONDS)
                executionSweep = active.scheduleWithFixedDelay(::sweepExecutions, 500L, 500L, TimeUnit.MILLISECONDS)
            } catch (_: RejectedExecutionException) {
            }
        }
    }

    @Synchronized
    private fun stopSweepingIfIdle(now: Long) {
        if (executingPlugins.isNotEmpty() || now - lastActivityNanos < 5_000_000_000L) return
        budgetSweep?.cancel(false)
        budgetSweep = null
        executionSweep?.cancel(false)
        executionSweep = null
    }

    fun stop() {
        budgetSweep?.cancel(false)
        budgetSweep = null
        executionSweep?.cancel(false)
        executionSweep = null
        mainThreadNanos.clear()
        overBudgetWindows.clear()
        lastSlowMillis.clear()
        loggedSlow.clear()
        alertedSlow.clear()
        scheduler?.shutdownNow()
        scheduler = null
        for (info in frozenExecutions.values) {
            controller.plugins[info.pluginId]?.setNotResponding(false)
        }
        frozenExecutions.clear()
        executingPlugins.clear()
    }

    fun onPluginExecutionStarted(pluginId: String?) {
        if (pluginId == null) return
        val thread = Thread.currentThread()
        val now = System.nanoTime()
        val mainEnter = if (thread === mainThread) now else 0L
        val stack = frames.get() ?: ArrayDeque<Frame>().also { frames.set(it) }
        stack.push(Frame(pluginId, mainEnter))
        if (stack.size != 1) return

        val info = ExecutionInfo(pluginId, now)
        executingPlugins[thread] = info
        lastActivityNanos = now
        if (budgetSweep == null && scheduler != null) ensureSweeping()
        val previousFrozen = frozenExecutions.remove(thread)
        if (previousFrozen != null) {
            if (previousFrozen.pluginId == pluginId) {
                frozenExecutions[thread] = info
            } else if (frozenExecutions.values.none { it.pluginId == previousFrozen.pluginId }) {
                controller.plugins[previousFrozen.pluginId]?.setNotResponding(false)
                NotificationCenter.getGlobalInstance().postNotificationNameOnUIThread(NotificationCenter.pluginIsNotResponding)
            }
        }
    }

    fun onPluginExecutionFinished(pluginId: String) {
        val thread = Thread.currentThread()
        val stack = frames.get()
        val top = stack?.peek()
        if (top != null && top.pluginId == pluginId) {
            stack.pop()
            if (top.mainEnterNanos != 0L) {
                val delta = System.nanoTime() - top.mainEnterNanos
                mainThreadNanos.computeIfAbsent(pluginId) { AtomicLong() }.addAndGet(delta)
                totalMainNanos.computeIfAbsent(pluginId) { AtomicLong() }.addAndGet(delta)
            }
            if (stack.isNotEmpty()) return
        }
        val info = executingPlugins[thread]
        if (info != null && info.pluginId == pluginId && executingPlugins.remove(thread, info)) {
            lastActivityNanos = System.nanoTime()
            val frozen = frozenExecutions.remove(thread)
            if (frozen != null && frozenExecutions.values.none { it.pluginId == frozen.pluginId }) {
                controller.plugins[frozen.pluginId]?.setNotResponding(false)
                NotificationCenter.getGlobalInstance().postNotificationNameOnUIThread(NotificationCenter.pluginIsNotResponding)
            }
        }
    }

    private fun sweepMainThreadBudget() {
        for ((pluginId, counter) in mainThreadNanos) {
            val spent = counter.getAndSet(0L)
            val streak = overBudgetWindows.computeIfAbsent(pluginId) { AtomicInteger() }
            if (spent < MAIN_BUDGET_NANOS) {
                if (streak.get() == 0) {
                    lastSlowMillis.remove(pluginId)
                }
                streak.set(0)
                continue
            }
            val millis = spent / 1_000_000L
            lastSlowMillis[pluginId] = millis
            slowEventCounts.computeIfAbsent(pluginId) { AtomicInteger() }.incrementAndGet()
            logEvent(pluginId, "WARN", "Main thread spike: ${millis}ms/s")
            if (streak.incrementAndGet() < SLOW_WINDOWS_BEFORE_ALERT) {
                continue
            }
            streak.set(0)
            if (loggedSlow.add(pluginId)) {
                FileLog.e("PluginsWatchdog: plugin $pluginId is holding the main thread for ${millis}ms/s")
            }
            NotificationCenter.getGlobalInstance()
                .postNotificationNameOnUIThread(NotificationCenter.pluginIsNotResponding)
            val activity = LaunchActivity.getSafeLastFragment()?.parentActivity
            if (activity != null && alertedSlow.add(pluginId) && !isWarningMuted(pluginId)) {
                showSlowingDownAlert(pluginId, activity, millis)
            }
        }
    }

    private fun sweepExecutions() {
        val now = System.nanoTime()
        for ((thread, info) in executingPlugins) {
            if (now - info.startNanos < 5_000_000_000L) continue
            if (frozenExecutions.putIfAbsent(thread, info) != null) continue
            val plugin = controller.plugins[info.pluginId]
            if (plugin != null && !plugin.isNotResponding()) {
                plugin.setNotResponding(true)
                NotificationCenter.getGlobalInstance()
                    .postNotificationNameOnUIThread(NotificationCenter.pluginIsNotResponding)
            }
        }
        stopSweepingIfIdle(now)
    }

    fun getLastSlowMillis(pluginId: String?): Long = if (pluginId == null) 0L else lastSlowMillis[pluginId] ?: 0L

    fun isWarningMuted(pluginId: String?): Boolean =
        pluginId != null && controller.preferences.getBoolean("watchdog_muted_$pluginId", false)

    fun setWarningMuted(pluginId: String?, muted: Boolean) {
        if (pluginId == null) return
        controller.preferences.edit { putBoolean("watchdog_muted_$pluginId", muted) }
        if (!muted) alertedSlow.remove(pluginId)
    }

    private fun showSlowingDownAlert(pluginId: String, activity: Activity, millisPerSecond: Long) {
        val displayName = controller.plugins[pluginId]?.getName() ?: pluginId
        AndroidUtilities.runOnUIThread {
            if (activity.isFinishing) return@runOnUIThread
            try {
                AlertDialog.Builder(activity)
                    .setTitle(LocaleController.getString(R.string.PluginSlowingDownTitle))
                    .setMessage(LocaleController.formatString(R.string.PluginSlowingDownMessage, displayName, millisPerSecond))
                    .setPositiveButton(LocaleController.getString(R.string.Disable)) { _, _ ->
                        disablePluginPref(pluginId)
                        controller.setPluginEnabled(pluginId, false, null)
                    }
                    .setNeutralButton(LocaleController.getString(R.string.PluginWatchdogMute)) { _, _ ->
                        setWarningMuted(pluginId, true)
                        LaunchActivity.getSafeLastFragment()?.let { frag ->
                            BulletinFactory.of(frag).createSimpleBulletin(
                                R.raw.chats_infotip,
                                LocaleController.formatString(R.string.PluginWatchdogMuted, displayName)
                            ).show()
                        }
                    }
                    .setNegativeButton(LocaleController.getString(R.string.Cancel), null)
                    .show()
            } catch (t: Throwable) {
                FileLog.e("PluginsWatchdog: cannot show slowing-down alert", t)
            }
        }
    }

    fun forceDisablePlugin(pluginId: String, activity: Activity?) {
        disablePluginPref(pluginId)
        restartApp(activity)
    }

    fun forceDeletePlugin(pluginId: String, activity: Activity?) {
        disablePluginPref(pluginId)
        PluginsController.setPluginPinned(pluginId, false)
        controller.cleanupPlugin(pluginId)
        try {
            PipController.uninstallDependencies(pluginId)
        } catch (e: Exception) {
            FileLog.e("Failed to uninstall dependencies for frozen plugin $pluginId", e)
        }
        controller.clearPluginSettingsPreferences(pluginId, true)
        File(controller.pluginsDir, "$pluginId.py").delete()
        controller.plugins.remove(pluginId)
        controller.notifyPluginsChanged()
        restartApp(activity)
    }

    fun logEvent(pluginId: String, level: String, message: String) {
        synchronized(eventLog) {
            if (eventLog.size >= 120) {
                eventLog.removeFirst()
            }
            eventLog.addLast(WatchdogEvent(System.currentTimeMillis(), pluginId, level, message))
        }
    }

    fun getDiagnosticsSnapshot(): List<PerfSnapshot> {
        val ids = LinkedHashSet<String>()
        ids.addAll(controller.plugins.keys)
        ids.addAll(totalMainNanos.keys)
        ids.addAll(slowEventCounts.keys)
        return ids.map { id ->
            val plugin = controller.plugins[id]
            PerfSnapshot(
                pluginId = id,
                totalMainMs = (totalMainNanos[id]?.get() ?: 0L) / 1_000_000L,
                slowEvents = slowEventCounts[id]?.get() ?: 0,
                lastSlowMs = lastSlowMillis[id] ?: 0L,
                isNotResponding = plugin?.isNotResponding() == true
            )
        }.sortedWith(compareByDescending<PerfSnapshot> { it.slowEvents }.thenByDescending { it.totalMainMs })
    }

    fun getEventLogs(): List<WatchdogEvent> = synchronized(eventLog) { eventLog.toList().asReversed() }

    fun clearLogs() {
        synchronized(eventLog) { eventLog.clear() }
        slowEventCounts.clear()
        totalMainNanos.clear()
        lastSlowMillis.clear()
    }

    private fun disablePluginPref(pluginId: String) {
        controller.preferences.edit {
            putBoolean(PluginsController.PREF_PLUGIN_ENABLED_KEY_PREFIX + pluginId, false)
        }
    }

    private fun restartApp(activity: Activity?) {
        AndroidUtilities.runOnUIThread({
            if (activity != null) {
                val pm: PackageManager = activity.packageManager
                val intent: Intent? = pm.getLaunchIntentForPackage(activity.packageName)
                activity.finishAffinity()
                if (intent != null) {
                    activity.startActivity(intent)
                }
            }
            exitProcess(0)
        }, 200)
    }

    companion object {
        private const val MAIN_BUDGET_NANOS = 250L * 1_000_000L
        private const val SLOW_WINDOWS_BEFORE_ALERT = 3

        @JvmStatic
        fun showNotRespondingAlert(plugin: Plugin) {
            val fragment = LaunchActivity.getSafeLastFragment() ?: return
            val activity = fragment.parentActivity
            val builder = AlertDialog.Builder(activity, fragment.resourceProvider)
                .setTitle(
                    LocaleController.formatString(
                        R.string.PluginIsNotRespondingAlert,
                        plugin.getName()
                    )
                )
                .setItems(
                    arrayOf(
                        LocaleController.getString(R.string.WaitMore),
                        LocaleController.getString(R.string.Disable),
                        LocaleController.getString(R.string.Delete)
                    ),
                    intArrayOf(
                        R.drawable.msg_recent,
                        R.drawable.msg_block,
                        R.drawable.msg_delete
                    )
                ) { _, which ->
                    if (which == 1) {
                        PluginsController.getInstance().watchdog.forceDisablePlugin(
                            plugin.getId(),
                            activity
                        )
                    } else if (which == 2) {
                        PluginsController.getInstance().watchdog.forceDeletePlugin(
                            plugin.getId(),
                            activity
                        )
                    }
                }

            val dialog = builder.create()
            dialog.show()
            dialog.setItemColor(
                dialog.itemsCount - 1,
                Theme.getColor(Theme.key_text_RedBold),
                Theme.getColor(Theme.key_text_RedRegular)
            )
        }
    }
}