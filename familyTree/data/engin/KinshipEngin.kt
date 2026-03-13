package com.pratik.learning.familyTree.data.engin

import com.pratik.learning.familyTree.data.local.dto.FamilyMember
import com.pratik.learning.familyTree.data.local.model.RelationContext
import com.pratik.learning.familyTree.utils.*

/**
 * KinshipEngine
 *
 * Resolves family relationships between two members
 * using MemberRelationAR (up to 4 generations).
 *
 * This engine does NOT use LCA or deep DFS.
 * It works deterministically using precomputed relatives.
 *
 * Supported:
 * - Parent
 * - Sibling
 * - Grandparent (Dada/Nana with gender accuracy)
 * - Uncle/Aunt (Father & Mother side)
 * - First Cousin (Chachera/Mamere)
 * - Second Cousin (Grandparent common)
 * - Gotra
 *
 * @author Pratik
 */
object KinshipEngine {


    // ============================================================
    // GRANDPARENT
    // ============================================================

}


/**
 * Detects Child → Parent relation.
 *
 * Condition:
 * Member1's parent == Member2
 *
 * Examples:
 * Pratik → Kailash (Son)
 * Payal → Rajni (Daughter)
 */
fun findChildParentRelationDeep(
    ctx: RelationContext
): RelationResultBoth? {

    val m1 = ctx.m1
    val m2 = ctx.m2

    ctx.m1Rel.parents
        .firstOrNull { it.second.memberId == ctx.m2Id }
        ?: return null

    val m2IsMale = m2.gender == "M"

    val relM1ToM2 =
        if (ctx.isM1Male) RELATION_TYPE_SON
        else RELATION_TYPE_DAUGHTER

    val relM2ToM1 =
        if (m2IsMale) RELATION_TYPE_FATHER
        else RELATION_TYPE_MOTHER

    val possessiveR1toR2 = relationPossessive(relM1ToM2)
    val possessiveR2toR1 = relationPossessive(relM2ToM1)

    val description = """
        ${m1.fullName}, ${m2.fullName} $possessiveR1toR2 ${relM1ToM2.inHindi()} हैं।
        
        अतः ${m2.fullName}, ${m1.fullName} $possessiveR2toR1 ${relM2ToM1.inHindi()} हैं 
        तथा ${m1.fullName}, ${m2.fullName} $possessiveR1toR2 ${relM1ToM2.inHindi()} हैं।
    """.trimIndent()

    return RelationResultBoth(
        relationTypeM1ToM2 = relM1ToM2,
        relationTypeM2ToM1 = relM2ToM1,
        description = description
    )
}


/**
 * Detects Parent → Child relation.
 *
 * Condition:
 * Member1's child == Member2
 *
 * Examples:
 * Kailash → Pratik (Father)
 * Rajni → Pratik (Mother)
 */
fun findParentChildRelationDeep(
    ctx: RelationContext
): RelationResultBoth? {

    val m1 = ctx.m1
    val m2 = ctx.m2

   ctx.m1Rel.children
        .firstOrNull { it.second.innerMember.memberId == ctx.m2Id }
        ?: return null

    val m1IsMale = m1.gender == "M"

    val relM1ToM2 =
        if (m1IsMale) RELATION_TYPE_FATHER
        else RELATION_TYPE_MOTHER

    val relM2ToM1 =
        if (ctx.isM2Male) RELATION_TYPE_SON
        else RELATION_TYPE_DAUGHTER

    val possessiveR1toR2 = relationPossessive(relM1ToM2)
    val possessiveR2toR1 = relationPossessive(relM2ToM1)

    val description = """
        ${m1.fullName}, ${m2.fullName} $possessiveR1toR2 ${relM1ToM2.inHindi()} हैं।
        
        अतः ${m2.fullName}, ${m1.fullName} $possessiveR2toR1 ${relM2ToM1.inHindi()} हैं 
        तथा ${m1.fullName}, ${m2.fullName} $possessiveR1toR2 ${relM1ToM2.inHindi()} हैं।
    """.trimIndent()

    return RelationResultBoth(
        relationTypeM1ToM2 = relM1ToM2,
        relationTypeM2ToM1 = relM2ToM1,
        description = description
    )
}


/**
 * Detects Sibling relationship.
 *
 * Condition:
 * Member1 and Member2 share same parents.
 *
 * Examples:
 * Payal ↔ Pratik
 * Pratik ↔ Satish
 */
fun findSiblingRelationDeep(
    ctx: RelationContext
): RelationResultBoth? {

    val m1 = ctx.m1
    val m2 = ctx.m2

    val siblingEntry = ctx.m1Rel.siblings
        .firstOrNull { it.second.innerMember.memberId == ctx.m2Id }
        ?: return null

    val m1IsMale = m1.gender == "M"
    val m2IsMale = m2.gender == "M"

    // 🔹 m1 → m2
    val relM1ToM2 =
        if (m1IsMale) RELATION_TYPE_BROTHER
        else RELATION_TYPE_SISTER

    // 🔹 m2 → m1
    val relM2ToM1 =
        if (m2IsMale) RELATION_TYPE_BROTHER
        else RELATION_TYPE_SISTER

    val possessiveR1toR2 = relationPossessive(relM1ToM2)
    val possessiveR2toR1 = relationPossessive(relM2ToM1)

    val siblingText = siblingWord(m1.gender, m2.gender)

    val description = """
        ${m1.fullName} और ${m2.fullName} $siblingText हैं।
        
        अतः ${m1.fullName}, ${m2.fullName} $possessiveR1toR2 ${relM1ToM2.inHindi()} हैं 
        तथा ${m2.fullName}, ${m1.fullName} $possessiveR2toR1 ${relM2ToM1.inHindi()} हैं।
    """.trimIndent()

    return RelationResultBoth(
        relationTypeM1ToM2 = relM1ToM2,
        relationTypeM2ToM1 = relM2ToM1,
        description = description
    )
}


//   Find cousin relations

fun findCousinRelationDeep(ctx: RelationContext): RelationResultBoth? {

    fun commonGrandParent(
        a: List<Pair<String, FamilyMember>>,
        b: List<Pair<String, FamilyMember>>
    ) = findCommonGrandParentWithSide(a, b)

    // 🔹 Father side cousin
    commonGrandParent(ctx.m1Rel.grandParentsFather, ctx.m2Rel.grandParentsFather)?.let { common ->

        val rel1 = if (ctx.isM1Male)
            RELATION_TYPE_COUSIN_BROTHER_FATHER_SIDE
        else
            RELATION_TYPE_COUSIN_SISTER_FATHER_SIDE

        val rel2 = if (ctx.isM2Male)
            RELATION_TYPE_COUSIN_BROTHER_FATHER_SIDE
        else
            RELATION_TYPE_COUSIN_SISTER_FATHER_SIDE

        val description = buildCousinDescription(
            ctx,
            common,
            rel1,
            rel2
        )

        return RelationResultBoth(
            relationTypeM1ToM2 = rel1.inHindi(),
            relationTypeM2ToM1 = rel2.inHindi(),
            description = description
        )
    }

    // 🔹 Mother side cousin
    commonGrandParent(ctx.m1Rel.grandParentsMother, ctx.m2Rel.grandParentsMother)?.let { common ->

        val rel1 = if (ctx.isM1Male)
            RELATION_TYPE_COUSIN_BROTHER_MOTHER_SIDE
        else
            RELATION_TYPE_COUSIN_SISTER_MOTHER_SIDE

        val rel2 = if (ctx.isM2Male)
            RELATION_TYPE_COUSIN_BROTHER_MOTHER_SIDE
        else
            RELATION_TYPE_COUSIN_SISTER_MOTHER_SIDE

        val description = buildCousinDescription(
            ctx,
            common,
            rel1,
            rel2
        )

        return RelationResultBoth(
            relationTypeM1ToM2 = rel1.inHindi(),
            relationTypeM2ToM1 = rel2.inHindi(),
            description = description
        )
    }

    // 🔹 Mixed side cousin
    commonGrandParent(
        ctx.m1Rel.grandParentsFather + ctx.m1Rel.grandParentsMother,
        ctx.m2Rel.grandParentsFather + ctx.m2Rel.grandParentsMother
    )?.let { common ->

        val rel1 =
            if (ctx.isM1Male) RELATION_TYPE_COUSIN_BROTHER
            else RELATION_TYPE_COUSIN_SISTER

        val rel2 =
            if (ctx.isM2Male) RELATION_TYPE_COUSIN_BROTHER
            else RELATION_TYPE_COUSIN_SISTER

        val description = buildCousinDescription(
            ctx,
            common,
            rel1,
            rel2
        )

        return RelationResultBoth(
            relationTypeM1ToM2 = rel1.inHindi(),
            relationTypeM2ToM1 = rel2.inHindi(),
            description = description
        )
    }

    return null
}
/**
 * Finds common grandparent between two lists
 * and preserves relation type for BOTH members.
 *
 * @return Triple(
 *   m1RelationType,
 *   m2RelationType,
 *   commonGrandParent
 * )
 */
private fun findCommonGrandParentWithSide(
    a: List<Pair<String, FamilyMember>>,
    b: List<Pair<String, FamilyMember>>
): Triple<String, String, FamilyMember>? {

    for (g1 in a) {
        for (g2 in b) {
            if (g1.second.memberId == g2.second.memberId) {
                return Triple(
                    g1.first,   // relation type for m1
                    g2.first,   // relation type for m2
                    g1.second   // common grandparent
                )
            }
        }
    }
    return null
}

private fun grandParentLabel(relType: String, gender: String?): String {
    return when (relType) {
        RELATION_TYPE_GRANDFATHER_F,
        RELATION_TYPE_GRANDMOTHER_F -> "दादा जी"

        RELATION_TYPE_GRANDFATHER_M,
        RELATION_TYPE_GRANDMOTHER_M -> "नाना जी"

        else -> "दादा जी"
    }
}

private fun buildCousinDescription(
    ctx: RelationContext,
    common: Triple<String, String, FamilyMember>,
    cousinRel1: String,
    cousinRel2: String
): String {

    val (m1RelType, m2RelType, grandParent) = common

    val m1SideLabel = grandParentLabel(m1RelType, ctx.m1.gender)
    val m2SideLabel = grandParentLabel(m2RelType, ctx.m2.gender)
    val possessiveR1toR2 = relationPossessive(cousinRel1)
    val possessiveR2toR1 = relationPossessive(cousinRel2)

    return """
        ${ctx.m1.fullName} के $m1SideLabel और 
        ${ctx.m2.fullName} के $m2SideLabel, 
        श्री ${grandParent.fullName} हैं।
        
        अतः ${ctx.m1.fullName}, ${ctx.m2.fullName} $possessiveR1toR2 ${cousinRel1.inHindi()} हैं 
        तथा ${ctx.m2.fullName}, ${ctx.m1.fullName} $possessiveR2toR1 ${cousinRel2.inHindi()} हैं।
    """.trimIndent()
}


/**
 * Detects Grandchild → Grandparent relation (Deep version).
 *
 * Condition:
 * m2 exists in m1's grandParents (Father side or Mother side)
 *
 * Returns symmetric relation types with explanation.
 */
fun findGrandChildRelationDeep(
    ctx: RelationContext
): RelationResultBoth? {
    logger("KinshipEngin", "findGrandChildRelationDeep")
    val m1 = ctx.m1
    val m2 = ctx.m2

    val grandParents =
        ctx.m1Rel.grandParentsFather + ctx.m1Rel.grandParentsMother

    val match = grandParents
        .firstOrNull { it.second.memberId == ctx.m2Id }
        ?: return null

    val relM2ToM1 = match.first   // e.g., दादा, नाना, दादी, नानी

    val relM1ToM2 = when (relM2ToM1) {

        // Father side grandparent
        RELATION_TYPE_GRANDFATHER_F,
        RELATION_TYPE_GRANDMOTHER_F ->
            if (ctx.isM1Male)
                RELATION_TYPE_GRANDCHILD          // पोते
            else
                RELATION_TYPE_GRANDCHILD_FEMALE        // पोती

        // Mother side grandparent
        RELATION_TYPE_GRANDFATHER_M,
        RELATION_TYPE_GRANDMOTHER_M ->
            if (ctx.isM1Male)
                RELATION_TYPE_GRANDCHILD_MOTHER_SIDE      // नाती
            else
                RELATION_TYPE_GRANDCHILD_MOTHER_SIDE_FEMALE    // नातिन

        else ->
            if (ctx.isM1Male)
                RELATION_TYPE_GRANDCHILD
            else
                RELATION_TYPE_GRANDCHILD_FEMALE
    }

    val possessiveR1toR2 = relationPossessive(relM1ToM2)
    val possessiveR2toR1 = relationPossessive(relM2ToM1)

    val sideText = when (relM2ToM1) {
        RELATION_TYPE_GRANDFATHER_F,
        RELATION_TYPE_GRANDMOTHER_F ->
            "पैतृक पक्ष से"

        RELATION_TYPE_GRANDFATHER_M,
        RELATION_TYPE_GRANDMOTHER_M ->
            "मातृ पक्ष से"

        else -> ""
    }

    val sideSuffix = if (sideText.isNotBlank()) " ($sideText)" else ""

    val description = """
        ${m1.fullName}, ${m2.fullName} $possessiveR1toR2 ${relM1ToM2.inHindi()} हैं$sideSuffix।
        
        अतः ${m2.fullName}, ${m1.fullName} $possessiveR2toR1 ${relM2ToM1.inHindi()} हैं 
        तथा ${m1.fullName}, ${m2.fullName} $possessiveR1toR2 ${relM1ToM2.inHindi()} हैं।
    """.trimIndent()

    return RelationResultBoth(
        relationTypeM1ToM2 = relM1ToM2,
        relationTypeM2ToM1 = relM2ToM1,
        description = description
    )
}



/**
 * Detects Grandparent → Grandchild relation (Deep version).
 *
 * Condition:
 * m1 exists in m2's grandParents (Father side or Mother side)
 *
 * Returns symmetric relation types with explanation.
 */
fun findGrandParentRelationDeep(
    ctx: RelationContext
): RelationResultBoth? {
    logger("KinshipEngin", "findGrandParentRelationDeep")
    val m1 = ctx.m1
    val m2 = ctx.m2

    val grandParents =
        ctx.m2Rel.grandParentsFather + ctx.m2Rel.grandParentsMother

    val match = grandParents
        .firstOrNull { it.second.memberId == ctx.m1Id }
        ?: return null

    val relM1ToM2 = match.first   // already correct type (दादा, नाना, दादी, नानी)

    val relM2ToM1 = when (relM1ToM2) {

        RELATION_TYPE_GRANDFATHER_F,
        RELATION_TYPE_GRANDMOTHER_F ->
            if (ctx.isM2Male)
                RELATION_TYPE_GRANDCHILD      // पोता
            else
                RELATION_TYPE_GRANDCHILD_FEMALE    // पोती

        RELATION_TYPE_GRANDFATHER_M,
        RELATION_TYPE_GRANDMOTHER_M ->
            if (ctx.isM2Male)
                RELATION_TYPE_GRANDCHILD_MOTHER_SIDE   // नाती
            else
                RELATION_TYPE_GRANDCHILD_MOTHER_SIDE_FEMALE // नातिन

        else ->
            if (ctx.isM2Male)
                RELATION_TYPE_GRANDCHILD
            else
                RELATION_TYPE_GRANDCHILD_FEMALE
    }

    val possessiveR1toR2 = relationPossessive(relM1ToM2)
    val possessiveR2toR1 = relationPossessive(relM2ToM1)

    val sideText = when (relM1ToM2) {
        RELATION_TYPE_GRANDFATHER_F,
        RELATION_TYPE_GRANDMOTHER_F ->
            "पैतृक पक्ष से"

        RELATION_TYPE_GRANDFATHER_M,
        RELATION_TYPE_GRANDMOTHER_M ->
            "मातृ पक्ष से"

        else -> ""
    }

    val sideSuffix = if (sideText.isNotBlank()) " ($sideText)" else ""

    val description = """
        ${m1.fullName}, ${m2.fullName} $possessiveR2toR1 ${relM1ToM2.inHindi()} हैं$sideSuffix।
        
        अतः ${m2.fullName}, ${m1.fullName} $possessiveR2toR1 ${relM2ToM1.inHindi()} हैं 
        तथा ${m1.fullName}, ${m2.fullName} $possessiveR1toR2 ${relM1ToM2.inHindi()} हैं।
    """.trimIndent()

    return RelationResultBoth(
        relationTypeM1ToM2 = relM1ToM2,
        relationTypeM2ToM1 = relM2ToM1,
        description = description
    )
}


/**
 * Detects Father-side Uncle/Aunt ↔ Nephew/Niece relation.
 *
 * Condition:
 * Member2 is sibling of Member1's father.
 *
 * Example:
 * Pratik → Ramesh (Tau Ji)
 * Satish → Kailash (Chacha Ji)
 * Pratik → Kanta (Bua Ji)
 */
fun findFatherSideUncleAuntRelationDeep(
    ctx: RelationContext
): RelationResultBoth? {
    logger("KinshipEngin", "findFatherSideUncleAuntRelationDeep")
    val m1 = ctx.m1
    val m2 = ctx.m2

    val commonGrandParent = ctx.m1Rel.grandParentsFather.firstOrNull { gp ->
        ctx.m2Rel.parents.any { it.second.memberId == gp.second.memberId }
    } ?: return null

    // 🔹 M1 → M2 (Nephew/Niece)
    val relM1ToM2 =
        if (ctx.isM1Male) RELATION_TYPE_SON_OF_BROTHER
        else RELATION_TYPE_DAUGHTER_OF_BROTHER

    // 🔹 Determine elder/younger
    val father = ctx.m1Rel.parents
        .firstOrNull { it.first == RELATION_TYPE_FATHER }
        ?.second ?: return null

    val isElder = m2.dob.isElderOne(father.dob)
    val m2IsMale = m2.gender == "M"

    // 🔹 M2 → M1 (Tau/Chacha/Bua)
    val relM2ToM1 = when {
        m2IsMale && isElder ->
            RELATION_TYPE_ELDER_BROTHER_OF_FATHER   // Tau

        m2IsMale ->
            RELATION_TYPE_YOUNGER_BROTHER_OF_FATHER // Chacha

        else ->
            RELATION_TYPE_SISTER_OF_FATHER          // Bua
    }

    // 🔹 Build detailed description
    val possessiveR1toR2 = relationPossessive(relM1ToM2)
    val possessiveR2toR1 = relationPossessive(relM2ToM1)
    val description = """
        ${m1.fullName} के पिता ${father.fullName}
        और ${m2.fullName} सगे भाई-बहन हैं।

        जिनके पिता ${commonGrandParent.second.fullName} हैं।

        अतः ${m2.fullName}, ${m1.fullName} $possessiveR2toR1 ${relM2ToM1.inHindi()} हैं
        तथा ${m1.fullName}, ${m2.fullName} $possessiveR1toR2 ${relM1ToM2.inHindi()} हैं।
    """.trimIndent()

    return RelationResultBoth(
        relationTypeM1ToM2 = relM1ToM2,
        relationTypeM2ToM1 = relM2ToM1,
        description = description
    )
}

/**
 * Detects Father-side Uncle/Aunt ↔ Nephew/Niece relation (Reverse).
 *
 * Condition:
 * Member1 is sibling of Member2's father.
 *
 * Example:
 * Ramesh → Pratik (Bhatija)
 * Kailash → Satish (Bhatija)
 * Kanta → Pratik (Bhatija)
 */
fun findFatherSideUncleAuntRelationDeepReverse(
    ctx: RelationContext
): RelationResultBoth? {

    logger("KinshipEngin", "findFatherSideUncleAuntRelationDeepReverse")

    val m1 = ctx.m1   // Uncle/Aunt side
    val m2 = ctx.m2   // Nephew/Niece side

    // 🔹 Find m2 father
    val father = ctx.m2Rel.parents
        .firstOrNull { it.first == RELATION_TYPE_FATHER }
        ?.second ?: return null

    // 🔹 Check if m1 and m2 father share same parent (common grandparent)
    val commonGrandParent = ctx.m2Rel.grandParentsFather.firstOrNull { gp ->
        ctx.m1Rel.parents.any { it.second.memberId == gp.second.memberId }
    } ?: return null

    // 🔹 Determine elder/younger (for Tau/Chacha)
    val isElder = m1.dob.isElderOne(father.dob)
    val m1IsMale = m1.gender == "M"

    // 🔹 M1 → M2 (Tau/Chacha/Bua)
    val relM1ToM2 = when {
        m1IsMale && isElder ->
            RELATION_TYPE_ELDER_BROTHER_OF_FATHER   // Tau

        m1IsMale ->
            RELATION_TYPE_YOUNGER_BROTHER_OF_FATHER // Chacha

        else ->
            RELATION_TYPE_SISTER_OF_FATHER          // Bua
    }

    // 🔹 M2 → M1 (Bhatija/Bhatiji)
    val relM2ToM1 =
        if (m2.gender == "M")
            RELATION_TYPE_SON_OF_BROTHER
        else
            RELATION_TYPE_DAUGHTER_OF_BROTHER

    // 🔹 Description
    val possessiveR1toR2 = relationPossessive(relM1ToM2)
    val possessiveR2toR1 = relationPossessive(relM2ToM1)

    val siblingWord = siblingWord(father.gender, m1.gender)
    val description = """
        ${m2.fullName} के पिता ${father.fullName}
        और ${m1.fullName} $siblingWord हैं।

        जिनके पिता ${commonGrandParent.second.fullName} हैं।

        अतः ${m1.fullName}, ${m2.fullName} $possessiveR1toR2 ${relM1ToM2.inHindi()} हैं
        तथा ${m2.fullName}, ${m1.fullName} $possessiveR2toR1 ${relM2ToM1.inHindi()} हैं।
    """.trimIndent()

    return RelationResultBoth(
        relationTypeM1ToM2 = relM1ToM2,
        relationTypeM2ToM1 = relM2ToM1,
        description = description
    )
}


/**
 * Detects Father-side Uncle/Aunt Spouse ↔ Nephew/Niece relation.
 *
 * Condition:
 * Member2 is spouse of Member1's father's sibling.
 *
 * Examples:
 * Pratik → Kanta (Tai Ji)
 * Satish → Rajni (Chachi Ji)
 * Pratik → Radheshyam (Phupha Ji)
 */
fun findFatherSideUncleAuntSpouseRelationDeep(
    ctx: RelationContext
): RelationResultBoth? {
    logger("KinshipEngin", "findFatherSideUncleAuntSpouseRelationDeep")
    val m1 = ctx.m1
    val m2 = ctx.m2

    // 🔹 Find father of m1
    val father = ctx.m1Rel.parents
        .firstOrNull { it.first == RELATION_TYPE_FATHER }
        ?.second ?: return null

    // 🔹 Find m2 spouse (real sibling of father)
    val m2Spouse = ctx.m2Rel.spouse?.second?.spouseDetails ?: return null

    // 🔹 Check if m2Spouse and father share same parent
    val commonGrandParent = ctx.m1Rel.grandParentsFather.firstOrNull { gp ->
        ctx.m2Rel.inLaws.any { it.second.memberId == gp.second.memberId }
    } ?: return null

    // 🔹 Confirm spouse is sibling of father
    val isSibling = ctx.m1Rel.grandParentsFather.any { gp ->
        ctx.m2Rel.inLaws.any { it.second.memberId == gp.second.memberId }
    }

    if (!isSibling) return null

    // 🔹 Determine elder/younger (based on actual sibling)
    val isElder = m2Spouse.dob.isElderOne(father.dob)

    val spouseIsMale = m2Spouse.gender == "M"
    val m2IsMale = m2.gender == "M"

    // 🔹 Determine relation type (m2 → m1)
    val relM2ToM1 = when {

        // Wife of elder brother of father → Tai Ji
        !m2IsMale && spouseIsMale && isElder ->
            RELATION_TYPE_WIFE_OF_ELDER_BROTHER_OF_FATHER

        // Wife of younger brother of father → Chachi Ji
        !m2IsMale && spouseIsMale ->
            RELATION_TYPE_WIFE_OF_YOUNGER_BROTHER_OF_FATHER

        // Husband of sister of father → Phupha Ji
        m2IsMale && !spouseIsMale ->
            RELATION_TYPE_HUSBAND_OF_SISTER_OF_FATHER

        else -> return null
    }

    // 🔹 m1 → m2 (Nephew/Niece)
    val relM1ToM2 =
        if (ctx.isM1Male) RELATION_TYPE_SON_OF_BROTHER
        else RELATION_TYPE_DAUGHTER_OF_BROTHER

    // 🔹 Grammar correction
    val possessiveR1toR2 = relationPossessive(relM1ToM2)
    val possessiveR2toR1 = relationPossessive(relM2ToM1)

    val siblingText = siblingWord(father.gender, m2Spouse.gender)
    val spousePhrase = spousePhrase(m2, m2Spouse)
    // 🔹 Description
    val description = """
        ${m1.fullName} के पिता ${father.fullName} 
        और ${m2.fullName} $spousePhrase $siblingText हैं।
        
        जिनके पिता ${commonGrandParent.second.fullName} हैं।
        
        अतः ${m2.fullName}, ${m1.fullName} $possessiveR2toR1 ${relM2ToM1.inHindi()} हैं 
        तथा ${m1.fullName}, ${m2.fullName} $possessiveR1toR2 ${relM1ToM2.inHindi()} हैं।
    """.trimIndent()

    return RelationResultBoth(
        relationTypeM1ToM2 = relM1ToM2,
        relationTypeM2ToM1 = relM2ToM1,
        description = description
    )
}



/**
 * Detects Father-side Nephew/Niece ↔ Uncle/Aunt Spouse relation.
 *
 * Condition:
 * Member1 is spouse of Member2's father's sibling.
 *
 * Examples:
 * Kanta ↔ Pratik (Tai Ji)
 * Rajni ↔ Satish (Chachi Ji)
 * Radheshyam ↔ Pratik (Phupha Ji)
 */
fun findFatherSideNephewNieceSpouseRelationDeep(
    ctx: RelationContext
): RelationResultBoth? {
    logger("KinshipEngin", "findFatherSideNephewNieceSpouseRelationDeep")
    val m1 = ctx.m1
    val m2 = ctx.m2

    // 🔹 Find m2 father
    val father = ctx.m2Rel.parents
        .firstOrNull { it.first == RELATION_TYPE_FATHER }
        ?.second ?: return null

    // 🔹 Find m1 spouse (actual sibling of father)
    val m1Spouse = ctx.m1Rel.spouse?.second?.spouseDetails ?: return null

    // 🔹 Check if m1Spouse and father share same parent (common grandparent)
    val commonGrandParent = ctx.m2Rel.grandParentsFather.firstOrNull { gp ->
        ctx.m1Rel.inLaws.any { it.second.memberId == gp.second.memberId }
    } ?: return null

    val isSibling = ctx.m2Rel.grandParentsFather.any { gp ->
        ctx.m1Rel.inLaws.any { it.second.memberId == gp.second.memberId }
    }

    if (!isSibling) return null

    // 🔹 Elder / Younger detection (based on actual sibling)
    val isElder = m1Spouse.dob.isElderOne(father.dob)

    val spouseIsMale = m1Spouse.gender == "M"
    val m1IsMale = m1.gender == "M"

    // 🔹 Determine relation (m1 → m2)
    val relM1ToM2 = when {

        // Wife of elder brother of father → Tai Ji
        !m1IsMale && spouseIsMale && isElder ->
            RELATION_TYPE_WIFE_OF_ELDER_BROTHER_OF_FATHER

        // Wife of younger brother of father → Chachi Ji
        !m1IsMale && spouseIsMale ->
            RELATION_TYPE_WIFE_OF_YOUNGER_BROTHER_OF_FATHER

        // Husband of sister of father → Phupha Ji
        m1IsMale && !spouseIsMale ->
            RELATION_TYPE_HUSBAND_OF_SISTER_OF_FATHER

        else -> return null
    }

    // 🔹 m2 → m1 (Nephew / Niece)
    val relM2ToM1 =
        if (ctx.isM2Male) RELATION_TYPE_SON_OF_BROTHER
        else RELATION_TYPE_DAUGHTER_OF_BROTHER

    // 🔹 Grammar correction
    val possessiveR1toR2 = relationPossessive(relM1ToM2)
    val possessiveR2toR1 = relationPossessive(relM2ToM1)

    val siblingText = siblingWord(father.gender, m1Spouse.gender)

    // 🔹 Spouse phrase (for clarity)
    val spousePhrase = spousePhrase(m1, m1Spouse)

    val description = """
        ${m2.fullName} के पिता ${father.fullName} 
        और ${m1.fullName} $spousePhrase $siblingText हैं।
        
        जिनके पिता ${commonGrandParent.second.fullName} हैं।
        
        अतः ${m1.fullName}, ${m2.fullName} $possessiveR1toR2 ${relM1ToM2.inHindi()} हैं 
        तथा ${m2.fullName}, ${m1.fullName} $possessiveR2toR1 ${relM2ToM1.inHindi()} हैं।
    """.trimIndent()

    return RelationResultBoth(
        relationTypeM1ToM2 = relM1ToM2,
        relationTypeM2ToM1 = relM2ToM1,
        description = description
    )
}



/**
 * Detects Mother-side Uncle/Aunt ↔ Nephew/Niece relation.
 *
 * Condition:
 * Member2 is sibling of Member1's mother.
 *
 * Examples:
 * Pratik ↔ Jitendra (Mama)
 * Payal ↔ Jitendra (Mama)
 * Abhishek ↔ Lakshmi (Maasi)
 */
fun findMotherSideUncleAuntRelationDeep(
    ctx: RelationContext
): RelationResultBoth? {
    logger("KinshipEngin", "findMotherSideUncleAuntRelationDeep")

    val m1 = ctx.m1
    val m2 = ctx.m2

    // 🔹 Find m1 mother
    val mother = ctx.m1Rel.parents
        .firstOrNull { it.first == RELATION_TYPE_MOTHER }
        ?.second ?: return null

    // 🔹 Check if m2 and mother share same parent (maternal grandparent)
    val commonGrandParent = ctx.m1Rel.grandParentsMother.firstOrNull { gp ->
        ctx.m2Rel.parents.any { it.second.memberId == gp.second.memberId }
    } ?: return null

    val isSibling = ctx.m1Rel.grandParentsMother.any { gp ->
        ctx.m2Rel.parents.any { it.second.memberId == gp.second.memberId }
    }

    if (!isSibling) return null

    val m2IsMale = m2.gender == "M"

    // 🔹 m2 → m1
    val relM2ToM1 =
        if (m2IsMale) RELATION_TYPE_BROTHER_OF_MOTHER  // Mama
        else RELATION_TYPE_SISTER_OF_MOTHER            // Maasi

    // 🔹 m1 → m2
    val relM1ToM2 =
        if (ctx.isM1Male) RELATION_TYPE_SON_OF_SISTER  // Bhanja
        else RELATION_TYPE_DAUGHTER_OF_SISTER          // Bhanji

    // 🔹 Grammar correction
    val possessiveR1toR2 = relationPossessive(relM1ToM2)
    val possessiveR2toR1 = relationPossessive(relM2ToM1)

    val siblingText = siblingWord(mother.gender, m2.gender)

    val description = """
        ${m1.fullName} की माता ${mother.fullName} 
        और ${m2.fullName} $siblingText हैं।
        
        जिनके पिता ${commonGrandParent.second.fullName} हैं।
        
        अतः ${m2.fullName}, ${m1.fullName} $possessiveR2toR1 ${relM2ToM1.inHindi()} हैं 
        तथा ${m1.fullName}, ${m2.fullName} $possessiveR1toR2 ${relM1ToM2.inHindi()} हैं।
    """.trimIndent()

    return RelationResultBoth(
        relationTypeM1ToM2 = relM1ToM2,
        relationTypeM2ToM1 = relM2ToM1,
        description = description
    )
}



/**
 * Detects Mother-side Uncle/Aunt Spouse ↔ Nephew/Niece relation.
 *
 * Condition:
 * Member2 is spouse of Member1's maternal uncle or aunt.
 *
 * Examples:
 * Pratik ↔ Neetu (Mami)
 * Payal ↔ Rekha (Mami)
 * Abhishek ↔ Chagan Lal (Mosa Ji)
 */
fun findMotherSideUncleAuntSpouseRelationDeep(
    ctx: RelationContext
): RelationResultBoth? {
    logger("KinshipEngin", "findMotherSideUncleAuntSpouseRelationDeep")
    val m1 = ctx.m1
    val m2 = ctx.m2

    // 🔹 Find m1 mother
    val mother = ctx.m1Rel.parents
        .firstOrNull { it.first == RELATION_TYPE_MOTHER }
        ?.second ?: return null

    // 🔹 Find m2 spouse (actual sibling of mother)
    val m2Spouse = ctx.m2Rel.spouse?.second?.spouseDetails ?: return null

    // 🔹 Check if m2Spouse and mother share same parent
    val commonGrandParent = ctx.m1Rel.grandParentsMother.firstOrNull { gp ->
        ctx.m2Rel.inLaws.any { it.second.memberId == gp.second.memberId }
    } ?: return null

    val isSibling = ctx.m1Rel.grandParentsMother.any { gp ->
        ctx.m2Rel.inLaws.any { it.second.memberId == gp.second.memberId }
    }

    if (!isSibling) return null

    val spouseIsMale = m2Spouse.gender == "M"
    val m2IsMale = m2.gender == "M"

    // 🔹 m2 → m1
    val relM2ToM1 = when {
        // Wife of mother's brother → Mami
        !m2IsMale && spouseIsMale ->
            RELATION_TYPE_WIFE_OF_BROTHER_OF_MOTHER

        // Husband of mother's sister → Mosa Ji
        m2IsMale && !spouseIsMale ->
            RELATION_TYPE_HUSBAND_OF_SISTER_OF_MOTHER

        else -> return null
    }

    // 🔹 m1 → m2
    val relM1ToM2 =
        if (ctx.isM1Male) RELATION_TYPE_SON_OF_SISTER
        else RELATION_TYPE_DAUGHTER_OF_SISTER

    val possessiveR1toR2 = relationPossessive(relM1ToM2)
    val possessiveR2toR1 = relationPossessive(relM2ToM1)

    val siblingText = siblingWord(mother.gender, m2Spouse.gender)

    val spousePhrase = spousePhrase(m2, m2Spouse)

    val description = """
        ${m1.fullName} की माता ${mother.fullName} 
        और ${m2.fullName} $spousePhrase $siblingText हैं।
        
        जिनके पिता ${commonGrandParent.second.fullName} हैं।
        
        अतः ${m2.fullName}, ${m1.fullName} $possessiveR2toR1 ${relM2ToM1.inHindi()} हैं 
        तथा ${m1.fullName}, ${m2.fullName} $possessiveR1toR2 ${relM1ToM2.inHindi()} हैं।
    """.trimIndent()

    return RelationResultBoth(
        relationTypeM1ToM2 = relM1ToM2,
        relationTypeM2ToM1 = relM2ToM1,
        description = description
    )
}


/**
 * Detects Mother-side Nephew/Niece ↔ Uncle/Aunt relation.
 *
 * Condition:
 * Member1 is maternal uncle/aunt of Member2.
 *
 * Examples:
 * Jitendra ↔ Pratik (Mama)
 * Jitendra ↔ Payal (Mama)
 * Lakshmi ↔ Abhishek (Maasi)
 */
fun findMotherSideNephewNieceRelationDeep(
    ctx: RelationContext
): RelationResultBoth? {
    logger("KinshipEngin", "findMotherSideNephewNieceRelationDeep")
    val m1 = ctx.m1
    val m2 = ctx.m2

    // 🔹 Find m2 mother
    val mother = ctx.m2Rel.parents
        .firstOrNull { it.first == RELATION_TYPE_MOTHER }
        ?.second ?: return null

    // 🔹 Check if m1 and mother share same parent (maternal grandparent)
    val commonGrandParent = ctx.m2Rel.grandParentsMother.firstOrNull { gp ->
        ctx.m1Rel.parents.any { it.second.memberId == gp.second.memberId }
    } ?: return null

    val isSibling = ctx.m2Rel.grandParentsMother.any { gp ->
        ctx.m1Rel.parents.any { it.second.memberId == gp.second.memberId }
    }

    if (!isSibling) return null

    val m1IsMale = m1.gender == "M"

    // 🔹 m1 → m2
    val relM1ToM2 =
        if (m1IsMale) RELATION_TYPE_BROTHER_OF_MOTHER   // Mama
        else RELATION_TYPE_SISTER_OF_MOTHER             // Maasi

    // 🔹 m2 → m1
    val relM2ToM1 =
        if (ctx.isM2Male) RELATION_TYPE_SON_OF_SISTER   // Bhanja
        else RELATION_TYPE_DAUGHTER_OF_SISTER           // Bhanji

    val possessiveR1toR2 = relationPossessive(relM1ToM2)
    val possessiveR2toR1 = relationPossessive(relM2ToM1)

    val siblingText = siblingWord(m1.gender, mother.gender)

    val description = """
        ${m2.fullName} की माता ${mother.fullName} 
        और ${m1.fullName} $siblingText हैं।
        
        जिनके पिता ${commonGrandParent.second.fullName} हैं।
        
        अतः ${m1.fullName}, ${m2.fullName} $possessiveR1toR2 ${relM1ToM2.inHindi()} हैं 
        तथा ${m2.fullName}, ${m1.fullName} $possessiveR2toR1 ${relM2ToM1.inHindi()} हैं।
    """.trimIndent()

    return RelationResultBoth(
        relationTypeM1ToM2 = relM1ToM2,
        relationTypeM2ToM1 = relM2ToM1,
        description = description
    )
}


/**
 * Detects Mother-side Nephew/Niece ↔ Uncle/Aunt Spouse relation.
 *
 * Condition:
 * Member1 is spouse of Member2's maternal uncle or aunt.
 *
 * Examples:
 * Neetu ↔ Pratik (Mami)
 * Rekha ↔ Payal (Mami)
 * Chagan Lal ↔ Abhishek (Mosa Ji)
 */
fun findMotherSideNephewNieceSpouseRelationDeep(
    ctx: RelationContext
): RelationResultBoth? {
    logger("KinshipEngin", "findMotherSideNephewNieceSpouseRelationDeep")
    val m1 = ctx.m1
    val m2 = ctx.m2

    // 🔹 Find m2 mother
    val mother = ctx.m2Rel.parents
        .firstOrNull { it.first == RELATION_TYPE_MOTHER }
        ?.second ?: return null

    // 🔹 Find m1 spouse (actual sibling of mother)
    val m1Spouse = ctx.m1Rel.spouse?.second?.spouseDetails ?: return null

    // 🔹 Check if m1Spouse and mother share same parent
    val commonGrandParent = ctx.m2Rel.grandParentsMother.firstOrNull { gp ->
        ctx.m1Rel.inLaws.any { it.second.memberId == gp.second.memberId }
    } ?: return null

    val isSibling = ctx.m2Rel.grandParentsMother.any { gp ->
        ctx.m1Rel.inLaws.any { it.second.memberId == gp.second.memberId }
    }

    if (!isSibling) return null

    val m1IsMale = m1.gender == "M"
    val spouseIsMale = m1Spouse.gender == "M"

    // 🔹 m1 → m2
    val relM1ToM2 = when {

        // Wife of mother's brother → Mami
        !m1IsMale && spouseIsMale ->
            RELATION_TYPE_WIFE_OF_BROTHER_OF_MOTHER

        // Husband of mother's sister → Mosa Ji
        m1IsMale && !spouseIsMale ->
            RELATION_TYPE_HUSBAND_OF_SISTER_OF_MOTHER

        else -> return null
    }

    // 🔹 m2 → m1
    val relM2ToM1 =
        if (ctx.isM2Male) RELATION_TYPE_SON_OF_SISTER
        else RELATION_TYPE_DAUGHTER_OF_SISTER

    val possessiveR1toR2 = relationPossessive(relM1ToM2)
    val possessiveR2toR1 = relationPossessive(relM2ToM1)

    val siblingText = siblingWord(mother.gender, m1Spouse.gender)
    val spousePhrase = spousePhrase(m1, m1Spouse)

    val description = """
        ${m2.fullName} की माता ${mother.fullName} 
        और ${m1.fullName} $spousePhrase $siblingText हैं।
        
        जिनके पिता ${commonGrandParent.second.fullName} हैं।
        
        अतः ${m1.fullName}, ${m2.fullName} $possessiveR1toR2 ${relM1ToM2.inHindi()} हैं 
        तथा ${m2.fullName}, ${m1.fullName} $possessiveR2toR1 ${relM2ToM1.inHindi()} हैं।
    """.trimIndent()

    return RelationResultBoth(
        relationTypeM1ToM2 = relM1ToM2,
        relationTypeM2ToM1 = relM2ToM1,
        description = description
    )
}



/**
 * Detects Jija ↔ Sala/Sali or Bhabhi ↔ Devar/Nanand relation.
 *
 * Condition:
 * - m1.spouse == sibling of m2
 * OR
 * - m2.spouse == sibling of m1
 *
 * Covers:
 * - Jija
 * - Sala
 * - Sali
 * - Bhabhi
 * - Devar
 * - Nanand
 */
fun findSpouseSiblingRelationDeep(
    ctx: RelationContext
): RelationResultBoth? {
    logger("KinshipEngin", "findSpouseSiblingRelationDeep")

    val m1 = ctx.m1
    val m2 = ctx.m2

    val m1Spouse = ctx.m1Rel.spouse?.second?.spouseDetails
    val m2Spouse = ctx.m2Rel.spouse?.second?.spouseDetails

    val m1SpouseId = m1Spouse?.memberId
    val m2SpouseId = m2Spouse?.memberId

    // =========================================================
    // 🔹 CASE 1: m1 is spouse of m2's sibling
    // =========================================================

    if (m1SpouseId != null) {
        val m2SiblingMatch = ctx.m2Rel.siblings
            .firstOrNull { it.second.innerMember.memberId == m1SpouseId }

        if (m2SiblingMatch != null) {

            val relM1ToM2 =
                if (m1.gender == "M")
                    RELATION_TYPE_HUSBAND_OF_SISTER     // Jija
                else
                    RELATION_TYPE_WIFE_OF_BROTHER       // Bhabhi

            val relM2ToM1 = when {
                relM1ToM2 == RELATION_TYPE_WIFE_OF_BROTHER && m2.gender == "M" ->
                    RELATION_TYPE_YOUNGER_BROTHER_OF_HUSBAND   // Devar

                relM1ToM2 == RELATION_TYPE_WIFE_OF_BROTHER ->
                    RELATION_TYPE_SISTER_OF_HUSBAND            // Nanand

                m2.gender == "M" ->
                    RELATION_TYPE_BROTHER_OF_WIFI              // Sala

                else ->
                    RELATION_TYPE_SISTER_OF_WIFI               // Sali
            }

            val possessiveR1toR2 = relationPossessive(relM1ToM2)
            val possessiveR2toR1 = relationPossessive(relM2ToM1)
            val siblingTextOne = siblingWord(m1Spouse.gender, m2.gender)
            val description = """
            ${m1.fullName} का विवाह ${m1Spouse.fullName} से हुआ है, 
            जो ${m2.fullName} $siblingTextOne हैं।
            
            अतः ${m1.fullName}, ${m2.fullName} $possessiveR1toR2 ${relM1ToM2.inHindi()} हैं 
            तथा ${m2.fullName}, ${m1.fullName} $possessiveR2toR1 ${relM2ToM1.inHindi()} हैं।
        """.trimIndent()

            return RelationResultBoth(
                relationTypeM1ToM2 = relM1ToM2,
                relationTypeM2ToM1 = relM2ToM1,
                description = description
            )
        }
    }


    // =========================================================
    // 🔹 CASE 2: m2 is spouse of m1's sibling
    // =========================================================
    if (m2SpouseId != null) {

        val m1SiblingMatch = ctx.m1Rel.siblings
            .firstOrNull { it.second.innerMember.memberId == m2SpouseId }
        if (m1SiblingMatch != null) {

            val relM2ToM1 =
                if (m2.gender == "M")
                    RELATION_TYPE_HUSBAND_OF_SISTER
                else
                    RELATION_TYPE_WIFE_OF_BROTHER

            val relM1ToM2 = when {
                relM2ToM1 == RELATION_TYPE_WIFE_OF_BROTHER && m1.gender == "M" ->
                    RELATION_TYPE_YOUNGER_BROTHER_OF_HUSBAND

                relM2ToM1 == RELATION_TYPE_WIFE_OF_BROTHER ->
                    RELATION_TYPE_SISTER_OF_HUSBAND

                m1.gender == "M" ->
                    RELATION_TYPE_BROTHER_OF_WIFI

                else ->
                    RELATION_TYPE_SISTER_OF_WIFI
            }

            val possessiveR1toR2 = relationPossessive(relM1ToM2)
            val possessiveR2toR1 = relationPossessive(relM2ToM1)
            val siblingTextTwo = siblingWord(m2Spouse.gender, m1.gender)

            val description = """
            ${m2.fullName} का विवाह ${m2Spouse.fullName} से हुआ है, 
            जो ${m1.fullName} $siblingTextTwo हैं।
            
            अतः ${m1.fullName}, ${m2.fullName} $possessiveR1toR2 ${relM1ToM2.inHindi()} हैं 
            तथा ${m2.fullName}, ${m1.fullName} $possessiveR2toR1 ${relM2ToM1.inHindi()} हैं।
        """.trimIndent()

            return RelationResultBoth(
                relationTypeM1ToM2 = relM1ToM2,
                relationTypeM2ToM1 = relM2ToM1,
                description = description
            )
        }
    }

    return null
}


/**
 * Detects Samdhi / Samdhan relation.
 *
 * Condition:
 * Member1's child is married to Member2's child.
 *
 * Example:
 * Kailash ↔ Rameshwar (Samdhi)
 */
fun findSamdhiRelationDeep(
    ctx: RelationContext
): RelationResultBoth? {
    logger("KinshipEngin", "findSamdhiRelationDeep")
    val m1 = ctx.m1
    val m2 = ctx.m2

    // 🔹 Find married children pair
    val match = ctx.m1Rel.children.firstOrNull { childPair ->
        val spouseId = childPair.second.spouseId
        ctx.m2Rel.children.any { it.second.innerMember.memberId == spouseId }
    } ?: return null

    val m1Child = match.second.innerMember

    val m2Child = ctx.m2Rel.children
        .first { it.second.innerMember.memberId == match.second.spouseId }
        .second.innerMember

    // 🔹 Child relation words
    val m1ChildWord = if (m1Child.gender == "M") "के पुत्र श्री ${m1Child.fullName}"
    else "की पुत्री श्रीमती ${m1Child.fullName}"

    val m2ChildWord = if (m2Child.gender == "M") "के पुत्र श्री ${m2Child.fullName}"
    else "की पुत्री श्रीमती ${m2Child.fullName}"

    val relM1ToM2 =
        if (m1.gender == "M") RELATION_TYPE_SAMDHII_MALE
        else RELATION_TYPE_SAMDHAN_FEMALE

    val relM2ToM1 =
        if (m2.gender == "M") RELATION_TYPE_SAMDHII_MALE
        else RELATION_TYPE_SAMDHAN_FEMALE

    val possessiveR1toR2 = relationPossessive(relM1ToM2)
    val possessiveR2toR1 = relationPossessive(relM2ToM1)

    val description = """
        ${m1.fullName} $m1ChildWord का विवाह  
        ${m2.fullName} $m2ChildWord से हुआ है।
        
        अतः ${m1.fullName}, ${m2.fullName} $possessiveR1toR2 ${relM1ToM2.inHindi()} हैं 
        तथा ${m2.fullName}, ${m1.fullName} $possessiveR2toR1 ${relM2ToM1.inHindi()} हैं।
    """.trimIndent()

    return RelationResultBoth(
        relationTypeM1ToM2 = relM1ToM2,
        relationTypeM2ToM1 = relM2ToM1,
        description = description
    )
}


/**
 * Detects Son-in-law / Daughter-in-law
 * and Father-in-law / Mother-in-law relation.
 *
 * Condition:
 * Member1 is married to Member2's child
 * OR
 * Member2 is married to Member1's child
 */
fun findInLawRelationDeep(
    ctx: RelationContext
): RelationResultBoth? {

    logger("KinshipEngine", "findInLawRelationDeep")

    val m1 = ctx.m1
    val m2 = ctx.m2

    // 🔹 Case 1: m1 is spouse of m2's child
    val m2ChildMatch = ctx.m2Rel.children.firstOrNull { childPair ->
        childPair.second.spouseId == m1.memberId
    }

    if (m2ChildMatch != null) {

        val m2Child = m2ChildMatch.second.innerMember

        val childWord =
            if (m2Child.gender == "M")
                "के पुत्र श्री ${m2Child.fullName}"
            else
                "की पुत्री श्रीमती ${m2Child.fullName}"

        val relM1ToM2 =
            if (m1.gender == "M")
                RELATION_TYPE_SON_IN_LAW
            else
                RELATION_TYPE_DAUGHTER_IN_LAW

        val relM2ToM1 =
            if (m2.gender == "M")
                RELATION_TYPE_FATHER_IN_LAW
            else
                RELATION_TYPE_MOTHER_IN_LAW

        val possessiveR1toR2 = relationPossessive(relM1ToM2)
        val possessiveR2toR1 = relationPossessive(relM2ToM1)

        val description = """
            ${m2.fullName} के $childWord का विवाह  
            ${m1.fullName} से हुआ है।
            
            अतः ${m1.fullName}, ${m2.fullName} $possessiveR1toR2 ${relM1ToM2.inHindi()} हैं 
            तथा ${m2.fullName}, ${m1.fullName} $possessiveR2toR1 ${relM2ToM1.inHindi()} हैं।
        """.trimIndent()

        return RelationResultBoth(
            relationTypeM1ToM2 = relM1ToM2,
            relationTypeM2ToM1 = relM2ToM1,
            description = description
        )
    }

    // 🔹 Case 2: m2 is spouse of m1's child
    val m1ChildMatch = ctx.m1Rel.children.firstOrNull { childPair ->
        childPair.second.spouseId == m2.memberId
    }

    if (m1ChildMatch != null) {

        val m1Child = m1ChildMatch.second.innerMember

        val childWord =
            if (m1Child.gender == "M")
                "के पुत्र श्री ${m1Child.fullName}"
            else
                "की पुत्री श्रीमती ${m1Child.fullName}"

        val relM1ToM2 =
            if (m1.gender == "M")
                RELATION_TYPE_FATHER_IN_LAW
            else
                RELATION_TYPE_MOTHER_IN_LAW

        val relM2ToM1 =
            if (m2.gender == "M")
                RELATION_TYPE_SON_IN_LAW
            else
                RELATION_TYPE_DAUGHTER_IN_LAW

        val possessiveR1toR2 = relationPossessive(relM1ToM2)
        val possessiveR2toR1 = relationPossessive(relM2ToM1)

        val description = """
            ${m1.fullName} के $childWord का विवाह  
            ${m2.fullName} से हुआ है।
            
            अतः ${m1.fullName}, ${m2.fullName} $possessiveR1toR2 ${relM1ToM2.inHindi()} हैं 
            तथा ${m2.fullName}, ${m1.fullName} $possessiveR2toR1 ${relM2ToM1.inHindi()} हैं।
        """.trimIndent()

        return RelationResultBoth(
            relationTypeM1ToM2 = relM1ToM2,
            relationTypeM2ToM1 = relM2ToM1,
            description = description
        )
    }

    return null
}

/**
 * Detects Sadhu (साढ़ू) relation.
 *
 * Condition:
 * Member1's wife and Member2's wife are sisters.
 *
 * Example:
 * Radheshyam ↔ ChaganLal (Sadhu)
 */
fun findSadhuRelationDeep(
    ctx: RelationContext
): RelationResultBoth? {

    logger("KinshipEngin", "findSadhuRelationDeep")

    val m1 = ctx.m1
    val m2 = ctx.m2

    // Sadhu applies only between two men
    if (!ctx.isM1Male || !ctx.isM2Male) return null

    val m1Spouse = ctx.m1Rel.spouse?.second?.spouseDetails ?: return null
    val m2Spouse = ctx.m2Rel.spouse?.second?.spouseDetails ?: return null

    // 🔹 Check if m2 spouse exists in m1 spouse siblings
    val isSadhu = ctx.m1Rel.spouseSiblings.any {
        it.second.innerMember.memberId == m2Spouse.memberId
    }

    if (!isSadhu) return null

    val description = """
        ${m1Spouse.fullName} और ${m2Spouse.fullName} सगी बहन हैं।
        
        अतः ${m1.fullName} और ${m2.fullName} आपस में साढ़ू हैं।
    """.trimIndent()

    return RelationResultBoth(
        relationTypeM1ToM2 = RELATION_TYPE_SADHU,
        relationTypeM2ToM1 = RELATION_TYPE_SADHU,
        description = description
    )
}


/**
 * Detects same gotra relation.
 *
 * @param ctx RelationContext of both members
 *
 * @return RelationResult if gotra matches.
 */
fun detectGotraRelationDeep(
    ctx: RelationContext
): RelationResultBoth? {
    logger("KinshipEngin", "detectGotraRelationDeep")
    val m1 = ctx.m1
    val m2 = ctx.m2
    if (m1.gotra.isBlank() || m2.gotra.isBlank()) return null

    if (m1.gotra.equals(m2.gotra, ignoreCase = true)) {

        val description = """
            ${m1.fullName} और ${m2.fullName} का गोत्र "${m1.gotra}" समान है।
            
            गोत्र समान होने का अर्थ है कि दोनों एक ही पितृ वंश परंपरा से संबंधित हैं।
            भले ही तीन पीढ़ियों तक सीधा रक्त संबंध न मिला हो,
            परंतु गोत्र समानता के कारण दोनों का मूल पूर्वज एक ही माना जाता है।
        """.trimIndent()

        return RelationResultBoth(
            relationTypeM1ToM2 = "समान गोत्र",
            relationTypeM2ToM1 = "समान गोत्र",
            description = description
        )
    }

    return null
}


private fun spousePhrase(person: FamilyMember, spouse: FamilyMember): String {

    val possessive = if (person.gender == "M") "की" else "के"
    val spouseWord = if (spouse.gender == "M") "पति श्री" else "पत्नी श्रीमती"

    return "$possessive $spouseWord ${spouse.fullName}"
}

private fun siblingWord(g1: String, g2: String): String {
    return when {
        g1 == "M" && g2 == "M" -> "सगे भाई"
        g1 == "F" && g2 == "F" -> "सगी बहन"
        else -> "सगे भाई-बहन"
    }
}