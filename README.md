# Open Lingo

Türkçe konuşanlar için **tamamen çevrimdışı** İngilizce öğrenme uygulaması (Android).

- **A1 → C2** altı seviye: konulara ayrılmış kelimeler, Türkçe anlatımlı gramer dersleri, okuma metinleri
- **Aralıklı tekrar** (SM-2 tabanlı) kelime destesi
- Kelime testleri: çoktan seçmeli, dinleyip seçme, yazma, boşluk doldurma
- **Dinleme ve dikte** pratiği, cihazın kendi metin okuma motoruyla telaffuz (ABD / İngiliz aksanı)
- Seviye belirleme testi ve her seviye için geçme sınavı
- Günlük hedef, seri, XP, istatistikler; sözlük ve günlük kalıplar
- İnternet izni yok, reklam yok, veri toplamaz

## Kurulum

[Releases](../../releases) sayfasından son `open-lingo-x.y.z.apk` dosyasını indirip telefonda açın
(bilinmeyen kaynaklardan yüklemeye izin vermeniz gerekebilir).

## Geliştirme

Kotlin + Jetpack Compose, minSdk 26. İçerik `app/src/main/assets/content/` altında düz metin dosyalarıdır:

| Dosya | Biçim |
|---|---|
| `vocab/A1.txt` | `# Konu` başlıkları, satırlar `word \| türkçe \| example sentence` |
| `grammar/A1.txt` | `## id \| English title \| Türkçe başlık`, paragraflar, `- madde`, `> example = örnek`, `? soru \| doğru \| yanlış \| yanlış` |
| `reading/A1.txt` | `## id \| Title \| Başlık`, paragraflar, `?` soruları |
| `phrases.txt` | `# Kategori`, satırlar `english \| türkçe` |
| `placement.txt` | `SEVİYE \| soru \| doğru \| yanlış...` |

`./gradlew testReleaseUnitTest` tüm içeriğin hatasız ayrıştırıldığını denetler.
`v*` etiketi gönderildiğinde GitHub Actions imzalı APK'yı derleyip Release'e ekler.

---
Mainstein
