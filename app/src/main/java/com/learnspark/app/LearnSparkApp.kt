package com.learnspark.app

import android.app.Application
import com.learnspark.app.audio.SoundManager
import com.learnspark.app.data.prefs.UserPrefs
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class LearnSparkApp : Application() {

    @Inject lateinit var prefs: UserPrefs

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        // SoundManager is a plain Kotlin object; initialize it once with the
        // application context, then load the persisted "sound enabled" pref.
        SoundManager.init(this)
        appScope.launch {
            SoundManager.soundEnabled = prefs.soundEnabled.first()
        }
    }
}
