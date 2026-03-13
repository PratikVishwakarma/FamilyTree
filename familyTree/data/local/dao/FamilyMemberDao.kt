package com.pratik.learning.familyTree.data.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.pratik.learning.familyTree.data.local.dto.CityStat
import com.pratik.learning.familyTree.data.local.dto.FamilyMember
import com.pratik.learning.familyTree.data.local.dto.FamilyRelation
import com.pratik.learning.familyTree.data.local.dto.FamilyStats
import com.pratik.learning.familyTree.data.local.dto.MemberAgeDto
import com.pratik.learning.familyTree.data.local.dto.MemberWithDOM
import com.pratik.learning.familyTree.data.local.dto.MemberWithFather
import com.pratik.learning.familyTree.data.local.dto.MemberWithSpouseDto
import kotlinx.coroutines.flow.Flow

@Dao
interface FamilyTreeDao {

    // ============================================================
    // MEMBER OPERATIONS
    // ============================================================

    @Query("SELECT * FROM members ORDER BY memberId DESC")
    fun getAllMembersForServer(): List<FamilyMember>

    @Query("SELECT * FROM relations")
    fun getAllRelationsForServer(): List<FamilyRelation>

    @Query("SELECT * FROM members ORDER BY memberId DESC")
    fun getAllMembers(): Flow<List<FamilyMember>>

    @Query("SELECT * FROM relations")
    fun getAllRelations(): Flow<List<FamilyRelation>>

    @Query("SELECT * FROM members WHERE memberId = :id")
    suspend fun getMemberById(id: Int): FamilyMember?

    @Query("DELETE FROM members WHERE memberId = :id")
    suspend fun deleteMember(id: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: FamilyMember): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllMembers(members: List<FamilyMember>)

    @Update
    suspend fun updateMember(member: FamilyMember)

    @Delete
    suspend fun deleteMembers(members: List<FamilyMember>)

    @Query("SELECT MAX(memberId) FROM members")
    suspend fun getMaxMemberId(): Int?

    @Query("SELECT COUNT(*) FROM members")
    suspend fun getMemberCount(): Int

    @Query("DELETE FROM members")
    suspend fun clearMembers()

    @Query("""
        UPDATE members 
        SET gotra = :gotra, 
            updatedAt = :updatedAt 
        WHERE memberId = :memberId
    """)
    suspend fun updateGotra(
        memberId: Int,
        gotra: String,
        updatedAt: Long = System.currentTimeMillis()
    )


    // ============================================================
    // LOAD/UPDATE FULL DATABASE
    // ============================================================
    @Transaction
    suspend fun insertAllMembersAndRelations(
        members: List<FamilyMember>,
        relations: List<FamilyRelation>,
        onProgress: (Int) -> Unit
    ) {

        val localMembers = getAllMembersForServer()
        val localRelations = getAllRelationsForServer()

        val localMemberMap = localMembers.associateBy { it.memberId }
        val serverMemberIds = members.map { it.memberId }.toSet()

        // 🔁 SWAPPED TRIPLE
        val localRelationMap = localRelations.associateBy {
            Triple(it.relatedMemberId, it.relatesToMemberId, it.relationType)
        }
        val serverRelationKeys = relations.map {
            Triple(it.relatedMemberId, it.relatesToMemberId, it.relationType)
        }.toSet()

        var totalOperations = 0

        for (member in members) {
            val local = localMemberMap[member.memberId]
            if (local == null) totalOperations++
            else if (member.updatedAt > local.updatedAt) totalOperations++
        }

        totalOperations += localMembers.count {
            it.memberId !in serverMemberIds && !it.isNewEntry
        }

        for (relation in relations) {
            val key = Triple(
                relation.relatedMemberId,
                relation.relatesToMemberId,
                relation.relationType
            )
            val local = localRelationMap[key]
            if (local == null) totalOperations++
            else if (relation.updatedAt > local.updatedAt) totalOperations++
        }

        totalOperations += localRelations.count {
            Triple(
                it.relatedMemberId,
                it.relatesToMemberId,
                it.relationType
            ) !in serverRelationKeys && !it.isNewEntry
        }

        totalOperations += 1

        if (totalOperations == 0) {
            onProgress(100)
            return
        }

        var completed = 0
        fun updateProgress() {
            completed++
            onProgress((completed * 100) / totalOperations)
        }

        // Members
        for (member in members) {
            val local = localMemberMap[member.memberId]
            if (local == null) {
                insertMember(member.copy(isNewEntry = false))
                updateProgress()
            } else if (member.updatedAt > local.updatedAt) {
                updateMember(member.copy(isNewEntry = false))
                updateProgress()
            }
        }

        val toDeleteMembers = localMembers.filter {
            it.memberId !in serverMemberIds && !it.isNewEntry
        }
        if (toDeleteMembers.isNotEmpty()) {
            deleteMembers(toDeleteMembers)
            repeat(toDeleteMembers.size) { updateProgress() }
        }

        // Relations
        for (relation in relations) {
            val key = Triple(
                relation.relatedMemberId,
                relation.relatesToMemberId,
                relation.relationType
            )
            val local = localRelationMap[key]

            if (local == null) {
                insertRelation(relation.copy(isNewEntry = false))
                updateProgress()
            } else if (relation.updatedAt > local.updatedAt) {
                updateRelation(relation.copy(isNewEntry = false))
                updateProgress()
            }
        }

        val relationsToDelete = localRelations.filter {
            Triple(
                it.relatedMemberId,
                it.relatesToMemberId,
                it.relationType
            ) !in serverRelationKeys && !it.isNewEntry
        }
        if (relationsToDelete.isNotEmpty()) {
            deleteRelations(relationsToDelete)
            repeat(relationsToDelete.size) { updateProgress() }
        }

        markAllAsSynced()
        updateProgress()
    }

    private suspend fun markAllAsSynced() {
        markAllMembersAsSynced()
        markAllRelationsAsSynced()
    }

    @Query("UPDATE members SET isNewEntry = 0 WHERE isNewEntry = 1")
    suspend fun markAllMembersAsSynced()

    @Query("UPDATE relations SET isNewEntry = 0 WHERE isNewEntry = 1")
    suspend fun markAllRelationsAsSynced()


    // ============================================================
    // RELATION OPERATIONS (SWAPPED USAGE)
    // ============================================================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRelation(relation: FamilyRelation)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllRelations(relations: List<FamilyRelation>)

    @Update
    suspend fun updateRelation(relation: FamilyRelation)

    @Delete
    suspend fun deleteRelations(relations: List<FamilyRelation>)

    @Query("DELETE FROM relations")
    suspend fun clearRelations()

    @Query("""
        DELETE FROM relations 
        WHERE relatedMemberId = :memberId 
           OR relatesToMemberId = :memberId
    """)
    suspend fun deleteRelationsForMember(memberId: Int)

    @Transaction
    suspend fun deleteMemberWithRelations(memberId: Int) {
        deleteRelationsForMember(memberId)
        deleteMember(memberId)
    }

    @Query("""
        DELETE FROM relations 
        WHERE relatedMemberId = :m1Id 
          AND relatesToMemberId = :m2Id 
          AND relationType = :type
    """)
    suspend fun deleteRelation(m1Id: Int, m2Id: Int, type: String)

    @Query("""
        DELETE FROM relations 
        WHERE relatedMemberId = :memberId 
           OR relatesToMemberId = :memberId
    """)
    suspend fun deleteAllRelationsForMember(memberId: Int)

    @Query("SELECT * FROM relations WHERE relatedMemberId = :memberId")
    fun getRelationsForMember(memberId: Int): Flow<List<FamilyRelation>>

    @Query("SELECT * FROM relations WHERE relatesToMemberId = :memberId")
    fun getInverseRelationsForMember(memberId: Int): Flow<List<FamilyRelation>>

    // ============================================================
    // TREE QUERIES (SWAPPED)
    // ============================================================

    @Query("""
        SELECT m2.*
        FROM relations r
        INNER JOIN members m2 ON r.relatesToMemberId = m2.memberId
        WHERE r.relatedMemberId = :childId
          AND r.relationType = :relationType
        LIMIT 1
    """)
    suspend fun getImmediateParentByType(childId: Int, relationType: String): FamilyMember?

    @Query("""
        SELECT m2.*, r.dom
        FROM relations r
        INNER JOIN members m2 ON r.relatesToMemberId = m2.memberId
        WHERE r.relatedMemberId = :memberId
          AND r.relationType IN ('Husband','Wife')
        LIMIT 1
    """)
    suspend fun getSpouse(memberId: Int): MemberWithDOM?

    @Query("""
        SELECT m2.*
        FROM relations r
        INNER JOIN members m2 ON r.relatedMemberId = m2.memberId
        WHERE r.relatesToMemberId = :memberId
          AND r.relationType IN ('Father','Mother')
        ORDER BY m2.dob ASC
    """)
    suspend fun getChildren(memberId: Int): List<FamilyMember>?

    @Query("""
        SELECT 
            c.*, 
            
            s.memberId AS spouseId,
            s.fullName AS spouseFullName,
    
            s.memberId AS sp_memberId,
            s.fullName AS sp_fullName,
            s.gender AS sp_gender,
            s.dob AS sp_dob,
            s.isLiving AS sp_isLiving,
            s.dod AS sp_dod,
            s.city AS sp_city,
            s.state AS sp_state,
            s.mobile AS sp_mobile,
            s.gotra AS sp_gotra,
            s.updatedAt AS sp_updatedAt,
            s.updatedBy AS sp_updatedBy,
            s.isNewEntry AS sp_isNewEntry
    
        FROM relations rParent
    
        INNER JOIN members c 
            ON rParent.relatedMemberId = c.memberId
    
        LEFT JOIN relations rSpouse ON 
            (
                (rSpouse.relatedMemberId = c.memberId AND rSpouse.relationType IN ('Husband','Wife'))
                OR
                (rSpouse.relatesToMemberId = c.memberId AND rSpouse.relationType IN ('Husband','Wife'))
            )
    
        LEFT JOIN members s ON 
            (
                CASE 
                    WHEN rSpouse.relatedMemberId = c.memberId 
                    THEN rSpouse.relatesToMemberId 
                    ELSE rSpouse.relatedMemberId 
                END
            ) = s.memberId
    
        WHERE rParent.relatesToMemberId = :memberId
          AND rParent.relationType IN ('Father','Mother')
    
        GROUP BY c.memberId
        ORDER BY c.dob ASC
    """)
    suspend fun getChildrenWithSpouse(memberId: Int): List<MemberWithSpouseDto>

    // ============================================================
    // PAGINATION SEARCH QUERIES (SWAPPED)
    // ============================================================

    @Query("""
       SELECT 
            m1.*,
            mFather.fullName AS fatherFullName,
            mHusband.fullName AS husbandFullName
        FROM members m1
        LEFT JOIN relations rFather
            ON rFather.relatedMemberId = m1.memberId 
            AND rFather.relationType = 'Father'
        LEFT JOIN members mFather
            ON mFather.memberId = rFather.relatesToMemberId
        
        LEFT JOIN relations rHusband
            ON (
                (m1.gender = 'F' AND rHusband.relatedMemberId = m1.memberId AND rHusband.relationType = 'Husband')
                OR (m1.gender = 'F' AND rHusband.relatesToMemberId = m1.memberId AND rHusband.relationType = 'Wife')
            )
        LEFT JOIN members mHusband
            ON (
                CASE 
                    WHEN rHusband.relatedMemberId = m1.memberId THEN rHusband.relatesToMemberId
                    ELSE rHusband.relatedMemberId
                END
            ) = mHusband.memberId
        
       WHERE
            (
                :searchQuery = ''
                OR m1.fullName LIKE '%' || :searchQuery || '%'
                OR m1.city LIKE '%' || :searchQuery || '%'
                OR m1.gotra LIKE '%' || :searchQuery || '%'
                OR m1.state LIKE '%' || :searchQuery || '%'
                OR :searchQuery LIKE '% %'   -- allow multi-word pass-through
            )
        
        AND (
            :isUnmarried = 0
            OR (
                NOT EXISTS (
                    SELECT 1
                    FROM relations r
                    WHERE r.relationType IN ('Husband', 'Wife')
                      AND (r.relatedMemberId = m1.memberId OR r.relatesToMemberId = m1.memberId)
                )
                AND (julianday('now') - julianday(m1.dob)) / 365.25 >= 18
            )
        )

GROUP BY m1.memberId
        ORDER BY
            CASE WHEN :sortBy = 'NAMEUP' THEN m1.fullName END ASC,
            CASE WHEN :sortBy = 'NAMEDOWN' THEN m1.fullName END DESC,
            CASE WHEN :sortBy = 'IDUP' THEN m1.memberId END ASC,
            CASE WHEN :sortBy = 'IDDOWN' THEN m1.memberId END DESC,
            CASE WHEN :sortBy = 'DOB' THEN m1.dob END ASC,
            CASE WHEN :sortBy = 'DOB' THEN m1.dob END DESC,
            m1.memberId DESC
        """
    )
    fun getAllMembersBySearchQuery(
        searchQuery: String,
        isUnmarried: Boolean,
        sortBy: String = "NAMEUP"
    ): PagingSource<Int, MemberWithFather>

    @Query("""
        SELECT 
            m1.*,
            mFather.fullName AS fatherFullName,
            mHusband.fullName AS husbandFullName
        FROM members m1
        LEFT JOIN relations rFather
            ON rFather.relatedMemberId = m1.memberId 
            AND rFather.relationType = 'Father'
        LEFT JOIN members mFather
            ON mFather.memberId = rFather.relatesToMemberId
        LEFT JOIN relations rHusband
            ON (
                (m1.gender = 'F' AND rHusband.relatedMemberId = m1.memberId AND rHusband.relationType = 'Husband')
                OR (m1.gender = 'F' AND rHusband.relatesToMemberId = m1.memberId AND rHusband.relationType = 'Wife')
            )
        LEFT JOIN members mHusband
            ON (
                CASE 
                    WHEN rHusband.relatedMemberId = m1.memberId THEN rHusband.relatesToMemberId
                    ELSE rHusband.relatedMemberId
                END
            ) = mHusband.memberId
        WHERE
            m1.memberId IN (:ids)
            AND m1.fullName LIKE '%' || :name || '%'
        GROUP BY m1.memberId
        ORDER BY
            CASE WHEN :sortBy = 'NAMEUP' THEN m1.fullName END ASC,
            CASE WHEN :sortBy = 'NAMEDOWN' THEN m1.fullName END DESC,
            CASE WHEN :sortBy = 'IDUP' THEN m1.memberId END ASC,
            CASE WHEN :sortBy = 'IDDOWN' THEN m1.memberId END DESC,
            CASE WHEN :sortBy = 'DOB' THEN m1.dob END ASC,
            CASE WHEN :sortBy = 'DOB' THEN m1.dob END DESC,
            m1.memberId DESC
        """
    )
    fun getMyFavMembersBySearchQuery(
        name: String,
        ids: List<Int>,
        sortBy: String = "IDDOWN"
    ): PagingSource<Int, MemberWithFather>


    @Query("""
        SELECT *
        FROM members m
        WHERE m.dob IS NOT NULL
        AND
        (
            (
                strftime('%m-%d', 'now') <= strftime('%m-%d', 'now', '+7 day')
                AND strftime('%m-%d', m.dob) BETWEEN 
                    strftime('%m-%d', 'now') 
                    AND strftime('%m-%d', 'now', '+7 day')
            )
            OR
            (
                strftime('%m-%d', 'now') > strftime('%m-%d', 'now', '+7 day')
                AND (
                    strftime('%m-%d', m.dob) >= strftime('%m-%d', 'now')
                    OR
                    strftime('%m-%d', m.dob) <= strftime('%m-%d', 'now', '+7 day')
                )
            )
        )
        ORDER BY strftime('%m-%d', m.dob) ASC
        """)
    suspend fun getUpcomingBirthdays(): List<FamilyMember>


    @Query("""
        SELECT *
        FROM members m
        WHERE m.dod IS NOT NULL
        AND
        (
            (
                strftime('%m-%d', 'now') <= strftime('%m-%d', 'now', '+7 day')
                AND strftime('%m-%d', m.dod) BETWEEN 
                    strftime('%m-%d', 'now') 
                    AND strftime('%m-%d', 'now', '+7 day')
            )
            OR
            (
                strftime('%m-%d', 'now') > strftime('%m-%d', 'now', '+7 day')
                AND (
                    strftime('%m-%d', m.dod) >= strftime('%m-%d', 'now')
                    OR
                    strftime('%m-%d', m.dod) <= strftime('%m-%d', 'now', '+7 day')
                )
            )
        )
        ORDER BY strftime('%m-%d', m.dod) ASC
        """)
    suspend fun getUpcomingDeathAnniversaries(): List<FamilyMember>


    @Query("""
        SELECT 
            m.*, 
            s.fullName AS spouseFullName, 
            s.memberId AS spouseId
        FROM relations r
        
        INNER JOIN members m 
            ON r.relatedMemberId = m.memberId
        
        INNER JOIN members s 
            ON r.relatesToMemberId = s.memberId
        
        WHERE r.relationType IN ('Husband','Wife')
          AND r.dom IS NOT NULL
          AND
          (
              (
                  strftime('%m-%d', 'now') <= strftime('%m-%d', 'now', '+7 day')
                  AND strftime('%m-%d', r.dom) BETWEEN 
                      strftime('%m-%d', 'now') 
                      AND strftime('%m-%d', 'now', '+7 day')
              )
              OR
              (
                  strftime('%m-%d', 'now') > strftime('%m-%d', 'now', '+7 day')
                  AND (
                      strftime('%m-%d', r.dom) >= strftime('%m-%d', 'now')
                      OR
                      strftime('%m-%d', r.dom) <= strftime('%m-%d', 'now', '+7 day')
                  )
              )
          )
        
        GROUP BY m.memberId
        ORDER BY strftime('%m-%d', r.dom) ASC
    """)
    suspend fun getUpcomingMarriageAnniversaries(): List<MemberWithSpouseDto>

    @Query("""
        SELECT *
        FROM members m
        WHERE m.memberId IN (:memberIds)
        AND m.dod IS NOT NULL
        AND
        (
            (
                strftime('%m-%d', 'now') <= strftime('%m-%d', 'now', '+' || :days || ' day')
                AND strftime('%m-%d', m.dod) BETWEEN 
                    strftime('%m-%d', 'now') 
                    AND strftime('%m-%d', 'now', '+' || :days || ' day')
            )
            OR
            (
                strftime('%m-%d', 'now') > strftime('%m-%d', 'now', '+' || :days || ' day')
                AND (
                    strftime('%m-%d', m.dod) >= strftime('%m-%d', 'now')
                    OR
                    strftime('%m-%d', m.dod) <= strftime('%m-%d', 'now', '+' || :days || ' day')
                )
            )
        )
        ORDER BY strftime('%m-%d', m.dod) ASC
        """)
    suspend fun getMembersWithUpcomingDeathAnniversaries(
        memberIds: List<Int>,
        days: Int
    ): List<FamilyMember>


    @Query("""
        SELECT *
        FROM members m
        WHERE m.memberId IN (:memberIds)
        AND m.dob IS NOT NULL
        AND
        (
            (
                strftime('%m-%d', 'now') <= strftime('%m-%d', 'now', '+' || :days || ' day')
                AND strftime('%m-%d', m.dob) BETWEEN 
                    strftime('%m-%d', 'now') 
                    AND strftime('%m-%d', 'now', '+' || :days || ' day')
            )
            OR
            (
                strftime('%m-%d', 'now') > strftime('%m-%d', 'now', '+' || :days || ' day')
                AND (
                    strftime('%m-%d', m.dob) >= strftime('%m-%d', 'now')
                    OR
                    strftime('%m-%d', m.dob) <= strftime('%m-%d', 'now', '+' || :days || ' day')
                )
            )
        )
        ORDER BY strftime('%m-%d', m.dob) ASC
        """)
    suspend fun getMembersWithUpcomingBirthday(
        memberIds: List<Int>,
        days: Int
    ): List<FamilyMember>

    @Query("""
        SELECT 
            m.*, 
            s.fullName AS spouseFullName, 
            s.memberId AS spouseId,
            r.dom AS dom
        FROM relations r
        
        INNER JOIN members m 
            ON r.relatedMemberId = m.memberId
        
        INNER JOIN members s 
            ON r.relatesToMemberId = s.memberId
        
        WHERE r.relationType = 'Husband'
        AND r.dom IS NOT NULL
        AND (
            r.relatedMemberId IN (:memberIds)
            OR
            r.relatesToMemberId IN (:memberIds)
        )
        AND
        (
            (
                strftime('%m-%d', 'now') <= strftime('%m-%d', 'now', '+' || :days || ' day')
                AND strftime('%m-%d', r.dom) BETWEEN 
                    strftime('%m-%d', 'now') 
                    AND strftime('%m-%d', 'now', '+' || :days || ' day')
            )
            OR
            (
                strftime('%m-%d', 'now') > strftime('%m-%d', 'now', '+' || :days || ' day')
                AND (
                    strftime('%m-%d', r.dom) >= strftime('%m-%d', 'now')
                    OR
                    strftime('%m-%d', r.dom) <= strftime('%m-%d', 'now', '+' || :days || ' day')
                )
            )
        )
        ORDER BY strftime('%m-%d', r.dom) ASC
        """)
    suspend fun getUpcomingMarriageAnniversaries(
        memberIds: List<Int>,
        days: Int
    ): List<MemberWithSpouseDto>



    // App Insights related
    @Query(
        """
    SELECT
        COUNT(*) AS totalMembers,
        SUM(CASE WHEN gender = 'M' THEN 1 ELSE 0 END) AS maleCount,
        SUM(CASE WHEN gender = 'F' THEN 1 ELSE 0 END) AS femaleCount,
        SUM(CASE WHEN dod = '' THEN 1 ELSE 0 END) AS livingCount,
        SUM(CASE WHEN dod != '' THEN 1 ELSE 0 END) AS deceasedCount
    FROM members
    """
    )
    suspend fun getFamilyStats(): FamilyStats

    @Query(
        """
        SELECT city, COUNT(*) as count
        FROM members
        GROUP BY city
        ORDER BY count DESC
        LIMIT 4 
        """
    )
    suspend fun getCityStats(): List<CityStat>


    @Query("""
        SELECT memberId, fullName, dob
        FROM members
        WHERE dob != ''
        ORDER BY dob ASC
        LIMIT 1
        """)
    suspend fun getEldestMember(): MemberAgeDto?


    @Query("""
        SELECT memberId, fullName, dob
        FROM members
        WHERE dob != ''
        ORDER BY dob DESC
        LIMIT 1
        """)
    suspend fun getYoungestMember(): MemberAgeDto?


    @Query("""
        SELECT memberId, fullName, dob
        FROM members
        WHERE dod = ''
        AND dob != ''
        ORDER BY dob ASC
        LIMIT 1
        """)
    suspend fun getEldestLivingMember(): MemberAgeDto?
}

