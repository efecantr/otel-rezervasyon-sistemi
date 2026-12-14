package com.ekip11.otel.istisna;

/**
 * Veritabanı (JDBC) hatalarını sarmalar. DAO katmanı SQLException yerine bunu fırlatır;
 * böylece üst katmanlar JDBC ayrıntısına bağımlı olmaz.
 */
public class VeriErisimIstisnasi extends RuntimeException {

    public VeriErisimIstisnasi(String mesaj, Throwable sebep) {
        super(mesaj, sebep);
    }
}
