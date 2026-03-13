package com.pratik.learning.familyTree.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import com.google.firebase.storage.FirebaseStorage
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.pratik.learning.familyTree.data.AppData
import com.pratik.learning.familyTree.data.engin.BioEngin
import com.pratik.learning.familyTree.data.engin.BioEngin.generateBio
import com.pratik.learning.familyTree.data.engin.EventShareEngine
import com.pratik.learning.familyTree.data.engin.EventType
import com.pratik.learning.familyTree.data.engin.RelationResultBoth
import com.pratik.learning.familyTree.data.engin.RelativesEngine.fetchAllRelativesForMember
import com.pratik.learning.familyTree.data.engin.RelativesEngine.getParentsByMemberId
import com.pratik.learning.familyTree.data.engin.buildDescendantNode
import com.pratik.learning.familyTree.data.engin.detectGotraRelationDeep
import com.pratik.learning.familyTree.data.engin.findChildParentRelationDeep
import com.pratik.learning.familyTree.data.engin.findCousinRelationDeep
import com.pratik.learning.familyTree.data.engin.findFatherSideNephewNieceSpouseRelationDeep
import com.pratik.learning.familyTree.data.engin.findFatherSideUncleAuntRelationDeep
import com.pratik.learning.familyTree.data.engin.findFatherSideUncleAuntRelationDeepReverse
import com.pratik.learning.familyTree.data.engin.findFatherSideUncleAuntSpouseRelationDeep
import com.pratik.learning.familyTree.data.engin.findGrandChildRelationDeep
import com.pratik.learning.familyTree.data.engin.findGrandParentRelationDeep
import com.pratik.learning.familyTree.data.engin.findInLawRelationDeep
import com.pratik.learning.familyTree.data.engin.findMotherSideNephewNieceRelationDeep
import com.pratik.learning.familyTree.data.engin.findMotherSideNephewNieceSpouseRelationDeep
import com.pratik.learning.familyTree.data.engin.findMotherSideUncleAuntRelationDeep
import com.pratik.learning.familyTree.data.engin.findMotherSideUncleAuntSpouseRelationDeep
import com.pratik.learning.familyTree.data.engin.findParentChildRelationDeep
import com.pratik.learning.familyTree.data.engin.findSadhuRelationDeep
import com.pratik.learning.familyTree.data.engin.findSamdhiRelationDeep
import com.pratik.learning.familyTree.data.engin.findSiblingRelationDeep
import com.pratik.learning.familyTree.data.engin.findSpouseSiblingRelationDeep
import com.pratik.learning.familyTree.data.engin.getRelationWithMember
import com.pratik.learning.familyTree.data.local.dao.FamilyTreeDao
import com.pratik.learning.familyTree.data.local.dto.AncestorNode
import com.pratik.learning.familyTree.data.local.dto.AppInsightsUiState
import com.pratik.learning.familyTree.data.local.dto.CalendarScreeMemberUiData
import com.pratik.learning.familyTree.data.local.dto.DescendantNode
import com.pratik.learning.familyTree.data.local.dto.DualAncestorTree
import com.pratik.learning.familyTree.data.local.dto.FamilyMember
import com.pratik.learning.familyTree.data.local.dto.FamilyRelation
import com.pratik.learning.familyTree.data.local.dto.FullFamilyTree
import com.pratik.learning.familyTree.data.local.dto.MemberRelationAR
import com.pratik.learning.familyTree.data.local.dto.MemberWithDOM
import com.pratik.learning.familyTree.data.local.dto.MemberWithFather
import com.pratik.learning.familyTree.data.local.dto.MemberWithSpouseDto
import com.pratik.learning.familyTree.data.local.dto.TimelineEvent
import com.pratik.learning.familyTree.data.local.dto.TimelineEventType
import com.pratik.learning.familyTree.data.local.model.MemberFilter
import com.pratik.learning.familyTree.data.local.model.RelationContext
import com.pratik.learning.familyTree.notifications.NotificationHelper.buildAndSendNotification
import com.pratik.learning.familyTree.notifications.NotificationHelper.showEventNotification
import com.pratik.learning.familyTree.utils.DATA_BACKUP_FILE_NAME
import com.pratik.learning.familyTree.utils.DATA_BACKUP_FILE_PATH
import com.pratik.learning.familyTree.utils.DateUtils
import com.pratik.learning.familyTree.utils.DateUtils.calculateAgeFromDob
import com.pratik.learning.familyTree.utils.DateUtils.isToday
import com.pratik.learning.familyTree.utils.DateUtils.toHindiReadableDate
import com.pratik.learning.familyTree.utils.GENDER_TYPE_MALE
import com.pratik.learning.familyTree.utils.GOOGLE_PLAY_STORE_LINK
import com.pratik.learning.familyTree.utils.HiText
import com.pratik.learning.familyTree.utils.RELATION_TYPE_FATHER
import com.pratik.learning.familyTree.utils.RELATION_TYPE_HUSBAND
import com.pratik.learning.familyTree.utils.RELATION_TYPE_MOTHER
import com.pratik.learning.familyTree.utils.RELATION_TYPE_SON
import com.pratik.learning.familyTree.utils.RELATION_TYPE_WIFE
import com.pratik.learning.familyTree.utils.SyncPrefs.getCurrentDBVersion
import com.pratik.learning.familyTree.utils.SyncPrefs.getMyFavMemberIDs
import com.pratik.learning.familyTree.utils.SyncPrefs.getMyUerID
import com.pratik.learning.familyTree.utils.SyncPrefs.setCurrentDBVersion
import com.pratik.learning.familyTree.utils.SyncPrefs.setIsDataUpdateRequired
import com.pratik.learning.familyTree.utils.SyncPrefs.setLastSyncTime
import com.pratik.learning.familyTree.utils.extractAllFamilyMember
import com.pratik.learning.familyTree.utils.getAppVersionCode
import com.pratik.learning.familyTree.utils.getCombinedName
import com.pratik.learning.familyTree.utils.getSpouseRelation
import com.pratik.learning.familyTree.utils.inHindi
import com.pratik.learning.familyTree.utils.loadFromLocalJson
import com.pratik.learning.familyTree.utils.logger
import com.pratik.learning.familyTree.utils.toRelationMap
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate

class FamilyTreeRepositoryImpl(
    private val dao: FamilyTreeDao,
    private val storage: FirebaseStorage,
    private val firestore: FirebaseFirestore,
    @ApplicationContext private val context: Context
) : FamilyTreeRepository {

    private var scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val dataEventFlow = MutableSharedFlow<SyncState>(
        replay = 1,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    // Member Flow for UI updates
    override val allMembers: Flow<List<FamilyMember>> = dao.getAllMembers()

    override suspend fun insertAllMembers(members: List<FamilyMember>) {
        dao.insertAllMembers(members)
    }

    override suspend fun insertMember(member: FamilyMember): Long {
        member.memberId = (dao.getMaxMemberId() ?: 0) + 1
        logger("insertMember: $member")
        return dao.insertMember(member)
    }

    override suspend fun updateMember(
        member: FamilyMember,
        isGotraChanged: Boolean,
        spouseId: Int
    ) {
        logger("updateMember: $member  isGotraChanged = $isGotraChanged  spouseId = $spouseId")
        dao.updateGotra(member.memberId, member.gotra)
        if (spouseId != -1) {
            logger("updateMember: spouseId = $spouseId")
            dao.updateGotra(spouseId, member.gotra)
        }
        updateDescendantsGotra(member.memberId, member.gotra)

        dao.updateMember(member)
    }

    override suspend fun deleteMember(id: Int) {
        logger("deleteMember: $id")
        dao.deleteMemberWithRelations(id)
    }

    override suspend fun deleteAllRelations(id: Int) {
        logger("deleteAllRelations: $id")
        dao.deleteRelationsForMember(id)
    }

    // Relation operations
    override suspend fun getRelationsForMember(memberId: Int): Flow<List<FamilyRelation>> {
        logger("getRelationsForMember: $memberId")
        return dao.getRelationsForMember(memberId)
    }

    override suspend fun insertRelation(relation: FamilyRelation) {
        logger("insertRelation: $relation")
        dao.insertRelation(relation)
    }

    override suspend fun insertAllRelation(relation: List<FamilyRelation>) {
        logger("insertAllRelation: $relation")
        dao.insertAllRelations(relation)
    }

    override suspend fun deleteRelation(m1Id: Int, m2Id: Int, type: String) {
        logger("deleteRelation: $m1Id, $m2Id, $type")
        dao.deleteRelation(m1Id, m2Id, type)
    }

    override suspend fun getMemberById(id: Int): FamilyMember? {
        return dao.getMemberById(id)
    }

    override fun getPagedMembersForSearchByName(
        name: String,
        isUnmarried: Boolean
    ): Flow<PagingData<MemberWithFather>> {
        logger("getPagedMembersForSearchByName Loading page with matched: $name")
        return Pager(
            config = PagingConfig(
                pageSize = 50,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { dao.getAllMembersBySearchQuery(name, isUnmarried) }
        ).flow
    }

    override fun getPagedMembersForSearchByFilter(
        name: String,
        filterMatrix: MemberFilter
    ): Flow<PagingData<MemberWithFather>> {
        logger("getPagedMembersForSearchByFilter Loading page with matched: $name")
        return Pager(
            config = PagingConfig(
                pageSize = 50,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                dao.getAllMembersBySearchQuery(
                    name,
                    filterMatrix.isUnmarried,
                    filterMatrix.sortBy
                )
            }
        ).flow
    }

    override fun getPagedFavMembersForSearchByFilter(
        name: String,
        ids: List<Int>
    ): Flow<PagingData<MemberWithFather>> {
        logger("getPagedFavMembersForSearchByFilter Loading page with matched: $name and ids = $ids")
        return Pager(
            config = PagingConfig(
                pageSize = 50,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { dao.getMyFavMembersBySearchQuery(name, ids) }
        ).flow
    }

    /**
     * to update the Gotra of all the unmarried or male members when elderly gotra is updated
     * */
    private suspend fun updateDescendantsGotra(memberId: Int, newGotra: String) {
        dao.getChildrenWithSpouse(memberId).forEach { child ->
            if (child.spouseId == null || child.spouseId == -1) {
                logger("updateDescendantsGotra:: updating gotra for ${child.innerMember.fullName} , newGotra = $newGotra")
                updateDescendantsGotra(child.innerMember.memberId, newGotra)
                dao.updateGotra(child.innerMember.memberId, newGotra)
            } else {
                if (child.innerMember.gender == GENDER_TYPE_MALE) {
                    logger("updateDescendantsGotra:: updating gotra for ${child.innerMember.fullName}  || spouse = ${child.spouseFullName}, newGotra = $newGotra")
                    updateDescendantsGotra(child.innerMember.memberId, newGotra)
                    dao.updateGotra(child.innerMember.memberId, newGotra)
                    dao.updateGotra(child.spouseId, newGotra)
                }
            }
        }
    }

    // The complex, derived relationship logic (like reciprocal and inferred relations)
    // should live here or in a separate 'TreeLogicManager' service, not in the DAO.


    private suspend fun buildAncestryNode(
        member: FamilyMember,
        level: Int,
        familyTreeDao: FamilyTreeDao,
        isParental: Boolean = true
    ): AncestorNode {
        logger("buildAncestryNode:: called for member = ${member.fullName},  isParental = $isParental")
        // 1. Get Spouse using getSpouse()
        val spouse = familyTreeDao.getSpouse(member.memberId)

        // 2. Recursively find Father's line
        val father = familyTreeDao.getImmediateParentByType(member.memberId, "Father")
        val fatherNode =
            father?.let { buildAncestryNode(it, level = level + 1, familyTreeDao, isParental) }

        // 3. Recursively find Mother's line
        val mother = familyTreeDao.getImmediateParentByType(member.memberId, "Mother")
        val motherNode =
            mother?.let { buildAncestryNode(it, level = level + 1, familyTreeDao, isParental) }
        logger("buildAncestryNode:: member = ${member.fullName}, father = $fatherNode, mother = $motherNode  isParental = $isParental level: $level")

        // 4. Construct the AncestorNode
        val parents = mutableListOf<AncestorNode>()
        if (fatherNode != null) parents.add(fatherNode)
        if (motherNode != null && level < 1 ) parents.add(motherNode)

        return AncestorNode(
            member = member,
            spouse = spouse,
            parents = parents,
            level = level + 1,
            relationWithMember = getRelationWithMember(level + 1, isParental)
        )
    }

    override suspend fun getFullAncestorTree(memberId: Int): DualAncestorTree? {
        // 1. Get the starting member (e.g., Pratik)
        val startingMember = dao.getMemberById(memberId) ?: return null

        // 2. Find the root of the paternal line
        val father = dao.getImmediateParentByType(startingMember.memberId, "Father")

        // 3. Find the root of the maternal line
        val mother = dao.getImmediateParentByType(startingMember.memberId, "Mother")

        // 4. Build the full tree recursively for each line
        val paternalTree = father?.let { buildAncestryNode(it, level = 1, dao, isParental = true) }
        val maternalTree = mother?.let { buildAncestryNode(it, level = 1, dao, isParental = false) }

        // 5. Find the current couple
        val currentSpouse = dao.getSpouse(startingMember.memberId)

        return DualAncestorTree(
            self = startingMember,
            spouse = currentSpouse,
            paternalLineRoot = paternalTree,
            maternalLineRoot = maternalTree
        )
    }

    override suspend fun getCompleteFamilyTree(memberId: Int): FullFamilyTree? {
        val member = dao.getMemberById(memberId) ?: return null

        // Spouse
        val spouse = dao.getSpouse(memberId)

        // Build both ancestor and descendant trees
        val ancestors = getFullAncestorTree(memberId)
        val descendants = getFullDescendantTree(memberId)

        return FullFamilyTree(
            self = member,
            spouse = spouse,
            ancestors = ancestors,
            descendants = descendants
        )
    }

    override suspend fun getFullDescendantTree(memberId: Int): DescendantNode? {
        // 1. Get the starting member
        val startingMember = dao.getMemberById(memberId) ?: return null

        // 2. Build the descendant tree from this member
        return buildDescendantNode(startingMember, level = 1, familyTreeDao = dao)
    }

    override suspend fun getParentsWithMemberId(memberId: Int): List<Pair<String, FamilyMember>> {
        logger("getParentsWithMemberId:: memberId = $memberId")
        return getParentsByMemberId(memberId, dao)

    }

    override suspend fun getSpouse(memberId: Int): MemberWithDOM? {
        logger("getSpouse:: memberId = $memberId")
        return dao.getSpouse(memberId)
    }

    override suspend fun getChildren(memberId: Int): List<FamilyMember> {
        logger("getChildren:: memberId = $memberId")
        return dao.getChildren(memberId) ?: emptyList()
    }

    override suspend fun getChildrenWithSpouse(memberId: Int): List<MemberWithSpouseDto> {
        logger("getChildrenWithSpouse:: memberId = $memberId")
        return dao.getChildrenWithSpouse(memberId)
    }

    /**
     * Download, parse, check and store the data from the server to the local and update the local
     *
     * */
    override suspend fun downloadDataFromServer(newDBVersion: Long?, emitState: Boolean): Boolean {
        logger("loadLocalDBFromServer:: Started fetching data from Server")
        try {
            if (emitState) dataEventFlow.tryEmit(SyncState.DownloadingStarted)
            val gson = Gson()
            // 1. Download JSON file with timeout
            val json = if (emitState) {
                withTimeout(15_000) {
                    if (emitState) dataEventFlow.tryEmit(SyncState.Downloading(0))

                    val bytes = downloadJsonFromStorage()

                    if (emitState) dataEventFlow.tryEmit(SyncState.Downloading(30))

                    bytes
                }
            } else {
                downloadJsonFromStorage()
            }

            logger("loadLocalDBFromServer:: Successfully fetched from db start parsing ")
            // 2. Parse JSON into data classes
            val type = object : TypeToken<Map<String, Any>>() {}.type
            val jsonObject = gson.fromJson<Map<String, Any>>(json, type)

            val membersJson = gson.toJson(jsonObject["familyTree_members"])
            val relationsJson = gson.toJson(jsonObject["familyTree_relations"])

            val members = gson.fromJson(membersJson, Array<FamilyMember>::class.java).toList()
            val relations = gson.fromJson(relationsJson, Array<FamilyRelation>::class.java).toList()
            logger("loadLocalDBFromServer:: Successfully parsed start storing")

            logger("loadLocalDBFromServer:: start storing for total members = ${members.size}, relations = ${relations.size}")
            // 3. Update Room database
            dao.insertAllMembersAndRelations(
                members = members,
                relations = relations
            ) { storePercent ->

                val scaled = 60 + (storePercent * 30 / 100)
                logger("loadLocalDBFromServer:: Storing into DB = $scaled")
                if (emitState) dataEventFlow.tryEmit(SyncState.Storing(scaled))
            }
//            dao.insertAllMembersAndRelations(members = members, relations = relations)
            setLastSyncTime(context, System.currentTimeMillis())
            if (emitState) dataEventFlow.tryEmit(SyncState.Success)

//            update the local db version with latest
            val finalVersion = newDBVersion ?: getCurrentAppData().first
            setCurrentDBVersion(context, finalVersion)

            return true
        } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
            logger("downloadDataFromServer:: Timeout - slow internet")
            if (emitState)
                dataEventFlow.tryEmit(SyncState.Error("इंटरनेट बहुत धीमा है..."))
            return false

        } catch (e: Exception) {
            Log.e("loadLocalDBFromServer", "Sync failed: ${e.message}", e)
            if (emitState) dataEventFlow.tryEmit(SyncState.Error("डाउनलोड असफल"))
            return false
        }
    }

    private suspend fun downloadJsonFromStorage(): String {
        val ref = storage.reference.child(DATA_BACKUP_FILE_PATH)
        val bytes = ref.getBytes(10 * 1024 * 1024).await()
        return String(bytes)
    }


    override suspend fun syncDataToFirebase(isAlsoDownload: Boolean) {
        logger("syncDataToFirebase Started syncing data to Firebase server, isAlsoDownload = $isAlsoDownload")
        withContext(Dispatchers.IO) {
            try {
                // Step 1: Fetch all local data
                val members = dao.getAllMembersForServer()
                val relations = dao.getAllRelationsForServer()

                logger("syncDataToFirebase:: syncDataToFirebase uploading ${members.size} members & ${relations.size} relations.")
                // Step 2: Prepare JSON
                val dataMap = mapOf(
                    "familyTree_members" to members,
                    "familyTree_relations" to relations
                )
                val jsonString = GsonBuilder().setPrettyPrinting().create().toJson(dataMap)

                // Step 3: Create temp file
                val tempFile = File(context.cacheDir, DATA_BACKUP_FILE_NAME)
                tempFile.writeText(jsonString)

                // Step 4: Upload to Firebase Storage
                val storageRef = storage.reference.child(DATA_BACKUP_FILE_PATH)
                val uploadTask = storageRef.putFile(Uri.fromFile(tempFile)).await()

                logger("syncDataToFirebase:: syncDataToFirebase ✅ Upload complete: ${uploadTask.metadata?.path}")

                // Step 5: Delete local temp file
                tempFile.delete()
                logger("syncDataToFirebase:: syncDataToFirebase 🧹 Temp file deleted")

                /*============Updating the dbVersion on FB and local =================*/
                val now = System.currentTimeMillis()
                firestore
                    .collection("appData")
                    .document("vishwakarmaVansh")
                    .set(
                        mapOf(
                            "dbVersion" to now,
                            "updatedBy" to "mobileApp"
                        ),
                        SetOptions.merge()
                    )
                    .await()
                setCurrentDBVersion(context, now)

                setIsDataUpdateRequired(context, false)
                if (isAlsoDownload) {
                    logger("syncDataToFirebase:: syncDataToFirebase 📥 Downloading data from server")
                    downloadDataFromServer(now)
                }

            } catch (e: Exception) {
                logger("syncDataToFirebase:: syncDataToFirebase ❌ Sync failed: ${e.message}")
            }
        }
    }

    override suspend fun verifyInternetAccess(): Boolean = withContext(Dispatchers.IO) {
//        return@withContext false
        try {
            val url = URL("https://clients3.google.com/generate_204")
            val connection = url.openConnection() as? HttpURLConnection

            connection?.run {
                connectTimeout = 1500
                readTimeout = 1500
                requestMethod = "GET"
                connect()

                val isConnected = (responseCode == 204)
                logger(
                    "verifyInternetAccess",
                    "HTTP check response: $responseCode, success: $isConnected"
                )

                disconnect()
                return@withContext isConnected
            }

            logger("verifyInternetAccess:: Failed to open HTTP connection")
            return@withContext false
        } catch (e: Exception) {
            logger("verifyInternetAccess:: Exception: ${e.message}")
            return@withContext false
        }
    }

    /**
     * check if there is no data in the data base and internet availability
     * if no data and active internet then download the data from server
     * if no data and no internet then load data from local backup
     * if have data and internet then check the db versions and update the data if required
     * if have data and no internet then do nothing
     * */
    override suspend fun initializeAppData() {

        val memberCount = dao.getMemberCount()
        val hasInternet = verifyInternetAccess()

        logger("initializeAppData:: memberCount=$memberCount, internet=$hasInternet")

        when {
            // 🔴 First install + No Internet
            memberCount == 0 && !hasInternet -> {
                logger("initializeAppData:: No data & no internet → load local JSON")
                loadFromLocalJson(context, dao, dataEventFlow)
            }

            // 🟢 First install + Internet
            memberCount == 0 && hasInternet -> {
                logger("initializeAppData:: No data & internet → download from server")
                val success = downloadDataFromServer()

                if (!success) {
                    logger("Fallback to local JSON due to failure/timeout")
                    loadFromLocalJson(context, dao, dataEventFlow)
                    dataEventFlow.tryEmit(SyncState.LoadedLocalData)

                    // Optional: launch background retry
                    launchBackgroundSync()
                }
            }

            // 🟡 Have data + No Internet
            memberCount > 0 && !hasInternet -> {
                logger("initializeAppData:: Have data & no internet → use local DB")
//                dataEventFlow.tryEmit(SyncState.Success)
                dataEventFlow.tryEmit(SyncState.LoadedLocalData)
            }

            // 🔵 Have data + Internet
            memberCount > 0 && hasInternet -> {
                logger("initializeAppData:: Have data & internet → checking version")

                val appData = getCurrentAppData()
                val serverVersion = appData.first
                val localVersion = getCurrentDBVersion(context)
                AppData.appLatestVersion = appData.second.first
                AppData.appCurrentVersion = context.getAppVersionCode()
                AppData.appUpdatedMessage = appData.second.second

                logger("initializeAppData:: serverVersion = $serverVersion, localVersion = $localVersion, appData = $appData")
                if (serverVersion > localVersion) {
                    logger("initializeAppData:: db version mismatch → updating")
                    downloadDataFromServer(serverVersion)
                } else {
                    logger("initializeAppData:: db Version matched → no update required")
                    dataEventFlow.tryEmit(SyncState.Success)
                }
            }
        }
    }

    private fun launchBackgroundSync() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                downloadDataFromServer(emitState = false)
            } catch (_: Exception) {
            }
        }
    }

    suspend fun getCurrentAppData(): Pair<Long, Pair<Long, String>> {
        return try {
            withTimeout(5000) { // 5 seconds max
                val snapshot = firestore
                    .collection("appData")
                    .document("vishwakarmaVansh")
                    .get(Source.DEFAULT)
                    .await()

                val dbVersion = snapshot.getLong("dbVersion") ?: 0
                val currentAppVersion = snapshot.getLong("currentAppVersion") ?: 0
                val appUpdateMessage = snapshot.getString("updateMessage") ?: "New features and performance improvements available."
                Pair(dbVersion, Pair(currentAppVersion, appUpdateMessage))
            }
        } catch (e: Exception) {
            logger("DBVersion", "Failed: ${e.message}")
            getCurrentDBVersion(context)
            Pair(getCurrentDBVersion(context), Pair(context.getAppVersionCode(), ""))
        }
    }

    override suspend fun getMemberRelatives(memberId: Int): MemberRelationAR {
        logger("getMemberRelatives:: memberId = $memberId")
        return fetchAllRelativesForMember(memberId, dao)
    }


    /**
     * to get the relationship between two members
     * @param member1Relatives: MemberRelationAR info of all the relatives for member 1
     * @param member2Relatives: MemberRelationAR info of all the relatives for member 1
     * @return Pair of relation between two members in Hindi Pair of relation texts (Member1 → Member2, Member2 → Member1) in Hindi
     * */
    override suspend fun getMembersBetweenRelations(
        member1Relatives: MemberRelationAR,
        member2Relatives: MemberRelationAR
    ): Triple<String, String, String> {

        val m1 = member1Relatives.member ?: return Triple("", "", "")
        val m2 = member2Relatives.member ?: return Triple("", "", "")

        val relationContext = RelationContext(
            m1 = m1,
            m2 = m2,
            m1Rel = member1Relatives,
            m2Rel = member2Relatives
        )

        val relation = findDeepRelations(relationContext)

        return relation?.let { it ->
            Triple(
                it.relationTypeM1ToM2.inHindi(),
                relation.relationTypeM2ToM1.inHindi(),
                it.description
            )
        } ?: Triple("", "", "")
    }

    private fun buildSpouseSiblingDescription(
        m1: FamilyMember,
        m2: FamilyMember,
        rel1: String,
        rel2: String
    ): String {
        return "${m1.fullName}, ${m2.fullName} के ${rel1.inHindi()} हैं, " +
                "और ${m2.fullName}, ${m1.fullName} के ${rel2.inHindi()} हैं।"
    }

    /**
     * getting the relation between two members and the description in between them
     * @param ctx: RelationContext: context of the relation
     * @return RelationResultBoth: result of the relation between two members and the description in between them
     * */
    private fun findDeepRelations(ctx: RelationContext): RelationResultBoth? {
        logger("findDeepRelations RelationResultBoth:: called")
        return findChildParentRelationDeep(ctx)?.let { relation ->
            logger("getMembersBetweenRelations", "findChildParentRelationDeep: $relation")
            relation
        }
            ?: findParentChildRelationDeep(ctx)?.let { relation ->
                logger("getMembersBetweenRelations", "findParentChildRelationDeep: $relation")
                relation
            }
            ?: findGrandParentRelationDeep(ctx)?.let { relation ->
                logger("getMembersBetweenRelations", "findGrandParentRelationDeep: $relation")
                relation
            }
            ?: findGrandChildRelationDeep(ctx)?.let { relation ->
                logger("getMembersBetweenRelations", "findGrandChildRelationDeep: $relation")
                relation
            }
            ?: findSiblingRelationDeep(ctx)?.let { relation ->
                logger("getMembersBetweenRelations", "findSiblingRelationDeep: $relation")
                relation
            }
            ?: findCousinRelationDeep(ctx)?.let { relation ->
                logger("getMembersBetweenRelations", "findCousinRelationDeep: $relation")
                relation
            }
            ?: findFatherSideUncleAuntRelationDeep(ctx)?.let { relation ->
                logger(
                    "getMembersBetweenRelations",
                    "findFatherSideUncleAuntRelationDeep: $relation"
                )
                relation
            }
            ?: findFatherSideUncleAuntRelationDeepReverse(ctx)?.let { relation ->
                logger(
                    "getMembersBetweenRelations",
                    "findFatherSideUncleAuntRelationDeepReverse: $relation"
                )
                relation
            }
            ?: findFatherSideUncleAuntSpouseRelationDeep(ctx)?.let { relation ->
                logger(
                    "getMembersBetweenRelations",
                    "findFatherSideUncleAuntSpouseRelationDeep: $relation"
                )
                relation
            }
            ?: findFatherSideNephewNieceSpouseRelationDeep(ctx)?.let { relation ->
                logger(
                    "getMembersBetweenRelations",
                    "findFatherSideNephewNieceSpouseRelationDeep: $relation"
                )
                relation
            }
            ?: findSpouseSiblingRelationDeep(ctx)?.let { relation ->
                logger("getMembersBetweenRelations", "findSpouseSiblingRelationDeep: $relation")
                relation
            }
            ?: findMotherSideUncleAuntSpouseRelationDeep(ctx)?.let { relation ->
                logger(
                    "getMembersBetweenRelations",
                    "findMotherSideUncleAuntSpouseRelationDeep: $relation"
                )
                relation
            }
            ?: findMotherSideUncleAuntRelationDeep(ctx)?.let { relation ->
                logger(
                    "getMembersBetweenRelations",
                    "findMotherSideUncleAuntRelationDeep: $relation"
                )
                relation
            }
            ?: findMotherSideNephewNieceRelationDeep(ctx)?.let { relation ->
                logger(
                    "getMembersBetweenRelations",
                    "findMotherSideNephewNieceRelationDeep: $relation"
                )
                relation
            }
            ?: findMotherSideNephewNieceSpouseRelationDeep(ctx)?.let { relation ->
                logger(
                    "getMembersBetweenRelations",
                    "findMotherSideNephewNieceSpouseRelationDeep: $relation"
                )
                relation
            }
            ?: findSamdhiRelationDeep(ctx)?.let { relation ->
                logger("getMembersBetweenRelations", "findSamdhiRelationDeep: $relation")
                relation
            }
            ?: findInLawRelationDeep(ctx)?.let { relation ->
                logger("getMembersBetweenRelations", "findInLawRelationDeep: $relation")
                relation
            }
            ?: findSadhuRelationDeep(ctx)?.let { relation ->
                logger("getMembersBetweenRelations", "findSadhuRelationDeep: $relation")
                relation
            }
            ?: detectGotraRelationDeep(ctx)?.let { relation ->
                logger("getMembersBetweenRelations", "detectGotraRelationDeep: $relation")
                relation
            }

    }




    override suspend fun getMemberSmallBio(
        memberRelatives: MemberRelationAR,
        isAncestorBio: Boolean
    ): String {
        logger("getMemberSmallBio: ${memberRelatives.member?.fullName}")
        val member = memberRelatives.member ?: return ""
        if (isAncestorBio) {
            BioEngin.dao = dao
            return generateBio(memberRelatives)
        }

        val memberName = member.fullName

        val fatherName =
            memberRelatives.parents
                .firstOrNull { it.first == RELATION_TYPE_FATHER }
                ?.second?.fullName

        val motherName =
            memberRelatives.parents
                .firstOrNull { it.first == RELATION_TYPE_MOTHER }
                ?.second?.fullName

        val spouseName = memberRelatives.spouse?.second?.spouseDetails?.fullName

        val isMale = member.gender == GENDER_TYPE_MALE
        val childWord = if (isMale) HiText.MALE_CHILD else HiText.FEMALE_CHILD

        val bio = StringBuilder()

        // --- Birth / Death ---
        bio.append("$memberName ${HiText.BORN_} ${member.dob.toHindiReadableDate()} ${HiText.ON} हुआ")
        if (!member.isLiving) {
            bio.append(" ${HiText.DIED} ${member.dod.toHindiReadableDate()} ${HiText.ON} हुआ")
        }
        bio.append("। ")

        // --- Parents ---
        bio.append(
            "${HiText.VE} ${HiText.SHREE} $fatherName ${HiText.AND} " +
                    "${HiText.SHREEMATI} $motherName के $childWord ${HiText.IS}।\n"
        )

        // --- Marriage ---
        if (!spouseName.isNullOrBlank()) {
            bio.append(
                "${HiText.HAS_SINGLE} ${HiText.MARRIAGE} ${if (isMale) HiText.SHREEMATI else HiText.SHREE} $spouseName से हुआ।\n\n"
            )
        }

        // --- Children ---
        if (memberRelatives.children.isNotEmpty()) {
            if (memberRelatives.children.size == 1) {
                val firstChild = memberRelatives.children[0]
                val childGender = if (firstChild.first == RELATION_TYPE_SON)
                    HiText.MALE_CHILD
                else
                    HiText.FEMALE_CHILD
                bio.append(
                    "${HiText.HAS} ${HiText.ONLY_ONE} $childGender, ${firstChild.second.innerMember.fullName} हैं।\n"
                )
            } else {
                bio.append(
                    "${HiText.HAS} ${memberRelatives.children.size} ${HiText.CHILDREN} हैं।\n"
                )
                memberRelatives.children.forEachIndexed { index, child ->
                    val childName = child.second.innerMember.fullName
                    val genderText =
                        if (child.first == RELATION_TYPE_SON)
                            HiText.MALE_CHILD
                        else
                            HiText.FEMALE_CHILD

                    bio.append("$childName $genderText")
                    when (index) {
                        memberRelatives.children.lastIndex - 1 -> bio.append(", और ")
                        memberRelatives.children.lastIndex -> bio.append("")
                        else -> bio.append(", ")
                    }
                }
            }
        }
        return bio.toString().trim()
    }


    /**
     * to create the timeline for the first member
     * */
    override suspend fun createMemberTimeline(memberRelatives: MemberRelationAR): List<TimelineEvent> {
        logger("createMemberTimeline: ${memberRelatives.member?.fullName}")
        if (memberRelatives.member == null) return emptyList()
        val member = memberRelatives.member!!
        val timeline = mutableListOf<TimelineEvent>()
        memberRelatives.spouse?.let { spouse ->
            timeline.add(
                TimelineEvent(
                    TimelineEventType.MARRIAGE,
                    "${spouse.second.spouseDetails.fullName} ${HiText.MARRIED_TO}",
                    "",
                    spouse.second.dom ?: ""
                )
            )
            if (!spouse.second.spouseDetails.isLiving) {
                val relation =
                    if (spouse.second.spouseDetails.gender == GENDER_TYPE_MALE) RELATION_TYPE_HUSBAND else RELATION_TYPE_WIFE
                timeline.add(
                    TimelineEvent(
                        TimelineEventType.DEATH,
                        "${relation.inHindi()} ${HiText.DIED_ON}",
                        "",
                        spouse.second.spouseDetails.dod
                    )
                )
            }
        }
        if (memberRelatives.children.isNotEmpty()) {
            memberRelatives.children.forEach {
                if (it.second.innerMember.gender == GENDER_TYPE_MALE)
                    timeline.add(
                        TimelineEvent(
                            TimelineEventType.SON_BIRTH,
                            "${HiText.SON_BORN}: ${it.second.innerMember.fullName}",
                            "",
                            it.second.innerMember.dob
                        )
                    )
                else
                    timeline.add(
                        TimelineEvent(
                            TimelineEventType.DAUGHTER_BIRTH,
                            "${HiText.DAUGHTER_BORN}: ${it.second.innerMember.fullName}",
                            "",
                            it.second.innerMember.dob
                        )
                    )
            }
        }
        if (memberRelatives.grandchildren.isNotEmpty()) {
            memberRelatives.grandchildren.forEach {
                if (it.second.innerMember.gender == GENDER_TYPE_MALE)
                    timeline.add(
                        TimelineEvent(
                            TimelineEventType.SON_BIRTH,
                            "${it.first.inHindi()} ${HiText.BORN_1}: ${it.second.innerMember.fullName}",
                            "",
                            it.second.innerMember.dob
                        )
                    )
                else
                    timeline.add(
                        TimelineEvent(
                            TimelineEventType.DAUGHTER_BIRTH,
                            "${it.first.inHindi()} ${HiText.BORN_1}: ${it.second.innerMember.fullName}",
                            "",
                            it.second.innerMember.dob
                        )
                    )
            }
        }
        if (!member.isLiving) {
            timeline.add(
                TimelineEvent(
                    TimelineEventType.DEATH,
                    HiText.DIEDED,
                    "",
                    member.dod
                )
            )
        }
        timeline.sortBy { it.date }
        timeline.add(
            0,
            TimelineEvent(
                TimelineEventType.BIRTH,
                HiText.BORN,
                "${member.city}, ${member.state}",
                member.dob,
            ),
        )
        return timeline
    }

    override suspend fun getMemberCalendarEvents(
        memberIDs: List<Int>,
        days: Int,
        relationMaps: Map<Int, String>
    ): Map<String, List<Pair<LocalDate, CalendarScreeMemberUiData>>> {
        logger("getMemberCalendarEvents: called for ids: $memberIDs")
        val birthdays = getMembersWithUpcomingBirthday(memberIDs.distinct(), days)

        val deaths = getMembersWithUpcomingDeathAnniversary(memberIDs.distinct(), days)

        val marriages = getMembersWithUpcomingMarriageAnniversary(memberIDs.distinct(), days)

        val allEvents = mutableListOf<Pair<LocalDate, CalendarScreeMemberUiData>>()

        logger("getMemberCalendarEvents: birthday: ${birthdays.size}  death: ${deaths.size}  marriage: ${marriages.size}")
        // 🎂 Birthdays
        birthdays.forEach { mem ->
            val eventDate = DateUtils.getNextOccurrence(mem.dob) ?: return@forEach

            allEvents.add(
                eventDate to CalendarScreeMemberUiData(
                    title = mem.fullName,
                    description = "🎂जन्मदिन - ${DateUtils.getRelativeDayLabelHindi(mem.dob)} (${calculateAgeFromDob(mem.dob)})",
                    relation = relationMaps[mem.memberId] ?: "",
                    memberId = mem.memberId,
                    isToday = isToday(mem.dob)
                )
            )
        }

        // 🕯 Death
        deaths.forEach { mem ->
            val eventDate = DateUtils.getNextOccurrence(mem.dod) ?: return@forEach

            allEvents.add(
                eventDate to CalendarScreeMemberUiData(
                    title = mem.fullName,
                    description = "🕊️पुण्यतिथि - ${DateUtils.getRelativeDayLabelHindi(mem.dod)}",
                    relation = relationMaps[mem.memberId] ?: "",
                    memberId = mem.memberId,
                    isToday = isToday(mem.dod)
                )
            )
        }

        // 💍 Marriage
        marriages.forEach { mem ->
            val eventDate = DateUtils.getNextOccurrence(mem.dom) ?: return@forEach
            val relation = relationMaps[mem.innerMember.memberId] ?: ""
            var description = "💍शादी की सालगिरह - ${DateUtils.getRelativeDayLabelHindi(mem.dom)}"
            mem.dom?.let {
                description += " (${calculateAgeFromDob(mem.dom)})"
            }
            allEvents.add(
                eventDate to CalendarScreeMemberUiData(
                    title = mem.innerMember.fullName
                        .getCombinedName(mem.spouseFullName ?: "", true),
                    description = description,
                    relation = if (relation.isNotEmpty()) "${relation.inHindi()} - ${
                        relation.getSpouseRelation().inHindi()
                    }" else "",
                    memberId = mem.innerMember.memberId,
                    isToday = isToday(mem.dom)
                )
            )
        }

        // Sort by real upcoming date
        val sorted = allEvents.sortedBy { it.first }

        // Group by relative label
        val grouped = sorted.groupBy {
            DateUtils.getRelativeDayLabelHindi(
                it.first.toString()
            )
        }
        return grouped
    }

    suspend fun getMembersWithUpcomingBirthday(
        memberIDs: List<Int>,
        days: Int
    ): List<FamilyMember> {
        return dao.getMembersWithUpcomingBirthday(memberIDs, days)
    }

    suspend fun getMembersWithUpcomingDeathAnniversary(
        memberIDs: List<Int>,
        days: Int
    ): List<FamilyMember> {
        return dao.getMembersWithUpcomingDeathAnniversaries(memberIDs, days)
    }

    suspend fun getMembersWithUpcomingMarriageAnniversary(
        memberIDs: List<Int>,
        days: Int
    ): List<MemberWithSpouseDto> {
        return dao.getUpcomingMarriageAnniversaries(memberIDs, days)
    }


    /**
     * Generates a respectful death anniversary share message.
     *
     * Handles:
     * - MemberId
     * Priority order:
     * spouse > children > parents
     */
    override suspend fun generateDeathAnniversaryShareText(
        eventType: EventType,
        memberId: Int,
    ): String {
        val member = getMemberById(memberId) ?: return ""
        val spouse = getSpouse(memberId)
        val children = getChildren(memberId)
        val parents = getParentsWithMemberId(memberId)
        val father = parents.firstOrNull {it.first == RELATION_TYPE_FATHER}
        val mother = parents.firstOrNull {it.first == RELATION_TYPE_MOTHER}

        val message = EventShareEngine.generateShareText(
            type = eventType,
            member = member,
            spouse = spouse?.spouseDetails,
            children = children,
            father = father?.second,
            mother = mother?.second,
            playStoreLink = GOOGLE_PLAY_STORE_LINK
        )

        return message
    }




    /**
     * Check, generate notification content and send vai notification helper
     * */
    override suspend fun checkAndSendEventNotification(): Boolean {
        logger("checkAndSendEventNotification:: called")
        val myUserId = getMyUerID(context)
        if (myUserId != -1) {
            val myMemberIds = mutableSetOf<Int>()
            myMemberIds.addAll(getMyFavMemberIDs(context))

            val relatives = getMemberRelatives(myUserId)
            myMemberIds.addAll(relatives.extractAllFamilyMember().map { it.memberId })

            val memberCalendarEvents =
                getMemberCalendarEvents(myMemberIds.toList(), 1, relatives.toRelationMap())
            logger("checkAndSendEventNotification:: memberCalendarEvents = ${memberCalendarEvents.size}")
            val uiList: List<CalendarScreeMemberUiData> =
                memberCalendarEvents
                    .values                       // Collection<List<Pair<...>>>
                    .flatten()                     // List<Pair<...>>
                    .map { it.second }
            logger("checkAndSendEventNotification:: uiList = $uiList")
            if (uiList.isNotEmpty())
                showEventNotification(context, uiList)
            return true
        } else {
            buildAndSendNotification(
                "अपनी प्रोफाइल को सेलेक्ट करे।",
                "अपनी प्रोफाइल को सेलेक्ट करे",
                "और जाने अपने करीबी रिश्तेदारों का ख़ास दिन।",
                context,
                "daily_events"
            )
            return true
        }
    }

    override suspend fun getAppInsights(): AppInsightsUiState {
        logger("getAppInsights:: called")
        val stats = dao.getFamilyStats()
        val cities = dao.getCityStats()
        val youngestMember = dao.getYoungestMember()
        val eldestMember = dao.getEldestMember()
        val eldestLivingMember = dao.getEldestLivingMember()

        return AppInsightsUiState(
            totalMembers = stats.totalMembers,
            maleCount = stats.maleCount,
            femaleCount = stats.femaleCount,
            livingCount = stats.livingCount,
            deceasedCount = stats.deceasedCount,
            youngestMember = youngestMember,
            eldestMember = eldestMember,
            eldestLivingMember = eldestLivingMember,
            cityStats = cities
        )
    }
}

