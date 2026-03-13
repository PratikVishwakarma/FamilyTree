package com.pratik.learning.familyTree.presentation.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.pratik.learning.familyTree.data.local.dto.FamilyMember
import com.pratik.learning.familyTree.data.local.dto.MemberRelationAR
import com.pratik.learning.familyTree.data.local.dto.MemberWithFather
import com.pratik.learning.familyTree.navigation.MemberDetailsRoute
import com.pratik.learning.familyTree.presentation.component.Container
import com.pratik.learning.familyTree.presentation.component.FilterChip
import com.pratik.learning.familyTree.presentation.component.MemberInfoSection
import com.pratik.learning.familyTree.presentation.component.MemberSearchPicker
import com.pratik.learning.familyTree.presentation.component.MemberSmallTile
import com.pratik.learning.familyTree.presentation.component.RectangleButton
import com.pratik.learning.familyTree.presentation.component.RelationGroup
import com.pratik.learning.familyTree.presentation.component.RelationGroupDivider
import com.pratik.learning.familyTree.presentation.component.RelationGroupWithSpouse
import com.pratik.learning.familyTree.presentation.component.RelationSpouse
import com.pratik.learning.familyTree.presentation.viewmodel.AppViewModel
import com.pratik.learning.familyTree.presentation.viewmodel.MembersViewModel
import com.pratik.learning.familyTree.presentation.viewmodel.MySpaceUIState
import com.pratik.learning.familyTree.presentation.viewmodel.MySpaceViewModel
import com.pratik.learning.familyTree.utils.MemberFormState
import com.pratik.learning.familyTree.utils.inHindi
import com.pratik.learning.familyTree.utils.logger


@Composable
fun MySpaceScreen(
    membersViewModel: MembersViewModel = hiltViewModel<MembersViewModel>(),
    mySpaceVM: MySpaceViewModel = hiltViewModel<MySpaceViewModel>(),
    appVM: AppViewModel,
    navController: NavController
) {

    val onMemberClick: (Int) -> Unit = { memberId ->
        navController.navigate(route = MemberDetailsRoute(memberId))
    }

    val mySpaceMember by mySpaceVM.member.collectAsState()
    val memberBio by mySpaceVM.memberSmallBio.collectAsState()
    val relatives by mySpaceVM.relatives.collectAsState()
    var showPicker by remember { mutableStateOf(false) }
    val myFavMembers = mySpaceVM.favMember.collectAsLazyPagingItems()

    val uiState by mySpaceVM.uiState.collectAsStateWithLifecycle()

    BackHandler {
        appVM.closeApp()
    }
    Container(
        title = "My Space".inHindi(),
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
                .padding(horizontal = 0.dp, vertical = 0.dp),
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
                mySpaceMember?.let { it ->
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Top,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            RectangleButton(
                                modifier = Modifier
                                    .height(48.dp)
                                    .weight(1f),
                                text = "Profile".inHindi(),
                                selected = uiState is MySpaceUIState.MyProfile,
                                onClick = {
                                    mySpaceVM.switchSection(MySpaceUIState.MyProfile())
                                }
                            )
                            VerticalDivider(
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                                modifier = Modifier.height(48.dp),
                                thickness = 1.dp
                            )
                            RectangleButton(
                                modifier = Modifier
                                    .height(48.dp)
                                    .weight(1f),
                                text = "Relatives".inHindi() + " (${mySpaceVM.toRelationMap.size})",
                                selected = uiState is MySpaceUIState.MyRelatives,
                                onClick = {
                                    mySpaceVM.switchSection(MySpaceUIState.MyRelatives())
                                }
                            )
                            VerticalDivider(
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                                modifier = Modifier.height(48.dp),
                                thickness = 1.dp
                            )
                            RectangleButton(
                                modifier = Modifier
                                    .height(48.dp)
                                    .weight(1f),
                                text = "List".inHindi(),
                                selected = uiState is MySpaceUIState.MyFavList,
                                onClick = {
                                    mySpaceVM.switchSection(MySpaceUIState.MyFavList())
                                }
                            )
                        }
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                            thickness = 0.5.dp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        logger("MySpaceScreen UiState: $uiState")
                        when (uiState) {
                            is MySpaceUIState.MyProfile -> {
                                MyProfile(
                                    it, memberBio, {
                                        mySpaceVM.setMySpaceUserId(-1)
                                    },
                                    onSharedClick = {
                                        mySpaceVM.shareBio(mySpaceVM.generateShareText(memberBio))
                                    })
                            }

                            is MySpaceUIState.MyRelatives -> {
                                MyRelatives(relatives, { memberId ->
                                    onMemberClick(memberId)
                                })
                            }

                            is MySpaceUIState.MyFavList -> {
                                MyFavMemberList(myFavMembers, { memberId ->
                                    onMemberClick(memberId)
                                }, mySpaceVM)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MyProfile(
    memberDetails: FamilyMember,
    bio: String = "",
    onNotMeClick: () -> Unit,
    onSharedClick: (() -> Unit)? = null
) {
    LazyColumn(
        Modifier.padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            MemberInfoSection(
                MemberFormState(
                    fullName = memberDetails.fullName,
                    gotra = memberDetails.gotra,
                    dob = memberDetails.dob,
                    gender = memberDetails.gender,
                    isLiving = memberDetails.isLiving,
                    dod = memberDetails.dod,
                    city = memberDetails.city,
                    state = memberDetails.state,
                    mobile = memberDetails.mobile
                ),
                onSharedClick = onSharedClick
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = bio.inHindi(),
                style = typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(12.dp))
            FilterChip(
                text = "It's not me".inHindi(),
                value = "",
                selected = true,
                onClick = { _ ->
                    onNotMeClick()
                }
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}


@Composable
fun MyRelatives(relatives: MemberRelationAR, onMemberClick: (Int) -> Unit) {
    LazyColumn(Modifier.padding(horizontal = 12.dp)) {
        item {
            RelationGroup("Parents ", relatives.parents, onMemberClick)
            RelationSpouse(
                "Spouse",
                relatives.spouse?.let { listOf(it) } ?: emptyList(),
                onMemberClick)
            RelationGroupWithSpouse("Children", relatives.children.distinct(), onMemberClick)
            RelationGroupWithSpouse(
                "Grandchildren",
                relatives.grandchildren.distinct(),
                onMemberClick
            )
            RelationGroupWithSpouse("Siblings", relatives.siblings.distinct(), onMemberClick)
            RelationGroup(
                "father-grandparents",
                relatives.grandParentsFather.distinct(),
                onMemberClick
            )
            RelationGroupWithSpouse(
                "father-uncle and aunt",
                relatives.uncleAuntFatherSide.distinct(),
                onMemberClick
            )
            RelationGroupWithSpouse(
                "father side cousins",
                relatives.uncleAuntFatherSideChildren.distinct(),
                onMemberClick
            )
            if (relatives.grandParentsMother.isNotEmpty()) {
                RelationGroupDivider("mother side".inHindi())
                RelationGroup(
                    "mother-grandparents",
                    relatives.grandParentsMother.distinct(),
                    onMemberClick
                )
                RelationGroupWithSpouse(
                    "mother-uncle and aunt",
                    relatives.uncleAuntMotherSide.distinct(),
                    onMemberClick
                )
                RelationGroupWithSpouse(
                    "mother side cousins",
                    relatives.uncleAuntMotherSideChildren.distinct(),
                    onMemberClick
                )
            }

            if (relatives.siblingsChildren.isNotEmpty()) {
                RelationGroupDivider("siblings children".inHindi())
                RelationGroupWithSpouse(
                    "",
                    relatives.siblingsChildren.distinct(),
                    onMemberClick
                )
            }

            if (relatives.inLaws.isNotEmpty()) {
                RelationGroupDivider("in-laws side".inHindi())
                RelationGroup("In-Laws", relatives.inLaws.distinct(), onMemberClick)
                RelationGroupWithSpouse(
                    "Spouse siblings",
                    relatives.spouseSiblings.distinct(),
                    onMemberClick
                )
            }
        }
    }
}

@Composable
fun MyFavMemberList(
    members: LazyPagingItems<MemberWithFather>,
    onMemberClick: (Int) -> Unit,
    mySpaceVM: MySpaceViewModel
) {
    LazyColumn(Modifier.padding(horizontal = 12.dp)) {
        items(members.itemCount) { index ->
            val mem = members[index]
            mem?.let { member ->
                val relatedName =
                    if (!member.husbandFullName.isNullOrEmpty()) "पति - श्री ${member.husbandFullName}" else if (!member.fatherFullName.isNullOrEmpty()) "पिता - श्री ${member.fatherFullName}" else ""
                val description =
                    if (relatedName.isNotEmpty()) "$relatedName - ${member.city}" else member.city
                MemberSmallTile(
                    title = member.fullName,
                    description = description,
                    relation = mySpaceVM.toRelationMap[member.memberId] ?: "",
                    onSinglePress = {
                        onMemberClick(member.memberId)
                    },
                    onLongPress = {

                    }
                )
            }
        }
        members.apply {
            when {
                loadState.refresh is LoadState.Loading -> {
                    // Initial load
                    item { CircularProgressIndicator() }
                }

                loadState.append is LoadState.Loading -> {
                    // Pagination load
                    item { CircularProgressIndicator() }
                }

                loadState.append is LoadState.Error -> {
                    // Handle initial load error
                    item {
                        Text("Load error. Try again.")
                    }
                }
            }
        }
    }
}