# The owner's documents

The app has a page called **Certificates and documents**. Clients can read it. Only Gopal Bansal can change it, inside the app, after signing in with the **owner's key**.

The files are kept at [dbbyte.com](https://dbbyte.com), in a bucket (a storage folder) called `snktaxfin-documents`.

## For Gopal Bansal

1. In the app, open **Certificates and documents** from Home, then tap **Add or change documents** at the bottom.
2. Paste the owner's key and tap **Sign in**. This is needed only once on each phone. To learn how it works first, tap **Practise**: nothing you do there is published.
3. **Add documents** takes any type of file up to 100 MB. You can choose several at once.
4. Tap a document to change the name clients see, replace the file, or delete it.

Clients see a change the next time they open the page. The app needs no update.

Pictures and PDFs open inside the app. Word, Excel, video and everything else opens in another app on the client's phone. Photos are saved again before they are published, which removes the place and time that phones hide in them.

**Everything here is public.** Anyone with the app can see it, save it and pass it on. Deleting a document removes it from the app, but not from the phone of someone who already saved it.

- Never add Aadhaar, PAN, passport, bank details or any client's papers
- Cover signatures and personal numbers before you add a certificate, and write "SNK Tax Fin" across it
- Do not add anything offering loans, insurance or investments. Google Play does not allow that from a personal developer account

## The owner's key

Make it in the dbbyte dashboard under **API Keys**:

- **Access:** only the bucket `snktaxfin-documents`, not all buckets
- **Permissions:** read, write and delete

Treat it like a password. Give it to Gopal Bansal in person, and never put it in this repository, in the app's code or in a chat.

If the phone is lost or someone else sees the key, revoke it in the dashboard and make a new one. Clients notice nothing, because the app they use has no key inside it.

## The public address

Clients read the files from a public address. It is `DOCUMENTS_ADDRESS` in `content/BusinessContent.kt`, and looks like this:

`https://cdn.dbbyte.com/PUBLIC-TOKEN/snktaxfin-documents/`

To find it, open the bucket in the dashboard, copy the CDN link of `documents.json`, and leave off `documents.json`. It is not a secret. While it is empty, the owner can add documents but clients see "Nothing here yet".

Do not delete `documents.json`. It is the list of what is published.

## Limits of the free plan

In December 2026: 5 GB of storage, 100 GB of downloads and 10,000 requests in any 30 days. Beyond that the page stops loading new documents until the count falls. Nothing is charged, and documents a client has already opened still open.
