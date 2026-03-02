package com.pratik.learning.familyTree.data.searchEngin

data class AncestorInfo(
    val depth: Int,
    val firstLinkType: String?,
    val path: List<Int> // from member up to this ancestor
)

data class RelationResult(
    val title: String,
    val relationType: String,
    val description: String
)

data class RelationResultBoth(
    val relationTypeM1ToM2: String,
    val relationTypeM2ToM1: String,
    val description: String
)