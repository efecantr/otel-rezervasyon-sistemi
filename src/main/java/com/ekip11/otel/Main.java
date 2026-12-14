package com.ekip11.otel;

import com.ekip11.otel.arayuz.Arayuz;
import com.ekip11.otel.arayuz.GirisEkrani;
import com.ekip11.otel.servis.OtelYonetimFacade;
import com.ekip11.otel.veritabani.VeritabaniYoneticisi;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Otel Rezervasyon ve Müşteri Takip Sistemi - uygulamanın giriş noktası.
 *
 * Katmanlı mimari:
 *   arayuz (Swing ekranları)  ->  servis (OtelYonetimFacade)  ->  dao (JDBC)  ->  veritabani (SQLite, Singleton)
 *                                         |-> durum (State), gozlemci (Observer), odeme (Strategy), factory (Factory)
 */
public class Main {

    public static void main(String[] args) {
        Arayuz.temaYukle();
        SwingUtilities.invokeLater(() -> {
            OtelYonetimFacade facade;
            try {
                facade = new OtelYonetimFacade();
            } catch (RuntimeException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Uygulama başlatılamadı:\n" + e.getMessage(),
                        "Hata", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
                return;
            }
            System.out.println("Veritabanı: " + VeritabaniYoneticisi.getInstance().getDosyaYolu());
            new GirisEkrani(facade).setVisible(true);
        });
        Runtime.getRuntime().addShutdownHook(new Thread(() -> VeritabaniYoneticisi.getInstance().kapat()));
    }
}
