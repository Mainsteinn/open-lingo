<p align="center"><img src="docs/banner.svg" alt="Open Lingo" width="100%"></p>

<p align="center">
  <b>Türkçe konuşanlar için tamamen çevrimdışı, reklamsız İngilizce öğrenme uygulaması.</b><br>
  Kelime, gramer, okuma, dinleme ve konuşma kalıpları tek uygulamada; her şey telefonunda kalır.
</p>

<p align="center">
  <a href="https://github.com/Mainsteinn/open-lingo/releases/latest"><strong>APK'yı indir</strong></a> ·
  <a href="#neler-var">Özellikler</a> ·
  <a href="#kurulum">Kurulum</a> ·
  <a href="#geliştirme">Geliştirme</a>
</p>

<p align="center">
  <a href="https://github.com/Mainsteinn/open-lingo/releases/latest"><img alt="Sürüm" src="https://img.shields.io/github/v/release/Mainsteinn/open-lingo?label=s%C3%BCr%C3%BCm&color=3949D6"></a>
  <a href="https://github.com/Mainsteinn/open-lingo/actions/workflows/android.yml"><img alt="Derleme" src="https://img.shields.io/github/actions/workflow/status/Mainsteinn/open-lingo/android.yml?branch=main&label=derleme"></a>
  <a href="LICENSE"><img alt="Lisans: MIT" src="https://img.shields.io/badge/lisans-MIT-lightgrey"></a>
  <img alt="Android 8 ve üzeri" src="https://img.shields.io/badge/Android-8%2B-3949D6">
  <img alt="İnternet gerekmez" src="https://img.shields.io/badge/internet-gerekmez-3949D6">
  <img alt="Reklam ve takip yok" src="https://img.shields.io/badge/reklam%20%26%20takip-yok-3949D6">
</p>

<p align="center">
  <img src="docs/screenshots/vocab-00.webp" width="24%" alt="Bugün ekranı">
  <img src="docs/screenshots/vocab-03.webp" width="24%" alt="Kelime listesi ve telaffuz">
  <img src="docs/screenshots/vocab-04.webp" width="24%" alt="Kelime testi">
  <img src="docs/screenshots/reading-04.webp" width="24%" alt="Okuma metni">
</p>
<p align="center">
  <img src="docs/screenshots/home-dark-00.webp" width="24%" alt="Koyu tema: Bugün">
  <img src="docs/screenshots/grammar-04.webp" width="24%" alt="Koyu tema: gramer dersi">
  <img src="docs/screenshots/grammar-05.webp" width="24%" alt="Koyu tema: alıştırma">
  <img src="docs/screenshots/home-dark-01.webp" width="24%" alt="Koyu tema: profil ve ilerleme">
</p>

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
- Hesap, reklam, analitik ya da takip kodu yoktur. İlerleme yalnızca cihazda tutulur.

<details>
<summary><strong>İmza ve derleme ayrıntıları</strong></summary>

- Sürümler GitHub Actions'ta derlenir, R8 ile küçültülür, kayıt (log) çağrıları silinir ve `CN=Mainstein` sertifikasıyla imzalanır. İmza sertifikasının SHA-256 parmak izi:

  ```
  9F:75:84:0E:6E:63:41:FD:35:35:08:76:EA:9D:FB:4E:7B:BE:FF:38:79:17:CE:09:E5:81:49:92:05:CF:9E:7A
  ```

  CI her sürümde bunu doğrular; her Release'in sürüm notunda APK'nın SHA-256 özeti bulunur.
- Tüm GitHub Actions adımları commit SHA'sına sabitlenmiştir. Bağımlılıklar Dependabot ile haftalık güncellenir; yalnızca yama (patch) güncellemeleri otomatik birleşir.

</details>

## Kurulum

1. [Releases](../../releases/latest) sayfasından `open-lingo-x.y.z.apk` dosyasını indir.
2. Telefonda dosyayı aç; gerekirse "bilinmeyen kaynaklardan yükleme" iznini ver.
3. Yeni sürümler aynı anahtarla imzalıdır, eskisinin üzerine kurulur ve ilerlemen korunur.

> Ses çıkmıyorsa: Ayarlar → Erişilebilirlik → Metin okuma çıkışı bölümünden İngilizce ses paketini indir.

## Geliştirme

Kotlin · Jetpack Compose (Material 3) · AGP 9.5 · minSdk 26 · targetSdk 36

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

**Sürüm çıkarmak:** `app/build.gradle.kts` içindeki `versionName` ve `versionCode` değerlerini artırıp (`versionCode` = ana×10000 + ara×100 + yama, örn. 1.0.3 → 10003) `main`'e göndermek yeterli; GitHub Actions imzalı APK'yı derleyip Release açar.

## Katkı ve lisans

Hata bildirimi ve önerilere açığız: [issue aç](https://github.com/Mainsteinn/open-lingo/issues). Güvenlik açıkları için [SECURITY.md](.github/SECURITY.md).

Kod [MIT lisansı](LICENSE) ile dağıtılır, © 2026 Mainstein. Başlık yazı tipi: [Space Grotesk](https://github.com/floriankarsten/space-grotesk) (SIL Open Font License 1.1), APK içinde gömülüdür.
