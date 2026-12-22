# AeroOps 1.0 · Havaalanı Bilet Sistemi

**KYZ205 · Grup 2** — Java 17 ve Swing ile geliştirdiğimiz masaüstü uygulamasında uçuş aramadan kapıda biniş kontrolüne kadar bir yolcunun işlemlerini takip edebilirsiniz. Uygulama eğitim amaçlıdır. Gerçek bilet düzenlemez ve ödeme almaz.

[Sunumu indir (PDF)](https://github.com/TalhaAhmedYa/-kyz205-proje-grup-2/raw/refs/heads/main/docs/AeroOps_Binis_Sunumu.pdf) · [PDF’yi GitHub’da görüntüle](docs/AeroOps_Binis_Sunumu.pdf) · [PowerPoint sunumunu indir](https://github.com/TalhaAhmedYa/-kyz205-proje-grup-2/raw/refs/heads/main/docs/AeroOps_Binis_Sunumu.pptx) · [Uygulamayı indir (JAR)](https://github.com/TalhaAhmedYa/-kyz205-proje-grup-2/raw/refs/heads/main/AeroOps.jar)

![AeroOps ana ekranında Ankara Esenboğa – Belgrad seferi](docs/ana-ekran.png)

## Çalıştırma

Masaüstü desteği olan Java 17 veya üstünü kullanın. İndirdiğiniz `AeroOps.jar` dosyasını yazılabilir bir klasöre taşıyın. O klasörde aşağıdaki komutu çalıştırın.

```sh
java -jar AeroOps.jar
```

IntelliJ IDEA'da **File → Open** ile `src` klasörünü içeren proje kökünü açın. Project SDK için JDK 17 veya üstünü seçin. Gerekirse `src` klasörünü **Mark Directory as → Sources Root** olarak işaretleyin. [Main.java](src/Main.java) içindeki `main` metodunu çalıştırın.

Uygulama uçuşları, yolcu bilgilerini ve biletleri çalışma klasöründeki `aeroops_data` dizinine kaydeder. Yalnızca örnek veri girin. Yeni bir deneme için farklı bir çalışma klasörü kullanın.

## Ankara Esenboğa – Belgrad örneği

1. Ana ekranda **Ankara Esenboğa → Belgrad** kısayolunu açın. Saat 07.45'te kalkan **AO205** seferini seçin.
2. Tek yön, yetişkin ve **ExtraFly** seçenekleriyle ilerleyin. Örnek yolcu Deniz Kaya, belge numarası `DEMO205`, e-posta `demo@example.com`, telefon `05000000000`.
3. **8A** koltuğunu seçin. Ek hizmet veya mil kullanmadan satışı tamamlayın. İlk satışta 3.200 TL taban ücretin 1,25 katsayısıyla çarpılması ve 980 TL vergi ve harcın eklenmesiyle toplam **4.980 TL** oluşur.
4. Oluşan PNR kodunu not edin. **Biletlerim ve check-in** ekranında bileti açıp check-in işlemini tamamlayın. Biniş kartında **D05** kapısını kontrol edin.
5. **Personel → Kapı kontrolü** ekranında AO205'i seçin. Aynı PNR'ı iki kez okutun. İlk işlem binişi kaydeder, ikinci işlem mükerrer tarama uyarısı verir.

Personel ekranlarının örnek parolası `admin123`. Örnek mil kartları `TK100001`, `TK100002`, `TK100003` ve `TK100004`.

## Kod yapısı

| Bölüm | Görevi |
| --- | --- |
| [Model](src/com/aeroops/model) | Uçuş, yolcu, bilet, ücret paketi, sadakat ve özel hizmet bilgilerini temsil eder. |
| [AirportService](src/com/aeroops/service/AirportService.java) | Fiyatı hesaplar, satışı kaydeder, koltuk ve kapı kontrollerini yapar. |
| [DataStore](src/com/aeroops/storage/DataStore.java) | Yerel kayıtları okur ve yazar. Biniş kartı ve yolcu listesi çıktısı üretir. |
| [Swing arayüzü](src/com/aeroops/ui) | Yolcu ekranlarını, uçuş panosunu, kapı kontrolünü ve operasyon merkezini içerir. |

## Testler

[BookingPanelTestSuite](tests/com/aeroops/test/BookingPanelTestSuite.java) giriş doğrulama, tarih aralığı ve uçuş filtreleri için 29 kontrol içerir. [BoardingTest](tests/com/aeroops/test/BoardingTest.java) Ankara–Belgrad satışını, kaydın yeniden okunmasını ve dört kapı senaryosunu gerçek servis sınıfıyla sınar.

PowerShell'de proje kökünden çalıştırın. Kapı testi her çalıştırmada ayrı bir geçici dizin kullanır.

```powershell
$classes = Join-Path $PWD 'out'
$files = (Get-ChildItem src,tests -Recurse -Filter *.java).FullName
javac -encoding UTF-8 --release 17 -d $classes $files
java -cp $classes com.aeroops.test.BookingPanelTestSuite
$demo = New-Item -ItemType Directory -Path (Join-Path $env:TEMP ([guid]::NewGuid().ToString()))
Push-Location $demo.FullName
try { java -cp $classes com.aeroops.test.BoardingTest } finally { Pop-Location }
```

## Ekip ve belgeler

| Ekip üyesi | Sorumluluk |
| --- | --- |
| Ahmed Talha Yağar | GitHub deposu, dallar ve commit düzeni |
| Ege Hüseyinoğlu | Birim testleri, hata ayıklama ve kod düzenleme |
| Yasin Eröz | README, proje raporu ve sunum |
| Ortak görev | UML sınıf diyagramı, sınıflar ve kullanıcı arayüzü |

[Görev dağılımı](docs/Gorevler.md) · [Test ve kalite sunumu](Havaalanı%20Bilet%20Sistemi%20—%20Test%20ve%20Kalite%20Sunumu.pdf) · [Tanıtım videosu](video.mp4) · [Google Drive üzerinden izle](https://drive.google.com/file/d/1NlIoGVQQILkPg3zvhtuwLgIPa9scMsaS/view?usp=drivesdk)
