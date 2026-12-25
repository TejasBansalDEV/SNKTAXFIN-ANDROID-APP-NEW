# SNK Tax Fin for Android

A simple information app for SNK Tax Fin, Ludhiana. It works offline, asks for no permissions and has no server.

**Status:** step 2 of 6. Home, all seven service pages and the EMI calculator are built and waiting for design approval. The Services and Contact tabs, sending documents, certificates and the privacy text open a "still to come" page.

## Build

Needs JDK 17 or newer and the Android SDK (platform 37.1).

```bash
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

Tests save pictures of every screen to `app/build/pictures`. Add `-PmotionClip` to also save animation frames to `app/build/motion`.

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
- **Button and label text:** `app/src/main/res/values/strings.xml`

All service text is a draft until Gopal Bansal approves it.

## The design idea: See-Through

Two clear sheets, coral and aqua. Where they cross they make a third colour, plum on white and pale on dark, and that colour marks what matters most. Any result can be looked through to see how it was worked out.

## Typeface

[Anek Latin](https://github.com/EkType/Anek) by Ek Type, under the SIL Open Font License (`licenses/AnekLatin-OFL.txt`).
