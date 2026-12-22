package com.aeroops.test;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================================
 * HAVAALANI BİLET SİSTEMİ - TEST VE KALİTE GÜVENCE (QA) PAKETİ
 * ============================================================================
 * Sorumlu : Ege Hüseyinoğlu (Test ve Kalite Sorumlusu)
 * Hedef   : BookingPanel.java (Birim Testleri, Hata Ayıklama ve Refaktör)
 *
 * ----------------------------------------------------------------------------
 * 1. HATA AYIKLAMA (DEBUGGING) BULGULARI (BookingPanel.java)
 * ----------------------------------------------------------------------------
 * [BUG-01] NullPointerException Riski (updateSummary & completeBooking):
 *          extraBagCombo.getSelectedItem() doğrudan int'e unbox ediliyor.
 *          Seçim null olduğunda çalışma zamanı hatası (NPE) fırlatır.
 *
 * [BUG-02] Ters Tarih Aralığı Kontrolü Eksik (openFlightFilterDialog):
 *          Başlangıç tarihi bitiş tarihinden sonra girildiğinde (start > end)
 *          kullanıcıya uyarı verilmiyor, sadece boş tablo dönüyor.
 *
 * [BUG-03] Tek Yön Uçuşta 2. Uçuşun Aktif Kalması (completeBooking):
 *          Seyahat tipi "Tek Yön" seçili olsa bile leg2Combo'da seçili bir
 *          uçuş varsa servise gönderilebiliyor.
 *
 * [BUG-04] Boş/Geçersiz Form Doğrulaması Eksik (completeBooking):
 *          Yolcu adı, TC/Pasaport no ve pasaport geçerlilik tarihi UI
 *          tarafında doğrulanmadan doğrudan servise gönderiliyor.
 *
 * [BUG-05] Split Güvenliği Eksik (updateSummary):
 *          flight.getOrigin().split(" ")[0] çağrısı origin null veya boş
 *          geldiğinde hata riski taşır.
 *
 * ----------------------------------------------------------------------------
 * 2. REFAKTÖR (REFACTORING) İYİLEŞTİRMELERİ
 * ----------------------------------------------------------------------------
 * - Sabitler (Constants): Tekrarlayan metinler ("Tüm ", "İkinci uçuş", vb.)
 *   merkezi sabitlere alındı.
 * - Sorumluluk Ayrımı (Separation of Concerns): UI (Swing) içine gömülü olan
 *   iş mantığı, filtreleme ve dönüşüm metotları test edilebilir saf (pure)
 *   metotlar halinde BookingLogic sınıfına ayrıştırıldı.
 * - Null-Safe Tasarım: Tüm girdi ve dönüşümlerde null/boş değer güvenliği
 *   sağlandı.
 * ============================================================================
 */
public class BookingPanelTestSuite {

    // ========================================================================
    // BÖLÜM 1: REFAKTÖR EDİLMİŞ VE HATA AYIKLANMIŞ İŞ MANTIĞI (BookingLogic)
    // ========================================================================
    public static class BookingLogic {

        public static final String ALL_PREFIX = "Tüm ";
        public static final String NO_SECOND_LEG_PREFIX = "İkinci uçuş";
        public static final String TRIP_ONE_WAY = "ONE_WAY";
        public static final String TRIP_ROUND_TRIP = "ROUND_TRIP";
        public static final String TRIP_CONNECTING = "CONNECTING";

        /**
         * [REFAKTÖR + BUG-03 ÇÖZÜMÜ]
         * Seçilen etiket metninden uçuş kodunu güvenli şekilde çıkarır.
         * Tek yön seçiliyse 2. uçuşu her zaman "YOK" olarak döndürür.
         */
        public static String extractFlightCode(String label, String tripTypeCode) {
            if (TRIP_ONE_WAY.equals(tripTypeCode)) {
                return "YOK";
            }
            if (label == null || label.isBlank() || label.startsWith(NO_SECOND_LEG_PREFIX)) {
                return "YOK";
            }
            int idx = label.indexOf(" - ");
            return idx > 0 ? label.substring(0, idx).trim() : label.trim();
        }

        /**
         * Türkçe seyahat tipini sistem koduna (IATA/Internal) dönüştürür.
         */
        public static String mapTripType(String trLabel) {
            if (trLabel == null) return TRIP_ONE_WAY;
            return switch (trLabel.trim()) {
                case "Gidiş-Dönüş" -> TRIP_ROUND_TRIP;
                case "Aktarmalı Uçuş" -> TRIP_CONNECTING;
                default -> TRIP_ONE_WAY;
            };
        }

        /**
         * Türkçe vize durumunu sistem koduna dönüştürür.
         */
        public static String mapVisaStatus(String trLabel) {
            if (trLabel == null) return "EXEMPT";
            return switch (trLabel.trim()) {
                case "Geçerli Vize Var" -> "VALID_VISA";
                case "Vize Gerekli (Eksik)" -> "VISA_REQUIRED";
                default -> "EXEMPT";
            };
        }

        /**
         * Yolcu tipi etiketinden IATA PTC kodunu (ADT, CHD, INF) üretir.
         */
        public static String mapPassengerType(String paxLabel) {
            if (paxLabel == null) return "ADT";
            if (paxLabel.startsWith("Çocuk")) return "CHD";
            if (paxLabel.startsWith("Bebek")) return "INF";
            return "ADT";
        }

        /**
         * [BUG-01 ÇÖZÜMÜ] Null-safe ekstra bagaj değeri döndürür.
         */
        public static int safeExtraBaggage(Integer selectedValue) {
            return (selectedValue == null || selectedValue < 0) ? 0 : selectedValue;
        }

        /**
         * [BUG-05 ÇÖZÜMÜ] Havalimanı metninden şehir/IATA kodunu güvenli çıkarır.
         */
        public static String extractAirportCode(String locationText) {
            if (locationText == null || locationText.isBlank()) {
                return "---";
            }
            return locationText.trim().split("\\s+")[0];
        }

        /**
         * [BUG-02 ÇÖZÜMÜ] Tarih aralığı doğrulaması (Format + Mantıksal Sıra).
         * Hata yoksa null, hata varsa açıklayıcı mesaj döndürür.
         */
        public static String validateDateRange(String startStr, String endStr) {
            LocalDate start = null;
            LocalDate end = null;
            try {
                if (startStr != null && !startStr.isBlank()) {
                    start = LocalDate.parse(startStr.trim());
                }
                if (endStr != null && !endStr.isBlank()) {
                    end = LocalDate.parse(endStr.trim());
                }
            } catch (DateTimeParseException ex) {
                return "Hatalı tarih formatı! Beklenen format: YYYY-AA-GG";
            }

            if (start != null && end != null && end.isBefore(start)) {
                return "Bitiş tarihi, başlangıç tarihinden önce olamaz!";
            }
            return null; // Geçerli
        }

        /**
         * [BUG-04 ÇÖZÜMÜ] Biletleme öncesi zorunlu yolcu alanlarını doğrular.
         */
        public static List<String> validateBookingInputs(String fullName, String docNo, String passportExp) {
            List<String> errors = new ArrayList<>();
            if (fullName == null || fullName.trim().length() < 3) {
                errors.add("Yolcu adı soyadı en az 3 karakter olmalıdır.");
            }
            if (docNo == null || docNo.trim().length() < 5) {
                errors.add("Geçerli bir TC Kimlik veya Pasaport numarası giriniz.");
            }
            if (passportExp != null && !passportExp.isBlank()) {
                try {
                    LocalDate expDate = LocalDate.parse(passportExp.trim());
                    if (expDate.isBefore(LocalDate.now())) {
                        errors.add("Pasaport geçerlilik süresi dolmuş.");
                    }
                } catch (DateTimeParseException e) {
                    errors.add("Pasaport geçerlilik tarihi YYYY-AA-GG formatında olmalıdır.");
                }
            }
            return errors;
        }

        /**
         * Uçuşun verilen filtre kriterlerine uyup uymadığını kontrol eder.
         */
        public static boolean matchesFlightFilter(
                String flightNo, String airline, String origin, String dest, String depDate,
                String filterOrig, String filterDest, String filterAir, String query,
                LocalDate startDate, LocalDate endDate) {

            boolean okOrig = filterOrig == null || filterOrig.startsWith(ALL_PREFIX) || filterOrig.equals(origin);
            boolean okDest = filterDest == null || filterDest.startsWith(ALL_PREFIX) || filterDest.equals(dest);
            boolean okAir = filterAir == null || filterAir.startsWith(ALL_PREFIX) || filterAir.equals(airline);

            String q = query == null ? "" : query.trim().toLowerCase();
            boolean okQuery = q.isEmpty()
                    || (flightNo != null && flightNo.toLowerCase().contains(q))
                    || (origin != null && origin.toLowerCase().contains(q))
                    || (dest != null && dest.toLowerCase().contains(q))
                    || (airline != null && airline.toLowerCase().contains(q));

            boolean okDate = true;
            if (depDate != null && !depDate.isBlank()) {
                try {
                    LocalDate fDate = LocalDate.parse(depDate.trim());
                    if (startDate != null && fDate.isBefore(startDate)) okDate = false;
                    if (endDate != null && fDate.isAfter(endDate)) okDate = false;
                } catch (DateTimeParseException ignored) {
                    okDate = false;
                }
            }

            return okOrig && okDest && okAir && okQuery && okDate;
        }
    }

    // ========================================================================
    // BÖLÜM 2: BİRİM TESTLERİ (UNIT TESTS - HARİCİ KÜTÜPHANE GEREKTİRMEZ)
    // ========================================================================
    private static int passedCount = 0;
    private static int failedCount = 0;

    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("  AEROOPS - BOOKINGPANEL BİRİM TEST PAKETİ BAŞLATILIYOR");
        System.out.println("  Sorumlu: Ege Hüseyinoğlu (Test ve Kalite Sorumlusu)");
        System.out.println("============================================================\n");

        testExtractFlightCode();
        testTripTypeMapping();
        testVisaStatusMapping();
        testPassengerTypeMapping();
        testSafeExtraBaggage();
        testExtractAirportCode();
        testDateRangeValidation();
        testBookingInputValidation();
        testFlightFiltering();

        System.out.println("\n============================================================");
        System.out.printf("  TEST SONUCU: %d BAŞARILI | %d BAŞARISIZ | TOPLAM: %d%n",
                passedCount, failedCount, (passedCount + failedCount));
        System.out.println("============================================================");

        if (failedCount > 0) {
            System.exit(1); // CI/CD (GitHub Actions) uyumlu çıkış kodu
        }
    }

    // --- TEST METOTLARI ---

    private static void testExtractFlightCode() {
        assertEquals("Uçuş kodu ayıklama (Gidiş-Dönüş)",
                "TK1923",
                BookingLogic.extractFlightCode("TK1923 - IST -> ESB (14:30)", "ROUND_TRIP"));

        assertEquals("Tek yön seçiliyse 2. uçuş YOK olmalı (BUG-03)",
                "YOK",
                BookingLogic.extractFlightCode("TK1923 - IST -> ESB (14:30)", "ONE_WAY"));

        assertEquals("İkinci uçuş eklenmesin seçeneği",
                "YOK",
                BookingLogic.extractFlightCode("İkinci uçuş eklenmesin", "ROUND_TRIP"));

        assertEquals("Null etiket güvenliği",
                "YOK",
                BookingLogic.extractFlightCode(null, "CONNECTING"));
    }

    private static void testTripTypeMapping() {
        assertEquals("Seyahat tipi: Tek Yön", "ONE_WAY", BookingLogic.mapTripType("Tek Yön"));
        assertEquals("Seyahat tipi: Gidiş-Dönüş", "ROUND_TRIP", BookingLogic.mapTripType("Gidiş-Dönüş"));
        assertEquals("Seyahat tipi: Aktarmalı", "CONNECTING", BookingLogic.mapTripType("Aktarmalı Uçuş"));
        assertEquals("Seyahat tipi: Null varsayılanı", "ONE_WAY", BookingLogic.mapTripType(null));
    }

    private static void testVisaStatusMapping() {
        assertEquals("Vize: Muaf", "EXEMPT", BookingLogic.mapVisaStatus("Vize Muaf"));
        assertEquals("Vize: Geçerli", "VALID_VISA", BookingLogic.mapVisaStatus("Geçerli Vize Var"));
        assertEquals("Vize: Eksik", "VISA_REQUIRED", BookingLogic.mapVisaStatus("Vize Gerekli (Eksik)"));
        assertEquals("Vize: Null varsayılanı", "EXEMPT", BookingLogic.mapVisaStatus(null));
    }

    private static void testPassengerTypeMapping() {
        assertEquals("Yolcu tipi: Yetişkin", "ADT", BookingLogic.mapPassengerType("Yetişkin"));
        assertEquals("Yolcu tipi: Çocuk", "CHD", BookingLogic.mapPassengerType("Çocuk (%25 İndirim)"));
        assertEquals("Yolcu tipi: Bebek", "INF", BookingLogic.mapPassengerType("Bebek (%85 İndirim)"));
        assertEquals("Yolcu tipi: Null varsayılanı", "ADT", BookingLogic.mapPassengerType(null));
    }

    private static void testSafeExtraBaggage() {
        assertEquals("Bagaj: Normal değer (20 KG)", 20, BookingLogic.safeExtraBaggage(20));
        assertEquals("Bagaj: Null değer koruması (BUG-01)", 0, BookingLogic.safeExtraBaggage(null));
        assertEquals("Bagaj: Negatif değer koruması", 0, BookingLogic.safeExtraBaggage(-10));
    }

    private static void testExtractAirportCode() {
        assertEquals("Havalimanı kodu: Normal", "IST", BookingLogic.extractAirportCode("IST İstanbul Havalimanı"));
        assertEquals("Havalimanı kodu: Boşluklu", "ESB", BookingLogic.extractAirportCode("  ESB Ankara  "));
        assertEquals("Havalimanı kodu: Null koruması (BUG-05)", "---", BookingLogic.extractAirportCode(null));
    }

    private static void testDateRangeValidation() {
        assertNull("Tarih aralığı: Geçerli aralık",
                BookingLogic.validateDateRange("2026-12-20", "2026-12-27"));

        assertNotNull("Tarih aralığı: Ters tarih hatası (BUG-02)",
                BookingLogic.validateDateRange("2026-12-27", "2026-12-20"));

        assertNotNull("Tarih aralığı: Geçersiz format hatası",
                BookingLogic.validateDateRange("20-12-2026", "2026-12-27"));
    }

    private static void testBookingInputValidation() {
        List<String> valid = BookingLogic.validateBookingInputs("Ege Hüseyinoğlu", "12345678901", "2030-12-31");
        assertEquals("Geçerli yolcu formu hatasız olmalı", 0, valid.size());

        List<String> invalid = BookingLogic.validateBookingInputs("A", "12", "2020-01-01");
        assertEquals("Hatalı formda 3 hata yakalanmalı (BUG-04)", 3, invalid.size());
    }

    private static void testFlightFiltering() {
        boolean match = BookingLogic.matchesFlightFilter(
                "TK101", "Turkish Airlines", "IST İstanbul", "ESB Ankara", "2026-12-25",
                "IST İstanbul", "Tüm Varış Yerleri", "Tüm Havayolları", "tk101",
                LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 30)
        );
        assertTrue("Uçuş filtresi: Eşleşen uçuş kabul edilmeli", match);

        boolean outOfDate = BookingLogic.matchesFlightFilter(
                "TK101", "Turkish Airlines", "IST İstanbul", "ESB Ankara", "2027-01-15",
                "Tüm Kalkış Yerleri", "Tüm Varış Yerleri", "Tüm Havayolları", "",
                LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 30)
        );
        assertFalse("Uçuş filtresi: Tarih dışı uçuş elenmeli", outOfDate);
    }

    // --- BASİT ASSERTION YARDIMCILARI ---

    private static void assertEquals(String testName, Object expected, Object actual) {
        if ((expected == null && actual == null) || (expected != null && expected.equals(actual))) {
            pass(testName);
        } else {
            fail(testName, "Beklenen: [" + expected + "], Gelen: [" + actual + "]");
        }
    }

    private static void assertTrue(String testName, boolean condition) {
        if (condition) pass(testName);
        else fail(testName, "Beklenen: true, Gelen: false");
    }

    private static void assertFalse(String testName, boolean condition) {
        if (!condition) pass(testName);
        else fail(testName, "Beklenen: false, Gelen: true");
    }

    private static void assertNull(String testName, Object value) {
        if (value == null) pass(testName);
        else fail(testName, "Beklenen: null, Gelen: [" + value + "]");
    }

    private static void assertNotNull(String testName, Object value) {
        if (value != null) pass(testName);
        else fail(testName, "Beklenen: null olmaması, Gelen: null");
    }

    private static void pass(String testName) {
        passedCount++;
        System.out.println("[PASS] " + testName);
    }

    private static void fail(String testName, String detail) {
        failedCount++;
        System.err.println("[FAIL] " + testName + " -> " + detail);
    }
}