<p align="center"><img src="docs/banner.svg" alt="Open Lingo" width="100%"></p>

<p align="center">
  <a href="https://github.com/Mainsteinn/open-lingo/releases/latest"><img alt="Sürüm" src="https://img.shields.io/github/v/release/Mainsteinn/open-lingo?label=s%C3%BCr%C3%BCm&color=3949D6"></a>
  <a href="https://github.com/Mainsteinn/open-lingo/actions/workflows/android.yml"><img alt="Derleme" src="https://img.shields.io/github/actions/workflow/status/Mainsteinn/open-lingo/android.yml?branch=main&label=derleme"></a>
  <a href="LICENSE"><img alt="Lisans: MIT" src="https://img.shields.io/badge/lisans-MIT-FF8A3D"></a>
  <img alt="Android 8+" src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.5-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white">
  <img alt="Offline" src="https://img.shields.io/badge/internet-gerekmez-1FA971">
  <img alt="No tracking" src="https://img.shields.io/badge/reklam%20%26%20takip-yok-E0457B">
</p>

<p align="center"><b>Türkçe konuşanlar için tamamen çevrimdışı, reklamsız İngilizce öğrenme uygulaması.</b><br>
Kelime, gramer, okuma, dinleme ve konuşma kalıpları tek uygulamada; her şey telefonunda kalır.</p>

<p align="center"><a href="../../releases/latest"><b>⬇ Son APK'yı indir</b></a></p>

---

## Ekran görüntüleri

<p align="center">
  <img src="docs/screenshots/phone-vocab-00.png" width="24%" alt="Bugün">
  <img src="docs/screenshots/phone-vocab-01.png" width="24%" alt="Seviyeler">
  <img src="docs/screenshots/phone-grammar-04.png" width="24%" alt="Gramer dersi">
  <img src="docs/screenshots/phone-vocab-04.png" width="24%" alt="Kelime testi">
</p>
<p align="center">
  <img src="docs/screenshots/phone-reading-04.png" width="24%" alt="Okuma">
  <img src="docs/screenshots/phone-practice-02.png" width="24%" alt="Aralıklı tekrar">
  <img src="docs/screenshots/phone-grammar-05.png" width="24%" alt="Koyu tema alıştırma">
</p>
<p align="center"><img src="docs/screenshots/tablet-00.png" width="60%" alt="Tablet ve katlanabilir"></p>

## Neler var?

| | |
|---|---|
| 📚 **A1 → C2 müfredatı** | CEFR, British Council/EAQUALS Core Inventory, Cambridge English Profile ve MEB programına göre düzenlenmiş ~790 kelime, 88 gramer dersi, 25 okuma ve diyalog |
| 🇹🇷 **Türkçe anlatım** | Her gramer konusu Türkçe açıklama ve sesli örneklerle; "Türklerin sık yaptığı hatalar" ve yanıltıcı kelimeler bölümleri |
| 🧠 **Aralıklı tekrar** | SM-2 tabanlı kelime destesi; zorlandığın kelimeler sık, bildiklerin seyrek gelir |
| ✍️ **Alıştırma türleri** | Çoktan seçmeli, yazma, boşluk doldurma, dinleyip seçme, dikte, cümle kurma |
| 🎧 **Dinleme ve telaffuz** | Cihazın kendi ses motoruyla Amerikan / İngiliz aksanı, ayarlanabilir hız |
| 🎯 **Seviye testleri** | Başlangıç seviye belirleme testi ve her seviyenin sonunda geçme sınavı |
| 🔥 **Motivasyon** | Günlük hedef, seri, XP, haftalık grafik, günlük hatırlatma |
| 📖 **Ek araçlar** | Çevrimdışı sözlük, 105 düzensiz fiil, 92 günlük konuşma kalıbı |
| 📱 **Her cihaz** | Telefon, tablet, yatay ekran, koyu tema; katlanabilirlerde masa ve kitap duruşu |

## Gizlilik ve güvenlik

- **İnternet izni yok.** Uygulama ağa hiç bağlanamaz; tüm içerik APK'nın içindedir.
- Hesap, reklam, analitik ya da takip kodu yoktur. İlerleme yalnızca cihazda (SQLite) tutulur.
- Sürümler R8 ile küçültülür, kayıt (log) çağrıları silinir, APK imzalıdır (sertifika: `CN=Mainstein`).
- İmza sertifikası SHA-256 parmak izi: `9F:75:84:0E:6E:63:41:FD:35:35:08:76:EA:9D:FB:4E:7B:BE:FF:38:79:17:CE:09:E5:81:49:92:05:CF:9E:7A`. CI her sürümde bunu doğrular; her Release'te APK'nın SHA-256 özeti (`.sha256` dosyası ve sürüm notu) bulunur.
- CI'daki tüm GitHub Actions adımları commit SHA'sına sabitlenmiştir; Dependabot yalnızca yama (patch) güncellemelerini otomatik birleştirir.
- Bağımlılıklar Dependabot ile haftalık güncellenir.

## Kurulum

1. [Releases](../../releases/latest) sayfasından `open-lingo-x.y.z.apk` dosyasını indir.
2. Telefonda dosyayı aç; gerekirse "bilinmeyen kaynaklardan yükleme" iznini ver.
3. Yeni sürümler aynı anahtarla imzalıdır, eskisinin üzerine kurulur ve ilerlemen korunur.

> Ses çıkmıyorsa: Ayarlar → Erişilebilirlik → Metin okuma çıkışı bölümünden İngilizce ses paketini indir.

## Geliştirme

Kotlin 2.5 · Jetpack Compose (Material 3) · AGP 9.5 · minSdk 26 · targetSdk 36

```bash
./gradlew testDebugUnitTest   # içerik doğrulama + ekran görüntüsü testleri (Robolectric/Roborazzi)
./gradlew assembleRelease
```

İçerik `app/src/main/assets/content/` altında düz metin dosyalarıdır; yeni ders ya da kelime eklemek için kod yazmak gerekmez:

| Dosya | Biçim |
|---|---|
| `vocab/A1.txt` | `# Konu` başlıkları, satırlar `word \| türkçe \| example sentence` |
| `grammar/A1.txt` | `## id \| English title \| Türkçe başlık`, paragraflar, `- madde`, `### alt başlık`, `> example = örnek`, `? soru \| doğru \| yanlış \| yanlış` |
| `reading/A1.txt` | `## id \| Title \| Başlık`, paragraflar, `?` soruları |
| `phrases.txt` | `# Kategori`, satırlar `english \| türkçe` |
| `irregular.txt` | `base \| past \| participle \| türkçe` |
| `placement.txt` | `SEVİYE \| soru \| doğru \| yanlış...` |

**Sürüm çıkarmak:** `version.txt` içindeki numarayı artırıp `main`'e göndermek yeterli; GitHub Actions imzalı APK'yı derleyip Release açar.

---
## Katkı ve lisans

Hata bildirimi ve önerilere açığız: [issue aç](https://github.com/Mainsteinn/open-lingo/issues). Güvenlik açıkları için [SECURITY.md](.github/SECURITY.md).

Kod [MIT lisansı](LICENSE) ile dağıtılır. Başlık yazı tipi: [Space Grotesk](https://github.com/floriankarsten/space-grotesk) (SIL Open Font License 1.1), APK içinde gömülüdür.

<p align="center">Mainstein</p>
