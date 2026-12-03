package com.odakkampi.app

import android.app.Application
import com.odakkampi.app.data.Repo
import com.odakkampi.app.notify.TimerAlarm

class OdakApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Repo.init(this)
        TimerAlarm.createChannel(this)
    }
}
