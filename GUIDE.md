# MISSION 2027 — Phase 1A Guide (सब कुछ फ़ोन से)

एक बार में एक step करें। हर command को copy करें, Termux में long-press करके Paste करें, Enter दबाएँ।
`आपका-USERNAME` की जगह अपना GitHub username लिखें।

## 0. GitHub repository (mobile website)

github.com → **+** → **New repository** → नाम `mission2027` → **Private**।
README, .gitignore और license **न जोड़ें**। Repository खाली रहनी चाहिए।

## 1. Termux तैयार करें

Termux को F-Droid या Termux के GitHub release से install करें।

`pkg update && pkg upgrade -y`
Termux के packages update करता है। कोई सवाल पूछे तो Enter दबाएँ।

`pkg install -y git gh openjdk-17 unzip`
git (code भेजना), gh (GitHub login और secrets), openjdk-17 (signing key बनाना), unzip (ZIP खोलना)।

## 2. ZIP खोलें

ZIP पहले फ़ोन के Downloads में save करें।

`termux-setup-storage`
Termux को Downloads देखने की permission देता है। **Allow** दबाएँ।

`cd ~ && unzip ~/storage/downloads/mission2027-phase1a.zip`
Project `~/mission2027` folder में खुलेगा। "No such file" आए तो `ls ~/storage/downloads` से सही नाम देखें।

`cd ~/mission2027`
Project folder के अंदर जाता है। आगे की commands यहीं से चलानी हैं।

## 3. GitHub login

`gh auth login --hostname github.com --git-protocol https --web --scopes workflow`
एक 8-अक्षर का code दिखेगा। Browser में github.com/login/device खोलें, code डालें और Authorize करें।
(`workflow` की अनुमति build file push करने के लिए चाहिए। Password कहीं type नहीं करना पड़ता।)

`gh auth setup-git`
git को इसी login का इस्तेमाल करना सिखाता है।

## 4. Git setup

`git config --global user.name "आपका-USERNAME"`
हर बदलाव पर आपका नाम लिखा जाएगा।

`git config --global user.email "आपका-USERNAME@users.noreply.github.com"`
आपका असली email code history में नहीं जाएगा।

`git init -b main`
इस folder को git project बनाता है।

`git remote add origin https://github.com/आपका-USERNAME/mission2027.git`
बताता है कि code किस repository में भेजना है।

## 5. Signing key बनाएँ (सिर्फ़ एक बार, जीवन भर के लिए)

`mkdir -p ~/m2027-key`
Key का folder project के **बाहर** बनता है, इसलिए वह GitHub पर नहीं जा सकती।

`keytool -genkeypair -v -keystore ~/m2027-key/m2027.p12 -storetype PKCS12 -alias m2027 -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Mission 2027"`
Password दो बार पूछेगा (कम से कम 6 अक्षर; लंबा रखें)। Type करते समय कुछ नहीं दिखता, यह सामान्य है।
Password कागज़ पर या password manager में लिखें।
**यह command दोबारा चलाकर नई key न बनाएँ।**

## 6. Key का backup (push से पहले)

`cp ~/m2027-key/m2027.p12 ~/storage/downloads/m2027-key-backup.p12`
Downloads में एक copy बनती है।

अब इस file को अपने निजी Google Drive में upload करें (किसी से share न करें) और हो सके तो एक copy pen drive या दूसरी जगह रखें।
Password उसी file के साथ न रखें।

`rm ~/storage/downloads/m2027-key-backup.p12`
Upload पक्का होने के बाद ही चलाएँ। Downloads वाली copy हटती है, क्योंकि दूसरे apps उसे पढ़ सकते हैं।

ध्यान दें: Termux uninstall करने या उसका data clear करने से फ़ोन वाली key मिट जाएगी।
Key या password खो गया तो update install नहीं होगा; app uninstall करना पड़ेगा।

## 7. GitHub Secrets

`base64 -w 0 ~/m2027-key/m2027.p12 | gh secret set KEYSTORE_BASE64`
Key को text में बदलकर सीधे encrypted secret में डालता है। Screen पर key नहीं दिखती।

`gh secret set KEYSTORE_PASSWORD`
"Paste your secret" पर वही password डालें।

`gh secret set KEY_ALIAS --body m2027`
Key का नाम।

`gh secret list`
तीनों नाम दिखने चाहिए। Values कभी नहीं दिखेंगी।

Website से भी हो सकता है: repo → Settings → Secrets and variables → Actions → New repository secret।
पर KEYSTORE_BASE64 बहुत लंबा होता है, इसलिए Termux वाला तरीका आसान है।

## 8. Code भेजें

`git add .`
सारी files चुनता है। `.gitignore` key files को बाहर रखता है।

`git status`
सूची देखें। उसमें `.p12`, `.jks` या password वाली कोई file **नहीं** होनी चाहिए।

`git commit -m "Phase 1A"`
बदलाव को फ़ोन में save करता है।

`git push -u origin main`
GitHub पर भेजता है और build अपने-आप शुरू होता है।

## 9. APK build और download (mobile website)

1. Repo → **Actions** tab → **Build APK** की सबसे नई run खोलें।
2. हरा ✓ आने तक रुकें। लाल ✗ हो तो job खोलें और लाल step का screenshot भेजें।
3. नीचे **Artifacts** → `mission2027-apk` download करें (यह ZIP होता है)।
4. Files app में ZIP extract करें → APK पर tap करें।
5. पहली बार "Install unknown apps" की अनुमति Files app को दें।

Artifacts न दिखें तो browser में "Desktop site" चालू करें और GitHub में login रहें।

## 10. Update बिना uninstall

तीन चीज़ें वही रहनी चाहिए: App ID `com.mission2027.app`, वही signing key, और बढ़ता हुआ version code (Actions खुद बढ़ाता है)।
Repository delete करके दोबारा न बनाएँ, वरना version की गिनती 1 से शुरू होगी और update रुक जाएगा।

Test: Actions → Build APK → **Run workflow** → नया APK पुराने के ऊपर install करें। Version बढ़ना चाहिए और चुनी हुई भाषा बनी रहनी चाहिए।

## 11. सुरक्षा

- Repository Private रखें। फिर भी key या password कभी file में न लिखें।
- Screenshot भेजते समय password या login code न दिखाएँ।
- काम ख़त्म होने पर चाहें तो `gh auth logout` करें (अगली बार फिर login करना होगा)।

## 12. Test checklist (Phase 1A)

- [ ] APK install हुआ, icon सही दिखा
- [ ] चारों tabs खुलते हैं
- [ ] हिन्दी / English बदलती है, app बंद करके खोलने पर भी
- [ ] Update पुराने app के ऊपर install हुआ

### Phone check (Moto G34)

- [ ] Usage access: पहली कोशिश में क्या हुआ? "Restricted setting" आया?
- [ ] "Allow restricted settings" के बाद permission चालू हुई?
- [ ] कोई दूसरा app खोलकर लौटें → "आख़िरी app पढ़ें" से उसका नाम दिखा?
- [ ] Display over other apps चालू हुई?
- [ ] "5 सेकंड में block screen" दबाकर दूसरा app खोलें → block screen उसके ऊपर आया? (छूने पर या 10 सेकंड में हट जाता है)

### Accessibility (अलग Lab app, वैकल्पिक, आख़िर में)

`mission2027-lab-test` artifact का APK "M2027 Lab" नाम से अलग install होता है।

- [ ] Install हुआ या Play Protect ने रोका?
- [ ] Phone check → Accessibility settings → Lab service चालू हुई?
- [ ] Test के बाद Lab app uninstall कर दें

Play Protect रोके तो उसे बंद न करें। बस screenshot भेजें; वही test का नतीजा है।
Lab app की key हर build में अलग हो सकती है, इसलिए उसका नया version डालने से पहले पुराना हटाएँ।
मुख्य app Accessibility का इस्तेमाल नहीं करता।

## Phase 1A में क्या बना

| Files | काम |
| --- | --- |
| `.github/workflows/build.yml` | Tests, signed APK, signature जाँच |
| `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `app/build.gradle.kts` | Project setup |
| `AndroidManifest.xml`, `res/` | Permissions, theme, icon, हिन्दी/English |
| `MainActivity.kt`, `MissionRoot.kt`, `core/design/Theme.kt` | App और navigation |
| `feature/check/`, `feature/settings/` | Phone check, भाषा |
| `domain/LastApp.kt` और `LastAppTest.kt` | 2 unit tests |
| `app/src/lab/` | सिर्फ़ Accessibility test app |

अभी नहीं है: exams, database, timer, blocking. Database 1B से आएगा।
