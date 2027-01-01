# TL Incoterms Pro — Application Android Hybride (v2)
*CFPC Maurice Delafosse · BTS 1 Transport Logistique (Salle A03, Année 2026/2027)*

Application mobile hybride Android native & PWA web de niveau professionnel, conçue pour la maîtrise des 11 règles Incoterms® 2020 de la Chambre de Commerce Internationale (ICC), les calculs douaniers, les exercices TD, le planning de classe et la numérisation de documents hors-ligne.

---

## 🌟 Fonctionnalités Réelles (v2)

### 1. Maîtrise des 11 Incoterms® 2020 (Apprendre)
- Fiches détaillées pour chaque règle (EXW, FCA, CPT, CIP, DAP, DPU, DDP, FAS, FOB, CFR, CIF).
- Répartition claire des coûts et des risques entre vendeur et acheteur.
- Formules exactes d'examen, transferts de risques, documents requis et écoute audio intégrée.

### 2. S'entraîner (Exercices & Quiz)
- **Simulateur TD & Cas GALSEN** : Générateur d'exercices pratiques avec calculs d'approche, correction détaillée étape par étape et diagnostic d'erreurs (pièges CIP/CIF, majoration 110%, poids taxé aérien).
- **Quiz (4 niveaux)** : Évaluation des connaissances avec score de maîtrise et animations de réussite.

### 3. Outils & Calculatrices Professionnelles
- **Calcul EXW → DDP** : Simulateur de coûts de transport international avec conversion en direct (Taux de change Live 1 EUR = 655,957 FCFA).
- **Calculatrice & Comparateur** : Outils de calcul rapide et comparatif croisé des 11 règles.
- **Arbre de décision & Frises / Corridors** : Aide à la sélection de l'Incoterm optimal selon le mode de transport.
- **Planning (Salle A03)** : Emploi du temps officiel de la classe BTS 1 Transport Logistique pour l'année 2026/2027.

### 4. Partager / PDF ▾ (Export d'Exercices)
Depuis l'onglet Exercices, exportez et partagez vos sujets et corrigés via 4 boutons fonctionnels (gérés par le pont natif `AndroidBridge`) :
- **PDF Énoncé seul** : Génère un fichier PDF officiel format A4 dans le dossier `Download/TL_Incoterms/`.
- **PDF + Corrigé** : Génère un fichier PDF complet incluant l'énoncé, les données et le corrigé détaillé.
- **Imprimer** : Ouvre la boîte de dialogue d'impression native Android (`PrintManager`) pour impression directe ou export PDF système.
- **Export .txt** : Enregistre un fichier texte UTF-8 propre dans `Download/TL_Incoterms/`.

### 5. Studio Documentaire & OCR Hors-Ligne (Scan & OCR)
Numérisez vos documents et justificatifs transport directement depuis l'application grâce au module natif (Google ML Kit Document Scanner) :
- **Correction géométrique automatique** : Recadrage des coins, redressement de perspective et amélioration de la lisibilité.
- **2 choix d'export après scan** :
  1. Enregistrer le document scanné et encadré en **Image JPG** ou en **PDF scanné**.
  2. Extraire tout le texte proprement via le moteur **OCR latin hors-ligne** et l'exporter en **PDF texte vérifié**.
- **Mon espace** : Historique local sécurisé (Room Database) de tous vos scans et notes.

---

## 📦 Téléchargement de la Release v2
Téléchargez l'application signée et prête à installer :
👉 **[Télécharger l'APK officiel (v2)](https://github.com/FlexG78/tl-incoterms-cfpc/releases/latest/download/app-release.apk)**

---

## 🛠️ Compilation locale (Android Studio)
Pour compiler le projet depuis les sources :
1. Prérequis : **JDK 17** et Android Studio Ladybug / Koala+.
2. Configurez votre keystore Release hors du projet (ex. `C:/Users/Mbfle/Cle_TL_Incoterms/release-key.jks`) et le fichier `keystore.properties` à la racine (ignoré par Git).
3. Exécutez les tâches Gradle :
   ```bash
   ./gradlew.bat clean assembleDebug
   ./gradlew.bat assembleRelease
   ```
