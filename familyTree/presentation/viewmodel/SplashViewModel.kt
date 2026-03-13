package com.pratik.learning.familyTree.presentation.viewmodel

import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.os.Build
import android.provider.Settings
import androidx.lifecycle.viewModelScope
import com.pratik.learning.familyTree.FamilyTreeApp.Companion.isAdmin
import com.pratik.learning.familyTree.data.repository.FamilyTreeRepository
import com.pratik.learning.familyTree.data.repository.SyncState
import com.pratik.learning.familyTree.utils.SyncPrefs.getIsDataUpdateRequired
import com.pratik.learning.familyTree.utils.logger
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val familyTreeRepository: FamilyTreeRepository,
    @ApplicationContext val context: Context
) : BaseViewModel() {

    var relationType = ""

    private val _syncState = MutableStateFlow<SyncState?>(null)
    val syncState: StateFlow<SyncState?> = _syncState

    private val _isDataLoaded = MutableStateFlow(false)
    var isDataLoaded: StateFlow<Boolean> = _isDataLoaded

    private val _error = MutableStateFlow("")
    var error: StateFlow<String> = _error

    private val _isDataLoadedLocally = MutableStateFlow(false)
    val isDataLoadedLocally = _isDataLoadedLocally.asStateFlow()

    private val _dataLoadingMessage = MutableStateFlow("डेटा लोड हो रहा है...")
    val dataLoadingMessage: StateFlow<String> = _dataLoadingMessage



    init {
        logger("init called::")
        addDataDownloadListener()
        viewModelScope.launch(Dispatchers.IO) {
            delay(1000) //delay to get current user
            initiateDataSyncBasedOnUser()
        }
    }

    private fun addDataDownloadListener() {
        familyTreeRepository.dataEventFlow
            .onEach { state ->
                when (state) {
                    is SyncState.LoadedLocalData -> {
                        logger("downloadDataFromServer: LoadedLocalData")
                        _isDataLoadedLocally.value = true
                    }
                    is SyncState.DownloadingStarted -> {
                        logger("downloadDataFromServer: DownloadingStarted")
                        _dataLoadingMessage.value = "डेटा डाउनलोड शुरू हो गया है..."
                        _isDataLoaded.value = false
                    }
                    is SyncState.Downloading -> {
                        logger("downloadDataFromServer: Downloading: ${state.percent} %")
                        _dataLoadingMessage.value = "डेटा डाउनलोड हो रहा है..."
                        _isDataLoaded.value = false
                    }

                    is SyncState.Storing -> {
                        logger("downloadDataFromServer: Storing: ${state.percent} %")
                        _dataLoadingMessage.value = "${state.percent}% डेटा लोड हो गया..."
                        _isDataLoaded.value = false
                    }

                    is SyncState.Success -> {
                        logger("downloadDataFromServer: Success: moving to Home")
                        _isDataLoaded.value = true
                    }

                    is SyncState.Error -> {
                        _isDataLoaded.value = false
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    /**
     * recheck internet because their is no data on the local to show
     * */
    fun retryDataSync() {
        logger("retryDataSync called")
        redirectTONetwork()
    }

    /**
     * user is going to next screen with old data
     * */
    fun moveToNextScreen() {
        _isDataLoaded.value = true
    }

    /**
     * recheck the internet and load the data accordingly
     * */
    fun checkInternetAndSync() {
        viewModelScope.launch(Dispatchers.IO) {
            _isDataLoadedLocally.value = false
            delay(750)
            familyTreeRepository.initializeAppData()
        }
    }

    /**
     * to check the internet connection and sync the data
     * if (admin) then check is data need to upload then download the data
     * else just download the data if required
     * */
    fun initiateDataSyncBasedOnUser() {
        logger("initiateDataSyncBasedOnUser called::")
        viewModelScope.launch(Dispatchers.IO) {
            val verifyInternetAccess = familyTreeRepository.verifyInternetAccess()
            logger("initiateDataSyncBasedOnUser verifyInternetAccess = $verifyInternetAccess")
            if (verifyInternetAccess) {
                if (isAdmin && getIsDataUpdateRequired(context)) {
                    logger("Uploading data to server is required")
                    uploadDataOnServer()
                } else {
                    familyTreeRepository.initializeAppData()
                }
            } else {
                familyTreeRepository.initializeAppData()
            }
        }
    }


    /**
     * start uploading the data on the server and if required download after that
     * */
    private fun uploadDataOnServer() {
        viewModelScope.launch(Dispatchers.IO) {
            _dataLoadingMessage.value = "लोकल डाटा अपलोड हो रहा है..."
            familyTreeRepository.syncDataToFirebase(isAlsoDownload = true)
        }
    }

    /**
     * to open the network settings
     * */
    private fun redirectTONetwork() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            context.startActivity(Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY).apply { addFlags(FLAG_ACTIVITY_NEW_TASK) })
        } else {
            context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).apply { addFlags(FLAG_ACTIVITY_NEW_TASK) })
        }
    }

}

