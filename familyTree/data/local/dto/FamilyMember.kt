package com.pratik.learning.familyTree.data.local.dto


import androidx.annotation.Keep
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Defines the main table for storing family members.
 */
@Keep
@Entity(tableName = "members")
data class FamilyMember(
    // Primary key, auto-generated for new members
    @PrimaryKey
    var memberId: Int = 0,
    val fullName: String,
    val gender: String, // "M" or "F"
    val dob: String, // Date of Birth (ISO format "YYYY-MM-DD")
    val isLiving: Boolean,
    val dod: String="", // Date of Death (Nullable)
    val city: String="",
    val state: String ="",
    val mobile: String ="",
    val gotra: String ="",
    val updatedAt: String = System.currentTimeMillis().toString(),
    val updatedBy: String = "",
    var isNewEntry: Boolean = false
)

/**
 * Data class to hold the result of the query: a member's full details
 * joined with their father's full name.
 */
@Keep
data class MemberWithFather(
    // Fields from the FamilyMember entity
    val memberId: Int,
    val fullName: String,
    val gender: String,
    val dob: String,
    val isLiving: Boolean,
    val dod: String,
    val city: String="",
    val state: String ="",
    val mobile: String ="",
    val gotra: String ="",

    // Field from the JOIN operation (the father's name)
    val fatherFullName: String?,
    // Field from the JOIN operation (the father's name)
    val husbandFullName: String?
)
@Keep
data class MemberWithSpouseDto(
    @Embedded val innerMember: FamilyMember,
    val spouseId: Int?,
    val spouseFullName: String?,
    val dom: String? = null,
    @Embedded(prefix = "sp_")
    val spouse: FamilyMember? = null
)


@Keep
data class MemberWithDOM(
    @Embedded val spouseDetails: FamilyMember,
    val dom: String? = null,
)

@Keep
data class DualAncestorTree(
    val self: FamilyMember?,
    val spouse: MemberWithDOM?,
    val paternalLineRoot: AncestorNode?,
    val maternalLineRoot: AncestorNode?)
@Keep
data class AncestorNode(
    val level: Int,
    val member: FamilyMember,
    val spouse: MemberWithDOM?,
    val parents: List<AncestorNode>,
    val relationWithMember: String = ""
)
@Keep
data class FullFamilyTree(
    val self: FamilyMember,
    val spouse: MemberWithDOM? = null,
    val ancestors: DualAncestorTree? = null,
    val descendants: DescendantNode? = null
)
@Keep
data class DescendantNode(
    val member: FamilyMember,
    val spouse: MemberWithDOM? = null,
    val children: List<DescendantNode> = emptyList(),
    val level: Int,
    val relationWithMember: String
)


@Keep
data class MemberRelationAR(
    var member: FamilyMember? = null,
    var spouse: Pair<String, MemberWithDOM>? = null,
    val parents: MutableList<Pair<String, FamilyMember>> = mutableListOf(),
    val inLaws: MutableList<Pair<String, FamilyMember>> = mutableListOf(),
    val siblings: MutableList<Pair<String, MemberWithSpouseDto>> = mutableListOf(),
    val siblingsChildren: MutableList<Pair<String, MemberWithSpouseDto>> = mutableListOf(),
    val spouseSiblings: MutableList<Pair<String, MemberWithSpouseDto>> = mutableListOf(),
    val spouseSiblingsChildren: MutableList<Pair<String, MemberWithSpouseDto>> = mutableListOf(),
    val children: MutableList<Pair<String, MemberWithSpouseDto>> = mutableListOf(),
    val grandchildren: MutableList<Pair<String, MemberWithSpouseDto>> = mutableListOf(),
    val grandParentsFather: MutableList<Pair<String, FamilyMember>> = mutableListOf(),
    val grandParentsMother: MutableList<Pair<String, FamilyMember>> = mutableListOf(),
    val uncleAuntFatherSide: MutableList<Pair<String, MemberWithSpouseDto>> = mutableListOf(),
    val uncleAuntFatherSideChildren: MutableList<Pair<String, MemberWithSpouseDto>> = mutableListOf(),
    val uncleAuntMotherSide: MutableList<Pair<String, MemberWithSpouseDto>> = mutableListOf(),
    val uncleAuntMotherSideChildren: MutableList<Pair<String, MemberWithSpouseDto>> = mutableListOf(),
)

@Keep
data class CalendarScreeMemberUiData(
    val title: String,
    val description: String,
    val relation: String,
    val memberId: Int,
    val isToday: Boolean
)


@Keep
enum class TimelineEventType {
    BIRTH,
    MARRIAGE,
    SON_BIRTH,
    DAUGHTER_BIRTH,
    DEATH
}

@Keep
data class TimelineEvent(
    val type: TimelineEventType,
    val title: String,
    val subtitle: String,
    val date: String
)

@Keep
data class AncestryLevel(
    val level: Int,
    val name: String,
    val dob: String? = null,
    val relation: String
)

