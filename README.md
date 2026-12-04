# Skardu Wheel: setup, build and publishing guide

Skardu Wheel is a native Android app written in Kotlin and Jetpack Compose. It is a small local marketplace for cars and motorcycles in Skardu, Kharmang, Shigar, Roundu and Khaplu.

You don't need to install Android Studio. The app is built in the cloud for free by GitHub, and the ad data is stored in a free Supabase backend.

| Part | What it is | Cost |
|---|---|---|
| App | This source code (Kotlin + Compose, minSdk 26 / Android 8+, targetSdk 36) | – |
| Backend | Supabase: a database for the ads, plus storage for the photos | Free tier |
| Build | GitHub Actions turns the code into a signed `.aab` and `.apk` | Free |
| Store | Google Play Console | US$25 once |

You need to provide: a Supabase account, a GitHub account, an email address for ad reports, and a Play Console account.

---

## Step 1: Create the backend on Supabase (about 10 minutes)

1. Go to **supabase.com** and sign up (signing in with GitHub is easiest). Then click **New project**.
   - Name: `skardu-wheel`. Choose a strong database password and save it.
   - Region: **Mumbai (ap-south-1)**. It's the closest to Pakistan, so the app loads fastest.
2. When the project is ready, open **SQL Editor → New query**. Paste in the whole of `supabase/setup.sql` and click **Run**. You should see "Success". This step creates:
   - the `ads` table, with the same validation rules the app uses;
   - the public `vehicle-photos` storage bucket (JPEG only, 2 MB maximum);
   - security rules that let anyone **read** and **post** ads, but nobody can edit or delete them from the app.
3. Copy two values. Look under **Project Settings → API Keys**, or the **Connect** button at the top of the page:
   - **Project URL**, which looks like `https://abcdefghijk.supabase.co`
   - **Publishable key**, which starts with `sb_publishable_...`. The older **anon** key, which starts with `eyJ...`, also works.

> **Note:** Supabase pauses free projects after about 7 days with no activity. Once people are using the app daily this won't happen. During testing, if it pauses, open the Supabase dashboard and click **Restore**.

**Moderation:** to delete an ad, go to **Table Editor → ads**, select the row and delete it. The photo files are in **Storage → vehicle-photos**.

---

## Step 2: Put the code on GitHub and add your secrets (about 15 minutes)

1. Sign up at **github.com**. Then click **New repository** and name it `skardu-wheel`.
   - Choose **Public** if you want GitHub to host the privacy policy for free (see Step 5). No passwords are stored in the code, so a public repository is safe.
2. On the new repository page, click **uploading an existing file**. Drag in **everything inside** the unzipped `SkarduWheel` folder, then click **Commit changes**.
   - Check that the folder `.github/workflows/build.yml` appears in the repository. Without it, nothing gets built.
   - **Do not** upload the `.jks` key file or `keystore-details.txt`.
3. Go to **Settings → Secrets and variables → Actions → New repository secret**. Add these seven secrets, using the names exactly as written:

| Secret name | Value |
|---|---|
| `SUPABASE_URL` | Your Project URL from Step 1 |
| `SUPABASE_KEY` | Your publishable (or anon) key from Step 1 |
| `REPORT_EMAIL` | The email address that should receive "Report this ad" messages |
| `KEYSTORE_BASE64` | The entire contents of `keystore-base64.txt` (one long line) |
| `KEYSTORE_PASSWORD` | From `keystore-details.txt` |
| `KEY_PASSWORD` | From `keystore-details.txt` (same value) |
| `KEY_ALIAS` | `upload` |

---

## Step 3: Build the app (about 5 to 8 minutes, automatic)

1. Open the **Actions** tab. Click **Build Skardu Wheel**, then **Run workflow**.
2. When the run shows a green tick, open it and scroll to **Artifacts**. Download `SkarduWheel-build-N`. It's a zip file containing:
   - `SkarduWheel-vN.aab`: you upload this to Google Play;
   - `SkarduWheel-vN.apk`: you install this directly on a phone for testing.
3. If the run shows a red cross, open the failed step, copy the red error lines and send them to Claude to fix.

Each new build automatically gets a higher version number, which Google Play requires for updates. To change the app later, edit a file on GitHub. The build runs again on its own.

---

## Step 4: Test on your phone

1. Send the `.apk` to your phone (WhatsApp it to yourself as a *document*, or use Google Drive) and open it.
2. When Android asks, allow **Install unknown apps** for WhatsApp or Files, then tap **Install**. If Play Protect shows a warning, tap **More details → Install anyway**. It warns because the app isn't from the Play Store yet.
3. Test checklist:
   - [ ] The app opens and shows "No vehicles for sale yet".
   - [ ] **Sell Your Vehicle** → tap **Submit** with the form empty. Every field should be highlighted in red.
   - [ ] Fill in the whole form and submit. Your ad should appear on the home screen within a few seconds.
   - [ ] Tap the ad. You should see the large photo, all the details, and the **Call Seller** button, which opens the dialer.
   - [ ] Close the app completely and reopen it. The ad should still be there.
   - [ ] Turn on airplane mode and reopen the app. The saved ads should still show.
   - [ ] On a second phone, the same ad should appear (pull down to refresh).
   - [ ] **Report this ad** should open your email app addressed to your `REPORT_EMAIL`.

Delete your test ads from Supabase (Table Editor) before going live.

---

## Step 5: Host the privacy policy

Google requires a public privacy policy URL.

1. Open `docs/index.html` on GitHub. Click the pencil icon and replace **both** `YOUR-EMAIL@gmail.com` with your real email. Commit the change.
2. Go to **Settings → Pages**. Set Source to **Deploy from a branch**, Branch to **main**, folder **/docs**, then **Save**.
3. After about a minute your policy is live at `https://YOUR-GITHUB-NAME.github.io/skardu-wheel/`. If you'd rather keep the repository private, paste the same text into a free **Google Sites** page instead.

---

## Step 6: Publish on Google Play

### 6a. Account and app
1. Go to **play.google.com/console**. Create a **personal** developer account, pay US$25, and complete identity verification. Verification can take a few days.
2. Click **Create app**. Name: **Skardu Wheel**. Language: English. Type: App. Free.

### 6b. Store listing (Grow → Store presence → Main store listing)
- **Short description** (80 characters max):
  `Buy and sell cars and motorcycles in Skardu, Shigar, Kharmang, Roundu & Khaplu.`
- **Full description**:
  ```
  Skardu Wheel is the simple local marketplace for vehicles in Baltistan.

  • Browse cars and motorcycles for sale near you
  • See photo, price, model year, location and seller's number at a glance
  • Call the seller directly with one tap — no middlemen, no fees
  • Post your own vehicle in under a minute
  • Light and fast, works on slow internet and older phones

  Serving Skardu, Kharmang, Shigar, Roundu and Khaplu.
  ```
- **App icon**: `store-assets/play-icon-512.png`
- **Feature graphic**: `store-assets/feature-graphic-1024x500.png`
- **Phone screenshots** (at least 2): take them on your phone after posting one or two real ads. Use the home screen, an ad's detail screen, and the Sell form.
- **Category**: Auto & Vehicles. Enter your contact email.

### 6c. App content (Policy → App content): answers for this app
- **Privacy policy**: your URL from Step 5.
- **Ads**: No, the app contains no ads.
- **App access**: All functionality is available without special access.
- **Content rating**: fill in the questionnaire. Answer "Yes" to *users can interact / share content* (user-generated ads). Everything else is No.
- **Target audience**: 18 and over.
- **Data safety**:
  - Does the app collect or share data? **Yes**
  - Is data encrypted in transit? **Yes**
  - Can users request deletion? **Yes** (by email)
  - Data types collected:
    - **Personal info → Phone number**: Collected, provided by the user, for **App functionality**
    - **Photos and videos → Photos**: Collected, provided by the user, for **App functionality**
  - Nothing else is collected (no location, no device IDs, no analytics).
- **Government apps**: No. **Financial features**: None. **Health**: No.

### 6d. The required closed test (12 testers, 14 days)
New personal accounts must do this once, before the app can go public.

1. Go to **Test and release → Testing → Closed testing → Create track**, then **Testers**. Add an email list of **at least 12 people** with Android phones and Gmail accounts. Add 15 to 20 to be safe: colleagues, family, field staff.
2. **Create new release**. Accept **Play App Signing** when asked. Upload the `.aab` file, add release notes, then **Save → Review → Start rollout**.
3. Send testers the **opt-in link** shown on the Testers tab. Each tester must open it, tap **Become a tester**, then install from the Play Store.
4. Testers must stay opted in for **14 days in a row**. Ask them to open the app a few times during that period.
5. After 14 days, go to **Dashboard → Apply for production**, answer the short questions, and submit. Review usually takes a few days. Then promote the release to **Production**.

---

## Keep your signing key safe

`skardu-wheel-upload.jks` and `keystore-details.txt` sign every update. Keep copies in two private places, such as Google Drive and a USB drive. Because Play App Signing is used, Google can reset a lost upload key, but this is slow, so don't lose it.

---

## Building on your own computer instead (optional)

1. Install **Android Studio** and open the `SkarduWheel` folder.
2. Add these lines to `local.properties` in the project folder:
   ```
   SUPABASE_URL=https://xxxx.supabase.co
   SUPABASE_KEY=sb_publishable_xxxx
   REPORT_EMAIL=you@gmail.com
   KEYSTORE_FILE=C:/path/to/skardu-wheel-upload.jks
   KEYSTORE_PASSWORD=...
   KEY_PASSWORD=...
   KEY_ALIAS=upload
   ```
3. Press **Run ▶** to test on a phone, or use **Build → Generate Signed App Bundle**.

---

## Project layout

```
app/src/main/java/pk/skarduwheel/app/
  MainActivity.kt      app entry point and screen switching
  MainViewModel.kt     app state and Sell-form validation
  AdRepository.kt      talks to Supabase (load ads, upload photos, post ads)
  ImageUtil.kt         shrinks photos to ~150 KB before upload (fast on slow internet)
  Model.kt             Ad data, the 5 locations, PKR/lakh/phone formatting
  ui/HomeScreen.kt     list of ad cards, pull to refresh, Sell button
  ui/SellScreen.kt     Sell Your Vehicle form
  ui/DetailScreen.kt   large photo, details, Call Seller, Report
supabase/setup.sql     backend setup (run once)
docs/index.html        privacy policy
store-assets/          Play Store icon and feature graphic
.github/workflows/     cloud build that produces the .aab and .apk
```

Design choices for low-end phones and slow connections:
- No heavy SDKs: the app uses plain HTTP and Coil for images.
- Photos are resized on the phone before upload: a ~1280px main photo and a ~480px thumbnail for the list.
- The last ad list is cached, so the app opens instantly and works offline.
- The release build is shrunk with R8.
