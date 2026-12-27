# 🌿 স্বাস্থ্য জ্ঞান - Android App

**Body & Health Knowledge** — বাংলা আয়ুর্বেদ স্বাস্থ্যতথ্য অ্যাপ

## আর্কিটেকচার: Offline-First

```
বান্ডেলড ডেটা (assets/health_articles.json)
    ↓ প্রথম ইনস্টলে স্বয়ংক্রিয়ভাবে Room DB-তে লোড
    ↓ সব সময় অফলাইনে কাজ করে

Firebase Firestore (নতুন ডেটা)
    ↓ ইন্টারনেট সংযোগে SyncWorker চলে (প্রতি ৬ ঘণ্টা)
    ↓ শুধু নতুন আর্টিকেল Room DB-তে যোগ হয়
    ↓ এরপর অফলাইনেও দেখা যাবে
```

## ফিচার
- ✅ ইনস্ট্যান্ট সার্চ (Room DB, 300ms debounce)
- ✅ ক্যাটাগরি ফিল্টার (চোখ, পেট, ঘুম...)
- ✅ ট্যাগ সিস্টেম (ভেষজ/ওষুধ আলাদা)
- ✅ বুকমার্ক
- ✅ শেয়ার ও কপি
- ✅ Dark Mode
- ✅ Firebase নতুন ডেটা অটো-সিঙ্ক
- ✅ Admin Panel (Firebase-এ নতুন ডেটা যোগ)

## সেটআপ
1. `google-services.json` Firebase থেকে ডাউনলোড করে `app/` ফোল্ডারে রাখুন
2. `health_articles.json` → `app/src/main/assets/` ফোল্ডারে রাখুন
3. Android Studio-তে Sync করুন
4. Run করুন

## Admin security (first run)

- There is no default admin password or default recovery code. Anyone who knew the old defaults cannot log in with them.
- On a fresh install, the first admin login asks you to create a strong admin password (at least 10 characters, with uppercase and lowercase English letters and one digit).
- Setup generates a recovery code and shows it once. Store it in a safe place. The app stores only salted PBKDF2 hashes of the password and recovery code.
- If an existing install still has an old-format/default credential, the next admin login forces you to set a new password and shows a new recovery code once.
- Changing the password or recovery code invalidates the old value immediately. Using the recovery code also invalidates it and generates a new one.
- After 5 failed admin login or recovery attempts, admin login is locked for 15 minutes. The lock is saved on the device and survives an app restart.

## Firestore security rules and admin custom claim

The repository now contains `firestore.rules` and `firebase.json`. The rules are default-deny:

- `healthArticles` and `postMeta` (including `reactors` and `verifiers`): public read only.
- All writes require Firebase Authentication with the custom claim `admin == true`.
- `appConfig` (admin credential hashes) is readable and writable only by an authenticated admin.

> **WARNING — OWNER DECISION REQUIRED:** The current app does not sign in to Firebase Authentication and does not send an admin ID token with its requests. If you deploy these rules before the app is updated to send authenticated admin requests, Firestore will reject all cloud writes from the app. This blocks admin create/edit/delete/pin, admin credential sync, public reactions, and public verifications. Offline and local features still work. Deploy the rules only when you accept this, or after the app auth work is done. Do not commit `google-services.json` or any service account key.

### Step 1: Create the admin user and set the custom claim

1. Open the Firebase Console for this project.
2. Go to **Build > Authentication > Sign-in method** and enable **Email/Password** (or the sign-in method you plan to use).
3. Go to **Authentication > Users > Add user**. Enter an admin email and a strong password. Create the user. Copy the user **UID**.
4. Go to **Project settings > Service accounts > Generate new private key**. Download the JSON key file. Keep it outside the repository and never commit it.
5. Run a small Node script with the Firebase Admin SDK to set the claim:

```bash
npm install firebase-admin
ADMIN_KEY_PATH=/absolute/path/to/service-account.json ADMIN_UID=<PASTE_ADMIN_UID> node -e "
const admin = require('firebase-admin');
admin.initializeApp({ credential: admin.credential.cert(require(process.env.ADMIN_KEY_PATH)) });
admin.auth().setCustomUserClaims(process.env.ADMIN_UID, { admin: true })
  .then(() => { console.log('admin claim set'); process.exit(0); })
  .catch((error) => { console.error(error); process.exit(1); });
"
```

6. Check the result: run `admin.auth().getUser(process.env.ADMIN_UID)` in the same script setup and confirm `customClaims` contains `{ admin: true }`. The user must sign in again to receive a new token.

### Step 2: Deploy the rules

Use one of these methods:

**Firebase Console:**

1. Open **Build > Firestore Database > Rules**.
2. Replace the rules content with the full content of `firestore.rules` from this repository.
3. Click **Publish**.

**Firebase CLI (optional):**

```bash
firebase deploy --only firestore:rules --project <YOUR_FIREBASE_PROJECT_ID>
```

`firebase.json` points the CLI to `firestore.rules`.

### Step 3: App work still needed for authenticated admin requests

- Sign the admin in with Firebase Authentication on the device, for example with an admin email and password or a secure admin sign-in flow.
- Send the Firebase ID token with admin Firestore writes so `request.auth.token.admin == true` is present.
- Decide how public reactions and verifications should work under default-deny rules. They currently write without authentication and will be denied after the rules are deployed.
- After that app work lands, redeploy `firestore.rules` and test admin create, edit, delete, pin, and credential sync.
