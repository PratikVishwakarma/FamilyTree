package com.pratik.learning.familyTree

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.work.BackoffPolicy
import androidx.work.Configuration
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.pratik.learning.familyTree.notifications.NotificationHelper.scheduleDailyEventWorker
import com.pratik.learning.familyTree.utils.SyncOnExitWorker
import com.pratik.learning.familyTree.utils.enqueueSyncWork
import com.pratik.learning.familyTree.utils.logger
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class FamilyTreeApp : Application(), DefaultLifecycleObserver, Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
    companion object {
        var isAdmin = false
        var currentUserEmail = ""
    }

    override fun onCreate() {
        super<Application>.onCreate()
        FirebaseAppCheck.getInstance()
            .installAppCheckProviderFactory(
                PlayIntegrityAppCheckProviderFactory.getInstance()
            )
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onStart(owner: LifecycleOwner) {
        super.onStart(owner)
        scheduleDailyEventWorker(this)
    }
    override fun onStop(owner: LifecycleOwner) {
        logger("App onStop called:: calling enqueueSyncWork if Admin: $isAdmin")
        enqueueSyncWork(this)
    }



}