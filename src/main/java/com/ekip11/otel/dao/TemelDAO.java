package com.ekip11.otel.dao;

import com.ekip11.otel.istisna.VeriErisimIstisnasi;
import com.ekip11.otel.veritabani.VeritabaniYoneticisi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Tüm DAO sınıflarının ortak JDBC işlemlerini (PreparedStatement hazırlama, parametre atama,
 * sonuçları listeye çevirme, hata sarmalama) tek yerde toplayan soyut sınıf.
 * Her alt DAO yalnızca kendi tablosunun bir satırını nesneye nasıl çevireceğini yazar.
 *
 * Bağlantı her zaman Singleton VeritabaniYoneticisi üzerinden alınır.
 */
public abstract class TemelDAO<T> {

    protected Connection baglanti() {
        return VeritabaniYoneticisi.getInstance().getBaglanti();
    }

    /** ResultSet'in o anki satırını modele çevirir. */
    protected abstract T satirdanNesneye(ResultSet rs) throws SQLException;

    protected List<T> liste(String sql, Object... parametreler) {
        try (PreparedStatement ps = baglanti().prepareStatement(sql)) {
            parametreleriAta(ps, parametreler);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> sonuc = new ArrayList<>();
                while (rs.next()) {
                    sonuc.add(satirdanNesneye(rs));
                }
                return sonuc;
            }
        } catch (SQLException e) {
            throw new VeriErisimIstisnasi("Kayıtlar okunamadı: " + e.getMessage(), e);
        }
    }

    protected T tekil(String sql, Object... parametreler) {
        List<T> sonuc = liste(sql, parametreler);
        return sonuc.isEmpty() ? null : sonuc.get(0);
    }

    protected int guncelle(String sql, Object... parametreler) {
        try (PreparedStatement ps = baglanti().prepareStatement(sql)) {
            parametreleriAta(ps, parametreler);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new VeriErisimIstisnasi("Kayıt güncellenemedi: " + e.getMessage(), e);
        }
    }

    protected int ekleVeIdAl(String sql, Object... parametreler) {
        try (PreparedStatement ps = baglanti().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            parametreleriAta(ps, parametreler);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("Oluşturulan kaydın kimliği alınamadı.");
            }
        } catch (SQLException e) {
            throw new VeriErisimIstisnasi("Kayıt eklenemedi: " + e.getMessage(), e);
        }
    }

    protected int sayi(String sql, Object... parametreler) {
        try (PreparedStatement ps = baglanti().prepareStatement(sql)) {
            parametreleriAta(ps, parametreler);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new VeriErisimIstisnasi("Sorgu çalıştırılamadı: " + e.getMessage(), e);
        }
    }

    /** "?,?,?" biçiminde yer tutucu üretir (IN listeleri için). */
    protected static String yerTutucular(int adet) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < adet; i++) {
            sb.append(i == 0 ? "?" : ",?");
        }
        return sb.toString();
    }

    protected static Integer nullOlabilirInt(ResultSet rs, String sutun) throws SQLException {
        int deger = rs.getInt(sutun);
        return rs.wasNull() ? null : deger;
    }

    private void parametreleriAta(PreparedStatement ps, Object... parametreler) throws SQLException {
        for (int i = 0; i < parametreler.length; i++) {
            ps.setObject(i + 1, parametreler[i]);
        }
    }
}
