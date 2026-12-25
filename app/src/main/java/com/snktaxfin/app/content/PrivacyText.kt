package com.snktaxfin.app.content

/**
 * Drafts until Gopal Bansal approves them. The same words are in docs/privacy-policy.html, which goes on the
 * website because Google Play asks for a link: change both together.
 */
val privacyText = listOf(
    "What this app collects" to
        "Nothing. There is no account, no tracking and no advertising. The app cannot use the internet by itself.",
    "What stays on your phone" to
        "The papers you tick on a service page. They are saved on this phone only, and go when you remove the app.",
    "When you contact us" to
        "The buttons open your own phone, WhatsApp, email, maps or browser app. Those apps have their own privacy policies. " +
        "We receive only what you choose to send.",
    "When you send papers" to
        "This app does not upload or keep your files. It hands them to the email or WhatsApp app you pick, and you press Send there.",
    "Questions about your papers" to
        "To ask what we hold, or to have it corrected or deleted, write to ${Business.EMAIL}.",
)

val disclaimerText = listOf(
    "General information" to
        "This app gives general information about ${Business.NAME}. It is not legal, tax or investment advice for your case, " +
        "and it is not an advertisement or an invitation to give us work.",
    "Your case" to
        "Using this app does not make you our client. Please speak to us before you act.",
    "Calculators" to
        "Every result is an estimate from the figures you enter. Banks, lenders and tax offices decide the real amounts.",
    "Loans, insurance and investments" to
        "Lenders, insurers and fund houses make their own decisions and set their own terms. Investments can lose value.",
)
