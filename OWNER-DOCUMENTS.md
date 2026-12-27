# The owner's documents

The app shows two kinds of documents:

- **For everyone:** the page **Certificates and documents**
- **For one client:** the page **Open your documents**, which needs that client's code

Only Gopal Bansal can add or change them, inside the app, after signing in with the **owner's key**.

The files are kept at [dbbyte.com](https://dbbyte.com), in a bucket (a storage folder) called `snktaxfin-documents`.

## Sign in

In the app, open **Certificates and documents** from Home, then tap **Add or change documents** at the bottom. Paste the owner's key and tap **Sign in**. This is needed only once on each phone.

To learn how it works first, tap **Practise**: nothing you do there is published.

## Share documents with one client

1. Tap **Clients' documents**.
2. Type the client's name and tap **Add client**. Only you see the name. The app makes a code, such as `K7QF-M2XP-9RTD`.
3. Tap **Add documents** and choose the files, for example an invoice.
4. Tap **Send the code** and send it to the client, for example on WhatsApp.

The client taps **Open your documents** on Home and enters the code. It is remembered on their phone, so new documents you add appear there without a new code.

- **Wrong person has the code?** Open the client and tap **Make a new code**. The old one stops working. Send the client the new one.
- **Finished with a client?** Tap **Delete client**. Their documents are deleted from storage. Copies the client saved stay with the client.
- **Always check whose page you are on** before you add a document. The client's name is at the top.

### How they are protected

Each file is encrypted on your phone before it is uploaded, using the client's code. The storage company holds only encrypted files. Codes are always made by the app, because a code that a person chooses, such as a birthday, could be guessed.

The list of clients and their codes is encrypted with the owner's key. **Anyone who has the owner's key can open every client's documents**, so guard it well.

## Publish documents for everyone

1. After signing in, tap **Add for everyone** and choose any type of file up to 100 MB. You can choose several at once.
2. Tap a document to change the name clients see, replace the file, or delete it.

Clients see a change the next time they open the page. The app needs no update.

Pictures and PDFs open inside the app. Word, Excel, video and everything else opens in another app on the client's phone. Photos are saved again before they are published, which removes the place and time that phones hide in them.

**Everything on this page is public.** Anyone with the app can see it, save it and pass it on. Deleting a document removes it from the app, but not from the phone of someone who already saved it.

- Never add Aadhaar, PAN, passport, bank details or any client's papers here
- Cover signatures and personal numbers before you add a certificate, and write "SNK Tax Fin" across it
- Do not add anything offering loans, insurance or investments. Google Play does not allow that from a personal developer account

## The owner's key

Make it in the dbbyte dashboard under **API Keys**:

- **Access:** only the bucket `snktaxfin-documents`, not all buckets
- **Permissions:** read, write and delete

Treat it like a password. Give it to Gopal Bansal in person, and never put it in this repository, in the app's code or in a chat.

If the phone is lost or someone else sees the key, revoke it in the dashboard and make a new one. Clients notice nothing, because the app they use has no key inside it.

**After changing the key**, open **Clients' documents** and enter the earlier key once, to bring your client list over. It does not matter that it has been revoked. So keep the earlier key until you have done this. If someone else may have seen the earlier key, also make new codes for your clients.

## The public address

Clients read the files from a public address. It is `DOCUMENTS_ADDRESS` in `content/BusinessContent.kt`:

`https://cdn.dbbyte.com/2274676f/snktaxfin-documents/`

It is not a secret. If the bucket ever changes, open the new one in the dashboard, copy the CDN link of `documents.json`, and leave off `documents.json`.

Do not delete anything in the bucket by hand. `documents.json` is the list of what is published, `clients.zip` is the encrypted list of clients, and the files with long names are the documents.

## Limits of the free plan

In December 2026: 5 GB of storage, 100 GB of downloads and 10,000 requests in any 30 days. Beyond that the page stops loading new documents until the count falls. Nothing is charged, and documents a client has already opened still open.
