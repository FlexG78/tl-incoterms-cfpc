package sn.cfpc.tlincoterms

import android.app.Application
import sn.cfpc.tlincoterms.data.AppDatabase
import sn.cfpc.tlincoterms.native.NotificationHelper

class TLApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
    }
}
