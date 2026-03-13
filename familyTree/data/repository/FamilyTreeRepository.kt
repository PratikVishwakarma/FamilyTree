package com.pratik.learning.familyTree.data.repository

import androidx.paging.PagingData
import com.pratik.learning.familyTree.data.engin.EventType
import com.pratik.learning.familyTree.data.local.dto.AppInsightsUiState
import com.pratik.learning.familyTree.data.local.dto.CalendarScreeMemberUiData
import com.pratik.learning.familyTree.data.local.dto.MemberWithSpouseDto
import com.pratik.learning.familyTree.data.local.dto.DescendantNode
import com.pratik.learning.familyTree.data.local.dto.DualAncestorTree
import com.pratik.learning.familyTree.data.local.dto.FamilyMember
import com.pratik.learning.familyTree.data.local.dto.FamilyRelation
import com.pratik.learning.familyTree.data.local.dto.FullFamilyTree
import com.pratik.learning.familyTree.data.local.dto.MemberRelationAR
import com.pratik.learning.familyTree.data.local.dto.MemberWithDOM
import com.pratik.learning.familyTree.data.local.dto.MemberWithFather
import com.pratik.learning.familyTree.data.local.dto.TimelineEvent
import com.pratik.learning.familyTree.data.local.model.MemberFilter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import java.time.LocalDate

interface FamilyTreeRepository {

    val dataEventFlow: MutableSharedFlow<SyncState>

    val allMembers: Flow<List<FamilyMember>>

    suspend fun downloadDataFromServer(newDBVersion: Long? = null, emitState: Boolean = true): Boolean

    suspend fun syncDataToFirebase(isAlsoDownload: Boolean = false)

    suspend fun insertAllMembers(members: List<FamilyMember>)

    suspend fun insertMember(member: FamilyMember): Long

    suspend fun updateMember(member: FamilyMember, isGotraChanged: Boolean = false, spouseId: Int = -1)

    suspend fun deleteMember(id: Int)

    suspend fun deleteAllRelations(id: Int)

    // Relations operations
    suspend fun getRelationsForMember(memberId: Int): Flow<List<FamilyRelation>>

    suspend fun insertRelation(relation: FamilyRelation)

    suspend fun insertAllRelation(relation: List<FamilyRelation>)

    suspend fun deleteRelation(m1Id: Int, m2Id: Int, type: String)

    suspend fun getMemberById(id: Int): FamilyMember?

    fun getPagedMembersForSearchByName(name: String, isUnmarried: Boolean = false): Flow<PagingData<MemberWithFather>>
    fun getPagedMembersForSearchByFilter(name: String, filterMatrix: MemberFilter): Flow<PagingData<MemberWithFather>>

    suspend fun getSpouse(memberId: Int): MemberWithDOM?

    suspend fun getChildren(memberId: Int): List<FamilyMember>

    suspend fun getChildrenWithSpouse(memberId: Int): List<MemberWithSpouseDto>

    suspend fun getFullAncestorTree(memberId: Int): DualAncestorTree?

    suspend fun getCompleteFamilyTree(memberId: Int): FullFamilyTree?

    suspend fun getFullDescendantTree(memberId: Int): DescendantNode?

    suspend fun getParentsWithMemberId(memberId: Int): List<Pair<String, FamilyMember>>

    suspend fun verifyInternetAccess(): Boolean

    suspend fun initializeAppData()

    suspend fun getMemberRelatives(memberId: Int): MemberRelationAR

    suspend fun getMembersBetweenRelations(member1Relatives: MemberRelationAR, member2Relatives: MemberRelationAR): Triple<String, String, String>
    suspend fun getMemberSmallBio(memberRelatives: MemberRelationAR, isAncestorBio: Boolean = false): String
    suspend fun createMemberTimeline(memberRelatives: MemberRelationAR): List<TimelineEvent>
    fun getPagedFavMembersForSearchByFilter(name: String, ids: List<Int>): Flow<PagingData<MemberWithFather>>

    suspend fun getMemberCalendarEvents(memberIDs: List<Int>, days: Int, relationMaps: Map<Int, String>): Map<String, List<Pair<LocalDate, CalendarScreeMemberUiData>>>
    suspend fun checkAndSendEventNotification(): Boolean

    suspend fun getAppInsights(): AppInsightsUiState

    suspend fun generateDeathAnniversaryShareText(eventType: EventType, memberId: Int): String
}

