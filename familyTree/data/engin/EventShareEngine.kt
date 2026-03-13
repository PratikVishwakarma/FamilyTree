package com.pratik.learning.familyTree.data.engin

import androidx.annotation.Keep
import com.pratik.learning.familyTree.data.local.dto.FamilyMember
import com.pratik.learning.familyTree.utils.GENDER_TYPE_MALE
import com.pratik.learning.familyTree.utils.getCombinedChildrenNames
import java.time.LocalDate
import java.time.Period


/**
 * Represents the type of family event for which a share message
 * should be generated.
 *
 * Supported event types:
 * - BIRTHDAY → Member birthday celebration
 * - DEATH_ANNIVERSARY → Member death remembrance
 * - MARRIAGE_ANNIVERSARY → Wedding anniversary of a couple
 */
@Keep
enum class EventType {
    BIRTHDAY,
    DEATH_ANNIVERSARY,
    MARRIAGE_ANNIVERSARY
}

/**
 * EventShareEngine generates culturally appropriate share messages
 * for family events.
 *
 * The engine is responsible for producing formatted text messages
 * that can be shared through WhatsApp, SMS, Telegram, etc.
 *
 * Supported events:
 * - Birthday greetings
 * - Death anniversary remembrance
 * - Marriage anniversary wishes
 *
 * It also automatically formats family relations such as spouse,
 * children, or parents depending on the available data.
 */
object EventShareEngine {

    fun generateShareText(
        type: EventType,
        member: FamilyMember,
        spouse: FamilyMember? = null,
        children: List<FamilyMember> = emptyList(),
        father: FamilyMember? = null,
        mother: FamilyMember? = null,
        playStoreLink: String
    ): String {

        return when (type) {

            EventType.BIRTHDAY ->
                generateBirthdayMessage(member, spouse, children, father, mother, playStoreLink)

            EventType.DEATH_ANNIVERSARY ->
                generateDeathAnniversaryMessage(
                    member,
                    spouse,
                    children,
                    father,
                    mother,
                    playStoreLink
                )

            EventType.MARRIAGE_ANNIVERSARY ->
                generateMarriageAnniversaryMessage(member, spouse, playStoreLink)
        }
    }

    /**
     * Builds a relation description for the member.
     *
     * The relation text depends on the available family data and follows
     * a priority order to keep the message short and readable.
     *
     * Priority:
     * spouse → children → parents
     *
     * Example outputs:
     *
     * "श्रीमती पूजा शर्मा जी के पति"
     *
     * "और आरव एवं काव्या के पिताजी"
     *
     * "श्री रामलाल शर्मा और श्रीमती सीमा शर्मा के पुत्र"
     *
     * @param member Target member.
     * @param spouse Optional spouse reference.
     * @param children Optional children list.
     * @param father Optional father reference.
     * @param mother Optional mother reference.
     *
     * @return A formatted relation description string.
     */
    private fun buildRelationText(
        member: FamilyMember,
        spouse: FamilyMember?,
        children: List<FamilyMember>,
        father: FamilyMember?,
        mother: FamilyMember?
    ): String {

        val isMale = member.gender == GENDER_TYPE_MALE

        val builder = StringBuilder()

        when {

            spouse != null -> {

                if (isMale)
                    builder.append("श्रीमती ${spouse.fullName} जी के पति")
                else
                    builder.append("श्री ${spouse.fullName} जी की पत्नी")

                if (children.isNotEmpty()) {

                    val childNames = children.map { it.fullName }

                    val childrenText = childNames.getCombinedChildrenNames()

                    val parentWord =
                        if (isMale) "के पिताजी" else "की माताजी"

                    builder.append("\nऔर $childrenText $parentWord")
                }
            }

            father != null || mother != null -> {

                val childWord =
                    if (isMale) "पुत्र" else "पुत्री"

                when {
                    father != null && mother != null ->
                        builder.append("श्री ${father.fullName} जी और श्रीमती ${mother.fullName} जी के $childWord")

                    father != null ->
                        builder.append("श्री ${father.fullName} जी के $childWord")

                    mother != null ->
                        builder.append("श्रीमती ${mother.fullName} जी के $childWord")
                }
            }
        }

        return builder.toString()
    }

    /**
     * Generates a birthday greeting message for a family member.
     *
     * The message includes:
     * - Member name
     * - Current age (if DOB available)
     * - Spouse/children or parent relation
     * - Blessing message
     * - App promotion section
     *
     * Example output:
     *
     * 🎂 जन्मदिन की हार्दिक शुभकामनाएँ 🎂
     *
     * आज धर्मेंद्र पिपलोदिया जी (आयु 45 वर्ष),
     * श्रीमती पूजा पिपलोदिया जी के पति
     * और आरव एवं काव्या के पिताजी
     * का जन्मदिन है।
     *
     * @param member Member celebrating birthday.
     * @param spouse Optional spouse.
     * @param children Optional children.
     * @param father Optional father.
     * @param mother Optional mother.
     * @param playStoreLink Application Play Store link.
     *
     * @return A formatted birthday greeting message.
     */
    private fun generateBirthdayMessage(
        member: FamilyMember,
        spouse: FamilyMember?,
        children: List<FamilyMember>,
        father: FamilyMember?,
        mother: FamilyMember?,
        playStoreLink: String
    ): String {

        val dob = member.dob.let { LocalDate.parse(it) }

        val age = dob?.let { Period.between(it, LocalDate.now()).years }

        val relationText = buildRelationText(member, spouse, children, father, mother)

        return """
🎂 *जन्मदिन की हार्दिक शुभकामनाएँ* 🎂
            
आज ${member.fullName} जी${age?.let { " (आयु $it वर्ष)" } ?: ""},

$relationText
का जन्मदिन है।

🎉 ईश्वर उन्हें स्वस्थ, सुखी और दीर्घायु जीवन प्रदान करे।

💐 जन्मदिन की बहुत-बहुत शुभकामनाएँ 💐

──────────────

📜 यह संदेश हमारे *परिवार वंश वृक्ष ऐप* से साझा किया गया है।

📱 ऐप डाउनलोड करें:
$playStoreLink
""".trimIndent()
    }


    /**
     * Generates a respectful death anniversary remembrance message.
     *
     * The message includes:
     * - Member name
     * - Age at death (if DOB available)
     * - Spouse/children or parents reference
     * - Anniversary year calculation
     * - Tribute message
     *
     * Example output:
     *
     * 🪔 पुण्यतिथि स्मरण 🪔
     *
     * आज लक्ष्मी पिपलोदिया जी (आयु 72 वर्ष),
     * श्री छग्गनलाल पिपलोदिया जी की धर्मपत्नी
     * और धर्मेंद्र पिपलोदिया एवं पुष्प विश्वकर्मा की माताजी
     * की 10वीं पुण्यतिथि है।
     *
     * @param member Deceased member.
     * @param spouse Optional spouse reference.
     * @param children Optional children list.
     * @param father Optional father reference.
     * @param mother Optional mother reference.
     * @param playStoreLink Application Play Store link.
     *
     * @return A formatted remembrance message.
     */
    private fun generateDeathAnniversaryMessage(
        member: FamilyMember,
        spouse: FamilyMember?,
        children: List<FamilyMember>,
        father: FamilyMember?,
        mother: FamilyMember?,
        playStoreLink: String
    ): String {

        val dod = member.dod.let { LocalDate.parse(it) } ?: return ""

        val dob = member.dob.let { LocalDate.parse(it) }

        val anniversaryYear =
            Period.between(dod, LocalDate.now()).years

        val age = dob?.let { Period.between(it, dod).years }

        val relationText = buildRelationText(member, spouse, children, father, mother)

        return """
🪔 *पुण्यतिथि स्मरण* 🪔

आज ${member.fullName} जी${age?.let { " (आयु $it वर्ष)" } ?: ""},

$relationText
की ${anniversaryYear}वीं पुण्यतिथि है।

🙏 ईश्वर उनकी आत्मा को शांति प्रदान करे।
🌸 सादर श्रद्धांजलि 🌸

──────────────

📜 यह श्रद्धांजलि हमारे *परिवार वंश वृक्ष ऐप* से साझा की गई है।

📱 ऐप डाउनलोड करें:
$playStoreLink
""".trimIndent()
    }


    /**
     * Generates a marriage anniversary greeting message for a couple.
     *
     * The message includes:
     * - Husband name
     * - Wife name
     * - Anniversary celebration wishes
     * - App promotion footer
     *
     * Example output:
     *
     * 💍 विवाह वर्षगांठ की हार्दिक शुभकामनाएँ 💍
     *
     * आज धर्मेंद्र पिपलोदिया जी और
     * पूजा पिपलोदिया जी की विवाह वर्षगांठ है।
     *
     * @param member One spouse participating in the anniversary.
     * @param spouse Other spouse participating in the anniversary.
     * @param playStoreLink Application Play Store link.
     *
     * @return A formatted anniversary greeting message.
     */
    private fun generateMarriageAnniversaryMessage(
        member: FamilyMember,
        spouse: FamilyMember?,
        playStoreLink: String
    ): String {

        if (spouse == null) return ""

        return """
💍 *विवाह वर्षगांठ की हार्दिक शुभकामनाएँ* 💍

आज ${member.fullName} जी और
${spouse.fullName} जी की विवाह वर्षगांठ है।

💐 ईश्वर से प्रार्थना है कि उनका जीवन
सदैव प्रेम, सुख और समृद्धि से भरा रहे।

🎉 विवाह वर्षगांठ की हार्दिक बधाई 🎉

──────────────

📜 यह संदेश हमारे *परिवार वंश वृक्ष ऐप* से साझा किया गया है।

📱 ऐप डाउनलोड करें:
$playStoreLink
""".trimIndent()
    }
}