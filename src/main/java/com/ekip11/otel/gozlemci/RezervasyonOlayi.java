package com.ekip11.otel.gozlemci;

import com.ekip11.otel.model.Kullanici;
import com.ekip11.otel.model.Rezervasyon;

import java.time.LocalDateTime;

/** Gözlemcilere iletilen olay nesnesi: ne oldu, hangi rezervasyonda, kim yaptı, ne zaman. */
public class RezervasyonOlayi {

    private final OlayTipi tip;
    private final Rezervasyon rezervasyon;
    private final Kullanici islemYapan;
    private final LocalDateTime zaman;

    public RezervasyonOlayi(OlayTipi tip, Rezervasyon rezervasyon, Kullanici islemYapan) {
        this.tip = tip;
        this.rezervasyon = rezervasyon;
        this.islemYapan = islemYapan;
        this.zaman = LocalDateTime.now().withNano(0);
    }

    public OlayTipi getTip() {
        return tip;
    }

    public Rezervasyon getRezervasyon() {
        return rezervasyon;
    }

    public Kullanici getIslemYapan() {
        return islemYapan;
    }

    public LocalDateTime getZaman() {
        return zaman;
    }
}
