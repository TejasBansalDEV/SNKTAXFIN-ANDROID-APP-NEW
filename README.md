# SNK Tax Fin for Android

A simple information app about SNK Tax Fin, Ludhiana, the practice of Gopal Bansal, Advocate. Clients need no account. The owner adds documents from inside the app, for everyone or for one client, who opens them with a code. Everything else works offline.

**Status:** version 1.1.1 is complete except for the items under "Before release".

## Build

Needs JDK 17 or newer and the Android SDK (platform 37.1).

```bash
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

Tests save pictures of every screen to `app/build/pictures`. Add `-PmotionClip` to also save animation frames to `app/build/motion`. Pictures for Google Play go to `app/build/store`.

Release files: `./gradlew :app:bundleRelease` for Google Play, `:app:assembleRelease` for an APK. Both come out unsigned.

## Where things are

Everything is under `app/src/main/java/com/snktaxfin/app`.

| Folder | What it holds |
|---|---|
| `design/` | Colours, type, spacing and motion. Screens use these values and never their own |
| `sheets/` | The clear-sheet look: logo, marks, buttons, slider, two sheets, paper pile, look-through |
| `calculators/` | The GST maths, kept apart from the screens and tested on its own |
| `content/` | The business facts and service text, office hours, and the ticked papers |
| `actions/` | Handing over to the dialler, WhatsApp, email and maps |
| `published/` | The owner's documents: what clients read, what the owner can change, locking each client's files with their code, and drawing pictures and PDFs |
| `ui/` | The screens and moving between them |

## Changing the content

- **Phone, email, offices, hours, fee, qualifications and service text:** `content/BusinessContent.kt`
- **Privacy and disclaimer:** `content/PrivacyText.kt`, `PRIVACY.md` (the public page) and `docs/privacy-policy.html`. A test checks that all three say the same
- **Button and label text:** `app/src/main/res/values/strings.xml`
- **Certificates and other documents:** the owner adds them inside the app, with no app update. See [`OWNER-DOCUMENTS.md`](OWNER-DOCUMENTS.md)

**No loans, insurance, investments or other financial products.** Google Play accepts those only from organisation accounts, and this app is published from a personal one. A test fails if such wording comes back.

For every update that goes to Google Play, raise `versionCode` in `app/build.gradle.kts` by one.

## Before release

- [ ] Gopal Bansal approves all wording, and checks it against the Bar Council of India's limits on what an advocate may publish
- [ ] The owner has a key of their own, only for the documents bucket (`OWNER-DOCUMENTS.md`)
- [x] The privacy policy is online: [`PRIVACY.md`](PRIVACY.md)
- [ ] The app is tried on a real phone: calls, WhatsApp, email with files, directions, and adding and opening documents

## Publishing on Google Play

Every step and every form answer is in [`play/README.md`](play/README.md), with the store text and pictures beside it.

## The design idea: See-Through

Two clear sheets, coral and aqua. Where they cross they make a third colour, plum on white and pale on dark, and that colour marks what matters most. Any result can be looked through to see how it was worked out.

## Typeface

[Anek Latin](https://github.com/EkType/Anek) by Ek Type, under the SIL Open Font License (`licenses/AnekLatin-OFL.txt`).
