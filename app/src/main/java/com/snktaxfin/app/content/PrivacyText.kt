package com.snktaxfin.app.content

/**
 * Drafts until Gopal Bansal approves them. The same words are in PRIVACY.md, the page that Google Play links
 * to, and in docs/privacy-policy.html: change all three together.
 */
val privacyText = listOf(
    "About this policy" to
        "This is the privacy policy of the ${Business.NAME} app for Android. ${Business.NAME} is the practice of ${Business.OWNER}, " +
        "Advocate, in Ludhiana. Last updated on 27 December 2026.",
    "What this app collects" to
        "Nothing about how you use it. There is no client account, no tracking and no advertising. The only files it uploads are " +
        "the ones ${Business.OWNER} adds, which are explained below.",
    "When the app uses the internet" to
        "Only for documents that ${Business.OWNER} has added. They are kept in the United States by DBByte (dbbyte.com), a file storage " +
        "company, which can see your phone's internet address when you open them. We do not see who opens them.",
    "Documents for everyone" to
        "${Business.OWNER} can sign in to publish certificates and other documents. These are public. Copies are saved on your phone " +
        "so that you can see them again offline, and go when you remove the app.",
    "Documents shared with one client" to
        "${Business.OWNER} can share papers with a client, such as an invoice or a filed return. They can hold personal and tax details, " +
        "so each is encrypted on ${Business.OWNER}'s phone before it is uploaded, and opens only with that client's code. The list of " +
        "clients is encrypted too. Keep your code private, because anyone who has it can open your documents.",
    "How long shared documents are kept" to
        "Until ${Business.OWNER} deletes them. You can ask for yours to be corrected or deleted at any time: write to ${Business.EMAIL} " +
        "or call ${Business.PHONE_SHOWN}. On your phone, your code and copies of your documents stay until you tap Close and forget the code, " +
        "or remove the app. Copies you save in another app stay there.",
    "What stays on your phone" to
        "The papers you tick on a service page. They are saved on this phone only. They go when you untick them or remove the app.",
    "When you contact us" to
        "The buttons open your own phone, WhatsApp, email, maps or browser app. Those apps have their own privacy policies. " +
        "We receive only what you choose to send.",
    "When you send papers" to
        "This app does not upload or keep the papers you send us. It hands them to the email or WhatsApp app you pick, and you press Send there.",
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
