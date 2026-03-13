package com.pratik.learning.familyTree.data.engin

import com.pratik.learning.familyTree.data.local.dao.FamilyTreeDao
import com.pratik.learning.familyTree.data.local.dto.FamilyMember
import com.pratik.learning.familyTree.data.local.dto.MemberRelationAR
import com.pratik.learning.familyTree.utils.DateUtils.toHindiReadableDate
import com.pratik.learning.familyTree.utils.GENDER_TYPE_MALE
import com.pratik.learning.familyTree.utils.RELATION_TYPE_FATHER
import com.pratik.learning.familyTree.utils.RELATION_TYPE_MOTHER
import com.pratik.learning.familyTree.utils.RELATION_TYPE_SON

/**
 * BioEngine is responsible for generating a narrative biography
 * for a family member using relationship data.
 *
 * It converts structured genealogy data (MemberRelationAR)
 * into a readable Hindi biography including:
 *
 * - Birth information
 * - Parents
 * - Ancestry & generation
 * - Clan origin summary
 * - Marriage
 * - Children with spouse relations
 * - Grandchildren
 * - Branch statistics
 * - Lineage chain
 *
 * This engine is designed for genealogy / family tree applications.
 */
object BioEngin {

    lateinit var dao: FamilyTreeDao

    /**
     * Generates a complete biography for the provided member relations.
     *
     * This method orchestrates the entire bio generation by combining
     * multiple smaller sections such as birth, ancestry, marriage,
     * descendants and lineage information.
     *
     * @param rel The relationship data containing member, parents,
     * spouse, children, and extended family relations.
     *
     * @return A formatted Hindi biography describing the member's
     * family background and lineage.
     */
    suspend fun generateBio(rel: MemberRelationAR): String {

        val member = rel.member ?: return ""

        val bio = StringBuilder()

        bio.append(birthSection(rel))
        bio.append(ancestrySection(member))
        bio.append(clanSummary(member))
        bio.append(marriageSection(rel))
        bio.append(childrenSection(rel))
        bio.append(grandChildrenSection(rel))
        bio.append(branchSummary(member))
        bio.append(lineageChain(member))

        return bio.toString().trim()
    }

    /**
     * Generates the birth and parent description of the member.
     *
     * The section includes:
     * - Date of birth
     * - Father's name
     * - Mother's name
     * - Gender-specific wording (पुत्र / पुत्री)
     *
     * Example Output:
     * Kailash विश्वकर्मा का जन्म 1 मार्च 1970 को हुआ।
     * वे श्री Narbatlal Singh विश्वकर्मा और श्रीमती Narbada Bai विश्वकर्मा के पुत्र हैं।
     *
     * @param rel Member relationship data containing parents.
     *
     * @return Formatted birth section text.
     */
    private fun birthSection(rel: MemberRelationAR): String {

            val member = rel.member ?: return ""

            val father =
                rel.parents.firstOrNull { it.first == RELATION_TYPE_FATHER }
                    ?.second?.fullName ?: ""

            val mother =
                rel.parents.firstOrNull { it.first == RELATION_TYPE_MOTHER }
                    ?.second?.fullName ?: ""

            val childWord =
                if (member.gender == GENDER_TYPE_MALE) "पुत्र" else "पुत्री"

            return """
    ${member.fullName} का जन्म ${member.dob.toHindiReadableDate()} को हुआ।
    वे श्री $father और श्रीमती $mother के $childWord हैं।
    
    """.trimIndent() + "\n"
    }


    /**
     * Generates information about the member's generational ancestry.
     *
     * This identifies:
     * - Which generation the member belongs to
     * - The earliest known ancestor in the paternal lineage
     * - Optional birth year of the first ancestor
     *
     * Example Output:
     * Kailash विश्वकर्मा 5वीं पीढ़ी से हैं,
     * जिसकी शुरुआत Balaji विश्वकर्मा (ज. 1820) से होती है।
     *
     * @param member The family member whose ancestry is being calculated.
     *
     * @return A formatted ancestry description.
     */
    private suspend fun ancestrySection(member: FamilyMember): String {

        val ancestry = getFatherAncestryWithLevel(member, 0, dao)

        if (ancestry.isEmpty()) return ""

        val generation = ancestry.size
        val ancestor = ancestry.first()

        val ancestorName =
            ancestor.name.substringBefore("❤️").trim()

        val birthYear =
            ancestor.dob?.substringBefore("-")

        val ancestorText =
            if (!birthYear.isNullOrBlank())
                "$ancestorName (ज. $birthYear)"
            else ancestorName

        return """
${member.fullName} ${generation}वीं पीढ़ी से हैं,
जिसकी शुरुआत $ancestorText से होती है।

""".trimIndent() + "\n"
    }


    /**
     * Generates a summary describing the origin and current depth
     * of the family lineage.
     *
     * Example Output:
     * यह वंश Balaji विश्वकर्मा से प्रारंभ होकर अब 8वीं पीढ़ी तक पहुँच चुका है।
     *
     * This helps users understand the historical spread of the family tree.
     *
     * @param member The member used to determine ancestry depth.
     *
     * @return A formatted clan summary statement.
     */
    private suspend fun clanSummary(member: FamilyMember): String {

        val ancestry = getFatherAncestryWithLevel(member, 0, dao)

        if (ancestry.isEmpty()) return ""

        val descendantDepth = getDescendantDepth(member)

        val root = ancestry.first().name.substringBefore("❤️")
        val generation = ancestry.size + descendantDepth

        return "यह वंश $root से प्रारंभ होकर अब ${generation}वीं पीढ़ी तक पहुँच चुका है। \n\n"
    }


    /**
     * Generates the marriage description for the member.
     *
     * Gender-aware prefixes are automatically used:
     * - श्रीमती (for wife)
     * - श्री (for husband)
     *
     * Example Output:
     * इनका विवाह श्रीमती Rajni विश्वकर्मा से हुआ।
     *
     * @param rel Relationship object containing spouse information.
     *
     * @return Formatted marriage description or empty string if no spouse exists.
     */
    private fun marriageSection(rel: MemberRelationAR): String {

        val spouse =
            rel.spouse?.second?.spouseDetails?.fullName ?: return ""

        val member = rel.member ?: return ""

        val prefix =
            if (member.gender == GENDER_TYPE_MALE) "श्रीमती" else "श्री"

        return "इनका विवाह $prefix $spouse से हुआ। \n\n"
    }

    /**
     * Generates the list of children along with their spouse relationships.
     *
     * The method also determines the correct Hindi relationship titles:
     *
     * पुत्र + पत्नी → पुत्र वधु
     * पुत्री + पति → दामाद
     *
     * Example Output:
     *
     * इनकी 2 संतानें हैं —
     * Pratik विश्वकर्मा, पुत्र ❤️ Neha विश्वकर्मा पुत्र वधु,
     * और Payal विश्वकर्मा, पुत्री ❤️ Amit विश्वकर्मा दामाद।
     *
     * @param rel Relationship object containing children information.
     *
     * @return Formatted children section text.
     */
    private fun childrenSection(rel: MemberRelationAR): String {

        if (rel.children.isEmpty()) return ""

        val builder = StringBuilder()

        builder.append("इनकी ${rel.children.size} संतानें हैं —\n")

        rel.children.forEachIndexed { index, child ->

            val name = child.second.innerMember.fullName
            val spouse = child.second.spouse?.fullName

            val isSon = child.first == RELATION_TYPE_SON

            val childWord = if (isSon) "पुत्र" else "पुत्री"
            val spouseWord = if (isSon) "पुत्र वधु" else "दामाद"

            builder.append("$name, $childWord")

            if (!spouse.isNullOrBlank()) {
                builder.append("  ❤️ $spouse, $spouseWord।")
            }

            when (index) {
                rel.children.lastIndex -> builder.append(" \n\n")
                rel.children.lastIndex - 1 -> builder.append(",\nऔर ")
                else -> builder.append(",\n")
            }
        }

        return builder.toString()
    }

    /**
     * Generates the grandchildren section of the biography.
     *
     * Each grandchild is displayed with reference to their parent.
     *
     * Example Output:
     *
     * इनके 3 पोते-पोतियाँ हैं —
     * Aarav (Pratik के पुत्र),
     * Siya (Pratik की पुत्री),
     * और Ved (Payal के पुत्र)।
     *
     * @param rel Relationship data containing grandchildren.
     *
     * @return Formatted grandchildren section text.
     */
    private fun grandChildrenSection(rel: MemberRelationAR): String {

        if (rel.grandchildren.isEmpty()) return ""

        val builder = StringBuilder()

        builder.append("इनके ${rel.grandchildren.size} पोते-पोतियाँ हैं। —\n")

        rel.grandchildren.forEachIndexed { index, gc ->

            val name = gc.second.innerMember.fullName

            builder.append(name)

            when (index) {
                rel.grandchildren.lastIndex -> builder.append("\n\n")
                rel.grandchildren.lastIndex - 1 -> builder.append(",\nऔर ")
                else -> builder.append(",\n")
            }
        }

        return builder.toString()
    }

    /**
     * Generates a statistical summary of the member's family branch.
     *
     * This includes:
     * - Total number of descendants
     * - Total members in the branch including the root member
     *
     * Example Output:
     *
     * Kailash विश्वकर्मा की शाखा में कुल 5 वंशज हैं।
     * यह शाखा अब 6 सदस्यों तक पहुँच चुकी है।
     *
     * @param member The root member of the branch.
     *
     * @return Branch summary text.
     */
    private suspend fun branchSummary(member: FamilyMember): String {

        val descendants = countDescendants(member)

        if (descendants == 0) return ""

        return """
        ${member.fullName} की शाखा में कुल $descendants वंशज हैं। 
        इन्हे मिलाकर यह शाखा अब ${descendants + 1} सदस्यों तक पहुँच चुकी है।
        
        
        """.trimIndent()
    }

    /**
     * Generates a compact lineage chain representing the paternal
     * ancestry from the earliest known ancestor to the current member.
     *
     * Example Output:
     *
     * वंश क्रम: Balaji → Ramlal → Shyamlal → Mahesh → Kailash → Pratik
     *
     * This helps visualize the direct generational path.
     *
     * @param member The member whose lineage chain is required.
     *
     * @return A formatted lineage chain string.
     */
    private suspend fun lineageChain(member: FamilyMember): String {

        val ancestry = getFatherAncestryWithLevel(member, 0, dao)

        if (ancestry.isEmpty()) return ""

        val names = ancestry.map {
            it.name.substringBefore("❤️").trim()
        }

        return "वंश क्रम: ${names.joinToString(" → ")}"
    }

    /**
     * Recursively counts all descendants of a member.
     *
     * This method traverses the family tree downward and counts:
     * - children
     * - grandchildren
     * - great-grandchildren
     * - any further generations
     *
     * This ensures that branch statistics remain accurate even
     * for deep family trees.
     *
     * @param member The member whose descendants should be counted.
     *
     * @return Total number of descendants.
     */
    private suspend fun countDescendants(member: FamilyMember): Int {

        val children = dao.getChildrenWithSpouse(member.memberId)

        if (children.isEmpty()) return 0

        var count = 0

        children.forEach { child ->
            if (child.innerMember.gender == "M" || (child.innerMember.gender == "F" && (child.spouseId
                    ?: -1) == -1)
            ) {
                count += 1
                count += countDescendants(child.innerMember)
            }
        }

        return count
    }

    /**
     * Calculates the maximum descendant depth for a member.
     *
     * Example:
     *
     * Shyamlal
     * └ Mahesh
     *    └ Kailash
     *       └ Pratik
     *          └ Shritik
     *
     * Depth = 4
     */
    suspend fun getDescendantDepth(
        member: FamilyMember,
    ): Int {

        val children = dao.getChildren(member.memberId)

        if (children.isNullOrEmpty()) return 0

        var maxDepth = 0

        children.forEach { child ->

            if (child.gender == "M") {
                val depth = 1 + getDescendantDepth(child)

                if (depth > maxDepth) {
                    maxDepth = depth
                }
            }
        }

        return maxDepth
    }
}
