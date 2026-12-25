package com.snktaxfin.app.content

import androidx.annotation.DrawableRes
import com.snktaxfin.app.sheets.Mark
import java.time.DayOfWeek
import java.time.LocalTime

/**
 * Everything the app says about SNK Tax Fin. Change a fact here and every screen follows.
 * All wording is a draft until Gopal Bansal has approved it.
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
    const val WEBSITE = "snktaxfin.com"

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
 * and write "SNK Tax Fin" across it. Without a scan, a clearly marked sample is shown.
 */
data class Certificate(val name: String, @DrawableRes val scan: Int? = null)

val certificates = listOf(
    Certificate("Bar Council enrolment"),
    Certificate("LL.B"),
    Certificate("MA (Economics)"),
    Certificate("CS (Executive)"),
    Certificate("NISM"),
)

data class Office(val name: String, val address: String)

/** One service page. [note] is for anything a client must not misunderstand. */
data class Service(
    val mark: Mark,
    val name: String,
    val summary: String,
    val helpsWith: List<String>,
    val papers: List<String>,
    val note: String? = null,
    val showsFee: Boolean = false,
    val calculators: List<Calculator> = emptyList(),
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
        listOf("PAN card", "Aadhaar card", "Form 16 from your employer", "Bank statements for the year", "Proof of investments and deductions"),
    ),
    Service(
        Mark.Gst, "GST",
        "Registration, returns and advice for your business.",
        listOf("New GST registration", "GST return filing", "Advice on following GST rules"),
        listOf("PAN card", "Aadhaar card", "Photograph", "Proof of business address", "Bank statement or cancelled cheque", "Sales and purchase bills"),
        calculators = listOf(Calculator.Gst),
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
    Service(
        Mark.Insurance, "Insurance",
        "Help with understanding cover and the paperwork.",
        listOf("Understanding what a policy covers", "Paperwork for a new policy"),
        listOf("Identity proof", "Address proof", "Age proof", "Papers of any policy you already have"),
        note = "The insurance company provides the cover. Read its policy document before you pay.",
    ),
    Service(
        Mark.Loans, "Loans",
        "Get your papers ready, and see what a loan really costs.",
        listOf("Understanding EMI and total interest", "Preparing papers for a loan application"),
        listOf("PAN card", "Aadhaar card", "Salary slips or income tax returns", "Bank statements", "Property papers, for a home loan"),
        note = "The bank or lender decides on every loan. Approval is never guaranteed.",
        calculators = listOf(Calculator.Emi, Calculator.Eligibility),
    ),
    Service(
        Mark.Investments, "Investments",
        "Talk through your investments and the tax on them.",
        listOf("Understanding tax on investments", "Keeping the right records for your return"),
        listOf("PAN card", "Aadhaar card", "Bank details", "Statements of current investments"),
        note = "Investments can lose value. Read all scheme documents before you invest.",
        calculators = listOf(Calculator.Sip, Calculator.FixedDeposit),
    ),
)

fun serviceFor(mark: Mark): Service = services.first { it.mark == mark }
