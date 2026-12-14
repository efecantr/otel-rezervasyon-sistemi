package com.ekip11.otel.durum;

import com.ekip11.otel.istisna.IsKuraliIstisnasi;
import com.ekip11.otel.model.OdaDurumu;
import com.ekip11.otel.model.Rezervasyon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * TASARIM DESENİ: STATE  (aynı zamanda projedeki 3. abstract class)
 *
 * Rezervasyonun yaşam döngüsü:
 *
 *     ONAYLANDI ──checkIn──> GIRIS_YAPILDI ──checkOut──> TAMAMLANDI
 *         │
 *         └──iptalEt──> IPTAL_EDILDI
 *
 * Her durum ayrı bir sınıftır ve yalnızca kendisinde GEÇERLİ olan geçişleri override eder.
 * Bu soyut sınıftaki varsayılan davranış "bu durumda bu işlem yapılamaz" hatasıdır.
 * Böylece "if (durum == IPTAL) ... else if (durum == TAMAMLANDI) ..." zincirleri yazılmaz;
 * örneğin iptal edilmiş rezervasyona check-in yapılamaması, IptalEdildiDurumu'nun checkIn'i
 * override ETMEMESİYLE kendiliğinden sağlanır. Yeni bir durum eklemek için yalnızca
 * yeni bir alt sınıf yazmak yeterlidir.
 */
public abstract class RezervasyonDurumu {

    /** Veritabanındaki durum kodundan durum nesnesine eşleme (if-else yerine kayıt tablosu). */
    private static final Map<String, Supplier<RezervasyonDurumu>> KAYITLI_DURUMLAR = new LinkedHashMap<>();

    static {
        KAYITLI_DURUMLAR.put(OnaylandiDurumu.KOD, OnaylandiDurumu::new);
        KAYITLI_DURUMLAR.put(GirisYapildiDurumu.KOD, GirisYapildiDurumu::new);
        KAYITLI_DURUMLAR.put(TamamlandiDurumu.KOD, TamamlandiDurumu::new);
        KAYITLI_DURUMLAR.put(IptalEdildiDurumu.KOD, IptalEdildiDurumu::new);
    }

    public static RezervasyonDurumu koddanOlustur(String kod) {
        Supplier<RezervasyonDurumu> uretici = KAYITLI_DURUMLAR.get(kod);
        if (uretici == null) {
            throw new IllegalArgumentException("Bilinmeyen rezervasyon durumu: " + kod);
        }
        return uretici.get();
    }

    public static List<RezervasyonDurumu> tumDurumlar() {
        List<RezervasyonDurumu> liste = new ArrayList<>();
        for (Supplier<RezervasyonDurumu> uretici : KAYITLI_DURUMLAR.values()) {
            liste.add(uretici.get());
        }
        return Collections.unmodifiableList(liste);
    }

    /** Odayı meşgul eden (tarih çakışması kontrolüne giren) durumların kodları. */
    public static List<String> aktifDurumKodlari() {
        List<String> kodlar = new ArrayList<>();
        for (RezervasyonDurumu d : tumDurumlar()) {
            if (d.odayiMesgulEder()) {
                kodlar.add(d.getKod());
            }
        }
        return kodlar;
    }

    // ---- Her durumun kendini tanıtması ----

    public abstract String getKod();

    public abstract String getAd();

    /**
     * Bu durumdaki rezervasyonun odaya yansıması (Observer: OdaDurumGozlemcisi kullanır).
     *
     * @param mevcut                         odanın şu anki durumu
     * @param odadaBaskaAktifRezervasyonVar  aynı odada başka onaylı/konaklayan rezervasyon var mı
     */
    public abstract OdaDurumu odaDurumunuBelirle(OdaDurumu mevcut, boolean odadaBaskaAktifRezervasyonVar);

    // ---- Geçişler: varsayılan olarak geçersiz ----

    public void checkIn(Rezervasyon rezervasyon) {
        throw gecersizIslem("check-in yapılamaz");
    }

    public void checkOut(Rezervasyon rezervasyon) {
        throw gecersizIslem("check-out yapılamaz");
    }

    public void iptalEt(Rezervasyon rezervasyon) {
        throw gecersizIslem("iptal işlemi yapılamaz");
    }

    /** Tarih/oda/kişi sayısı güncellemesi bu durumda yapılabilir mi? */
    public void guncellemeyiDogrula() {
        throw gecersizIslem("tarih, oda veya kişi bilgisi güncellenemez");
    }

    // ---- Duruma bağlı kurallar: varsayılan olarak kapalı ----

    /** Bu durumda yeni ödeme alınabilir mi? */
    public boolean odemeKabulEder() {
        return false;
    }

    /** Bu durumdaki rezervasyonun ödeme kaydı silinebilir (iade/düzeltme) mi? */
    public boolean odemeKaydiSilinebilir() {
        return false;
    }

    /** Bu durumdaki rezervasyon, odanın tarihlerini meşgul eder mi? */
    public boolean odayiMesgulEder() {
        return false;
    }

    protected IsKuraliIstisnasi gecersizIslem(String islem) {
        return new IsKuraliIstisnasi("'" + getAd() + "' durumundaki rezervasyon için " + islem + ".");
    }

    @Override
    public String toString() {
        return getAd();
    }
}
