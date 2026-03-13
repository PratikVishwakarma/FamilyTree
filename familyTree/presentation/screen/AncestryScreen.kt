package com.pratik.learning.familyTree.presentation.screen

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.glance.text.Text
import androidx.navigation.NavController
import com.pratik.learning.familyTree.navigation.AncestryRoute
import com.pratik.learning.familyTree.presentation.component.Container
import com.pratik.learning.familyTree.presentation.component.DualFamilyTreeView
import com.pratik.learning.familyTree.presentation.viewmodel.MemberDetailsViewModel
import com.pratik.learning.familyTree.utils.inHindi
import com.pratik.learning.familyTree.utils.logger

@Composable
fun AncestryScreen(navController: NavController, viewModel: MemberDetailsViewModel) {

    val context = LocalContext.current
    LaunchedEffect(key1 = true) {
        Log.d("DetailsScreen", "LaunchedEffect")
        viewModel.fetchAncestry()
    }

    var isAlreadyShowToastOnce by rememberSaveable { mutableStateOf(false) }
    val familyTree = viewModel.familyTree.collectAsState().value
    val descendantTree = viewModel.descendantTree.collectAsState().value
    Container(
        title = "Family Tree",
        rightButton = null
    ) {
        LazyColumn {
            item {
                Text(
                    modifier = Modifier.padding(8.dp),
                    text = "Please scroll left or down to see whole family tree".inHindi(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center
                )
            }
            item {
                familyTree?.let {
                    val onMemberClick: (Int) -> Unit = { memberId ->
                        navController.navigate(route = AncestryRoute(memberId))
                    }
                    DualFamilyTreeView(
                        it,
                        descendantTree,
                        onMemberClick = onMemberClick,
                        onFinalSize = { width, height ->
                            logger("DualFamilyTreeView: width: $width  || height: $height")
                            if (width > 1000 || height > 2000) {
                                if (isAlreadyShowToastOnce) return@DualFamilyTreeView
                                isAlreadyShowToastOnce = true
                                logger("DualFamilyTreeView: width: showing toast")
                                Toast.makeText(
                                    context, "Please scroll left or down to see whole family tree".inHindi(),
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    )
                }
            }
        }
    }
}