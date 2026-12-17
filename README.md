# Murajaa KMP - Application de révision arabe (Kotlin Multiplatform)

Version Kotlin Multiplatform + Compose Multiplatform de votre application Murajaa, conçue pour :
- **Android** (natif)
- **Desktop** Windows/macOS/Linux (natif JVM, pas Electron)
- **iOS** (futur, code prêt)
- **Web/WASM** (optionnel)

## 🏗 Architecture

```
composeApp/
├── commonMain/           # 90% code partagé
│   ├── data/             # SQLDelight (DB locale, SRS, sync)
│   ├── domain/           # SM-2 Algorithm, TTS/STT interfaces, Sync
│   ├── ui/               # Compose Multiplatform (thème Médine, composants)
│   └── platform/         # Expect declarations
├── androidMain/          # Implémentations Android (TTS, STT, permissions)
├── desktopMain/          # Implémentations Desktop (FreeTTS/Vosk stubs)
└── iosMain/              # (futur) Implémentations iOS
```

## 🚀 Démarrage rapide

### Prérequis
- **JDK 17+** (Temurin/Eclipse Adoptium recommandé)
- **Android SDK** (API 34) pour build Android
- **Git**

### Windows (PowerShell)
```powershell
# 1. Clone / aller dans le dossier
cd C:\Users\olivi\MurajaaKMP

# 2. Build Desktop (JVM)
./gradlew composeApp:run

# 3. Build Android APK (debug)
./gradlew composeApp:assembleDebug

# 4. Installer sur device/emulator connecté
./gradlew composeApp:installDebug
```

### Linux/macOS (Terminal)
```bash
cd ~/MurajaaKMP
./gradlew composeApp:run          # Desktop
./gradlew composeApp:assembleDebug # Android
```

## 📦 Fonctionnalités implémentées

### ✅ Core
- **SQLDelight** : DB SQLite locale type-safe (vocab, SRS, phrases, évaluations)
- **SM-2 Algorithm** : SRS complet avec états NEW/LEARNING/REVIEW/RELEARNING/MASTERED
- **Sync Engine** : File-based (JSON export/import via Telegram/Drive/réseau local)
- **Expect/Actual** : TTS, STT, Sync - implémentations natives par plateforme

### ✅ Android
- **TTS** : `TextToSpeech` natif (arabe supporté)
- **STT** : `SpeechRecognizer` natif (reconnaissance arabe)
- **Permissions** : Microphone via Accompanist

### ✅ Desktop (Windows/Linux/macOS)
- **TTS** : Stub (à connecter FreeTTS / MaryTTS / Windows SAPI / macOS `say` / Linux `espeak`)
- **STT** : Stub (à connecter Vosk / Whisper.cpp)
- **Fenêtre native** : Compose Desktop (1024x768, redimensionnable)

### ✅ UI (Style Murajaa)
- **Thème Médine** : Teal primary (#0D9488), support dark/light
- **Composants** : FlashCard (flip), SRS buttons (Encore/Difficile/Bon/Facile), Progress chips
- **Texte arabe** : Tailles adaptées (28-36sp), vocalisation, alignement RTL
- **Navigation** : Bottom bar 4 onglets (Révision, Leçons, Exercices, Réglages)

## 🔧 Configuration

### Variables d'environnement utiles
```bash
# JDK 17 path (si pas dans PATH)
export JAVA_HOME=/path/to/jdk-17

# Android SDK (pour build Android)
export ANDROID_HOME=$HOME/Android/Sdk
export PATH=$PATH:$ANDROID_HOME/platform-tools
```

### Fichier `local.properties` (créé auto par Android Studio)
```properties
sdk.dir=/home/user/Android/Sdk
```

## 📱 Build & Distribution

### Android
```bash
# APK Debug
./gradlew composeApp:assembleDebug
# → composeApp/build/outputs/apk/debug/composeApp-debug.apk

# AAB Release (Play Store)
./gradlew composeApp:bundleRelease
# → composeApp/build/outputs/bundle/release/composeApp-release.aab
```

### Desktop
```bash
# Exécutable natif (MSI/EXE sur Windows, DMG sur macOS, DEB/TAR.GZ sur Linux)
./gradlew composeApp:packageDmg      # macOS
./gradlew composeApp:packageMsi      # Windows
./gradlew composeApp:packageDeb      # Linux (Debian/Ubuntu)
./gradlew composeApp:packageTarGz    # Linux (generic)
```

## 🔄 Synchronisation données (Medine ↔ Murajaa)

### Stratégie actuelle : File-based JSON
1. **Export depuis Medine (Hermes agent)** :
   ```bash
   python scripts/export-for-murajaa.py --output murajaa-sync-$(date +%s).json
   ```
2. **Transfert** : Telegram, Google Drive, clé USB, partage réseau local
3. **Import dans Murajaa** : Menu "Sync" → "Importer fichier JSON"

### Structure JSON d'échange
```json
{
  "version": 1702656000000,
  "vocab": [...],
  "srs": [...],
  "phrases": [...],
  "settings": {...}
}
```

### Évolution future
- Serveur local HTTP sur PC (Ktor) ↔ App Android sur même WiFi
- Supabase/Firebase pour cloud sync
- WebDAV/Nextcloud auto-hébergé

## 🧪 Tests

```bash
# Tests unitaires communs
./gradlew composeApp:commonTest

# Tests Android (Robolectric)
./gradlew composeApp:androidTest

# Tests Desktop (JVM)
./gradlew composeApp:desktopTest
```

## 📁 Données initiales (Leçon 18 - Duel)

Les données sont pré-chargées via SQLDelight :
- 32 entrées vocab (pronoms détachés/attachés, noms, adjectifs, verbes, termes grammaticaux)
- 15 phrases contextualisées
- Configuration SRS (intervalles : 10min, 1j, 3j, 7j, 14j, 30j)

Pour ajouter le vocabulaire Telegram des leçons suivantes :
```bash
# Depuis le dossier Hermes data
python scripts/import-telegram-vocab.py --lecon 19 --input vocab_telegram.txt
```

## 🛠 Personnalisation

### Thème (couleurs, typo)
Éditer `composeApp/src/commonMain/kotlin/com/murajaa/ui/theme/Theme.kt`

### Intervalles SRS
```kotlin
// Dans SRSConfig ou via settings DB
val customIntervals = listOf(5, 1440, 4320, 10080, 20160, 43200) // minutes
```

### Police arabe
Ajouter une police `.ttf` dans `commonMain/resources/fonts/` et la charger dans `Theme.kt`

## 🐛 Dépannage

### "Could not find kotlin-gradle-plugin"
```bash
./gradlew --refresh-dependencies
```

### Erreur SQLDelight "Table not found"
```bash
./gradlew composeApp:clean composeApp:generateCommonMainSqlDelightInterface
```

### TTS ne parle pas arabe (Android)
Vérifier que "Google Text-to-Speech" est installé et que la voix arabe est téléchargée dans Paramètres → Langues et saisie → Sortie texte-parole

### Build Desktop échoue sur Windows
```powershell
# Installer Visual Studio Build Tools (Desktop development with C++)
# Ou utiliser JDK Temurin 17 avec MSYS2
```

## 📄 Licence

MIT - Développé pour usage personnel (Nawaa Stratégie)

---

**Prochaines étapes recommandées :**
1. `./gradlew composeApp:run` → tester Desktop
2. Connecter vrai TTS Desktop (FreeTTS/Vosk)
3. Implémenter `ExercisesScreen` (QCM, Trous, Transformation)
4. Ajouter sync HTTP local (Ktor server sur PC + client Android)
5. Build APK et tester sur téléphone