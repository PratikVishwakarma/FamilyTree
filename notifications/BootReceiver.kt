package com.pratik.learning.familyTree.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.pratik.learning.familyTree.notifications.NotificationHelper.scheduleDailyEventWorker

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        scheduleDailyEventWorker(context)
    }
}