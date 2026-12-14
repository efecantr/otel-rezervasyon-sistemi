package com.ekip11.otel.yardimci;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Şifreler veritabanında düz metin olarak değil, rastgele tuz (salt) eklenmiş
 * SHA-256 özeti olarak saklanır. Biçim: "tuz:ozet".
 */
public final class SifreYardimcisi {

    private static final SecureRandom RASTGELE = new SecureRandom();

    private SifreYardimcisi() {
    }

    public static String hashle(String sifre) {
        byte[] tuz = new byte[16];
        RASTGELE.nextBytes(tuz);
        String tuzMetni = Base64.getEncoder().encodeToString(tuz);
        return tuzMetni + ":" + ozetAl(tuzMetni, sifre);
    }

    public static boolean dogrula(String sifre, String kayitliHash) {
        if (sifre == null || kayitliHash == null || !kayitliHash.contains(":")) {
            return false;
        }
        String[] parcalar = kayitliHash.split(":", 2);
        return MessageDigest.isEqual(
                ozetAl(parcalar[0], sifre).getBytes(StandardCharsets.UTF_8),
                parcalar[1].getBytes(StandardCharsets.UTF_8));
    }

    private static String ozetAl(String tuz, String sifre) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] ozet = md.digest((tuz + sifre).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : ozet) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algoritması bulunamadı", e);
        }
    }
}
