package com.pratik.learning.familyTree.presentation.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.pratik.learning.familyTree.data.engin.EventType
import com.pratik.learning.familyTree.data.local.dto.CalendarScreeMemberUiData
import com.pratik.learning.familyTree.navigation.MemberDetailsRoute
import com.pratik.learning.familyTree.presentation.component.Container
import com.pratik.learning.familyTree.presentation.component.EventTile
import com.pratik.learning.familyTree.presentation.component.FilterChip
import com.pratik.learning.familyTree.presentation.component.MemberSearchPicker
import com.pratik.learning.familyTree.presentation.viewmodel.AppViewModel
import com.pratik.learning.familyTree.presentation.viewmodel.MembersViewModel
import com.pratik.learning.familyTree.presentation.viewmodel.MySpaceViewModel
import com.pratik.learning.familyTree.utils.inHindi
import java.time.LocalDate


@Composable
fun CalendarScreen(
    membersViewModel: MembersViewModel = hiltViewModel<MembersViewModel>(),
    mySpaceVM: MySpaceViewModel = hiltViewModel<MySpaceViewModel>(),
    appVM: AppViewModel,
    navController: NavController
) {

    val onMemberClick: (Int) -> Unit = { memberId ->
        navController.navigate(route = MemberDetailsRoute(memberId))
    }

    val mySpaceMember by mySpaceVM.member.collectAsState()
    var showPicker by remember { mutableStateOf(false) }
    val calendarMembers = mySpaceVM.calendarMembers.collectAsState()


    BackHandler {
        appVM.closeApp()
    }
    Container(
        title = "Calendar".inHindi(),
        rightButton = {

        }
    ) {
        if (showPicker) {
            MemberSearchPicker(
                title = "Select User".inHindi(),
                viewModel = membersViewModel,
                onMemberSelected = {
                    mySpaceVM.setMySpaceUserId(it.memberId)
                },
                onDismissRequest = { showPicker = false }
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 0.dp),
            contentAlignment = Alignment.Center
        ) {
            if (mySpaceMember == null) {
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "please select your self message from my space".inHindi(),
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 0.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    FilterChip(
                        text = "Select User".inHindi(),
                        value = "",
                        selected = true,
                        onClick = { _ ->
                            showPicker = true
                        }
                    )
                }
            } else {
                mySpaceMember?.let {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Top,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if(calendarMembers.value.isNotEmpty())
                            MemberDOBandDODList(calendarMembers.value, onMemberClick, mySpaceVM)
                        else {
                            Box(Modifier
                                .fillMaxSize()
                                .padding(24.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "no event for next 7 days".inHindi(),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MemberDOBandDODList(
    groupedMembers: Map<String, List<Pair<LocalDate, CalendarScreeMemberUiData>>>,
    onMemberClick: (Int) -> Unit,
    mySpaceVM: MySpaceViewModel
) {

    LazyColumn {

        groupedMembers.forEach { (dayLabel, members) ->

            // 🔹 Section Header
            item {
                Text(
                    text = "🗓️ $dayLabel",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 0.dp)
                )
            }

            // 🔹 Members under that day
            items(members) { mem ->
                EventTile(
                    title = mem.second.title,
                    description = mem.second.description,
                    relation = mem.second.relation,
                    onSinglePress = {
                        onMemberClick(mem.second.memberId)
                    },
                    onShareClick =
                        if (mem.second.isToday) {
                            {
                                when {
                                    mem.second.description.contains("🕊️") ->
                                        mySpaceVM.shareDeathAnniversaryMessage(
                                            mem.second.memberId,
                                            EventType.DEATH_ANNIVERSARY
                                        )

                                    mem.second.description.contains("🎂") ->
                                        mySpaceVM.shareDeathAnniversaryMessage(
                                            mem.second.memberId,
                                            EventType.BIRTHDAY
                                        )

                                    mem.second.description.contains("💍") ->
                                        mySpaceVM.shareDeathAnniversaryMessage(
                                            mem.second.memberId,
                                            EventType.MARRIAGE_ANNIVERSARY
                                        )
                                }
                            }
                        } else null
                )
            }
            item{
                HorizontalDivider(Modifier
                    .padding(horizontal = 36.dp, vertical = 2.dp)
                    .height(0.5.dp), color = MaterialTheme.colorScheme.surfaceVariant)
            }
        }
    }
}