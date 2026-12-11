package com.space.fandroid.di

import android.content.Context
import com.space.fandroid.data.db.VnoiDatabase
import com.space.fandroid.data.preferences.ReaderPreferencesRepository
import com.space.fandroid.data.repository.OfflineWikiRepository
import com.space.fandroid.data.remote.RemoteContentManager
import com.space.fandroid.data.repository.WikiRepository
import com.space.fandroid.data.seed.WikiSeedImporter
import kotlinx.serialization.json.Json

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val json: Json = Json {
        ignoreUnknownKeys = true
    }

    val database: VnoiDatabase by lazy {
        VnoiDatabase.getInstance(appContext)
    }

    val preferencesRepository: ReaderPreferencesRepository by lazy {
        ReaderPreferencesRepository(
            context = appContext,
            json = json,
        )
    }

    val remoteContentManager: RemoteContentManager by lazy {
        RemoteContentManager(
            context = appContext,
            preferences = preferencesRepository,
            json = json,
        )
    }

    val seedImporter: WikiSeedImporter by lazy {
        WikiSeedImporter(
            context = appContext,
            database = database,
            preferences = preferencesRepository,
            json = json,
            remoteContentManager = remoteContentManager,
        )
    }

    val wikiRepository: WikiRepository by lazy {
        OfflineWikiRepository(
            articleDao = database.articleDao(),
            studyDao = database.studyDao(),
            preferences = preferencesRepository,
            seedImporter = seedImporter,
        )
    }
}
