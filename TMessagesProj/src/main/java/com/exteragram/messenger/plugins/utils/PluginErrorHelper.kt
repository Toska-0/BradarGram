package com.exteragram.messenger.plugins.utils

import android.text.TextUtils
import com.exteragram.messenger.utils.AppUtils
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.LocaleController
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.ActionBar.BaseFragment
import org.telegram.ui.Components.BulletinFactory
import java.util.regex.Pattern

object PluginErrorHelper {
    data class Diagnosis(val shortReason: String, val detailedReason: String, val rawReport: String)

    private val MODULE_PATTERN = Pattern.compile("No module named ['\"]([^'\"]+)['\"]")
    private val SYNTAX_PATTERN = Pattern.compile("(?:line |\\(?,\\s*line )(\\d+)")
    private val ATTR_PATTERN = Pattern.compile("(?:has no attribute|cannot import name) ['\"]([^'\"]+)['\"]")
    private val REQ_VER_PATTERN = Pattern.compile("(?:requires|needs).*?(\\d+\\.\\d+(?:\\.\\d+)?)", Pattern.CASE_INSENSITIVE)

    @JvmStatic
    fun diagnose(throwable: Throwable?): Diagnosis {
        val raw = AppUtils.stackTraceToString(throwable)
        return diagnoseRaw(raw, throwable?.message)
    }

    @JvmStatic
    fun diagnoseRaw(rawTrace: String?, fallbackMessage: String? = null): Diagnosis {
        val text = (rawTrace ?: fallbackMessage ?: "").trim()
        val lower = text.lowercase()
        val ru = LocaleController.getInstance().currentLocale?.language?.startsWith("ru") == true

        if (lower.contains("modulenotfounderror") || lower.contains("no module named")) {
            val m = MODULE_PATTERN.matcher(text)
            val mod = if (m.find()) m.group(1) else "?"
            val shortMsg = if (ru) "Не найден модуль Python: «$mod»" else "Missing Python module: '$mod'"
            val detail = if (ru) {
                "Плагин пытается импортировать библиотеку «$mod», но она не установлена.\n\n" +
                    "Как исправить: проверьте зависимости (__requirements__) или включите установку пакетов pip / переустановите плагин."
            } else {
                "The plugin tried to import '$mod', which is not installed.\n\n" +
                    "Fix: check plugin dependencies (__requirements__) or enable pip / reinstall the plugin."
            }
            return Diagnosis(shortMsg, detail, text)
        }
        if (lower.contains("syntaxerror") || lower.contains("indentationerror") || lower.contains("taberror")) {
            val m = SYNTAX_PATTERN.matcher(text)
            val line = if (m.find()) m.group(1) else null
            val shortMsg = if (ru) {
                if (line != null) "Ошибка синтаксиса в коде плагина (строка $line)" else "Ошибка синтаксиса в коде плагина"
            } else {
                if (line != null) "Syntax error in plugin code (line $line)" else "Syntax error in plugin code"
            }
            val detail = if (ru) {
                "$shortMsg.\n\nФайл плагина повреждён, скачан не полностью или содержит ошибку Python. Отправьте отчёт разработчику плагина."
            } else {
                "$shortMsg.\n\nThe plugin file may be corrupted or contains invalid Python syntax. Send the report to the plugin author."
            }
            return Diagnosis(shortMsg, detail, text)
        }
        if (lower.contains("nosuchmethoderror") || lower.contains("classnotfoundexception") ||
            lower.contains("nosuchfielderror") || lower.contains("attributeerror") || lower.contains("cannot import name")
        ) {
            val m = ATTR_PATTERN.matcher(text)
            val attr = if (m.find()) m.group(1) else null
            val shortMsg = if (ru) {
                if (attr != null) "Несовместимость с клиентом: не найден «$attr»" else "Несовместимость плагина с этой версией клиента"
            } else {
                if (attr != null) "Client incompatibility: '$attr' not found" else "Incompatible with this client version"
            }
            val detail = if (ru) {
                "$shortMsg.\n\nПлагин обращается к методу или классу Telegram/exteraGram, который изменился или отсутствует в текущей версии BradarGram. Требуется обновление самого плагина."
            } else {
                "$shortMsg.\n\nThe plugin references a Telegram/client API symbol that changed or is missing in this BradarGram version. The plugin needs an update."
            }
            return Diagnosis(shortMsg, detail, text)
        }
        if (lower.contains("app_version") || lower.contains("min_version") || lower.contains("sdk_version") || lower.contains("sdk version") || lower.contains("app version")) {
            val m = REQ_VER_PATTERN.matcher(text)
            val ver = if (m.find()) m.group(1) else null
            val shortMsg = if (ru) {
                if (ver != null) "Требуется более новая версия клиента/SDK ($ver)" else "Несовместимая версия клиента или Python SDK"
            } else {
                if (ver != null) "Requires newer client or SDK version ($ver)" else "Incompatible client or Python SDK version"
            }
            val detail = if (ru) {
                "$shortMsg.\n\nВ манифесте плагина указана минимальная версия Telegram или Python SDK, которая не совпадает с установленной."
            } else {
                "$shortMsg.\n\nThe plugin manifest requires a different client or Python SDK version."
            }
            return Diagnosis(shortMsg, detail, text)
        }
        return diagnoseOther(text, lower, ru, fallbackMessage)
    }
    private fun diagnoseOther(text: String, lower: String, ru: Boolean, fallbackMessage: String?): Diagnosis {
        if (lower.contains("permissionerror") || lower.contains("securityexception") || lower.contains("missing the")) {
            val shortMsg = if (ru) "Недостаточно прав или доступ запрещён" else "Permission denied or blocked operation"
            val detail = if (ru) {
                "Плагин попытался выполнить действие, для которого не хватает системных прав или разрешений безопасности."
            } else {
                "The plugin attempted an operation without sufficient permissions."
            }
            return Diagnosis(shortMsg, detail, text)
        }
        if (lower.contains("pip") || lower.contains("sslerror") || lower.contains("connectionerror") || lower.contains("timeout")) {
            val shortMsg = if (ru) "Ошибка сети или установки зависимостей (pip)" else "Network or dependency (pip) installation error"
            val detail = if (ru) {
                "Не удалось скачать нужные библиотеки или установить сетевое соединение при запуске плагина. Проверьте интернет/VPN и попробуйте включить снова."
            } else {
                "Failed to download required libraries or connect to the network while starting the plugin. Check your connection and retry."
            }
            return Diagnosis(shortMsg, detail, text)
        }
        val tailLine = text.lines().lastOrNull { it.isNotBlank() }?.take(160)
            ?: fallbackMessage?.take(160)
            ?: if (ru) "Неизвестная ошибка при запуске плагина" else "Unknown plugin error"
        val shortMsg = if (ru) "Ошибка запуска: $tailLine" else "Startup error: $tailLine"
        val detail = if (ru) {
            "При инициализации или включении плагина возникло исключение:\n\n$tailLine\n\nСкопируйте полный отчёт и отправьте автору плагина."
        } else {
            "An exception occurred while initializing or enabling the plugin:\n\n$tailLine\n\nCopy the full report to share with the plugin author."
        }
        return Diagnosis(shortMsg, detail, text)
    }

    @JvmStatic
    fun showErrorDialog(fragment: BaseFragment?, pluginName: String, rawOrThrowable: Any?) {
        val activity = fragment?.parentActivity ?: return
        val diag = when (rawOrThrowable) {
            is Throwable -> diagnose(rawOrThrowable)
            is String -> diagnoseRaw(rawOrThrowable)
            else -> diagnoseRaw(null)
        }
        val body = "${diag.shortReason}\n\n${diag.detailedReason}"
        val builder = AlertDialog.Builder(activity, fragment.resourceProvider)
            .setTitle("${LocaleController.getString(R.string.PluginErrorDialogTitle)}: $pluginName")
            .setMessage(body)
            .setPositiveButton(LocaleController.getString(R.string.OK), null)
        if (!TextUtils.isEmpty(diag.rawReport)) {
            builder.setNeutralButton(LocaleController.getString(R.string.PluginErrorCopyReport)) { _, _ ->
                if (AndroidUtilities.addToClipboard(diag.rawReport)) {
                    BulletinFactory.of(fragment).createCopyBulletin(LocaleController.getString(R.string.TextCopied)).show()
                }
            }
        }
        fragment.showDialog(builder.create())
    }
}
