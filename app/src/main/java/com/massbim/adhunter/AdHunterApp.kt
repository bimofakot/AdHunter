package com.massbim.adhunter

import android.app.Application
import com.massbim.core.common.crash.CrashRecoveryManager

class AdHunterApp : Application() {

    override fun onCreate() {
        super.onCreate()
        CrashRecoveryManager.install(
            context = this,
            appName = "AdHunter",
            versionName = BuildConfig.VERSION_NAME,
            versionCode = BuildConfig.VERSION_CODE,
        )
    }
}