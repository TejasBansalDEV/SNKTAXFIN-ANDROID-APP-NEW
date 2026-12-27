# Publishing SNK Tax Fin on Google Play

For a **personal** Google Play developer account.

## 1. Put the privacy policy online

Done. Google needs a public link, and this is it:

`https://github.com/TejasBansalDEV/SNKTAXFIN-ANDROID-APP-NEW/blob/main/PRIVACY.md`

It works only while this repository is public and the file stays where it is. The policy already on snktaxfin.com is about the website, not this app.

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
| Package name | `com.snktaxfin.clients` |
| Default language | English (India) |
| App or game | App |
| Free or paid | Free |

## 4. App content forms

Answer for what the app really does. If the app changes, check these again.

| Form | Answer |
|---|---|
| Privacy policy | The link from step 1 |
| Ads | No, the app has no ads |
| App access | Some parts are restricted. Add the instructions in the box below this table. No username or password is needed |
| Content rating | Category "Utility, productivity, communication, or other". No to every question about violence, sex, drugs, gambling, users talking to each other, or sharing location |
| Target audience | 18 and over |
| Data safety | Yes, the app collects data, because the owner can upload documents. See "Data safety answers" below |
| Advertising ID | No |
| Government apps | No, it is not made by or for a government |
| Financial features | "My app doesn't provide any financial features" |
| Health | No health features |
| News | No |

### App access instructions

Paste this into the form:

> Two places need a code or key, and both can be reviewed without one.
>
> 1. Clients can open documents shared with them by entering a code. To review this page: on Home, tap "Open your documents", then "See an example".
>
> 2. One page is only for the business owner, who adds the documents. To review it: on Home, tap "Certificates and documents", then "Add or change documents", then "Practise". This is the same page with every function working, including "Clients' documents", but changes stay on the phone. A code made while practising also works in "Open your documents" on the same phone.

### Data safety answers

| Question | Answer |
|---|---|
| Does the app collect or share any of the required data types? | Yes. Only the owner's page does, but the form covers everyone who uses the app |
| Is all of it encrypted in transit? | Yes |
| Which ways to create an account does the app support? | "My app does not allow users to create an account". The owner's key is made outside the app |
| Can people ask for their data to be deleted? | Yes. The owner deletes documents in the app, and clients can ask by email or phone, as the privacy policy says |
| Link for asking for data to be deleted | `https://github.com/TejasBansalDEV/SNKTAXFIN-ANDROID-APP-NEW/blob/main/DELETE-DATA.md` |
| Data types | **Name**, **Photos** and **Files and docs**. The names are the ones the owner types for clients |
| For each: collected or shared? | Collected. Not shared: DBByte only stores them for us, and the owner chooses who sees them |
| For each: processed only for a moment? | No, they are stored |
| For each: required or optional? | Optional |
| For each: why? | App functionality |

Clients' names and documents are encrypted before they leave the owner's phone, but declare them all the same: the public documents are not. Papers that clients send are not included. The app hands them to the client's own email or WhatsApp, and only when the client asks.

## 5. Store listing

| Field | What to use |
|---|---|
| Short description | `short-description.txt` |
| Full description | `description.txt` |
| App icon | `pictures/icon-512.png` |
| Feature graphic | `pictures/banner-1024x500.png` |
| Phone screenshots | `pictures/phone-1` to `phone-8` |
| 7-inch and 10-inch tablet screenshots | `pictures/tablet-1` to `tablet-4`, for both |
| Foldable screenshots (optional) | `pictures/fold-1` to `fold-6`. This box needs square, 4:3 and 10:16 pictures, not only 9:16 |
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

Release notes for the first version: `First version: services, papers to bring, sending papers, opening documents shared with you, certificates, GST calculator, contact and directions.`

## Later updates

Raise `versionCode` in `app/build.gradle.kts` by one, build, sign with the same key and upload.
