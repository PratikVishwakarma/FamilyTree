package com.pratik.learning.familyTree.utils

object HiText {
    const val BORN_ = "का जन्म"
    const val DIED = "और निधन"
    const val ON = "को"
    const val MALE_CHILD = "पुत्र"
    const val FEMALE_CHILD = "पुत्री"
    const val IS = "हैं"
    const val AND = "और"
    const val MARRIAGE = "विवाह"
    const val CHILDREN = "बच्चे"
    const val HAS = "उनके"
    const val HAS_SINGLE = "उनका"
    const val SHREE = "श्री"
    const val SHREEMATI = "श्रीमती"
    const val VE = "वे"
    const val HUE = "वे"
    const val ONLY_ONE = "केवल एक"
    const val MARRIED_TO = "से विवाह"
    const val DIED_ON = "का निधन"
    const val DIEDED = "निधन"
    const val BORN = "जन्म"
    const val BORN_1 = "प्राप्ति"
    const val SON_BORN = "पुत्र प्राप्ति"
    const val DAUGHTER_BORN = "पुत्री प्राप्ति"
    const val TIMELINE = "जीवन रेखा"

}


fun String.relationTextInHindi(): String {
    return when (this) {
        RELATION_TYPE_FATHER -> "के पिता"
        RELATION_TYPE_MOTHER -> "की माता"
        RELATION_TYPE_FATHER_IN_LAW -> "ससुर"
        RELATION_TYPE_MOTHER_IN_LAW -> "सास"
        RELATION_TYPE_BROTHER -> "भाई"
        RELATION_TYPE_SISTER -> "बहन"
        RELATION_TYPE_HUSBAND -> "के पति"
        RELATION_TYPE_WIFE -> "की पत्नी"
        RELATION_TYPE_SON -> "का पुत्र"
        RELATION_TYPE_DAUGHTER -> "की पुत्री"
        RELATION_TYPE_GRANDFATHER_F -> "दादा जी"
        RELATION_TYPE_GRANDMOTHER_F -> "दादीजी"
        RELATION_TYPE_GRANDFATHER_M -> "नाना जी"
        RELATION_TYPE_GRANDMOTHER_M -> "नानी जी"
        RELATION_TYPE_DAUGHTER_IN_LAW -> "बहू"
        RELATION_TYPE_SON_IN_LAW -> "दामाद"
        GENDER_TYPE_MALE -> "पुरुष"
        GENDER_TYPE_FEMALE -> "महिला"
        RELATION_TYPE_GRANDCHILD -> "पोता"
        RELATION_TYPE_GRANDCHILD_FEMALE -> "पोती"
        RELATION_TYPE_GRANDCHILD_MOTHER_SIDE -> "नाती"
        RELATION_TYPE_GRANDCHILD_MOTHER_SIDE_FEMALE -> "नवासी"
        RELATION_TYPE_COUSIN_BROTHER_FATHER_SIDE -> "चचेरा भाई"
        RELATION_TYPE_COUSIN_SISTER_FATHER_SIDE -> "चचेरी बहिन"
        RELATION_TYPE_COUSIN_BROTHER_MOTHER_SIDE -> "ममेरा भाई"
        RELATION_TYPE_COUSIN_SISTER_MOTHER_SIDE -> "ममेरी बहिन"
        RELATION_TYPE_COUSIN_SISTER -> "चचेरी/ममेरी बहिन"
        RELATION_TYPE_COUSIN_BROTHER -> "चचेरा/ममेरा भाई"
        RELATION_TYPE_ELDER_BROTHER_OF_FATHER -> "ताऊजी/बड़े पापा"
        RELATION_TYPE_WIFE_OF_ELDER_BROTHER_OF_FATHER -> "ताईजी/बड़ी मम्मी"
        RELATION_TYPE_YOUNGER_BROTHER_OF_FATHER -> "चाचा जी"
        RELATION_TYPE_WIFE_OF_YOUNGER_BROTHER_OF_FATHER -> "चाची जी"
        RELATION_TYPE_SISTER_OF_FATHER -> "बुआ जी"
        RELATION_TYPE_HUSBAND_OF_SISTER_OF_FATHER -> "फूफा जी"
        RELATION_TYPE_SON_OF_BROTHER -> "भतीजा"
        RELATION_TYPE_DAUGHTER_OF_BROTHER -> "भतीजी"
        RELATION_TYPE_BROTHER_OF_MOTHER -> "मामा जी"
        RELATION_TYPE_WIFE_OF_BROTHER_OF_MOTHER -> "मामी जी"
        RELATION_TYPE_SISTER_OF_MOTHER -> "मौसी जी"
        RELATION_TYPE_HUSBAND_OF_SISTER_OF_MOTHER -> "मौसा जी"
        RELATION_TYPE_SON_OF_SISTER -> "भांजा"
        RELATION_TYPE_DAUGHTER_OF_SISTER -> "भांजी"
        RELATION_TYPE_HUSBAND_OF_SISTER -> "जीजा जी"
        RELATION_TYPE_WIFE_OF_BROTHER -> "भाभी जी"
        RELATION_TYPE_YOUNGER_BROTHER_OF_HUSBAND -> "देवर जी"
        RELATION_TYPE_SISTER_OF_HUSBAND -> "ननद"
        RELATION_TYPE_SISTER_OF_WIFI -> "साली"
        RELATION_TYPE_HUSBAND_OF_SISTER_OF_WIFI -> "साडू"
        RELATION_TYPE_BROTHER_OF_WIFI -> "साला"
        "Full Name" -> "नाम"
        "Deceased" -> "स्वर्गवासी"
        "Gotra" -> "गोत्र"
        "DOB", "Date of Birth" -> "जन्मदिन"
        "DOD", "Date of Death" -> "मृत्यु दिवस"
        else -> this
    }
}


fun String.getSpouseRelation() : String {
    return when(this) {
        // beta - bahu
        RELATION_TYPE_SON -> RELATION_TYPE_DAUGHTER_IN_LAW
        RELATION_TYPE_DAUGHTER -> RELATION_TYPE_SON_IN_LAW

        // bhai - bhabhi
        RELATION_TYPE_BROTHER -> RELATION_TYPE_WIFE_OF_BROTHER
        RELATION_TYPE_WIFE_OF_BROTHER -> RELATION_TYPE_BROTHER

        // pota - pota bahu
        RELATION_TYPE_GRANDCHILD -> RELATION_TYPE_GRANDCHILD_WIFE
        RELATION_TYPE_GRANDCHILD_WIFE -> RELATION_TYPE_GRANDCHILD

        RELATION_TYPE_GRANDCHILD_FEMALE -> RELATION_TYPE_GRANDCHILD_FEMALE_HUSBAND
        RELATION_TYPE_GRANDCHILD_FEMALE_HUSBAND -> RELATION_TYPE_GRANDCHILD_FEMALE

        // nevaasi - nevaasi jammai
        RELATION_TYPE_GRANDCHILD_MOTHER_SIDE_FEMALE -> RELATION_TYPE_GRANDCHILD_MOTHER_SIDE_FEMALE_SPOUSE
        RELATION_TYPE_GRANDCHILD_MOTHER_SIDE_FEMALE_SPOUSE -> RELATION_TYPE_GRANDCHILD_MOTHER_SIDE_FEMALE

        // Tauji - Taiji
        RELATION_TYPE_ELDER_BROTHER_OF_FATHER -> RELATION_TYPE_WIFE_OF_ELDER_BROTHER_OF_FATHER
        RELATION_TYPE_WIFE_OF_ELDER_BROTHER_OF_FATHER -> RELATION_TYPE_ELDER_BROTHER_OF_FATHER

        // Nati - Nati bahu
        RELATION_TYPE_GRANDCHILD_MOTHER_SIDE_SPOUSE -> RELATION_TYPE_GRANDCHILD_MOTHER_SIDE
        RELATION_TYPE_GRANDCHILD_MOTHER_SIDE -> RELATION_TYPE_GRANDCHILD_MOTHER_SIDE_SPOUSE

        // chacha - chachi
        RELATION_TYPE_YOUNGER_BROTHER_OF_FATHER -> RELATION_TYPE_WIFE_OF_YOUNGER_BROTHER_OF_FATHER
        RELATION_TYPE_WIFE_OF_YOUNGER_BROTHER_OF_FATHER -> RELATION_TYPE_YOUNGER_BROTHER_OF_FATHER

        // bua - phupha ji
        RELATION_TYPE_SISTER_OF_FATHER -> RELATION_TYPE_HUSBAND_OF_SISTER_OF_FATHER
        RELATION_TYPE_HUSBAND_OF_SISTER_OF_FATHER -> RELATION_TYPE_SISTER_OF_FATHER

        // mama - mami
        RELATION_TYPE_BROTHER_OF_MOTHER -> RELATION_TYPE_WIFE_OF_BROTHER_OF_MOTHER
        RELATION_TYPE_WIFE_OF_BROTHER_OF_MOTHER -> RELATION_TYPE_BROTHER_OF_MOTHER

        // mosi - mosha ji
        RELATION_TYPE_SISTER_OF_MOTHER -> RELATION_TYPE_HUSBAND_OF_SISTER_OF_MOTHER
        RELATION_TYPE_HUSBAND_OF_SISTER_OF_MOTHER -> RELATION_TYPE_SISTER_OF_MOTHER

        // didi - jija ji
        RELATION_TYPE_SISTER -> RELATION_TYPE_HUSBAND_OF_SISTER
        RELATION_TYPE_HUSBAND_OF_SISTER -> RELATION_TYPE_SISTER

        // Devar - Devarani ji
        RELATION_TYPE_YOUNGER_BROTHER_OF_HUSBAND -> RELATION_TYPE_WIFI_OF_YOUNGER_BROTHER_OF_HUSBAND
        RELATION_TYPE_WIFI_OF_YOUNGER_BROTHER_OF_HUSBAND -> RELATION_TYPE_YOUNGER_BROTHER_OF_HUSBAND

//      // Jeth ji - Jethani ji
        RELATION_TYPE_ELDER_BROTHER_OF_HUSBAND -> RELATION_TYPE_WIFI_OF_ELDER_BROTHER_OF_HUSBAND
        RELATION_TYPE_WIFI_OF_ELDER_BROTHER_OF_HUSBAND -> RELATION_TYPE_ELDER_BROTHER_OF_HUSBAND

        // Nanad - Nanadoi
        RELATION_TYPE_SISTER_OF_HUSBAND -> RELATION_TYPE_HUSBAND_OF_SISTER_OF_HUSBAND
        RELATION_TYPE_HUSBAND_OF_SISTER_OF_HUSBAND -> RELATION_TYPE_SISTER_OF_HUSBAND

        // Sala - Bhabhi ji
        RELATION_TYPE_BROTHER_OF_WIFI -> RELATION_TYPE_WIFE_OF_BROTHER

        // Sali - साडू
        RELATION_TYPE_SISTER_OF_WIFI -> RELATION_TYPE_HUSBAND_OF_SISTER_OF_WIFI
        RELATION_TYPE_HUSBAND_OF_SISTER_OF_WIFI -> RELATION_TYPE_SISTER_OF_WIFI

        // Saas - Sasur
        RELATION_TYPE_FATHER_IN_LAW -> RELATION_TYPE_MOTHER_IN_LAW
        RELATION_TYPE_MOTHER_IN_LAW -> RELATION_TYPE_FATHER_IN_LAW

        // Husband - Wife
        RELATION_TYPE_HUSBAND -> RELATION_TYPE_WIFE
        RELATION_TYPE_WIFE -> RELATION_TYPE_HUSBAND

        //Chachera bhai - Bhabhi
        RELATION_TYPE_COUSIN_BROTHER_FATHER_SIDE -> RELATION_TYPE_WIFE_OF_BROTHER
        //Mamera bhai - Bhabhi
        RELATION_TYPE_COUSIN_BROTHER_MOTHER_SIDE -> RELATION_TYPE_WIFE_OF_BROTHER

        // Mamera bahen - Jija ji
        RELATION_TYPE_COUSIN_SISTER_MOTHER_SIDE -> RELATION_TYPE_HUSBAND_OF_SISTER

        // chachera bahen - Jija ji
        RELATION_TYPE_COUSIN_SISTER_FATHER_SIDE -> RELATION_TYPE_HUSBAND_OF_SISTER

        // Bhatija - Bhatija bahu
        RELATION_TYPE_SON_OF_BROTHER -> RELATION_TYPE_SOUSE_OF_SON_OF_BROTHER
        RELATION_TYPE_SOUSE_OF_SON_OF_BROTHER -> RELATION_TYPE_SON_OF_BROTHER
        RELATION_TYPE_SPOUSE_OF_DAUGHTER_OF_BROTHER -> RELATION_TYPE_DAUGHTER_OF_BROTHER
        RELATION_TYPE_DAUGHTER_OF_BROTHER -> RELATION_TYPE_SPOUSE_OF_DAUGHTER_OF_BROTHER
        RELATION_TYPE_SPOUSE_OF_SON_OF_SISTER -> RELATION_TYPE_SON_OF_SISTER
        RELATION_TYPE_SON_OF_SISTER -> RELATION_TYPE_SPOUSE_OF_SON_OF_SISTER
        RELATION_TYPE_SPOUSE_OF_DAUGHTER_OF_SISTER -> RELATION_TYPE_DAUGHTER_OF_SISTER
        RELATION_TYPE_DAUGHTER_OF_SISTER -> RELATION_TYPE_SPOUSE_OF_DAUGHTER_OF_SISTER
        else -> "$this's spouse"
    }
}


fun String.inHindi(): String {
    return relationHindiMap[this.lowercase().trim()] ?: this
}


private val relationHindiMap = mapOf(

    // 🔹 Core Family
    RELATION_TYPE_FATHER.lowercase() to "पिता",
    RELATION_TYPE_MOTHER.lowercase() to "माता",
    RELATION_TYPE_SON.lowercase() to "पुत्र",
    RELATION_TYPE_DAUGHTER.lowercase() to "पुत्री",
    RELATION_TYPE_HUSBAND.lowercase() to "पति",
    RELATION_TYPE_WIFE.lowercase() to "पत्नी",
    RELATION_TYPE_BROTHER.lowercase() to "भाई",
    RELATION_TYPE_SISTER.lowercase() to "बहन",

    // 🔹 In Laws
    RELATION_TYPE_SON_IN_LAW.lowercase() to "दामाद",
    RELATION_TYPE_DAUGHTER_IN_LAW.lowercase() to "बहू",
    RELATION_TYPE_FATHER_IN_LAW.lowercase() to "ससुर",
    RELATION_TYPE_MOTHER_IN_LAW.lowercase() to "सास",

    // 🔹 Grand Parents (Father Side)
    RELATION_TYPE_GRANDFATHER_F.lowercase() to "दादा जी",
    RELATION_TYPE_GRANDMOTHER_F.lowercase() to "दादी जी",

    // 🔹 Grand Parents (Mother Side)
    RELATION_TYPE_GRANDFATHER_M.lowercase() to "नाना जी",
    RELATION_TYPE_GRANDMOTHER_M.lowercase() to "नानी जी",

    // 🔹 Grand Children
    RELATION_TYPE_GRANDCHILD.lowercase() to "पोता",
    RELATION_TYPE_GRANDCHILD_FEMALE.lowercase() to "पोती",
    RELATION_TYPE_GRANDCHILD_MOTHER_SIDE.lowercase() to "नाती",
    RELATION_TYPE_GRANDCHILD_MOTHER_SIDE_FEMALE.lowercase() to "नवासी",

    // 🔹 Grand Children's spouse
    RELATION_TYPE_GRANDCHILD_WIFE.lowercase() to "पोता बहू",
    RELATION_TYPE_GRANDCHILD_FEMALE_HUSBAND.lowercase() to "पोती जमाई",
    RELATION_TYPE_GRANDCHILD_MOTHER_SIDE_SPOUSE.lowercase() to "नाती बहू",
    RELATION_TYPE_GRANDCHILD_MOTHER_SIDE_FEMALE_SPOUSE.lowercase() to "नवासी जमाई",

    RELATION_TYPE_GREAT_GRANDCHILD.lowercase() to "परपोता",
    RELATION_TYPE_GREAT_GREAT_GRANDCHILD.lowercase() to "पर परपोता",
    RELATION_TYPE_GREAT____GRANDCHILD.lowercase() to "पर...परपोता",

    // 🔹 Cousins
    RELATION_TYPE_COUSIN_BROTHER_FATHER_SIDE.lowercase() to "चचेरा भाई",
    RELATION_TYPE_COUSIN_SISTER_FATHER_SIDE.lowercase() to "चचेरी बहन",
    RELATION_TYPE_COUSIN_BROTHER_MOTHER_SIDE.lowercase() to "ममेरा भाई",
    RELATION_TYPE_COUSIN_SISTER_MOTHER_SIDE.lowercase() to "ममेरी बहन",
    RELATION_TYPE_COUSIN_SISTER.lowercase() to "चचेरी/ममेरी बहन",
    RELATION_TYPE_COUSIN_BROTHER.lowercase() to "चचेरा/ममेरा भाई",

    // 🔹 Father Side Extended
    RELATION_TYPE_ELDER_BROTHER_OF_FATHER.lowercase() to "ताऊजी / बड़े पापा",
    RELATION_TYPE_WIFE_OF_ELDER_BROTHER_OF_FATHER.lowercase() to "ताईजी / बड़ी मम्मी",
    RELATION_TYPE_YOUNGER_BROTHER_OF_FATHER.lowercase() to "चाचा जी",
    RELATION_TYPE_WIFE_OF_YOUNGER_BROTHER_OF_FATHER.lowercase() to "चाची जी",
    RELATION_TYPE_SISTER_OF_FATHER.lowercase() to "बुआ जी",
    RELATION_TYPE_HUSBAND_OF_SISTER_OF_FATHER.lowercase() to "फूफा जी",
    RELATION_TYPE_SON_OF_BROTHER.lowercase() to "भतीजा",
    RELATION_TYPE_SOUSE_OF_SON_OF_BROTHER.lowercase() to "भतीजा-बहु",
    RELATION_TYPE_DAUGHTER_OF_BROTHER.lowercase() to "भतीजी",
    RELATION_TYPE_SPOUSE_OF_DAUGHTER_OF_BROTHER.lowercase() to "जमाई",

    // 🔹 Mother Side Extended
    RELATION_TYPE_BROTHER_OF_MOTHER.lowercase() to "मामा जी",
    RELATION_TYPE_WIFE_OF_BROTHER_OF_MOTHER.lowercase() to "मामी जी",
    RELATION_TYPE_SISTER_OF_MOTHER.lowercase() to "मौसी जी",
    RELATION_TYPE_HUSBAND_OF_SISTER_OF_MOTHER.lowercase() to "मौसा जी",
    RELATION_TYPE_SON_OF_SISTER.lowercase() to "भांजा",
    RELATION_TYPE_SPOUSE_OF_SON_OF_SISTER.lowercase() to "भांजा-बहु",
    RELATION_TYPE_DAUGHTER_OF_SISTER.lowercase() to "भांजी",
    RELATION_TYPE_SPOUSE_OF_DAUGHTER_OF_SISTER.lowercase() to "जमाई",

    // 🔹 Spouse Side
    RELATION_TYPE_ELDER_BROTHER_OF_HUSBAND.lowercase() to "जेठ जी",
    RELATION_TYPE_WIFI_OF_ELDER_BROTHER_OF_HUSBAND.lowercase() to "जेठानी जी",
    RELATION_TYPE_YOUNGER_BROTHER_OF_HUSBAND.lowercase() to "देवर जी",
    RELATION_TYPE_WIFI_OF_YOUNGER_BROTHER_OF_HUSBAND.lowercase() to "देवरानी जी",
    RELATION_TYPE_SISTER_OF_HUSBAND.lowercase() to "ननद",
    RELATION_TYPE_HUSBAND_OF_SISTER_OF_HUSBAND.lowercase() to "ननदोई",

    RELATION_TYPE_SISTER_OF_WIFI.lowercase() to "साली",
    RELATION_TYPE_BROTHER_OF_WIFI.lowercase() to "साला",
    RELATION_TYPE_HUSBAND_OF_SISTER_OF_WIFI.lowercase() to "साढ़ू",

    RELATION_TYPE_HUSBAND_OF_SISTER.lowercase() to "जीजा जी",
    RELATION_TYPE_WIFE_OF_BROTHER.lowercase() to "भाभी जी",

    RELATION_TYPE_SAMDHII_MALE.lowercase() to "समधी",
    RELATION_TYPE_SAMDHAN_FEMALE.lowercase() to "समधन",
    RELATION_TYPE_SADHU.lowercase() to "साढ़ू",

    // 🔹 Gender
    GENDER_TYPE_MALE.lowercase() to "पुरुष",
    GENDER_TYPE_FEMALE.lowercase() to "महिला",

    // 🔹 Group Labels
    "parents" to "माता-पिता",
    "spouse" to "जीवन साथी",
    "in-laws" to "सास-ससुर",
    "siblings" to "भाई-बहन",
    "children" to "बच्चे",
    "father-grandparents" to "दादा-दादी",
    "mother-grandparents" to "नाना-नानी",
    "grandchildren" to "पोता-पोती",
    "mother-uncle and aunt" to "मामा-मामी / मौसा-मौसी",
    "father-uncle and aunt" to "ताऊ-ताई / चाचा-चाची / बुआ-फूफाजी",
    "in-laws side" to "ससुराल पक्ष",
    "mother side" to "ननिहाल पक्ष",
    "spouse siblings" to "साला-साली / भाभी",
    "siblings children" to "भांजा-भांजी / भतीजा-भतीजी ",
    "father side cousins" to "चचेरे भाई-बहन",
    "mother side cousins" to "ममेरे भाई-बहन",

// 🔹 Member Details
    "full name" to "नाम",
    "living" to "जीवित",
    "deceased" to "स्वर्गवासी",
    "dead" to "स्वर्गवासी",
    "gotra" to "गोत्र",
    "dob" to "जन्मदिन",
    "date of birth" to "जन्मदिन",
    "dod" to "मृत्यु दिवस",
    "date of death" to "मृत्यु दिवस",
    "mobile number" to "मोबाइल नंबर",

// 🔹 Actions
    "search" to "खोजें",
    "member search" to "सुची",
    "unmarried" to "अविवाहित",
    "add member" to "सदस्य जोड़ें",
    "member" to "सदस्य",
    "members" to "सदस्य",
    "add relation" to "संबंध जोड़ें",
    "see ancestry" to "वंशावली देखें",
    "delete member" to "सदस्य हटाएँ",
    "member details" to "सदस्य विवरण",
    "select member" to "सदस्य का चयन करें",
    "relation" to "संबंध",
    "please select a relation" to "कृपया एक संबंध चुनें",
    "please select a related person" to "कृपया संबंधित व्यक्ति का चयन करें",
    "person cannot be related to themselves" to "व्यक्ति स्वयं से संबंधित नहीं हो सकता",
    "edit" to "परिवर्तन",
    "delete all relations" to "सभी संबंध हटाएँ",
    "yes" to "हाँ",
    "no" to "नहीं",
    "cancel" to "नहीं",
    "please select your self message from my space" to "पहले आप अपनी प्रोफाइल को सेलेक्ट करे, यदि आप की प्रोफाइल एप्प में दर्ज नहीं है तो अबाउट सेक्शन में जा कर पहले अपनी जानकारी दर्ज करवा।",

// 🔹 Confirmations
    "are you sure you want to delete this member?"
            to "क्या आप वाकई इस सदस्य को हटाना चाहते हैं?",
    "are you sure you want to delete all the relations for member?"
            to "क्या आप वाकई सदस्य के सभी संबंध हटाना चाहते हैं?",

// 🔹 UI Info
    "please scroll left or down to see whole family tree"
            to "कृपया संपूर्ण परिवार वृक्ष देखने के लिए बाईं ओर या नीचे स्क्रॉल करें",
    "it's not me" to "यह मैं नहीं हूँ।",
    "years" to "वर्ष",
    "months" to "महीने",
    "select user" to "सदस्य चुनें",
    "no event for next 7 days" to "अगले 7 दिनों तक किस का जन्मदिन या पुण्यतिथि या सालगिरा नहीं है।",

// 🔹 Auth / Admin
    "admin" to "एडमिन",
    "login" to "लॉगिन",
    "about" to "अबाउट",
    "email" to "ईमेल",
    "password" to "पासवर्ड",
    "email cannot be empty" to "ईमेल खाली नहीं हो सकता",
    "invalid email format" to "सही ईमेल प्रारूप डालें",
    "password cannot be empty" to "पासवर्ड खाली नहीं हो सकता",
    "password must be greater than 4 characters"
            to "पासवर्ड 4 अक्षरों से अधिक का होना चाहिए",
    "incorrect email or password"
            to "गलत ईमेल या पासवर्ड",

    // my space
    "search by name" to "नाम, उपनाम, शहर, गोत्र",
    "my space" to "माय स्पेस",
    "profile" to "प्रोफाइल",
    "list" to "माय लिस्ट",

    // calendar
    "calendar" to "कैलेंडर",

    // insights

    "insights" to "इनसाइटस",

// 🔹 Misc
    "relatives" to "रिश्तेदार"
)

fun relationPossessive(relType: String): String {
    return when (relType) {

        // Feminine relations
        RELATION_TYPE_SISTER_OF_FATHER,
        RELATION_TYPE_SISTER_OF_MOTHER,
        RELATION_TYPE_DAUGHTER_OF_BROTHER,
        RELATION_TYPE_WIFE_OF_YOUNGER_BROTHER_OF_FATHER,
        RELATION_TYPE_WIFE_OF_ELDER_BROTHER_OF_FATHER,
        RELATION_TYPE_WIFE_OF_BROTHER_OF_MOTHER,
        RELATION_TYPE_DAUGHTER_OF_SISTER,
        RELATION_TYPE_GRANDCHILD_FEMALE,
        RELATION_TYPE_GRANDCHILD_MOTHER_SIDE_FEMALE,
        RELATION_TYPE_SISTER_OF_WIFI,
        RELATION_TYPE_MOTHER,
        RELATION_TYPE_WIFE_OF_BROTHER,
        RELATION_TYPE_SISTER,
        RELATION_TYPE_DAUGHTER,
        RELATION_TYPE_COUSIN_SISTER,
        RELATION_TYPE_COUSIN_SISTER_FATHER_SIDE,
        RELATION_TYPE_COUSIN_SISTER_MOTHER_SIDE,
        RELATION_TYPE_SAMDHAN_FEMALE
            -> "की"

        RELATION_TYPE_SON_OF_SISTER,
        RELATION_TYPE_SON_OF_BROTHER
            -> "का"

        else -> "के"
    }
}
