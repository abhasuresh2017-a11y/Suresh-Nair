package com.example.data.export

import com.example.data.model.Member

data class ImportValidationResult(
    val totalRows: Int,
    val validMembers: List<Member>,
    val duplicateMembershipNos: List<String>,
    val duplicateMobiles: List<String>,
    val errorRows: List<String>
)

object ExcelCsvManager {

    val TEMPLATE_HEADERS = listOf(
        "Membership_No",
        "Member_ID",
        "Full_Name",
        "Malayalam_Name",
        "DOB",
        "Gender",
        "Mobile",
        "WhatsApp",
        "Email",
        "Address",
        "Area",
        "Dombivli_Zone",
        "PIN",
        "Native_Place",
        "District",
        "Kerala_Address",
        "Occupation",
        "Blood_Group",
        "Spouse_Name",
        "Spouse_Membership_No",
        "Membership_Category",
        "Joining_Date",
        "Membership_Status",
        "Renewal_Date",
        "Remarks"
    )

    fun getCsvTemplate(): String {
        val headerRow = TEMPLATE_HEADERS.joinToString(",")
        val sampleRow1 = "KSD-LM-5001,MID-2026-5001,Unnikrishnan Nair,ഉണ്ണികൃഷ്ണൻ നായർ,14/06/1975,Male,9820199881,9820199881,unni.nair@example.com,\"Flat 101, Krishna CHS, Manpada Road\",Manpada Road,Dombivli East,421201,Kottayam,Kottayam,\"Uthradam, Pala, Kerala\",Civil Engineer,O+ve,Deepa Unnikrishnan,KSD-LM-5002,Life Member,10/01/2005,Active,Paid / Life,Active volunteer in Dombivli Samajam"
        val sampleRow2 = "KSD-OM-5002,MID-2026-5002,Anupama Jayaraj,അനുപമ ജയരാജ്,25/09/1986,Female,9833211224,9833211224,anupama.j@example.com,\"Flat 402, Sai Vihar, Ayre Road\",Ayre Road,Dombivli East,421201,Kollam,Kollam,\"Nandanam, Karunagappally, Kerala\",Bank Manager,B+ve,Jayaraj P.,,Ordinary Member,15/03/2024,Active,Paid (2026-2027),Joined youth wing"
        return "$headerRow\n$sampleRow1\n$sampleRow2"
    }

    fun parseAndValidateCsv(
        csvContent: String,
        existingMembers: List<Member>
    ): ImportValidationResult {
        val lines = csvContent.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) {
            return ImportValidationResult(0, emptyList(), emptyList(), emptyList(), listOf("File is empty"))
        }

        val existingNos = existingMembers.map { it.membershipNo.trim().uppercase() }.toMutableSet()
        val existingMobiles = existingMembers.map { it.mobile.filter { c -> c.isDigit() } }.filter { it.isNotBlank() }.toMutableSet()

        val headerLine = lines.first()
        val headers = parseCsvLine(headerLine).map { it.trim().lowercase().replace(" ", "_") }
        
        val validMembers = mutableListOf<Member>()
        val duplicateMembershipNos = mutableListOf<String>()
        val duplicateMobiles = mutableListOf<String>()
        val errorRows = mutableListOf<String>()

        val seenInFileNos = mutableSetOf<String>()
        val seenInFileMobiles = mutableSetOf<String>()

        for (i in 1 until lines.size) {
            val line = lines[i]
            val tokens = parseCsvLine(line)
            if (tokens.isEmpty() || tokens.all { it.isBlank() }) continue

            try {
                fun getVal(headerKey: String): String {
                    val index = headers.indexOf(headerKey.lowercase())
                    return if (index in tokens.indices) tokens[index].trim() else ""
                }

                // If headers were not standardized, fallback to position
                val membershipNo = getVal("membership_no").ifBlank { tokens.getOrElse(0) { "" }.trim() }
                val fullName = getVal("full_name").ifBlank { tokens.getOrElse(2) { "" }.trim() }
                val mobile = getVal("mobile").ifBlank { tokens.getOrElse(6) { "" }.trim() }

                if (membershipNo.isBlank() || fullName.isBlank()) {
                    errorRows.add("Row ${i + 1}: Missing mandatory Membership Number or Full Name")
                    continue
                }

                val upperNo = membershipNo.uppercase()
                val cleanMobile = mobile.filter { it.isDigit() }

                // Duplicate Check
                if (existingNos.contains(upperNo) || seenInFileNos.contains(upperNo)) {
                    duplicateMembershipNos.add("Row ${i + 1}: Duplicate Membership No '$upperNo'")
                }
                seenInFileNos.add(upperNo)

                if (cleanMobile.length >= 10 && (existingMobiles.contains(cleanMobile) || seenInFileMobiles.contains(cleanMobile))) {
                    duplicateMobiles.add("Row ${i + 1}: Duplicate Mobile '$cleanMobile' for member $fullName")
                }
                if (cleanMobile.isNotBlank()) seenInFileMobiles.add(cleanMobile)

                val member = Member(
                    membershipNo = upperNo,
                    memberId = getVal("member_id").ifBlank { tokens.getOrElse(1) { "MID-${System.currentTimeMillis() % 10000}" } },
                    fullName = fullName,
                    malayalamName = getVal("malayalam_name").ifBlank { tokens.getOrElse(3) { "" } },
                    dob = getVal("dob").ifBlank { tokens.getOrElse(4) { "01/01/1980" } },
                    gender = getVal("gender").ifBlank { tokens.getOrElse(5) { "Male" } },
                    mobile = mobile,
                    whatsapp = getVal("whatsapp").ifBlank { tokens.getOrElse(7) { mobile } },
                    email = getVal("email").ifBlank { tokens.getOrElse(8) { "" } },
                    address = getVal("address").ifBlank { tokens.getOrElse(9) { "" } },
                    area = getVal("area").ifBlank { tokens.getOrElse(10) { "Manpada Road" } },
                    dombivliZone = getVal("dombivli_zone").ifBlank { tokens.getOrElse(11) { "Dombivli East" } },
                    pincode = getVal("pin").ifBlank { tokens.getOrElse(12) { "421201" } },
                    nativePlace = getVal("native_place").ifBlank { tokens.getOrElse(13) { "" } },
                    nativeDistrict = getVal("district").ifBlank { tokens.getOrElse(14) { "Ernakulam" } },
                    keralaAddress = getVal("kerala_address").ifBlank { tokens.getOrElse(15) { "" } },
                    occupation = getVal("occupation").ifBlank { tokens.getOrElse(16) { "" } },
                    bloodGroup = getVal("blood_group").ifBlank { tokens.getOrElse(17) { "O+ve" } },
                    spouseName = getVal("spouse_name").ifBlank { tokens.getOrElse(18) { "" } },
                    spouseMembershipNo = getVal("spouse_membership_no").ifBlank { tokens.getOrElse(19) { "" } },
                    membershipCategory = getVal("membership_category").ifBlank { tokens.getOrElse(20) { "Life Member" } },
                    joiningDate = getVal("joining_date").ifBlank { tokens.getOrElse(21) { "01/01/2010" } },
                    membershipStatus = getVal("membership_status").ifBlank { tokens.getOrElse(22) { "Active" } },
                    renewalPaymentStatus = getVal("renewal_date").ifBlank { tokens.getOrElse(23) { "Paid / Life" } },
                    remarks = getVal("remarks").ifBlank { tokens.getOrElse(24) { "Imported via CSV" } },
                    profileCompletion = 85,
                    lastUpdated = System.currentTimeMillis()
                )
                validMembers.add(member)
            } catch (e: Exception) {
                errorRows.add("Row ${i + 1}: Parse error (${e.localizedMessage})")
            }
        }

        return ImportValidationResult(
            totalRows = lines.size - 1,
            validMembers = validMembers,
            duplicateMembershipNos = duplicateMembershipNos,
            duplicateMobiles = duplicateMobiles,
            errorRows = errorRows
        )
    }

    fun exportMembersToCsv(members: List<Member>): String {
        val sb = StringBuilder()
        sb.append(TEMPLATE_HEADERS.joinToString(",")).append("\n")

        for (m in members) {
            val row = listOf(
                escapeCsv(m.membershipNo),
                escapeCsv(m.memberId),
                escapeCsv(m.fullName),
                escapeCsv(m.malayalamName),
                escapeCsv(m.dob),
                escapeCsv(m.gender),
                escapeCsv(m.mobile),
                escapeCsv(m.whatsapp),
                escapeCsv(m.email),
                escapeCsv(m.address),
                escapeCsv(m.area),
                escapeCsv(m.dombivliZone),
                escapeCsv(m.pincode),
                escapeCsv(m.nativePlace),
                escapeCsv(m.nativeDistrict),
                escapeCsv(m.keralaAddress),
                escapeCsv(m.occupation),
                escapeCsv(m.bloodGroup),
                escapeCsv(m.spouseName),
                escapeCsv(m.spouseMembershipNo),
                escapeCsv(m.membershipCategory),
                escapeCsv(m.joiningDate),
                escapeCsv(m.membershipStatus),
                escapeCsv(m.renewalPaymentStatus),
                escapeCsv(m.remarks)
            )
            sb.append(row.joinToString(",")).append("\n")
        }

        return sb.toString()
    }

    private fun escapeCsv(value: String): String {
        var res = value.trim()
        if (res.contains(",") || res.contains("\"") || res.contains("\n")) {
            res = res.replace("\"", "\"\"")
            return "\"$res\""
        }
        return res
    }

    private fun parseCsvLine(line: String): List<String> {
        val tokens = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false

        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '\"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '\"') {
                        sb.append('\"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                c == ',' && !inQuotes -> {
                    tokens.add(sb.toString())
                    sb.clear()
                }
                else -> {
                    sb.append(c)
                }
            }
            i++
        }
        tokens.add(sb.toString())
        return tokens
    }
}
