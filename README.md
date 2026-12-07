# AeroOps Enterprise — Kurumsal Havaalanı PSS / DCS / FIDS / BHS / OCC Sistemi (Java)

Gerçek havacılık yazılım mimarisi (**Amadeus Altéa / Sabre PSS**, **SITA / Altéa DCS**, **FIDS**, **BHS**, **OCC**) esas alınarak geliştirilmiş masaüstü (Java Swing) uygulamasıdır.

[tanıtım video içi tıklayın](https://drive.google.com/file/d/1NlIoGVQQILkPg3zvhtuwLgIPa9scMsaS/view?usp=drivesdk)

## Gerçek Havacılık Modülleri
1. **FIDS (Flight Information Display System):** Canlı yerel ve UTC (ZULU) saatli, renk kodlu, filtrelemeli havaalanı uçuş bilgi ekranı.
2. **PSS (Passenger Service System):**
   - Dinamik Fiyatlandırma (Yield Management — doluluk oranına göre otomatik fiyat çarpanı)
   - Ücret Paketleri (EcoFly, ExtraFly, PrimeFly, Business Class)
   - Yolcu Tipleri (ADT Yetişkin, CHD Çocuk, INF Bebek)
   - IATA 13 haneli E-Bilet No (havayolu muhasebe kodlu: TK=235, PC=624, VF=204, LH=220, BA=125, EK=176) ve 6 haneli PNR
   - IATA SSR Özel Hizmet Kodları (VGML, GFML, CHML, WCHR, UMNR, PETC)
   - Sadakat Programı (Miles&Smiles / FFP — mil kazanma, otomatik statü yükseltme ve mil ile indirim)
3. **DCS (Departure Control System):**
   - Etkileşimli 2D Uçak Koltuk Haritası (B737-800, A321neo, B787-9 Dreamliner, A350-900; Business 2-2, Economy 3-3, Acil Çıkış sıraları)
   - Online/Kontuar Check-in, Biniş Sıra No (SEQ) ve Boarding Group (Group 1-4) atama
   - Bagaj Yönetimi (BHS) ve 10 haneli IATA Bagaj Etiketi (Bag Tag) üretimi
   - Tarayıcıda açılıp yazdırılabilen **HTML Biniş Kartı (Boarding Pass)** oluşturma
   - Paket kurallarına göre otomatik iptal ve iade (Refund) hesaplama
4. **Gate (Kapı Biniş Tarayıcısı):** PNR/E-Bilet tarama simülasyonu, canlı biniş ilerleme çubuğu, yanlış kapı / mükerrer tarama / eksik check-in güvenlik engeli.
5. **OCC (Operations Control Center — Admin Paneli):**
   - Yönetici Şifresi: `admin123`
   - Yeni uçuş planlama, rötar/kapı/kontuar/durum güncelleme (FIDS ekranına anlık yansır)
   - Uçuş bazlı yolcu manifestosu ve **Excel uyumlu CSV dışa aktarma**
   - Finansal Ciro, Ek Hizmet Geliri, İade ve Ortalama Doluluk (Load Factor) Analiz Paneli
   - Sistem Denetim Kayıtları (`aeroops_data/audit_log.txt`)

## IntelliJ IDEA'da Çalıştırma
1. ZIP dosyasını bir klasöre çıkartın.
2. IntelliJ IDEA -> **Open** -> `HavaalaniBiletSistemi` klasörünü seçin.
3. Sağ üstte JDK uyarısı çıkarsa bilgisayarınızdaki JDK'yı (Java 17 / 21 / 27) seçin.
4. `src/Main.java` dosyasını açıp yeşil **Run (▶)** butonuna basın.

## Hazır Test Bilgileri
- **Admin (OCC) Şifresi:** `admin123`
- **Örnek Miles&Smiles Kartları:** `TK100001` (Elite Plus), `TK100002` (Elite), `TK100003` (Classic Plus), `TK100004` (Classic)

- # Havaalanı Bilet Sistemi — Grup Görev Dağılımı
- GitHub Sorumlusu (Ahmed Talha Yağar): Repo oluşturma, commit düzeni ve branch yönetimi.
- Tasarım Sorumlusu (Ortak Görev): UML sınıf diyagramı, sınıf ve arayüz (UI) tasarımı.
- Test ve Kalite Sorumlusu (Ege Hüseyinoğlu): Birim testleri (unit test), hata ayıklama (debugging) ve refaktör.
- Dokümantasyon Sorumlusu (Yasin Eröz): README.md dosyası, proje raporu ve sunum hazırlığı.
