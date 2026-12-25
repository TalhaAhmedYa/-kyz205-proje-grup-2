package com.aeroops.test;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * ============================================================================
 * AEROOPS HAVAALANI BİLET SİSTEMİ - TEST, HATA AYIKLAMA VE REFAKTÖR PAKETİ
 * ============================================================================
 * Proje        : Havaalanı Bilet Sistemi (AeroOps)
 * Hedef Sınıf  : com.aeroops.ui.BookingPanel
 * Sorumlu      : Ege Hüseyinoğlu — Test ve Kalite Sorumlusu
 * Görev Kapsamı: Birim Testleri (Unit Test), Hata Ayıklama (Debugging), Refaktör
 * Java Sürümü  : Java 17+ (Harici kütüphane / JUnit bağımlılığı gerektirmez)
 *
 * ----------------------------------------------------------------------------
 * 1. HATA AYIKLAMA (DEBUGGING) RAPORU — BookingPanel.java Analizi
 * ----------------------------------------------------------------------------
 * [BUG-01] NullPointerException Riski (Unboxing Hatası):
 *          updateSummary() ve completeBooking() içinde
 *          `(Integer) extraBagCombo.getSelectedItem()` ve
 *          `(Integer) redeemMilesSpinner.getValue()` değerleri null geldiğinde
 *          primitive `int` dönüşümü sırasında NullPointerException fırlatır.
 *          -> Çözüm: safeExtraBaggage() ve safeRedeemMiles() null-safe metotları.
 *
 * [BUG-02] Rota IATA Kodu Ayrıştırma Hatası:
 *          `flight.getOrigin().split(" ")[0]` ifadesi origin/destination null,
 *          boş veya baştan boşluklu (" IST İstanbul") geldiğinde NPE ya da
 *          boş metin üretmektedir.
 *          -> Çözüm: extractAirportCode() ile trim + regex ("\\s+") + "---" yedeği.
 *
 * [BUG-03] Tarih Aralığı Doğrulama ve Sessiz Hata Yutma (Swallowed Exception):
 *          openFlightFilterDialog() içinde başlangıç > bitiş tarih kontrolü yoktur.
 *          Ayrıca `LocalDate.parse(f.getDepartureDate())` bloğundaki boş catch
 *          hatayı yutarak bozuk tarihli uçuşları geçerli (`okDate = true`) sayar.
 *          -> Çözüm: validateDateRange() ve bozuk tarihli uçuşları eleyen filterFlights().
 *
 * [BUG-04] Çoklu Uçuş (Gidiş-Dönüş / Aktarmalı) Tutarsızlığı ve Eksik Dinleyici:
 *          tripTypeCombo ve leg2Combo üzerinde ActionListener tanımlı değildir;
 *          Gidiş-Dönüş veya Aktarmalı seçiminde 2. uçuş seçilmeden ("YOK") veya
 *          1. uçuşla aynı sefer seçilerek rezervasyon gönderilebilmektedir.
 *          -> Çözüm: validateBookingInput() içinde 2. uçuş zorunluluk ve tekillik kontrolü.
 *
 * [BUG-05] Form & APIS Ön Doğrulama Eksikliği:
 *          Yolcu adı, TC/Pasaport no, pasaport son kullanma tarihi (süresi dolmuş/hatalı),
 *          eksik vize durumu ("Vize Gerekli (Eksik)") ve e-posta formatı servis
 *          katmanına iletilmeden önce arayüzde doğrulanmamaktadır.
 *          -> Çözüm: Kapsamlı ve çoklu hata listesi döndüren validateBookingInput().
 *
 * [BUG-06] extractFlightCode() Sınır Değer Hatası:
 *          Yalnızca boşluk içeren ("   ") veya baştan ayraçlı (" - ESB -> IST", idx == 0)
 *          girdilerde "YOK" yerine bozuk metin dönmektedir.
 *          -> Çözüm: Trim sonrası boşluk, önek ve `idx <= 0` koruması.
 *
 * [BUG-07] Türkçe Locale (I/ı) Büyük-Küçük Harf Arama Hatası:
 *          openFlightFilterDialog() içindeki `toLowerCase()` çağrısı locale
 *          belirtmediği için tr-TR JVM ortamında "IST" -> "ıst" dönüşümü yapar
 *          ve "ist" aramasında İstanbul uçuşlarını kaçırabilir.
 *          -> Çözüm: Locale.ROOT ile normalize edilmiş tutarlı metin araması.
 *
 * ----------------------------------------------------------------------------
 * 2. REFAKTÖR (REFACTORING) MİMARİSİ
 * ----------------------------------------------------------------------------
 * BookingPanel.java (~520 satır) içerisinde Swing UI bileşenlerine sıkı bağlı
 * (tightly coupled) olan dönüşüm, filtreleme ve doğrulama mantığı; bağımsız,
 * saf (pure), null-safe ve deterministik test edilebilir `BookingLogic` sınıfına
 * ayrıştırılmıştır.
 *
 * ----------------------------------------------------------------------------
 * 3. ÇALIŞTIRMA TALİMATI (Terminal / VS Code / CI)
 * ----------------------------------------------------------------------------
 *   Proje içinde (src/com/aeroops/test/BookingPanelTestSuite.java):
 *     javac -encoding UTF-8 src/com/aeroops/test/BookingPanelTestSuite.java
 *     java  -cp src com.aeroops.test.BookingPanelTestSuite
 * ============================================================================
 */
public class BookingPanelTestSuite {

    // ========================================================================
    // BÖLÜM 1: REFAKTÖR EDİLMİŞ İŞ MANTIĞI (UI'DAN AYRIŞTIRILMIŞ SAF KATMAN)
    // ========================================================================

    /**
     * {@code BookingPanel} arayüzünden ayrıştırılmış, Swing bağımlılığı olmayan
     * iş kuralları, veri dönüşümleri, filtreleme ve APIS/form doğrulama sınıfı.
     */
    public static final class BookingLogic {

        private static final Pattern EMAIL_PATTERN =
                Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

        private static final Pattern DOC_NO_PATTERN =
                Pattern.compile("^[A-Za-z0-9]{5,20}$");

        private BookingLogic() {
            // Utility sınıfı — örneklenemez
        }

        /** Uçuş filtreleme ve eşleştirme testleri için hafif, değişmez uçuş kaydı. */
        public record FlightRecord(
                String flightNumber,
                String airline,
                String origin,
                String destination,
                String departureDate,
                String estimatedTime,
                double dynamicBasePrice,
                String status // SCHEDULED, BOARDING, DELAYED, DEPARTED, CANCELLED
        ) {}

        /** Tarih aralığı doğrulama çıktısı. */
        public record DateRangeResult(
                boolean valid,
                LocalDate start,
                LocalDate end,
                String errorMessage
        ) {}

        /** Biletleme öncesi form girdilerini tek yapıda toplayan DTO. */
        public record BookingFormInput(
                String leg1FlightNo,
                String tripTypeCode,
                String leg2FlightNo,
                String passengerName,
                String docNo,
                String passportExpiry,
                String visaStatusCode,
                String email,
                Integer extraBaggageKg,
                Integer redeemMiles
        ) {}

        /** Form ve APIS doğrulama sonucu (geçerlilik + tüm hata mesajları). */
        public record ValidationResult(boolean valid, List<String> errors) {
            public ValidationResult {
                errors = errors == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(errors));
            }
        }

        /**
         * Yolcu tipi Türkçe seçim etiketini IATA PTC (Passenger Type Code) koduna çevirir.
         *
         * @param selectedLabel ComboBox seçimi (ör. "Çocuk (%25 İndirim)")
         * @return {@code "ADT"}, {@code "CHD"} veya {@code "INF"}
         */
        public static String getPaxTypeCode(String selectedLabel) {
            if (selectedLabel == null || selectedLabel.isBlank()) {
                return "ADT";
            }
            String normalized = selectedLabel.trim();
            if (normalized.startsWith("Çocuk")) {
                return "CHD";
            }
            if (normalized.startsWith("Bebek")) {
                return "INF";
            }
            return "ADT";
        }

        /**
         * Seyahat tipi Türkçe etiketini sistem sabit koduna dönüştürür.
         */
        public static String mapTripType(String trLabel) {
            if (trLabel == null) {
                return "ONE_WAY";
            }
            return switch (trLabel.trim()) {
                case "Gidiş-Dönüş" -> "ROUND_TRIP";
                case "Aktarmalı Uçuş" -> "CONNECTING";
                default -> "ONE_WAY";
            };
        }

        /**
         * Vize durumu Türkçe etiketini APIS sistem koduna dönüştürür.
         */
        public static String mapVisaStatus(String trLabel) {
            if (trLabel == null) {
                return "EXEMPT";
            }
            return switch (trLabel.trim()) {
                case "Geçerli Vize Var" -> "VALID_VISA";
                case "Vize Gerekli (Eksik)" -> "VISA_REQUIRED";
                default -> "EXEMPT";
            };
        }

        /**
         * [BUG-06 Düzeltmesi] 2. uçuş ComboBox etiketinden sefer kodunu güvenli ayıklar.
         * Null, boşluklu, önekli ("İkinci uçuş...") veya bozuk ayraçlı (" - ...") girdilerde "YOK" döner.
         */
        public static String extractFlightCode(String label) {
            if (label == null) {
                return "YOK";
            }
            String trimmed = label.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("İkinci uçuş")) {
                return "YOK";
            }
            int idx = trimmed.indexOf(" - ");
            if (idx == 0) {
                return "YOK";
            }
            if (idx > 0) {
                String code = trimmed.substring(0, idx).trim();
                return code.isEmpty() ? "YOK" : code;
            }
            if (trimmed.startsWith("-")) {
                return "YOK";
            }
            return trimmed;
        }

        /**
         * [BUG-02 Düzeltmesi] Havalimanı metninden (ör. "IST İstanbul") IATA kodunu null-safe ayıklar.
         */
        public static String extractAirportCode(String location) {
            if (location == null || location.isBlank()) {
                return "---";
            }
            String[] parts = location.trim().split("\\s+");
            return (parts.length > 0 && !parts[0].isEmpty()) ? parts[0] : "---";
        }

        /**
         * [BUG-01 Düzeltmesi] Ekstra bagaj ağırlığını null ve negatif değerlere karşı korur.
         */
        public static int safeExtraBaggage(Integer selectedValue) {
            if (selectedValue == null || selectedValue < 0) {
                return 0;
            }
            return selectedValue;
        }

        /**
         * [BUG-01 Düzeltmesi] Harcanacak mil miktarını null ve negatif değerlere karşı korur.
         */
        public static int safeRedeemMiles(Integer spinnerValue) {
            if (spinnerValue == null || spinnerValue < 0) {
                return 0;
            }
            return spinnerValue;
        }

        /**
         * [BUG-03 Düzeltmesi] Tarih aralığı metinlerini ISO-8601 (YYYY-AA-GG) formatına
         * ve mantıksal sıraya (start <= end) göre doğrular.
         */
        public static DateRangeResult validateDateRange(String startTxt, String endTxt) {
            LocalDate start = null;
            LocalDate end = null;
            try {
                if (startTxt != null && !startTxt.isBlank()) {
                    start = LocalDate.parse(startTxt.trim());
                }
                if (endTxt != null && !endTxt.isBlank()) {
                    end = LocalDate.parse(endTxt.trim());
                }
            } catch (DateTimeParseException ex) {
                return new DateRangeResult(false, null, null, "Hatalı tarih formatı (YYYY-AA-GG olmalıdır).");
            }

            if (start != null && end != null && start.isAfter(end)) {
                return new DateRangeResult(false, start, end, "Başlangıç tarihi bitiş tarihinden sonra olamaz.");
            }
            return new DateRangeResult(true, start, end, null);
        }

        /**
         * [BUG-03 & BUG-07 Düzeltmesi] Uçuşları durum, rota, havayolu, serbest metin
         * ve tarih aralığına göre deterministik biçimde filtreler.
         * İptal/kalkmış ve bozuk tarihli seferleri dışarıda bırakır.
         */
        public static List<FlightRecord> filterFlights(
                List<FlightRecord> allFlights,
                String originFilter,
                String destFilter,
                String airlineFilter,
                String searchQuery,
                LocalDate startDate,
                LocalDate endDate
        ) {
            List<FlightRecord> result = new ArrayList<>();
            if (allFlights == null || allFlights.isEmpty()) {
                return result;
            }

            String q = normalizeForSearch(searchQuery);

            for (FlightRecord f : allFlights) {
                if (f == null) {
                    continue;
                }
                if ("CANCELLED".equalsIgnoreCase(f.status()) || "DEPARTED".equalsIgnoreCase(f.status())) {
                    continue;
                }

                boolean okOrigin = isAllOption(originFilter) || Objects.equals(f.origin(), originFilter);
                boolean okDest = isAllOption(destFilter) || Objects.equals(f.destination(), destFilter);
                boolean okAirline = isAllOption(airlineFilter) || Objects.equals(f.airline(), airlineFilter);

                boolean okQuery = q.isEmpty()
                        || normalizeForSearch(f.flightNumber()).contains(q)
                        || normalizeForSearch(f.origin()).contains(q)
                        || normalizeForSearch(f.destination()).contains(q)
                        || normalizeForSearch(f.airline()).contains(q);

                boolean okDate = isFlightDateWithinRange(f.departureDate(), startDate, endDate);

                if (okOrigin && okDest && okAirline && okQuery && okDate) {
                    result.add(f);
                }
            }
            return result;
        }

        /**
         * Tarih aralığı ve filtrelere uyan ilk aktif uçuşu otomatik atama için döndürür.
         */
        public static FlightRecord findFirstMatchingFlight(
                List<FlightRecord> flights,
                String originFilter,
                String destFilter,
                String airlineFilter,
                String searchQuery,
                LocalDate startDate,
                LocalDate endDate
        ) {
            List<FlightRecord> matched = filterFlights(
                    flights, originFilter, destFilter, airlineFilter, searchQuery, startDate, endDate
            );
            return matched.isEmpty() ? null : matched.get(0);
        }

        /**
         * [BUG-04 & BUG-05 Düzeltmesi] Rezervasyon öncesinde tüm zorunlu alanları,
         * APIS pasaport/vize kurallarını, e-posta biçimini ve 2. uçuş tutarlılığını doğrular.
         */
        public static ValidationResult validateBookingInput(BookingFormInput input, LocalDate referenceToday) {
            List<String> errors = new ArrayList<>();
            if (input == null) {
                errors.add("Rezervasyon formu verisi boş olamaz.");
                return new ValidationResult(false, errors);
            }

            LocalDate today = (referenceToday != null) ? referenceToday : LocalDate.now();

            if (input.leg1FlightNo() == null || input.leg1FlightNo().isBlank()) {
                errors.add("Aktif bir uçuş seçilmelidir.");
            }
            if (input.passengerName() == null || input.passengerName().trim().length() < 3) {
                errors.add("Yolcu adı soyadı en az 3 karakter olmalıdır.");
            }
            if (input.docNo() == null || !DOC_NO_PATTERN.matcher(input.docNo().trim()).matches()) {
                errors.add("Geçerli bir TC Kimlik veya Pasaport numarası (5-20 alfanümerik karakter) girilmelidir.");
            }

            if (input.passportExpiry() != null && !input.passportExpiry().isBlank()) {
                try {
                    LocalDate expiry = LocalDate.parse(input.passportExpiry().trim());
                    if (expiry.isBefore(today)) {
                        errors.add("Pasaport geçerlilik süresi dolmuş.");
                    }
                } catch (DateTimeParseException ex) {
                    errors.add("Pasaport geçerlilik tarihi formatı hatalı (YYYY-AA-GG).");
                }
            }

            if ("VISA_REQUIRED".equals(input.visaStatusCode())) {
                errors.add("Vize gerekli (eksik) durumu ile biletleme onaylanamaz.");
            }

            if (input.email() != null && !input.email().isBlank()
                    && !EMAIL_PATTERN.matcher(input.email().trim()).matches()) {
                errors.add("E-posta adresi geçersiz formatta.");
            }

            if ("ROUND_TRIP".equals(input.tripTypeCode()) || "CONNECTING".equals(input.tripTypeCode())) {
                String leg2 = input.leg2FlightNo();
                if (leg2 == null || leg2.isBlank() || "YOK".equalsIgnoreCase(leg2.trim())) {
                    errors.add("Gidiş-Dönüş veya Aktarmalı uçuşta 2. uçuş seçilmelidir.");
                } else if (input.leg1FlightNo() != null
                        && input.leg1FlightNo().trim().equalsIgnoreCase(leg2.trim())) {
                    errors.add("2. uçuş, 1. uçuş ile aynı sefer numarası olamaz.");
                }
            }

            if (input.extraBaggageKg() != null && input.extraBaggageKg() < 0) {
                errors.add("Ek bagaj ağırlığı negatif olamaz.");
            }
            if (input.redeemMiles() != null && input.redeemMiles() < 0) {
                errors.add("Harcanacak mil miktarı negatif olamaz.");
            }

            return new ValidationResult(errors.isEmpty(), errors);
        }

        private static boolean isAllOption(String filterValue) {
            return filterValue == null || filterValue.isBlank() || filterValue.startsWith("Tüm ");
        }

        private static boolean isFlightDateWithinRange(String departureDate, LocalDate start, LocalDate end) {
            if (start == null && end == null) {
                return true;
            }
            if (departureDate == null || departureDate.isBlank()) {
                return false;
            }
            try {
                LocalDate flightDate = LocalDate.parse(departureDate.trim());
                if (start != null && flightDate.isBefore(start)) {
                    return false;
                }
                if (end != null && flightDate.isAfter(end)) {
                    return false;
                }
                return true;
            } catch (DateTimeParseException ex) {
                // [BUG-03] Bozuk tarihli uçuşlar artık sessizce geçerli sayılmaz
                return false;
            }
        }

        /** [BUG-07] Türkçe 'İ'/'I' dönüşüm çakışmalarını önleyen normalize arama yardımcısı. */
        private static String normalizeForSearch(String text) {
            if (text == null) {
                return "";
            }
            return text.trim()
                    .replace('İ', 'I')
                    .replace('ı', 'i')
                    .toLowerCase(Locale.ROOT);
        }
    }

    // ========================================================================
    // BÖLÜM 2: BAĞIMSIZ BİRİM TEST MOTORU (CI / GITHUB ACTIONS UYUMLU)
    // ========================================================================

    private static int totalTests = 0;
    private static int passedTests = 0;
    private static int failedTests = 0;
    private static final List<String> failureLogs = new ArrayList<>();

    private static void runTest(String testId, String description, Runnable testBody) {
        totalTests++;
        long startNs = System.nanoTime();
        try {
            testBody.run();
            passedTests++;
            double elapsedMs = (System.nanoTime() - startNs) / 1_000_000.0;
            System.out.printf("  [PASS] %-7s | %-66s | %6.2f ms%n", testId, description, elapsedMs);
        } catch (AssertionError | Exception ex) {
            failedTests++;
            double elapsedMs = (System.nanoTime() - startNs) / 1_000_000.0;
            System.out.printf("  [FAIL] %-7s | %-66s | %6.2f ms%n", testId, description, elapsedMs);
            failureLogs.add(testId + " (" + description + ") -> " + ex.getMessage());
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + " | Beklenen: [" + expected + "], Gelen: [" + actual + "]");
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message + " | Beklenen: true, Gelen: false");
        }
    }

    private static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message + " | Beklenen: false, Gelen: true");
        }
    }

    private static void assertNotNull(Object obj, String message) {
        if (obj == null) {
            throw new AssertionError(message + " | Beklenen: null değil, Gelen: null");
        }
    }

    private static void assertNull(Object obj, String message) {
        if (obj != null) {
            throw new AssertionError(message + " | Beklenen: null, Gelen: [" + obj + "]");
        }
    }

    // ========================================================================
    // BÖLÜM 3: ÖRNEK TEST VERİ SETİ (FIXTURE)
    // ========================================================================

    private static List<BookingLogic.FlightRecord> buildSampleFlights() {
        return List.of(
                new BookingLogic.FlightRecord("TK101", "Turkish Airlines", "IST İstanbul", "ESB Ankara", "2026-12-26", "09:30", 1850.0, "SCHEDULED"),
                new BookingLogic.FlightRecord("PC202", "Pegasus", "SAW İstanbul", "ADB İzmir", "2026-12-27", "14:15", 1200.0, "BOARDING"),
                new BookingLogic.FlightRecord("TK303", "Turkish Airlines", "ESB Ankara", "BEG Belgrad", "2026-12-29", "18:00", 4900.0, "SCHEDULED"),
                new BookingLogic.FlightRecord("VF404", "AJet", "ESB Ankara", "IST İstanbul", "2026-12-26", "11:00", 1400.0, "CANCELLED"),
                new BookingLogic.FlightRecord("TK505", "Turkish Airlines", "IST İstanbul", "AYT Antalya", "2026-12-26", "08:00", 1600.0, "DEPARTED"),
                new BookingLogic.FlightRecord("XX999", "TestAir", "IST İstanbul", "ESB Ankara", "HATALI-TARIH", "22:00", 999.0, "SCHEDULED")
        );
    }

    // ========================================================================
    // BÖLÜM 4: BİRİM TEST SENARYOLARI (20 TEST VAKASI)
    // ========================================================================

    public static void main(String[] args) {
        long suiteStartNs = System.nanoTime();

        System.out.println("==================================================================================================");
        System.out.println("  AEROOPS HAVAALANI BİLET SİSTEMİ — BİRİM TEST VE KALİTE GÜVENCE RAPORU");
        System.out.println("  Hedef Sınıf    : com.aeroops.ui.BookingPanel");
        System.out.println("  Test Sorumlusu : Ege Hüseyinoğlu (Test ve Kalite Sorumlusu)");
        System.out.println("==================================================================================================");

        // --------------------------------------------------------------------
        // GRUP 1: IATA PTC, SEYAHAT TİPİ VE VİZE DÖNÜŞÜMLERİ
        // --------------------------------------------------------------------
        System.out.println("\n[GRUP 1] Yolcu Tipi, Seyahat Tipi ve Vize Eşleme Testleri");

        runTest("UT-01", "Yolcu tipi Türkçe etiketlerinden IATA PTC kod dönüşümü", () -> {
            assertEquals("ADT", BookingLogic.getPaxTypeCode("Yetişkin"), "Yetişkin -> ADT");
            assertEquals("CHD", BookingLogic.getPaxTypeCode("Çocuk (%25 İndirim)"), "Çocuk -> CHD");
            assertEquals("INF", BookingLogic.getPaxTypeCode("Bebek (%85 İndirim)"), "Bebek -> INF");
            assertEquals("ADT", BookingLogic.getPaxTypeCode(null), "Null -> ADT");
            assertEquals("ADT", BookingLogic.getPaxTypeCode("   "), "Boş -> ADT");
        });

        runTest("UT-02", "Seyahat tipi etiketlerinden sistem kodu eşlemesi", () -> {
            assertEquals("ONE_WAY", BookingLogic.mapTripType("Tek Yön"), "Tek Yön");
            assertEquals("ROUND_TRIP", BookingLogic.mapTripType("Gidiş-Dönüş"), "Gidiş-Dönüş");
            assertEquals("CONNECTING", BookingLogic.mapTripType("Aktarmalı Uçuş"), "Aktarmalı");
            assertEquals("ONE_WAY", BookingLogic.mapTripType(null), "Null -> ONE_WAY");
            assertEquals("ONE_WAY", BookingLogic.mapTripType("Bilinmeyen"), "Bilinmeyen -> ONE_WAY");
        });

        runTest("UT-03", "Vize durumu etiketlerinden APIS kodu eşlemesi", () -> {
            assertEquals("EXEMPT", BookingLogic.mapVisaStatus("Vize Muaf"), "Vize Muaf");
            assertEquals("VALID_VISA", BookingLogic.mapVisaStatus("Geçerli Vize Var"), "Geçerli Vize");
            assertEquals("VISA_REQUIRED", BookingLogic.mapVisaStatus("Vize Gerekli (Eksik)"), "Eksik Vize");
            assertEquals("EXEMPT", BookingLogic.mapVisaStatus(null), "Null -> EXEMPT");
        });

        // --------------------------------------------------------------------
        // GRUP 2: NULL-SAFETY VE SINIR DEĞER KORUMALARI (BUG-01, BUG-02, BUG-06)
        // --------------------------------------------------------------------
        System.out.println("\n[GRUP 2] Null-Safety ve Sınır Değer Testleri (BUG-01, BUG-02, BUG-06)");

        runTest("UT-04", "[BUG-01] Ekstra bagaj null ve negatif değer koruması", () -> {
            assertEquals(0, BookingLogic.safeExtraBaggage(null), "Null bagaj 0 dönmeli");
            assertEquals(0, BookingLogic.safeExtraBaggage(-15), "Negatif bagaj 0 dönmeli");
            assertEquals(0, BookingLogic.safeExtraBaggage(0), "Sıfır bagaj korunmalı");
            assertEquals(30, BookingLogic.safeExtraBaggage(30), "Geçerli bagaj korunmalı");
        });

        runTest("UT-05", "[BUG-01] Harcanacak mil null ve negatif değer koruması", () -> {
            assertEquals(0, BookingLogic.safeRedeemMiles(null), "Null mil 0 dönmeli");
            assertEquals(0, BookingLogic.safeRedeemMiles(-500), "Negatif mil 0 dönmeli");
            assertEquals(2500, BookingLogic.safeRedeemMiles(2500), "Geçerli mil korunmalı");
        });

        runTest("UT-06", "[BUG-02] Havalimanı IATA kodu null ve boşluk koruması", () -> {
            assertEquals("IST", BookingLogic.extractAirportCode("IST İstanbul"), "Standart format");
            assertEquals("ESB", BookingLogic.extractAirportCode("   ESB   Ankara  "), "Baştan/ortadan çoklu boşluk");
            assertEquals("---", BookingLogic.extractAirportCode(null), "Null girdi");
            assertEquals("---", BookingLogic.extractAirportCode("    "), "Boş girdi");
        });

        runTest("UT-07", "[BUG-06] 2. uçuş sefer kodu ayıklama sınır durumları", () -> {
            assertEquals("TK205", BookingLogic.extractFlightCode("TK205 - ESB -> IST (19:00)"), "Standart ComboBox metni");
            assertEquals("PC910", BookingLogic.extractFlightCode("PC910"), "Yalın sefer kodu");
            assertEquals("YOK", BookingLogic.extractFlightCode("İkinci uçuş eklenmesin"), "Varsayılan seçim");
            assertEquals("YOK", BookingLogic.extractFlightCode("  İkinci uçuş eklenmesin"), "Baştan boşluklu varsayılan");
            assertEquals("YOK", BookingLogic.extractFlightCode(null), "Null girdi");
            assertEquals("YOK", BookingLogic.extractFlightCode("     "), "Sadece boşluk");
            assertEquals("YOK", BookingLogic.extractFlightCode(" - ESB -> IST"), "Baştan ayraç (idx == 0)");
        });

        // --------------------------------------------------------------------
        // GRUP 3: TARİH ARALIĞI VE UÇUŞ FİLTRELEME (BUG-03, BUG-07)
        // --------------------------------------------------------------------
        System.out.println("\n[GRUP 3] Tarih Aralığı ve Uçuş Filtreleme Testleri (BUG-03, BUG-07)");

        runTest("UT-08", "[BUG-03] Başlangıç > Bitiş tarih aralığı reddedilmeli", () -> {
            var res = BookingLogic.validateDateRange("2026-12-30", "2026-12-25");
            assertFalse(res.valid(), "Ters aralık geçersiz olmalı");
            assertNotNull(res.errorMessage(), "Açıklayıcı hata mesajı dönmeli");
        });

        runTest("UT-09", "[BUG-03] Hatalı tarih formatı (GG-AA-YYYY) yakalanmalı", () -> {
            var res = BookingLogic.validateDateRange("26-12-2026", "2026-12-30");
            assertFalse(res.valid(), "Yanlış tarih formatı reddedilmeli");
            assertNotNull(res.errorMessage(), "Format uyarısı dönmeli");
        });

        runTest("UT-10", "Geçerli ve eşit sınır tarih aralığı onaylanmalı", () -> {
            var res = BookingLogic.validateDateRange("2026-12-26", "2026-12-26");
            assertTrue(res.valid(), "Aynı gün aralığı geçerli olmalı");
            assertEquals(LocalDate.of(2026, 12, 26), res.start(), "Başlangıç eşleşmeli");
            assertEquals(LocalDate.of(2026, 12, 26), res.end(), "Bitiş eşleşmeli");
            assertNull(res.errorMessage(), "Hata mesajı null olmalı");
        });

        runTest("UT-11", "[BUG-03] CANCELLED, DEPARTED ve bozuk tarihli uçuşlar elenmeli", () -> {
            List<BookingLogic.FlightRecord> filtered = BookingLogic.filterFlights(
                    buildSampleFlights(),
                    "Tüm Kalkış Yerleri", "Tüm Varış Yerleri", "Tüm Havayolları",
                    "",
                    LocalDate.of(2026, 12, 25), LocalDate.of(2026, 12, 31)
            );
            assertEquals(3, filtered.size(), "Yalnızca 3 aktif ve geçerli tarihli uçuş dönmeli");
            assertTrue(filtered.stream().noneMatch(f -> f.flightNumber().equals("VF404")), "CANCELLED elenmeli");
            assertTrue(filtered.stream().noneMatch(f -> f.flightNumber().equals("TK505")), "DEPARTED elenmeli");
            assertTrue(filtered.stream().noneMatch(f -> f.flightNumber().equals("XX999")), "Bozuk tarihli elenmeli");
        });

        runTest("UT-12", "[BUG-07] Türkçe locale (IST/ist, İzmir/izmir) arama tutarlılığı", () -> {
            Locale originalLocale = Locale.getDefault();
            try {
                Locale.setDefault(Locale.forLanguageTag("tr-TR"));
                List<BookingLogic.FlightRecord> byIst = BookingLogic.filterFlights(
                        buildSampleFlights(),
                        "Tüm Kalkış Yerleri", "Tüm Varış Yerleri", "Tüm Havayolları",
                        "ist",
                        LocalDate.of(2026, 12, 25), LocalDate.of(2026, 12, 31)
                );
                assertEquals(2, byIst.size(), "tr-TR altında 'ist' araması IST İstanbul (TK101) ve SAW İstanbul (PC202) bulmalı");
                assertTrue(byIst.stream().anyMatch(f -> f.flightNumber().equals("TK101")), "TK101 bulunmalı");
                assertTrue(byIst.stream().anyMatch(f -> f.flightNumber().equals("PC202")), "PC202 bulunmalı");

                List<BookingLogic.FlightRecord> byIzmir = BookingLogic.filterFlights(
                        buildSampleFlights(),
                        "Tüm Kalkış Yerleri", "Tüm Varış Yerleri", "Tüm Havayolları",
                        "izmir",
                        LocalDate.of(2026, 12, 25), LocalDate.of(2026, 12, 31)
                );
                assertEquals(1, byIzmir.size(), "tr-TR altında 'izmir' araması ADB İzmir (PC202) bulmalı");
                assertEquals("PC202", byIzmir.get(0).flightNumber(), "Eşleşen sefer PC202 olmalı");
            } finally {
                Locale.setDefault(originalLocale);
            }
        });

        runTest("UT-13", "Tarih aralığı ve rota filtresiyle ilk uçuş otomatik atama", () -> {
            var match = BookingLogic.findFirstMatchingFlight(
                    buildSampleFlights(),
                    "ESB Ankara", "BEG Belgrad", "Turkish Airlines",
                    "belgrad",
                    LocalDate.of(2026, 12, 28), LocalDate.of(2026, 12, 30)
            );
            assertNotNull(match, "Belgrad uçuşu bulunmalı");
            assertEquals("TK303", match.flightNumber(), "Doğru sefer atanmalı");

            var noMatch = BookingLogic.findFirstMatchingFlight(
                    buildSampleFlights(),
                    "ESB Ankara", "BEG Belgrad", "Turkish Airlines",
                    "",
                    LocalDate.of(2026, 12, 25), LocalDate.of(2026, 12, 27)
            );
            assertNull(noMatch, "Aralık dışında uçuş bulunmamalı");
        });

        // --------------------------------------------------------------------
        // GRUP 4: FORM, APIS VE ÇOKLU UÇUŞ DOĞRULAMA (BUG-04, BUG-05)
        // --------------------------------------------------------------------
        System.out.println("\n[GRUP 4] Form, APIS ve Çoklu Uçuş Doğrulama Testleri (BUG-04, BUG-05)");
        LocalDate referenceToday = LocalDate.of(2026, 12, 25);

        runTest("UT-14", "Geçerli Tek Yön rezervasyon verisi onaylanmalı", () -> {
            var input = new BookingLogic.BookingFormInput(
                    "TK101", "ONE_WAY", "YOK",
                    "Ege Hüseyinoğlu", "12345678901", "2030-12-31",
                    "EXEMPT", "ege.huseyinoglu@example.com", 10, 500
            );
            var res = BookingLogic.validateBookingInput(input, referenceToday);
            assertTrue(res.valid(), "Geçerli form onaylanmalı");
            assertEquals(0, res.errors().size(), "Hata listesi boş olmalı");
        });

        runTest("UT-15", "Geçerli Gidiş-Dönüş rezervasyon verisi onaylanmalı", () -> {
            var input = new BookingLogic.BookingFormInput(
                    "TK101", "ROUND_TRIP", "TK303",
                    "Ege Hüseyinoğlu", "U1234567", "2030-12-31",
                    "VALID_VISA", "ege@aeroops.com", 20, 0
            );
            var res = BookingLogic.validateBookingInput(input, referenceToday);
            assertTrue(res.valid(), "Geçerli gidiş-dönüş onaylanmalı");
        });

        runTest("UT-16", "[BUG-04] Gidiş-Dönüşte 2. uçuş eksikse ('YOK') reddedilmeli", () -> {
            var input = new BookingLogic.BookingFormInput(
                    "TK101", "ROUND_TRIP", "YOK",
                    "Ege Hüseyinoğlu", "12345678901", "2030-12-31",
                    "EXEMPT", "ege@example.com", 0, 0
            );
            var res = BookingLogic.validateBookingInput(input, referenceToday);
            assertFalse(res.valid(), "2. uçuş olmadan gidiş-dönüş reddedilmeli");
            assertEquals(1, res.errors().size(), "1 adet 2. uçuş hatası dönmeli");
        });

        runTest("UT-17", "[BUG-04] Aktarmalı uçuşta 1. ve 2. sefer aynıysa reddedilmeli", () -> {
            var input = new BookingLogic.BookingFormInput(
                    "TK101", "CONNECTING", "tk101",
                    "Ege Hüseyinoğlu", "12345678901", "2030-12-31",
                    "EXEMPT", "ege@example.com", 0, 0
            );
            var res = BookingLogic.validateBookingInput(input, referenceToday);
            assertFalse(res.valid(), "Aynı sefer aktarma olarak seçilememeli");
        });

        runTest("UT-18", "[BUG-05] Süresi dolmuş pasaport, eksik vize ve hatalı e-posta", () -> {
            var input = new BookingLogic.BookingFormInput(
                    "TK303", "ONE_WAY", "YOK",
                    "Ege Hüseyinoğlu", "U9876543", "2025-06-01",
                    "VISA_REQUIRED", "gecersiz-eposta@", 0, 0
            );
            var res = BookingLogic.validateBookingInput(input, referenceToday);
            assertFalse(res.valid(), "Hatalı APIS ve e-posta verileri reddedilmeli");
            assertEquals(3, res.errors().size(), "Pasaport, vize ve e-posta olmak üzere 3 hata yakalanmalı");
        });

        runTest("UT-19", "[BUG-05] Kısa yolcu adı, geçersiz kimlik no ve bozuk pasaport tarihi", () -> {
            var input = new BookingLogic.BookingFormInput(
                    "TK101", "ONE_WAY", "YOK",
                    "Al", "12", "31/12/2030",
                    "EXEMPT", "", 0, 0
            );
            var res = BookingLogic.validateBookingInput(input, referenceToday);
            assertFalse(res.valid(), "Eksik/bozuk kimlik verileri reddedilmeli");
            assertEquals(3, res.errors().size(), "Ad, belge no ve tarih formatı olmak üzere 3 hata dönmeli");
        });

        runTest("UT-20", "Null form girdisi ve negatif bagaj/mil savunma kontrolü", () -> {
            var nullRes = BookingLogic.validateBookingInput(null, referenceToday);
            assertFalse(nullRes.valid(), "Null form reddedilmeli");

            var negInput = new BookingLogic.BookingFormInput(
                    "TK101", "ONE_WAY", "YOK",
                    "Ege Hüseyinoğlu", "12345678901", "2030-12-31",
                    "EXEMPT", "", -10, -500
            );
            var negRes = BookingLogic.validateBookingInput(negInput, referenceToday);
            assertFalse(negRes.valid(), "Negatif bagaj/mil reddedilmeli");
            assertEquals(2, negRes.errors().size(), "Bagaj ve mil için 2 hata dönmeli");
        });

        // --------------------------------------------------------------------
        // ÖZET KALİTE METRİKLERİ
        // --------------------------------------------------------------------
        double totalMs = (System.nanoTime() - suiteStartNs) / 1_000_000.0;
        double passRate = totalTests == 0 ? 0.0 : (passedTests * 100.0) / totalTests;

        System.out.println("\n==================================================================================================");
        System.out.println("  TEST VE KALİTE ANALİZ ÖZETİ");
        System.out.println("--------------------------------------------------------------------------------------------------");
        System.out.printf("  Toplam Test Vakası : %d%n", totalTests);
        System.out.printf("  Başarılı (PASS)    : %d%n", passedTests);
        System.out.printf("  Başarısız (FAIL)   : %d%n", failedTests);
        System.out.printf("  Başarı Oranı       : %%%.1f%n", passRate);
        System.out.printf("  Toplam Çalışma     : %.2f ms%n", totalMs);
        System.out.println("==================================================================================================");

        if (!failureLogs.isEmpty()) {
            System.out.println("\nBAŞARISIZ TEST DETAYLARI:");
            failureLogs.forEach(log -> System.out.println(" - " + log));
            System.exit(1);
        }
    }
}
