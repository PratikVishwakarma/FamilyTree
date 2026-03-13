package com.pratik.learning.familyTree.data.engin

import com.pratik.learning.familyTree.data.local.dao.FamilyTreeDao
import com.pratik.learning.familyTree.data.local.dto.AncestryLevel
import com.pratik.learning.familyTree.data.local.dto.DescendantNode
import com.pratik.learning.familyTree.data.local.dto.FamilyMember
import com.pratik.learning.familyTree.utils.GENDER_TYPE_MALE
import com.pratik.learning.familyTree.utils.RELATION_TYPE_GRANDCHILD
import com.pratik.learning.familyTree.utils.RELATION_TYPE_GREAT_GRANDCHILD
import com.pratik.learning.familyTree.utils.RELATION_TYPE_GREAT_GREAT_GRANDCHILD
import com.pratik.learning.familyTree.utils.RELATION_TYPE_GREAT____GRANDCHILD
import com.pratik.learning.familyTree.utils.getCombinedName
import com.pratik.learning.familyTree.utils.inHindi
import com.pratik.learning.familyTree.utils.logger

object LineageEngin {
    lateinit var dao: FamilyTreeDao


}


suspend fun getFatherAncestryWithLevel(
    member: FamilyMember,
    level: Int,
    dao: FamilyTreeDao
): List<AncestryLevel> {

    val result = mutableListOf<AncestryLevel>()

    val spouse = dao.getSpouse(member.memberId)

    val father = dao.getImmediateParentByType(member.memberId, "Father")

    // 1️⃣ First go up (recursively)
    if (father != null) {
        result += getFatherAncestryWithLevel(father, level + 1, dao)
    }

    // 2️⃣ Then add current member (bottom-up collection)
    val combinedName =
        member.fullName.getCombinedName(spouse?.spouseDetails?.fullName ?: "")

    val relation = getRelationWithMember(level + 1, true)

    result += AncestryLevel(
        level = level,
        name = combinedName,
        dob = member.dob,
        relation = relation
    )

    return result
}

fun getRelationWithMember(level: Int, isParental: Boolean): String {
    logger("getRelationWithMember"," level = $level, isParental = $isParental")
    return when (level) {
        1 -> ""
        2 -> "पिता - माता"
        3 -> if (isParental) "दादा जी - दादी जी" else "नाना जी : नानी जी"
        4 -> if (isParental) "परदादा जी - परदादी जी" else "परनाना जी : परनानी जी"
        else -> if (isParental) "पर...परदादा जी - पर...परदादी जी" else "पर...परनाना जी : पर...परनानी जी"
    }
}


suspend fun buildDescendantNode(
    member: FamilyMember,
    level: Int,
    familyTreeDao: FamilyTreeDao
): DescendantNode {
    logger("LineageEngin","buildDescendantNode:: called for member = ${member.fullName}")

    val spouse = familyTreeDao.getSpouse(member.memberId)

    // Fetch all children
    val children = familyTreeDao.getChildren(member.memberId)
    logger("LineageEngin","buildDescendantNode:: member = ${member.fullName}, children = $children")

    // Recursively build descendant nodes
    val childNodes = children?.map { child ->
        buildDescendantNode(child, level + 1, familyTreeDao)
    }

    return DescendantNode(
        member = member,
        spouse = spouse,
        children = childNodes ?: emptyList(),
        level = level,
        relationWithMember = getDescendantRelationWithMember(
            level,
            member.gender == GENDER_TYPE_MALE
        )
    )
}

private fun getDescendantRelationWithMember(level: Int, isSon: Boolean): String {
    return when (level) {
        1 -> ""
        2 -> if (isSon) "पुत्र-बहू" else "पुत्री-दामाद"
        3 -> if (isSon) RELATION_TYPE_GRANDCHILD else "नवासा/नवासी"
        4 -> if (isSon) RELATION_TYPE_GREAT_GRANDCHILD else "प्रपौत्र/प्रपौत्री"
        5 -> if (isSon) RELATION_TYPE_GREAT_GREAT_GRANDCHILD else "प्रपौत्र/प्रपौत्री"
        else -> if (isSon) RELATION_TYPE_GREAT____GRANDCHILD else "प्रपौत्र/प्रपौत्री"
    }.inHindi()
}
