# Cinemaxx (Android TV)

## APK almak (en kolay): GitHub Actions
1. GitHub'da boş bir **private** depo aç, bu klasörü yükle (local.properties yüklenmez, .gitignore'da).
2. Depo > Settings > Secrets and variables > Actions > New secret
   Ad: `TMDB_API_KEY`  Değer: TMDB anahtarın
3. Actions sekmesi > "Build APK" > Run workflow. Bitince **Artifacts > Cinemaxx-apk** indir.

## Android Studio ile
Klasörü aç, `local.properties` içine `TMDB_API_KEY=...` ve sdk.dir yaz, Run/Build APK.

## TV'ye kurulum
APK'yı USB'ye koy veya `adb connect TV_IP` ardından `adb install app-release.apk`.
