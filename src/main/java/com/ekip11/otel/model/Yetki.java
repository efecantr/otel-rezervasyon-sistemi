package com.ekip11.otel.model;

/**
 * Rol bazlı yetkilendirmede kullanılan işlem yetkileri.
 * Hangi rolün hangi yetkiye sahip olduğunu Kullanici alt sınıfları belirler.
 */
public enum Yetki {
    PROFIL_YONET,          // Kendi profilini görüntüleme/güncelleme, şifre değiştirme
    ODA_ARA,               // Müsait oda arama
    KENDI_REZERVASYONU,    // Kendi adına rezervasyon oluşturma, listeleme, iptal
    MUSTERI_YONET,         // Müşteri kaydı, arama, güncelleme, silme
    ODA_YONET,             // Oda ekleme, güncelleme, silme, durum yönetimi
    REZERVASYON_YONET,     // Müşteri adına rezervasyon, tüm rezervasyonları filtreleme
    KONAKLAMA_YONET,       // Check-in / check-out
    ODEME_YONET            // Ödeme kaydı alma / silme
}
