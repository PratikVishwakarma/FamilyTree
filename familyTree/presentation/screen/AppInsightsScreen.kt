package com.pratik.learning.familyTree.presentation.screen

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.collectAsState
import androidx.hilt.navigation.compose.hiltViewModel
import com.pratik.learning.familyTree.presentation.component.InsightRow
import com.pratik.learning.familyTree.presentation.viewmodel.AppInsightsViewModel

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pratik.learning.familyTree.presentation.component.AgeInsightCard
import com.pratik.learning.familyTree.presentation.component.Container
import com.pratik.learning.familyTree.presentation.viewmodel.AppViewModel
import com.pratik.learning.familyTree.utils.DateUtils.calculateAgeFromDobToMonths
import com.pratik.learning.familyTree.utils.DateUtils.formatIsoDate
import com.pratik.learning.familyTree.utils.inHindi

@Composable
fun AppInsightsScreen(
    appVM: AppViewModel,
    appInsightsViewModel: AppInsightsViewModel = hiltViewModel()
) {

    BackHandler {
        appVM.closeApp()
    }
    val state = appInsightsViewModel.uiState.collectAsState()

    Container(
        title = "परिवार आँकड़े".inHindi(),
        paddingValues = PaddingValues(horizontal = 16.dp)
    ) {

        Box(modifier = Modifier.fillMaxSize()) {

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {

                item {

                    Text(
                        text = "📊 परिवार सारांश",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    InsightRow(
                        label = "कुल सदस्य",
                        value = state.value.totalMembers.toString()
                    )
                }

                item {
                    HorizontalDivider()
                }

                item {

                    Text(
                        text = "👨‍👩‍👧 लिंग वितरण",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    InsightRow("पुरुष", state.value.maleCount.toString())
                    InsightRow("महिला", state.value.femaleCount.toString())
                }

                item {
                    HorizontalDivider()
                }

                item {

                    Text(
                        text = "🧬 जीवन स्थिति",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    InsightRow("जीवित सदस्य", state.value.livingCount.toString())
                    InsightRow("स्वर्गीय सदस्य", state.value.deceasedCount.toString())
                }

                item {
                    HorizontalDivider()
                }
                // 👴 Age Insights Section
                item {

                    Text(
                        text = "👨‍👩‍👧 आयु संबंधित जानकारी",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                state.value.eldestMember?.let { member ->
                    item {
                        AgeInsightCard(
                            title = "👴 सबसे वरिष्ठ सदस्य",
                            memberName = member.fullName,
                            dob = formatIsoDate(member.dob)
                        )
                    }
                }

                state.value.youngestMember?.let { member ->
                    item {
                        AgeInsightCard(
                            title = "👶 सबसे छोटा सदस्य",
                            memberName = member.fullName,
                            dob = "${member.dob} (${calculateAgeFromDobToMonths(member.dob)})"
                        )
                    }
                }

                state.value.eldestLivingMember?.let { member ->
                    item {
                        AgeInsightCard(
                            title = "🧓 सबसे वरिष्ठ जीवित सदस्य",
                            memberName = member.fullName,
                            dob = "${member.dob} (${calculateAgeFromDobToMonths(member.dob)})"
                        )
                    }
                }

                item { HorizontalDivider() }
                item {
                    Text(
                        text = "🏙 शहर के अनुसार सदस्य",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                items(state.value.cityStats) { cityStat ->
                    InsightRow(
                        label = cityStat.city,
                        value = cityStat.count.toString()
                    )
                }
            }
        }
    }
}