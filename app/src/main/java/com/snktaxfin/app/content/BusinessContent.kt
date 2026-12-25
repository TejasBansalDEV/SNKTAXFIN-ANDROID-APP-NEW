package com.snktaxfin.app.content

import androidx.annotation.DrawableRes
import com.snktaxfin.app.sheets.Mark
import java.time.DayOfWeek
import java.time.LocalTime

/**
 * Everything the app says about SNK Tax Fin. Change a fact here and every screen follows.
 * All wording is a draft until Gopal Bansal has approved it.
 *
 * It holds no loans, insurance, investments or other financial products. Google Play accepts those only from an
 * organisation account, and this app is published from a personal one.
 */
object Business {
    const val NAME = "SNK Tax Fin"
    const val OWNER = "Gopal Bansal"
    const val OWNER_ROLE = "Advocate"
    const val EXPERIENCE = "About 25 years of experience"
    val qualifications = listOf("MA (Economics)", "LL.B", "CS (Executive)", "NISM")

    /** Country code first, digits only, as phone and WhatsApp links need it. */
    const val PHONE = "919463580756"
    const val PHONE_SHOWN = "94635 80756"
    const val EMAIL = "snktaxfin@gmail.com"

    const val CONSULTATION_FEE = 2_500L

    val offices = listOf(
        Office("Main office", "Sangam Palace Chowk, Ludhiana"),
        Office("Branch office", "22 Footi Road, Jassian Chowk, Ludhiana"),
    )

    val openDays: Set<DayOfWeek> = DayOfWeek.entries.toSet() - DayOfWeek.SUNDAY
    val opens: LocalTime = LocalTime.of(9, 0)
    val closes: LocalTime = LocalTime.of(19, 0)
}

/**
 * Professional certificates only. Never add Aadhaar, PAN or any other identity proof: anything in the app can be
 * copied by anyone who downloads it. Before adding a [scan], hide signatures and personal numbers in the picture
 * and write "SNK Tax Fin" across it.
 */
data class Certificate(val name: String, @DrawableRes val scan: Int)

/**
 * While this is empty, Home lists the qualifications and offers no certificates page. Waiting for scans of: Bar
 * Council enrolment, LL.B, MA (Economics), CS (Executive) and NISM.
 */
val certificates = listOf<Certificate>()

/** Where to check what the government itself says. */
data class OfficialSite(val name: String, val address: String)

val officialSites = listOf(
    OfficialSite("Income Tax Department", "incometax.gov.in"),
    OfficialSite("Goods and Services Tax", "gst.gov.in"),
    OfficialSite("GST rates", "cbic-gst.gov.in"),
    OfficialSite("Ministry of Corporate Affairs", "mca.gov.in"),
)

data class Office(val name: String, val address: String)

/** One service page. */
data class Service(
    val mark: Mark,
    val name: String,
    val summary: String,
    val helpsWith: List<String>,
    val papers: List<String>,
    val showsFee: Boolean = false,
)

val services = listOf(
    Service(
        Mark.IncomeTax, "Income tax returns",
        "Filing for salaried people, freelancers and businesses.",
        listOf(
            "Preparing and filing your return",
            "Checking tax already paid, and any refund due",
            "Knowing which papers and proofs you need",
        ),
        listOf("PAN card", "Aadhaar card", "Form 16 from your employer", "Bank statements for the year", "Proof of the deductions you claim"),
    ),
    Service(
        Mark.Gst, "GST",
        "Registration, returns and advice for your business.",
        listOf("New GST registration", "GST return filing", "Advice on following GST rules"),
        listOf("PAN card", "Aadhaar card", "Photograph", "Proof of business address", "Bank statement or cancelled cheque", "Sales and purchase bills"),
    ),
    Service(
        Mark.Company, "Company and ROC",
        "Start a company and keep its filings in order.",
        listOf("Private limited, LLP and one person company registration", "ROC filings", "Compliance after registration"),
        listOf("PAN card of each director", "Aadhaar card of each director", "Photographs", "Address proof of the office", "Permission letter from the office owner"),
    ),
    Service(
        Mark.Legal, "Legal consultation",
        "Advice, agreements and notices, from an advocate.",
        listOf("Consultation with an advocate", "Contracts and business agreements", "Legal notices"),
        listOf("Any notice or letter you received", "Agreements or contracts involved", "Identity proof", "A short note of dates and events"),
        showsFee = true,
    ),
)

fun serviceFor(mark: Mark): Service = services.first { it.mark == mark }
