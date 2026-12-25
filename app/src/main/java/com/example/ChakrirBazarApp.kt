package com.example

import android.app.Application
import com.example.data.local.ChakrirBazarDatabase
import com.example.data.local.PreferencesManager
import com.example.data.local.SecureTokenStore
import com.example.data.pdf.SamplePdfGenerator
import com.example.data.repository.ChakrirBazarRepository

class AppContainer(application: Application) {
    private val database = ChakrirBazarDatabase.getInstance(application)
    val preferencesManager = PreferencesManager(application)
    val secureTokenStore = SecureTokenStore(application)
    val pdfGenerator = SamplePdfGenerator(application)

    val repository = ChakrirBazarRepository(
        jobDao = database.jobDao(),
        bookDao = database.bookDao(),
        bookmarkDao = database.bookmarkDao(),
        readerDao = database.readerDao(),
        downloadDao = database.downloadDao(),
        notificationDao = database.notificationDao(),
        prefsManager = preferencesManager,
        tokenStore = secureTokenStore,
        pdfGenerator = pdfGenerator
    )
}

class ChakrirBazarApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
