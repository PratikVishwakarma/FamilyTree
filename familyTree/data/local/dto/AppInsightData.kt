package com.pratik.learning.familyTree.data.local.dto


data class FamilyStats(
    val totalMembers: Int,
    val maleCount: Int,
    val femaleCount: Int,
    val livingCount: Int,
    val deceasedCount: Int
)

data class AppInsightsUiState(
    val totalMembers: Int = 0,
    val maleCount: Int = 0,
    val femaleCount: Int = 0,
    val livingCount: Int = 0,
    val deceasedCount: Int = 0,
    val youngestMember: MemberAgeDto? = null,
    val eldestMember: MemberAgeDto? = null,
    val eldestLivingMember: MemberAgeDto? = null,
    val cityStats: List<CityStat> = emptyList()
)

data class CityStat(
    val city: String,
    val count: Int
)

data class MemberAgeDto(
    val memberId: String,
    val fullName: String,
    val dob: String = ""
)
