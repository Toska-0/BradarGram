package com.exteragram.messenger.utils

import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import com.exteragram.messenger.ExteraFileHandler
import com.exteragram.messenger.plugins.PluginsController
import com.exteragram.messenger.pluginsEngine
import com.exteragram.messenger.pluginsSafeMode
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.FileLog
import org.telegram.messenger.LocaleController
import org.telegram.messenger.R
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.LaunchActivity
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object IntentsController {
    const val SAFE_MODE_INTENT = "com.bradargram.plugins.safemode"
    const val PLUGIN_REPOSITORY_LINK = "exteraPluginRepo"
    const val PLUGIN_REPOSITORY_QUERY_KEY = "c"
    const val PLUGIN_REPOSITORY_GIT_QUERY_KEY = "git"

    fun handleIntent(intent: Intent): Boolean {
        val action = intent.action
        if (SAFE_MODE_INTENT == action) {
            pluginsSafeMode = true
            if (pluginsEngine && PluginsController.getInstance().isInitialized()) {
                PluginsController.getInstance().restart(true)
            }
            return true
        }
        val uri = intent.data ?: return false
        if (Intent.ACTION_VIEW == action) {
            val host = uri.host ?: uri.path ?: ""
            if (PLUGIN_REPOSITORY_LINK == host || uri.toString().startsWith("tg://$PLUGIN_REPOSITORY_LINK")) {
                val username = uri.getQueryParameter(PLUGIN_REPOSITORY_QUERY_KEY)
                val gitUrl = uri.getQueryParameter(PLUGIN_REPOSITORY_GIT_QUERY_KEY)
                val fragment = LaunchActivity.getSafeLastFragment()
                if (fragment != null) {
                    if (!username.isNullOrEmpty()) {
                        PluginsController.getInstance().openRepositoryLink(fragment, username)
                    } else if (!gitUrl.isNullOrEmpty()) {
                        PluginsController.getInstance().openGitRepositoryLink(fragment, gitUrl)
                    }
                }
                return true
            }
            val displayName = resolveDisplayName(uri)
            val ext = displayName.substringAfterLast('.', "").lowercase(Locale.ROOT)
            val fragment = LaunchActivity.getSafeLastFragment()
            if (ext == "plugin" && fragment != null && !AndroidUtilities.isInternalUri(uri)) {
                val tempFile = copyUriToTemp(uri, displayName)
                if (tempFile == null) {
                    BulletinFactory.of(fragment).createErrorBulletin(LocaleController.getString(R.string.ErrorOccurred)).show()
                    return true
                }
                return ExteraFileHandler.open(fragment, tempFile, tempFile.name, null)
            }
        }
        return false
    }

    private fun resolveDisplayName(uri: Uri): String {
        if (ContentResolver.SCHEME_CONTENT == uri.scheme) {
            try {
                ApplicationLoader.applicationContext.contentResolver
                    .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                        if (cursor.moveToFirst()) return cursor.getString(0) ?: "plugin.plugin"
                    }
            } catch (e: Exception) {
                FileLog.e(e)
            }
        }
        return uri.lastPathSegment ?: uri.path ?: "plugin.plugin"
    }

    private fun copyUriToTemp(uri: Uri, name: String): File? {
        return try {
            val tempDir = File(ApplicationLoader.getFilesDirFixed(), "temp").apply { mkdirs() }
            val safeName = name.substringAfterLast('/').ifEmpty { "plugin.plugin" }
            val out = File(tempDir, safeName)
            ApplicationLoader.applicationContext.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(out).use { output -> input.copyTo(output) }
            } ?: return null
            out
        } catch (e: Exception) {
            FileLog.e(e)
            null
        }
    }
}
