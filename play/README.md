# Publishing SNK Tax Fin on Google Play

For a **personal** Google Play developer account.

## 1. Put the privacy policy online

Google needs a public link to `docs/privacy-policy.html`. The quickest way, while this repository is public: on GitHub open **Settings > Pages**, choose **Deploy from a branch**, then branch `main` and folder `/docs`, and save. A few minutes later it is at:

`https://tejasbansaldev.github.io/SNKTAXFIN-ANDROID-APP-NEW/privacy-policy.html`

Open the link to check it before using it. The policy already on snktaxfin.com is about the website, not this app.

## 2. Sign the app

Google only accepts a signed file. The upload key proves that an update comes from you. Keep it and its password safe and private: never in this repository.

```bash
keytool -genkeypair -v -keystore upload.jks -alias upload -keyalg RSA -keysize 4096 -validity 10000
```

```bash
jarsigner -keystore upload.jks app-release.aab upload
```

Use the same key for every update.

## 3. Create the app

| Question | Answer |
|---|---|
| App name | SNK Tax Fin |
| Default language | English (India) |
| App or game | App |
| Free or paid | Free |

## 4. App content forms

Answer for what the app really does. If the app changes, check these again.

| Form | Answer |
|---|---|
| Privacy policy | The link from step 1 |
| Ads | No, the app has no ads |
| App access | Everything is available without special access |
| Content rating | Category "Utility, productivity, communication, or other". No to every question about violence, sex, drugs, gambling, users talking to each other, or sharing location |
| Target audience | 18 and over |
| Data safety | No, the app does not collect or share any of the listed data. It has no internet permission. Files are handed to the email or WhatsApp app only when the client chooses to, which Google does not count as sharing |
| Advertising ID | No |
| Government apps | No, it is not made by or for a government |
| Financial features | "My app doesn't provide any financial features" |
| Health | No health features |
| News | No |

## 5. Store listing

| Field | What to use |
|---|---|
| Short description | `short-description.txt` |
| Full description | `description.txt` |
| App icon | `pictures/icon-512.png` |
| Feature graphic | `pictures/banner-1024x500.png` |
| Phone screenshots | `pictures/phone-1` to `phone-8` |
| 7-inch and 10-inch tablet screenshots | `pictures/tablet-1` to `tablet-4`, for both |
| Category | Business |
| Email | snktaxfin@gmail.com |
| Phone | +91 94635 80756 |
| Website | Leave empty |
| Countries | India |

## 6. Test, then publish

If the personal account was created **after 13 November 2023**, Google first asks for a closed test: at least 12 people, opted in for 14 days in a row. After that, **Apply for production** appears on the dashboard. Older accounts can go straight to production.

1. **Test and release > Testing > Closed testing**: create a release and upload the signed `app-release.aab`. Accept Play App Signing when asked.
2. Add the testers' Google account emails and send them the link that Google shows. Ask 15 or more people, in case some leave. They must stay opted in for all 14 days.
3. Ask them to really use the app and tell you what they think. Google asks about this when you apply.

Release notes for the first version: `First version: services, papers to bring, sending papers, GST calculator, contact and directions.`

## Later updates

Raise `versionCode` in `app/build.gradle.kts` by one, build, sign with the same key and upload.
