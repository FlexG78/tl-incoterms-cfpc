# TL Incoterms Pro — Application Android Hybride (v19.1)

Projet **Kotlin + Jetpack Compose + Material 3** indépendant, créé dans :
`C:\Users\Mbfle\OneDrive\Documents\BTS_1_TL_CFPC\app\TLIncotermsPro`

*(Les dossiers existants `.gradle`, `.idea` et `src` du dossier parent n'ont pas été modifiés.)*

## 4 Espaces
1. **Accueil** — Tableau de bord (Bleu nuit / Turquoise / Violet / Orange), compteurs Room et accès rapides.
2. **Apprendre** — `TL Incoterms Pro v19.1` embarqué dans une `WebView` sécurisée via `WebViewAssetLoader` (`https://appassets.androidplatform.net/assets/www/index.html`).
3. **Studio** — Modules natifs complets :
   - **Scanner QR en direct** (`CameraX` + `ML Kit Barcode Scanning`)
   - **Scanner documentaire** (`ML Kit Document Scanner`)
   - **OCR hors-ligne** (`ML Kit Text Recognition`, latin)
   - **Générateur QR d'exercices** (`ZXing`, ECC H, PNG HD)
   - **Export PDF & PNG** (`PdfDocument` + `Storage Access Framework`)
4. **Mon espace** — Historique local **Room**, test de **Notification** (`POST_NOTIFICATIONS`), **Synchronisation cloud facultative** (désactivée par défaut).

## Ouvrir et compiler dans Android Studio
1. **File → Open** → sélectionner `C:\Users\Mbfle\OneDrive\Documents\BTS_1_TL_CFPC\app\TLIncotermsPro`.
2. **Important (JDK)** : si ton JBR affiche `javac 25.0.4.1`, règle **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK** sur **JDK 17** (ou **21**) pour une compatibilité optimale avec AGP 8.7.3 / KSP 2.0.21 / Room 2.6.1.
3. Laisser Gradle synchroniser les dépendances, puis lancer sur **`Medium_Phone_API_37.0`**.
4. Compiler l'APK Debug : **Build → Build Bundle(s) / APK(s) → Build APK(s)** (ou `.\gradlew.bat assembleDebug`).
5. APK Release signée : **Build → Generate Signed App Bundle / APK** avec ta propre clé de signature (`.jks` stocké hors Git).
