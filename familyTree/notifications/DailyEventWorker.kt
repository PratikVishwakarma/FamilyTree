package com.pratik.learning.familyTree.notifications

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.pratik.learning.familyTree.data.repository.FamilyTreeRepository
import com.pratik.learning.familyTree.utils.logger
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class DailyEventWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val repository: FamilyTreeRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        logger("DailyEventWorker:: doWork")
        repository.checkAndSendEventNotification()
        return Result.success()
    }
}