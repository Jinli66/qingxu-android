package com.qingxu.app

import android.app.Application
import com.qingxu.app.data.BackgroundRepository
import com.qingxu.app.data.QingXuRepository
import com.qingxu.app.data.SettingsStore
import com.qingxu.app.data.local.QingXuDatabase
import com.qingxu.app.widget.QingXuWidgetUpdater

class AppContainer(application: Application) {
    val database: QingXuDatabase = QingXuDatabase.create(application)
    val repository: QingXuRepository = QingXuRepository(database)
    val settingsStore: SettingsStore = SettingsStore(application)
    val backgroundRepository: BackgroundRepository = BackgroundRepository(application, settingsStore)
    val widgetUpdater: QingXuWidgetUpdater = QingXuWidgetUpdater(
        application,
        repository,
        settingsStore,
        backgroundRepository,
    )
}

class QingXuApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.backgroundRepository.cleanupPreviews()
    }
}
