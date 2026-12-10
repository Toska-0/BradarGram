package com.exteragram.messenger

import com.exteragram.messenger.plugins.PluginsController
import com.exteragram.messenger.utils.chats.ChatUtils
import org.telegram.messenger.MessageObject
import org.telegram.ui.ActionBar.BaseFragment
import org.telegram.ui.Components.MediaActionDrawable
import java.io.File
import java.util.Locale

object ExteraFileHandler {

    @JvmStatic
    fun getFileIcon(file: File?, fileName: String?, fileMessage: MessageObject?): Int {
        val name = fileName?.takeIf { it.isNotEmpty() }?.lowercase(Locale.ROOT) ?: return MediaActionDrawable.ICON_FILE
        return when {
            file != null && PluginsController.isPlugin(file, fileMessage) -> MediaActionDrawable.ICON_PLUGIN
            else -> PluginsController.getFileIconId(fileName)
                .takeIf { it != PluginsController.PLUGIN_FILE_ICON_NONE } ?: MediaActionDrawable.ICON_FILE
        }
    }

    @JvmStatic
    fun open(fragment: BaseFragment, messageObject: MessageObject?): Boolean {
        val fileName = messageObject?.documentName ?: return false
        val path = ChatUtils.getInstance().getPathToMessage(messageObject)
        if (path.isNullOrEmpty()) {
            return false
        }
        return open(fragment, File(path), fileName, messageObject, messageObject)
    }

    @JvmStatic
    fun open(fragment: BaseFragment, file: File, fileName: String?, source: MessageObject?): Boolean {
        return open(fragment, file, fileName, null, source)
    }

    private fun open(fragment: BaseFragment, file: File, fileName: String?, fileMessage: MessageObject?, source: MessageObject?): Boolean {
        val name = fileName?.lowercase(Locale.ROOT) ?: return false
        val path = file.absolutePath
        if (PluginsController.isPlugin(file, fileMessage) || name.endsWith(".plugin") || name.endsWith(".py")) {
            if (source != null) {
                PluginsController.getInstance().showInstallDialog(fragment, source, path)
            } else {
                PluginsController.getInstance().showInstallDialog(fragment, path)
            }
            return true
        }
        return false
    }
}
