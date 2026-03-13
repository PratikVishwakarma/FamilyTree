package com.pratik.learning.familyTree.presentation.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.pratik.learning.familyTree.navigation.Home
import com.pratik.learning.familyTree.presentation.component.AnimatedAppLogo
import com.pratik.learning.familyTree.presentation.component.AppUpdateDialog
import com.pratik.learning.familyTree.presentation.component.FamilyWordBackground
import com.pratik.learning.familyTree.presentation.component.OfflineDataScreen
import com.pratik.learning.familyTree.presentation.viewmodel.SplashViewModel
import com.pratik.learning.familyTree.utils.GOOGLE_PLAY_STORE_LINK
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    viewModel: SplashViewModel,
    navController: NavController
) {
    val scale = remember { Animatable(0.5f) }
    val mAlpha = remember { Animatable(0f) }

    val isDataLoaded = viewModel.isDataLoaded.collectAsStateWithLifecycle().value
    val dataLoadingMessage = viewModel.dataLoadingMessage.collectAsState().value
    val isDataLoadedLocally = viewModel.isDataLoadedLocally.collectAsState().value

    // Navigate to home when data loaded
    LaunchedEffect(isDataLoaded) {
        if (isDataLoaded) {
            navController.navigate(Home) {
                popUpTo(navController.graph.startDestinationId) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }

    // Animate logo
    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
            )
        }
        launch {
            mAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1000)
            )
        }
    }

    when {
        isDataLoadedLocally -> {
            OfflineDataScreen(
                onRetry = { viewModel.checkInternetAndSync() },
                openNetworkSetting = { viewModel.retryDataSync() },
                onContinueOffline = { viewModel.moveToNextScreen() }
            )
        }

        else -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                FamilyWordBackground()

                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    AnimatedAppLogo()

                    Spacer(modifier = Modifier.height(24.dp))

                    CircularProgressIndicator()

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = dataLoadingMessage,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

