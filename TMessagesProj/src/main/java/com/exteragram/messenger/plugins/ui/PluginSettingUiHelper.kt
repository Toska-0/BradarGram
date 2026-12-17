package com.exteragram.messenger.plugins.ui

import android.app.Dialog
import android.text.InputType
import android.util.TypedValue
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.exteragram.messenger.plugins.Plugin
import com.exteragram.messenger.plugins.PluginsController
import com.exteragram.messenger.plugins.models.DividerSetting
import com.exteragram.messenger.plugins.models.HeaderSetting
import com.exteragram.messenger.plugins.models.InputSetting
import com.exteragram.messenger.plugins.models.SelectorSetting
import com.exteragram.messenger.plugins.models.SettingItem
import com.exteragram.messenger.plugins.models.SwitchSetting
import com.exteragram.messenger.plugins.models.TextSetting
import com.exteragram.messenger.preferences.BasePreferencesActivity
import com.exteragram.messenger.utils.text.LocaleUtils
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Cells.NotificationsCheckCell
import org.telegram.ui.Cells.RadioColorCell
import org.telegram.ui.Cells.TextCell
import org.telegram.ui.Cells.TextCheckCell
import org.telegram.ui.Components.EditTextBoldCursor
import org.telegram.ui.Components.LayoutHelper
import org.telegram.ui.Components.UItem
import java.util.Objects

internal object PluginSettingUiHelper {

    fun negativeStableId(item: SettingItem): Int {
        val raw = when (item) {
            is SwitchSetting -> Objects.hash("switch", item.key)
            is InputSetting -> Objects.hash("input", item.key)
            is SelectorSetting -> Objects.hash("selector", item.key)
            is HeaderSetting -> Objects.hash("header", item.text)
            is DividerSetting -> Objects.hash("divider", item.text)
            is TextSetting -> Objects.hash("text", item.text)
            else -> item.hashCode()
        }
        val pos = (raw and 0x3FFFFFFF).let { if (it == 0) 1 else it }
        return -pos
    }

    fun buildUItem(plugin: Plugin, settingDef: SettingItem, fragment: BasePreferencesActivity): UItem? {
        val iconResId = settingDef.icon
            ?.takeIf { it.isNotEmpty() }
            ?.let { iconName ->
                val ctx = ApplicationLoader.applicationContext
                ctx.resources.getIdentifier(iconName, "drawable", ctx.packageName)
            } ?: 0

        val item = when (settingDef) {
            is HeaderSetting -> settingDef.text?.let { UItem.asHeader(it) }
            is SwitchSetting -> {
                val key = settingDef.key
                val text = settingDef.text
                if (key != null && text != null) {
                    val value = PluginsController.getInstance().getPluginSettingBoolean(plugin.getId(), key, settingDef.defaultValue)
                    UItem.asCheck(0, text).apply {
                        setChecked(value)
                        drawLine = false
                        settingDef.subtext?.let {
                            textValue = it
                            multiline = true
                        }
                        if (iconResId != 0) this.iconResId = iconResId
                        object2 = key
                    }
                } else null
            }
            is InputSetting -> {
                val key = settingDef.key
                val text = settingDef.text
                if (key != null && text != null) {
                    val value = PluginsController.getInstance().getPluginSettingString(plugin.getId(), key, settingDef.defaultValue)
                    UItem.asButton(0, text, value).apply {
                        if (iconResId != 0) this.iconResId = iconResId
                        object2 = key
                    }
                } else null
            }
            is SelectorSetting -> {
                val key = settingDef.key
                val text = settingDef.text
                if (key != null && text != null && settingDef.items.isNotEmpty()) {
                    var value = PluginsController.getInstance().getPluginSettingInt(plugin.getId(), key, settingDef.defaultValue)
                    if (value !in settingDef.items.indices) {
                        value = settingDef.defaultValue.coerceIn(settingDef.items.indices)
                        PluginsController.getInstance().setPluginSetting(plugin.getId(), key, value)
                    }
                    val arr = settingDef.items.map { it }.toTypedArray()
                    UItem.asButton(0, text, arr[value]).apply {
                        texts = arr
                        intValue = value
                        if (iconResId != 0) this.iconResId = iconResId
                        object2 = key
                    }
                } else null
            }
            is TextSetting -> UItem.asButton(0, settingDef.text).apply {
                if (iconResId != 0) this.iconResId = iconResId
                accent = settingDef.accent
                red = settingDef.red
                if (!settingDef.subtext.isNullOrEmpty()) {
                    subtext = settingDef.subtext
                    intValue = 60
                }
            }
            is DividerSetting -> {
                val formatted = settingDef.text?.let { LocaleUtils.fullyFormatText(it, fragment, null) } ?: ""
                UItem.asShadow(formatted)
            }
            else -> null
        } ?: return null

        item.id = negativeStableId(settingDef)
        item.settingItem = settingDef
        return item
    }

    fun handleClick(fragment: BasePreferencesActivity, plugin: Plugin, item: UItem, view: View) {
        if (!PluginsController.getInstance().isPluginActive(plugin)) return
        val settingItem = item.settingItem ?: return
        if (settingItem is TextSetting) {
            settingItem.onClickCallback?.let { runCatching { it.call(view) } }
            return
        }
        val key = item.object2 as? String ?: return
        when (view) {
            is TextCheckCell -> toggleSwitch(plugin, item, key, !view.isChecked) { view.isChecked = it }
            is NotificationsCheckCell -> toggleSwitch(plugin, item, key, !view.isChecked) { view.isChecked = it }
            is TextCell -> when (settingItem) {
                is SelectorSetting -> showSelectorDialog(fragment, plugin, item, view, key)
                is InputSetting -> showStringInputDialog(fragment, plugin, item, view, key)
            }
        }
    }

    private fun toggleSwitch(plugin: Plugin, item: UItem, key: String, newValue: Boolean, setChecked: (Boolean) -> Unit) {
        setChecked(newValue)
        item.setChecked(newValue)
        val onChange = (item.settingItem as? SwitchSetting)?.onChangeCallback
        PluginsController.runOnPluginsQueue {
            PluginsController.getInstance().setPluginSettingAndTriggerOnChange(plugin.getId(), key, newValue, onChange)
        }
    }

    private fun showStringInputDialog(fragment: BasePreferencesActivity, plugin: Plugin, item: UItem, view: View, key: String) {
        val inputSetting = item.settingItem as? InputSetting ?: return
        val act = fragment.parentActivity ?: return
        val rp = fragment.resourceProvider
        var dialog: AlertDialog? = null
        val container = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        inputSetting.subtext?.let { subtext ->
            container.addView(TextView(act).apply {
                setTextColor(Theme.getColor(Theme.key_dialogTextBlack, rp))
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16f)
                text = subtext
            }, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 24f, 5f, 24f, 12f))
        }
        val editText = EditTextBoldCursor(act).apply {
            lineYFix = true
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18f)
            setText(PluginsController.getInstance().getPluginSettingString(plugin.getId(), key, inputSetting.defaultValue))
            setTextColor(Theme.getColor(Theme.key_dialogTextBlack, rp))
            setHintColor(Theme.getColor(Theme.key_groupcreate_hintText, rp))
            setHintText(getString(R.string.EnterValue))
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            setPadding(0, AndroidUtilities.dp(6f), 0, AndroidUtilities.dp(6f))
        }
        container.addView(editText, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 24f, 0f, 24f, 10f))
        val onDone = {
            val text = editText.text?.toString().orEmpty()
            dialog?.dismiss()
            (view as? TextCell)?.setValue(text, true)
            PluginsController.runOnPluginsQueue {
                PluginsController.getInstance().setPluginSettingAndTriggerOnChange(plugin.getId(), key, text, inputSetting.onChangeCallback)
            }
        }
        dialog = AlertDialog.Builder(act, rp).apply {
            setTitle(item.text)
            makeCustomMaxHeight()
            setView(container)
            setWidth(AndroidUtilities.dp(292f))
            setPositiveButton(getString(R.string.Done)) { _, _ -> onDone() }
            setNegativeButton(getString(R.string.Cancel)) { d, _ -> d.dismiss() }
        }.create().apply {
            setOnDismissListener { AndroidUtilities.hideKeyboard(editText) }
            setOnShowListener { editText.requestFocus(); editText.setSelection(editText.length()); AndroidUtilities.showKeyboard(editText) }
            setDismissDialogByButtons(false)
        }
        fragment.showDialog(dialog)
    }

    private fun showSelectorDialog(fragment: BasePreferencesActivity, plugin: Plugin, item: UItem, view: View, key: String) {
        val selectorSetting = item.settingItem as? SelectorSetting ?: return
        val act = fragment.parentActivity ?: return
        val rp = fragment.resourceProvider
        var dialog: Dialog? = null
        val linearLayout = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        val itemsList = selectorSetting.items
        val currentValue = PluginsController.getInstance().getPluginSettingInt(plugin.getId(), key, selectorSetting.defaultValue)
        for (i in itemsList.indices) {
            val cell = RadioColorCell(act).apply {
                setPadding(AndroidUtilities.dp(4f), 0, AndroidUtilities.dp(4f), 0)
                setCheckColor(Theme.getColor(Theme.key_radioBackground, rp), Theme.getColor(Theme.key_dialogRadioBackgroundChecked, rp))
                setTextAndValue(itemsList[i], currentValue == i)
                background = Theme.createSelectorDrawable(Theme.getColor(Theme.key_listSelector, rp), Theme.RIPPLE_MASK_ALL)
                setOnClickListener {
                    dialog?.dismiss()
                    (view as? TextCell)?.setValue(itemsList[i], true)
                    PluginsController.runOnPluginsQueue {
                        PluginsController.getInstance().setPluginSettingAndTriggerOnChange(plugin.getId(), key, i, selectorSetting.onChangeCallback)
                    }
                }
            }
            linearLayout.addView(cell)
        }
        dialog = AlertDialog.Builder(act, rp).apply {
            setTitle(item.text)
            setView(linearLayout)
            setNegativeButton(getString(R.string.Cancel), null)
        }.create()
        fragment.showDialog(dialog)
    }
}
