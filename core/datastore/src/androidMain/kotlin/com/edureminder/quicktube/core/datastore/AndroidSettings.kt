package com.edureminder.quicktube.core.datastore

import android.content.Context
import android.os.Environment
import androidx.datastore.core.DataMigration
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.toMutablePreferences
import androidx.datastore.preferences.preferencesDataStore
import org.koin.android.ext.koin.androidContext
import java.io.File

private const val OLD_DOWNLOAD_FOLDER = "QuickTube"
private const val NEW_DOWNLOAD_FOLDER = "DUO"
private val downloadDirKey = stringPreferencesKey("download_dir")
private val downloadFolderMigrationDoneKey = booleanPreferencesKey("duo_download_folder_migration_done")

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "settings",
    produceMigrations = { context -> listOf(DuoDownloadFolderMigration(context)) },
)

/** One-time, collision-safe move of the legacy default folder. User-selected custom destinations are untouched. */
private class DuoDownloadFolderMigration(context: Context) : DataMigration<Preferences> {
    private val downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
    private val oldDir = File(downloads, OLD_DOWNLOAD_FOLDER)
    private val newDir = File(downloads, NEW_DOWNLOAD_FOLDER)

    override suspend fun shouldMigrate(currentData: Preferences): Boolean =
        currentData[downloadDirKey] == oldDir.absolutePath && currentData[downloadFolderMigrationDoneKey] != true

    override suspend fun migrate(currentData: Preferences): Preferences {
        val migrated = migrateDownloadFolderContents(oldDir, newDir)
        return currentData.toMutablePreferences().apply {
            // Keep the old location as the active folder if any files could not be safely moved.
            this[downloadDirKey] = if (migrated) newDir.absolutePath else oldDir.absolutePath
            this[downloadFolderMigrationDoneKey] = true
        }
    }

    override suspend fun cleanUp() = Unit
}

/** Moves/merges a legacy download folder without overwriting. Failed files remain in the old folder. */
internal fun migrateDownloadFolderContents(oldDir: File, newDir: File): Boolean {
    if (newDir.exists() && !newDir.isDirectory) return false
    if (!oldDir.exists()) return newDir.mkdirs() || newDir.isDirectory
    if (!oldDir.isDirectory) return false
    if (!newDir.exists() && oldDir.renameTo(newDir)) return true
    if (!newDir.mkdirs() && !newDir.isDirectory) return false
    oldDir.listFiles()?.forEach { migrateLegacyEntry(it, newDir) }
    val remaining = oldDir.listFiles()
    if (remaining != null && remaining.isEmpty()) oldDir.delete()
    return !oldDir.exists()
}

private fun migrateLegacyEntry(source: File, destinationParent: File) {
    if (source.isDirectory) {
        var destination = File(destinationParent, source.name)
        if (destination.exists() && !destination.isDirectory) destination = freeMigrationName(destinationParent, source.name)
        if (!destination.exists() && source.renameTo(destination)) return
        if (!destination.mkdirs() && !destination.isDirectory) return
        source.listFiles()?.forEach { migrateLegacyEntry(it, destination) }
        if (source.listFiles()?.isEmpty() == true) source.delete()
        return
    }
    val destination = freeMigrationName(destinationParent, source.name)
    if (source.renameTo(destination)) return
    runCatching {
        source.copyTo(destination, overwrite = false)
        if (source.length() == destination.length()) source.delete()
    }
}

private fun freeMigrationName(parent: File, name: String): File {
    val dot = name.lastIndexOf('.')
    val base = if (dot > 0) name.substring(0, dot) else name
    val extension = if (dot > 0) name.substring(dot) else ""
    var index = 1
    var candidate = File(parent, name)
    while (candidate.exists()) {
        candidate = File(parent, "$base ($index)$extension")
        index++
    }
    return candidate
}

internal actual fun createSettingsDataSource(scope: org.koin.core.scope.Scope): SettingsDataSource = SettingsDataSource(
    scope.androidContext().dataStore,
    File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), NEW_DOWNLOAD_FOLDER).absolutePath,
)
