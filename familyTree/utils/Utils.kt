package com.pratik.learning.familyTree.utils

import com.pratik.learning.familyTree.utils.DateUtils.calculateAgeFromDob
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.pratik.learning.familyTree.data.local.dto.FamilyMember
import com.pratik.learning.familyTree.data.local.dto.FamilyRelation
import java.io.File
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit
import androidx.core.net.toUri

@Composable
inline fun <reified T : ViewModel> NavBackStackEntry.sharedViewModel(
    navController: NavController
): T {
    val navGraphRoute = destination.parent?.route ?: return hiltViewModel()

    // Remember parent entry to avoid recomposition issues
    val parentEntry = remember(this) {
        navController.getBackStackEntry(navGraphRoute)
    }

    return hiltViewModel(parentEntry)
}


val genders = listOf(GENDER_TYPE_MALE, GENDER_TYPE_FEMALE)
val states = listOf(
    "Andhra Pradesh",
    "Arunachal Pradesh",
    "Assam",
    "Bihar",
    "Chhattisgarh",
    "Goa",
    "Gujarat",
    "Haryana",
    "Himachal Pradesh",
    "Jharkhand",
    "Karnataka",
    "Kerala",
    "Madhya Pradesh",
    "Maharashtra",
    "Manipur",
    "Meghalaya",
    "Mizoram",
    "Nagaland",
    "Odisha",
    "Punjab",
    "Rajasthan",
    "Sikkim",
    "Tamil Nadu",
    "Telangana",
    "Tripura",
    "Uttar Pradesh",
    "Uttarakhand",
    "West Bengal",
    "Andaman and Nicobar Islands",
    "Chandigarh",
    "Dadra and Nagar Haveli and Daman and Diu",
    "Delhi",
    "Jammu and Kashmir",
    "Ladakh",
    "Lakshadweep",
    "Puducherry"
)


fun getAvailableRelationsForGender(gender: String): List<String> {
    logger("Utils", "getAvailableRelationsForGender for gender: $gender")
    val maleRelations = listOf(
        RELATION_TYPE_HUSBAND,
    )

    val femaleRelations = listOf(
        RELATION_TYPE_WIFE,
    )

    val commonRelations = listOf(
        RELATION_TYPE_MOTHER,
        RELATION_TYPE_FATHER,
    )

    return when (gender) {
        GENDER_TYPE_MALE -> femaleRelations + commonRelations
        GENDER_TYPE_FEMALE -> maleRelations + commonRelations
        else -> commonRelations
    }
}

fun getIcon(relation: String): String {
    return when (relation) {
        RELATION_TYPE_FATHER, RELATION_TYPE_FATHER_IN_LAW -> "🧔‍♂️"
        RELATION_TYPE_MOTHER, RELATION_TYPE_MOTHER_IN_LAW, RELATION_TYPE_SISTER_OF_FATHER,
        RELATION_TYPE_WIFE_OF_ELDER_BROTHER_OF_FATHER, RELATION_TYPE_WIFE_OF_BROTHER_OF_MOTHER -> "🧑️"
        RELATION_TYPE_BROTHER, RELATION_TYPE_SON -> "👦️"
        RELATION_TYPE_SISTER, RELATION_TYPE_WIFE_OF_BROTHER, RELATION_TYPE_SISTER_OF_WIFI -> "️️👧️"
        RELATION_TYPE_HUSBAND, RELATION_TYPE_SON_IN_LAW, RELATION_TYPE_BROTHER_OF_WIFI,
        RELATION_TYPE_ELDER_BROTHER_OF_FATHER, RELATION_TYPE_YOUNGER_BROTHER_OF_FATHER,
        RELATION_TYPE_HUSBAND_OF_SISTER_OF_FATHER, RELATION_TYPE_BROTHER_OF_MOTHER,
        RELATION_TYPE_HUSBAND_OF_SISTER_OF_MOTHER, RELATION_TYPE_HUSBAND_OF_SISTER,
        RELATION_TYPE_HUSBAND_OF_SISTER_OF_WIFI -> "🤵🏻‍♂️"
        RELATION_TYPE_SON_OF_BROTHER, RELATION_TYPE_SPOUSE_OF_DAUGHTER_OF_BROTHER,
        RELATION_TYPE_SPOUSE_OF_DAUGHTER_OF_SISTER, RELATION_TYPE_SON_OF_SISTER -> "🤵🏻‍♂️"
        RELATION_TYPE_SPOUSE_OF_SON_OF_SISTER, RELATION_TYPE_DAUGHTER_OF_SISTER,
        RELATION_TYPE_DAUGHTER_OF_BROTHER, RELATION_TYPE_SOUSE_OF_SON_OF_BROTHER -> "👩🏻‍"

        RELATION_TYPE_GRANDCHILD, RELATION_TYPE_GRANDCHILD_MOTHER_SIDE,
        RELATION_TYPE_GRANDCHILD_MOTHER_SIDE_FEMALE_SPOUSE, RELATION_TYPE_GRANDCHILD_FEMALE_HUSBAND-> "🤵🏻‍♂️"

        RELATION_TYPE_GRANDCHILD_FEMALE, RELATION_TYPE_GRANDCHILD_WIFE,
        RELATION_TYPE_GRANDCHILD_MOTHER_SIDE_SPOUSE, RELATION_TYPE_GRANDCHILD_MOTHER_SIDE_FEMALE-> "👩🏻‍"

        RELATION_TYPE_COUSIN_BROTHER_FATHER_SIDE, RELATION_TYPE_COUSIN_BROTHER_MOTHER_SIDE -> "🤵🏻‍♂️"
        RELATION_TYPE_COUSIN_SISTER_FATHER_SIDE, RELATION_TYPE_COUSIN_SISTER_MOTHER_SIDE -> "👩🏻‍"
        RELATION_TYPE_WIFE, RELATION_TYPE_DAUGHTER_IN_LAW, RELATION_TYPE_DAUGHTER -> "👩🏻‍"
        RELATION_TYPE_GRANDFATHER_F, RELATION_TYPE_GRANDFATHER_M -> "👴"
        RELATION_TYPE_GRANDMOTHER_F, RELATION_TYPE_GRANDMOTHER_M -> "👵"
        else -> ""
    }
}


// Helper function to extract the last word (surname) from a full name string
fun String.getSurname(): String {
    return this.trim().substringAfterLast(' ', "")
}

// Helper function to extract all words except the last one (first name/given names)
fun String.getFirstName(): String {
    val surname = this.getSurname()
    return if (surname.isEmpty()) this else this.substringBeforeLast(' ', this)
}

fun String.getCombinedName(spouseName: String = "", inSingleLine: Boolean = false): String {
    val memberSN = this.getSurname()
    val spouseSN = spouseName.getSurname()
    if (spouseName.isEmpty()) return this
    return  if (memberSN == spouseSN && memberSN.isNotEmpty()) {
       this.getFirstName() + " ❤️ " + spouseName.getFirstName() + if(inSingleLine) " $memberSN" else " \n$memberSN"
    } else {
        "$this ❤️$spouseName $memberSN"
    }
}


fun FamilyMember.getCombineNameWithLivingStatus(spouse: FamilyMember?): String {
    val memberSN = this.fullName.getSurname()
    val spouseSN = spouse?.fullName?.getSurname()?: ""
    if (spouse == null) return "${this.fullName} ${ if(this.isLiving) "" else  "🕊"}"
    return  if (memberSN == spouseSN && memberSN.isNotEmpty()) {
        "${this.fullName.getFirstName()} ${ if(this.isLiving) "" else  "🕊"} ❤️ ${spouse.fullName.getFirstName()} ${if (spouse.isLiving) "" else "🕊"} \n$memberSN"
    } else {
        "${this.fullName} ${ if(this.isLiving) "" else  "🕊"}❤️${spouse.fullName} ${if (spouse.isLiving) "" else "🕊"} $memberSN"
    }
}

/**
 * Combines children names into a readable Hindi format.
 *
 * Example:
 * Input:
 * ["Shritik Vishwakarma", "Shritika Vishwakarma", "Hardik Vishwakarma"]
 *
 * Output:
 * "Shritik, Shritika और Hardik Vishwakarma"
 */
fun List<String>.getCombinedChildrenNames(): String {

    if (isEmpty()) return ""

    if (size == 1) return first()

    val firstNames = map { it.getFirstName() }
    val surnames = map { it.getSurname() }.filter { it.isNotEmpty() }

    val commonSurname =
        if (surnames.distinct().size == 1) surnames.first() else ""

    val namesPart = when (firstNames.size) {
        2 -> "${firstNames[0]} और ${firstNames[1]}"
        else ->
            firstNames.dropLast(1).joinToString(", ") +
                    " और ${firstNames.last()}"
    }

    return if (commonSurname.isNotEmpty()) {
        "$namesPart $commonSurname"
    } else {
        joinToString(", ")
    }
}



fun String.isElderOne(dob2: String): Boolean {
    logger("Utils", "isElderOne for dob1: $this, dob2: $dob2")
    val isElder = calculateAgeFromDob(this) > calculateAgeFromDob(dob2)
    logger("Utils", "dob1 isElderOne: $isElder")
    return isElder
}




fun Context.getAppVersionCode(): Long {
    val packageInfo = packageManager.getPackageInfo(packageName, 0)

    val currentVersion =  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        packageInfo.longVersionCode
    } else {
        packageInfo.versionCode.toLong()
    }
    logger("Utils", "getAppVersionCode: $currentVersion")
    return currentVersion
}

fun openPlayStore(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, url.toUri())
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    } catch (e: Exception) {
        val fallbackIntent = Intent(
            Intent.ACTION_VIEW,
            "https://play.google.com/store/apps/details?id=${context.packageName}".toUri()
        )
        fallbackIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(fallbackIntent)
    }
}


// Data class to hold the screen state (kept the same)
data class MemberFormState(
    val fullName: String = "",
    val dob: String = "",
    val gender: String = GENDER_TYPE_MALE,
    val isLiving: Boolean = true,
    val dod: String = "", // Date of Death
    val city: String = "",
    val state: String = "Madhya Pradesh",
    val gotra: String = "",
    val mobile: String = ""
)



// Data class to hold the screen state (kept the same)
data class RelationFormState(
    val relatesToMemberId: Int = -1,
    val relatesToFullName: String = "",
    val relation: String = "",
    val relatedToMemberId: Int = -1,
    val relatedToFullName: String = "",
    val dom: String = "" // Date of marriage in case of spouse relation
)


/**
 * A utility function to launch the native Android DatePickerDialog.
 */
fun showDatePicker(
    context: Context,
    date: String = "",
    minDate: String = "",
    onDateSelected: (String) -> Unit
) {
    val calendar = Calendar.getInstance()
    val todayCalendar = Calendar.getInstance()
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    // Try parsing the provided date
    if (date.isNotBlank()) {
        try {
            val parsedDate = dateFormat.parse(date)
            parsedDate?.let {
                calendar.time = it
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    } else {
        calendar.time = todayCalendar.time
    }


    val currentYear = calendar.get(Calendar.YEAR)
    val currentMonth = calendar.get(Calendar.MONTH)
    val currentDay = calendar.get(Calendar.DAY_OF_MONTH)

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            calendar.set(year, month, dayOfMonth)
            val formattedDate = dateFormat.format(calendar.time)
            onDateSelected(formattedDate)
        },
        currentYear,
        currentMonth,
        currentDay
    )

    // Optional: Prevent selecting less date for dod then dob
    datePickerDialog.datePicker.maxDate = todayCalendar.timeInMillis
    if (minDate.isNotBlank()) {
        try {
            val parsedDate = dateFormat.parse(minDate)
            parsedDate?.let {
               datePickerDialog.datePicker.minDate = it.time
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    datePickerDialog.show()
}


fun validateMemberData(member: MemberFormState): String {
    logger("MembersViewModel", "validateData: $member")
    val error = ""
    if (member.fullName.isBlank()) {
        return "Please enter a name"
    }
    if (member.fullName.length < 3) {
        return "Please enter a valid name"
    }
    if (member.gotra.isBlank()) {
        return "Please enter a Gotra"
    }
    if (member.gotra.length < 3) {
        return "Please enter a valid Gotra"
    }
    if (member.dob.isBlank()) {
        return "Please enter a date of birth"
    }

    if (member.gender.isBlank()) {
        return "Please select a gender"
    }

    if (!member.isLiving && member.dod.isBlank()) {
        return "Please enter a date of death"
    }

    if (member.city.isBlank()) {
        return "Please enter a city"
    }

    if (member.city.length < 3) {
        return "Please enter a valid city"
    }

    if (member.state.isBlank()) {
        return "Please enter a state"
    }

    if (member.state.length < 3) {
        return "Please enter a valid state"
    }

    return error
}



fun saveBitmapAsImage(context: Context, bitmap: Bitmap): Uri {
    val filename = "FamilyTree_${System.currentTimeMillis()}.png"
    val fos = context.openFileOutput(filename, Context.MODE_PRIVATE)
    bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
    fos.close()

    val file = File(context.filesDir, filename)
    return FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
}

fun saveBitmapAsPdf(context: Context, bitmap: Bitmap): Uri {
    val filename = "FamilyTree_${System.currentTimeMillis()}.pdf"
    val file = File(context.filesDir, filename)

    val document = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, 1).create()
    val page = document.startPage(pageInfo)
    val canvas = page.canvas
    canvas.drawBitmap(bitmap, 0f, 0f, null)
    document.finishPage(page)

    file.outputStream().use { document.writeTo(it) }
    document.close()

    return FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
}

fun shareFile(context: Context, uri: Uri, mimeType: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Share Family Tree"))
}



/**
 * Create and send a upload data request to the WorkManager
 * */
fun enqueueSyncWork(context: Context) {
    val constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()
    val workRequest = OneTimeWorkRequestBuilder<SyncOnExitWorker>()
        .setConstraints(constraints = constraints)
        .setBackoffCriteria(
            BackoffPolicy.EXPONENTIAL,
            10,
            TimeUnit.SECONDS
        )
        .build()

    WorkManager.getInstance(context)
        .enqueueUniqueWork(
            "sync_on_exit",
            ExistingWorkPolicy.KEEP,
            workRequest
        )
}

