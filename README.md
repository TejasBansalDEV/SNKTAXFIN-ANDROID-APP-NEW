# SNK Tax Fin for Android

A simple information app for SNK Tax Fin, Ludhiana. It works offline, asks for no permissions and has no server.

**Status:** step 1 of 6, the design language. The app currently opens a style board for review, not the finished screens.

## Build

Needs JDK 17 or newer and the Android SDK (platform 37.1).

```bash
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

Tests save pictures of the design to `app/build/pictures`. Add `-PmotionClip` to also save animation frames to `app/build/motion`.

## Where things are

Everything is under `app/src/main/java/com/snktaxfin/app`.

| Folder | What it holds |
|---|---|
| `design/` | Colours, type, spacing and motion. Screens use these values and never their own |
| `sheets/` | The clear-sheet look: logo, marks, buttons, slider, loan sheets, paper pile, look-through |
| `calculators/` | The maths, kept apart from the screens and tested on its own |
| `preview/` | The style board. Removed once the real Home screen exists |

## The design idea: See-Through

Two clear sheets, coral and aqua. Where they cross they make a third colour, plum on white and pale on dark, and that colour marks what matters most. Any result can be looked through to see how it was worked out.

## Typeface

[Anek Latin](https://github.com/EkType/Anek) by Ek Type, under the SIL Open Font License (`licenses/AnekLatin-OFL.txt`).
