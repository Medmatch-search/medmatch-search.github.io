# MedMatch

A free bilingual (English/French) website to search a medicine by brand name or active ingredients (one or several) and find products with the same ingredients in Canada, the United States, France, the European Union and Morocco.

- The site is one file, `index.html`, served by GitHub Pages.
- Data lives in a Supabase database and is read with a public, read-only key.
- `.github/workflows/keep-database-awake.yml` runs a small search every 2 days so the free database does not pause.

Not medical advice. Data sources and licences are listed at the bottom of the site.

## Android app

- `android/` is a small Android app that opens the site full screen. `.github/workflows/build-android-app.yml` builds it on every change to `android/` on `main` and publishes `MedMatch.apk` as a GitHub release.
- Newest version: https://github.com/Medmatch-search/medmatch-search.github.io/releases/latest/download/MedMatch.apk
- The app is signed with a key that the workflow creates on its first run and saves encrypted in `android/keystore/release.jks.enc`, unlocked by the repository secret `ANDROID_KEYSTORE_PASSWORD`. Keep that password safe and never change it: without it, updates can't be signed with the same key.
- The site itself can also be installed from the browser (menu, then "Install app" or "Add to Home screen") thanks to `manifest.webmanifest` and `sw.js`.
