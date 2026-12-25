package com.snktaxfin.app.content

/**
 * Drafts until Gopal Bansal approves them. The same words are in docs/privacy-policy.html, which goes on the
 * website because Google Play asks for a link: change both together.
 */
val privacyText = listOf(
    "About this policy" to
        "This is the privacy policy of the ${Business.NAME} app for Android. ${Business.NAME} is the practice of ${Business.OWNER}, " +
        "Advocate, in Ludhiana. Last updated on 25 December 2026.",
    "What this app collects" to
        "Nothing. There is no account, no tracking and no advertising. The app cannot use the internet by itself.",
    "What stays on your phone" to
        "The papers you tick on a service page. They are saved on this phone only. They go when you untick them or remove the app.",
    "When you contact us" to
        "The buttons open your own phone, WhatsApp, email, maps or browser app. Those apps have their own privacy policies. " +
        "We receive only what you choose to send.",
    "When you send papers" to
        "This app does not upload or keep your files. It hands them to the email or WhatsApp app you pick, and you press Send there.",
    "Papers you have sent us" to
        "They reach us through your email or WhatsApp, not through this app. To ask how long we keep them, or to have them " +
        "corrected or deleted, write to ${Business.EMAIL} or call ${Business.PHONE_SHOWN}.",
)

val disclaimerText = listOf(
    "General information" to
        "This app gives general information about ${Business.NAME}. It is not legal or tax advice for your case, " +
        "and it is not an advertisement or an invitation to give us work.",
    "Not a government app" to
        "${Business.NAME} is a private practice. It is not part of any government department, and does not speak for one.",
    "Your case" to
        "Using this app does not make you our client. Please speak to us before you act.",
    "GST calculator" to
        "Results come from the figures you enter. Check that the rate is right for your goods or service before you use them.",
)
