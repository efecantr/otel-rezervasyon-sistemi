package com.ekip11.otel.gozlemci;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * TASARIM DESENİ: OBSERVER - Subject (Yayıncı)
 *
 * Rezervasyon oluşturma, güncelleme, check-in, check-out, iptal ve ödeme olaylarını yayınlar.
 * Olayı üreten kod (OtelYonetimFacade) gözlemcilerin kim olduğunu BİLMEZ; yalnızca bildir()
 * çağırır. Oda durumu güncelleme, müşteri bildirimi, işlem günlüğü ve ekranların yenilenmesi
 * birbirinden bağımsız gözlemcilerdir. Yeni bir tepki (ör. e-posta gönderimi) eklemek için
 * facade'a dokunmadan yeni bir gözlemci kaydetmek yeterlidir.
 */
public class RezervasyonOlayYoneticisi {

    private final List<IRezervasyonGozlemcisi> gozlemciler = new CopyOnWriteArrayList<>();

    public void gozlemciEkle(IRezervasyonGozlemcisi gozlemci) {
        if (gozlemci != null && !gozlemciler.contains(gozlemci)) {
            gozlemciler.add(gozlemci);
        }
    }

    public void gozlemciCikar(IRezervasyonGozlemcisi gozlemci) {
        gozlemciler.remove(gozlemci);
    }

    public int gozlemciSayisi() {
        return gozlemciler.size();
    }

    public void bildir(RezervasyonOlayi olay) {
        for (IRezervasyonGozlemcisi gozlemci : gozlemciler) {
            try {
                gozlemci.guncelle(olay);
            } catch (RuntimeException e) {
                // Bir gözlemcinin hatası diğerlerinin bilgilendirilmesini engellemez.
                System.err.println("Gözlemci hatası (" + gozlemci.getClass().getSimpleName() + "): " + e.getMessage());
            }
        }
    }
}
