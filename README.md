# SNK Tax Fin for Android

A simple information app for SNK Tax Fin, Ludhiana. It works offline, asks for no permissions and has no server.

**Status:** version 1.0.0 is complete except for the items under "Before release".

## Build

Needs JDK 17 or newer and the Android SDK (platform 37.1).

```bash
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

Tests save pictures of every screen to `app/build/pictures`. Add `-PmotionClip` to also save animation frames to `app/build/motion`.

Release files: `./gradlew :app:bundleRelease` for Google Play, `:app:assembleRelease` for an APK. Both come out unsigned.

## Where things are

Everything is under `app/src/main/java/com/snktaxfin/app`.

| Folder | What it holds |
|---|---|
| `design/` | Colours, type, spacing and motion. Screens use these values and never their own |
| `sheets/` | The clear-sheet look: logo, marks, buttons, slider, loan sheets, paper pile, look-through |
| `calculators/` | The maths, kept apart from the screens and tested on its own |
| `content/` | The business facts and service text, office hours, and the ticked papers |
| `actions/` | Handing over to the dialler, WhatsApp, email and maps |
| `ui/` | The screens and moving between them |

## Changing the content

- **Phone, email, offices, hours, fee, qualifications and service text:** `content/BusinessContent.kt`
- **Privacy and disclaimer:** `content/PrivacyText.kt` and `docs/privacy-policy.html`. A test checks that both say the same
- **Button and label text:** `app/src/main/res/values/strings.xml`
- **Certificates:** put the picture in `app/src/main/res/drawable-nodpi/`, then add it to its line, for example `Certificate("LL.B", R.drawable.certificate_llb)`

For every update that goes to Google Play, raise `versionCode` in `app/build.gradle.kts` by one.

## Before release

- [ ] Gopal Bansal approves all wording, and checks it against the Bar Council of India's limits on what an advocate may publish
- [ ] Real certificates replace the five samples. Hide signatures and personal numbers in the picture itself and write "SNK Tax Fin" across it. Never add Aadhaar, PAN or other identity proofs
- [ ] `docs/privacy-policy.html` is on snktaxfin.com, because Google Play asks for the link
- [ ] The app is tried on a real phone: calls, WhatsApp, email with files, and directions

## Publishing on Google Play

1. Make an upload key once, on your own computer, and keep it and its password safe. It must never go into this repository or a chat.

   ```bash
   keytool -genkeypair -v -keystore upload.jks -alias upload -keyalg RSA -keysize 4096 -validity 10000
   ```

2. Sign the bundle.

   ```bash
   jarsigner -keystore upload.jks app-release.aab upload
   ```

3. In Play Console, create the app, turn on Play App Signing and upload the signed bundle.
4. Fill in the store forms. **Data safety:** the app itself collects and shares nothing. **Financial features:** declare what the app really has, which is loan and investment information and calculators, not lending or payments.

## The design idea: See-Through

Two clear sheets, coral and aqua. Where they cross they make a third colour, plum on white and pale on dark, and that colour marks what matters most. Any result can be looked through to see how it was worked out.

## Typeface

[Anek Latin](https://github.com/EkType/Anek) by Ek Type, under the SIL Open Font License (`licenses/AnekLatin-OFL.txt`).
