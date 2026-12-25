package com.snktaxfin.app.content

import androidx.annotation.StringRes
import com.snktaxfin.app.R
import com.snktaxfin.app.sheets.Mark

enum class Calculator(val mark: Mark, @StringRes val title: Int, @StringRes val summary: Int) {
    Emi(Mark.Emi, R.string.emi_title, R.string.emi_summary),
    Eligibility(Mark.Eligibility, R.string.eligibility_title, R.string.eligibility_summary),
    Gst(Mark.Percent, R.string.gst_title, R.string.gst_summary),
    Sip(Mark.Sip, R.string.sip_title, R.string.sip_summary),
    FixedDeposit(Mark.Deposit, R.string.fd_title, R.string.fd_summary),
}
