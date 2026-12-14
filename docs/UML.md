# UML ve Tasarım Diyagramları

Bu belgedeki tüm diyagramlar **Mermaid** ile yazılmıştır; GitHub sayfada doğrudan
çizer. Sınıf, metot ve tablo adları kaynak koddaki adlarla birebir aynıdır
(`src/main/java/com/ekip11/otel`).

İçindekiler

1. [Use-Case (Kullanım Durumu) Diyagramı](#1-use-case-kullanım-durumu-diyagramı)
2. [ER (Varlık-İlişki) Diyagramı](#2-er-varlık-i̇lişki-diyagramı)
3. [Sınıf Diyagramları](#3-sınıf-diyagramları)
   - 3.1 [Genel bakış ve katmanlar](#31-genel-bakış-ve-katmanlar)
   - 3.2 [Soyut sınıflar Kullanici ve Oda + Factory](#32-soyut-sınıflar-kullanici-ve-oda--factory)
   - 3.3 [State deseni](#33-state-deseni)
   - 3.4 [Observer deseni](#34-observer-deseni)
   - 3.5 [Strategy deseni](#35-strategy-deseni)
   - 3.6 [Facade + Singleton + DAO katmanı](#36-facade--singleton--dao-katmanı)
4. [Durum (State Machine) Diyagramı](#4-durum-state-machine-diyagramı)
5. [Sequence (Ardışıl) Diyagramları](#5-sequence-ardışıl-diyagramları)

---

## 1. Use-Case (Kullanım Durumu) Diyagramı

Mermaid'de ayrı bir use-case türü olmadığı için aktörler daire, kullanım
durumları oval olarak çizilmiştir.

```mermaid
flowchart LR
    MUSTERI((Müşteri))
    PERSONEL((Personel))

    subgraph SISTEM["Otel Rezervasyon ve Müşteri Takip Sistemi"]
        direction TB
        UC1(["Kayıt ol"])
        UC2(["Giriş yap / Çıkış yap"])
        UC3(["Profil bilgilerini ve şifreyi güncelle"])
        UC4(["Müsait oda ara<br/>(giriş-çıkış tarihi, kişi sayısı, oda tipi)"])
        UC5(["Rezervasyon oluştur"])
        UC6(["Rezervasyonlarını görüntüle / iptal et"])
        UC7(["Geçmiş konaklamalarını görüntüle"])
        UC8(["Bildirimlerini görüntüle"])
        UC9(["Müşteri yönet<br/>(ekle, ara, düzenle, sil, detay)"])
        UC10(["Oda yönet<br/>(ekle, düzenle, sil, durum değiştir)"])
        UC11(["Rezervasyon yönet<br/>(müşteri adına oluştur, filtrele, güncelle, iptal)"])
        UC12(["Check-in yap"])
        UC13(["Check-out yap"])
        UC14(["Ödeme al<br/>(kredi kartı / nakit / havale)"])
        UC15(["Ödeme kaydını iptal et / ödemeleri listele"])
        UC16(["Tarih çakışması, kapasite ve<br/>oda durumu kontrolü"])
    end

    MUSTERI --- UC1
    MUSTERI --- UC2
    MUSTERI --- UC3
    MUSTERI --- UC4
    MUSTERI --- UC5
    MUSTERI --- UC6
    MUSTERI --- UC7
    MUSTERI --- UC8

    PERSONEL --- UC2
    PERSONEL --- UC4
    PERSONEL --- UC9
    PERSONEL --- UC10
    PERSONEL --- UC11
    PERSONEL --- UC12
    PERSONEL --- UC13
    PERSONEL --- UC14
    PERSONEL --- UC15

    UC5 -.->|"«include»"| UC16
    UC11 -.->|"«include»"| UC16
    UC5 -.->|"«include»"| UC4
    UC13 -.->|"«ön koşul: kalan borç = 0»"| UC14
```

| Aktör | Yetkiler (`Yetki` enum) |
|---|---|
| Müşteri (`Musteri`) | `PROFIL_YONET`, `ODA_ARA`, `KENDI_REZERVASYONU` |
| Personel (`Personel`) | `PROFIL_YONET`, `ODA_ARA`, `MUSTERI_YONET`, `ODA_YONET`, `REZERVASYON_YONET`, `KONAKLAMA_YONET`, `ODEME_YONET` |

Yetki kontrolü `OtelYonetimFacade.yetkiGerekli(Yetki)` içinde
`Kullanici.yetkiliMi(Yetki)` çağrısıyla yapılır; yani hangi rolün neye yetkili
olduğu `if (rol == ...)` ile değil, alt sınıfın `getYetkiler()` metoduyla belirlenir.

---

## 2. ER (Varlık-İlişki) Diyagramı

Tablolar `veritabani/SemaOlusturucu.java` içinde oluşturulur (SQLite, `otel.db`).

```mermaid
erDiagram
    KULLANICILAR ||--o{ REZERVASYONLAR : "musteri_id (yapar)"
    KULLANICILAR |o--o{ REZERVASYONLAR : "olusturan_id (kaydeder)"
    ODALAR ||--o{ REZERVASYONLAR : "oda_id (ayrilir)"
    REZERVASYONLAR ||--o{ ODEMELER : "rezervasyon_id (odenir)"
    KULLANICILAR |o--o{ ODEMELER : "personel_id (tahsil eder)"
    KULLANICILAR ||--o{ BILDIRIMLER : "kullanici_id (alir)"
    REZERVASYONLAR |o--o{ BILDIRIMLER : "rezervasyon_id (ilgilidir)"

    KULLANICILAR {
        INTEGER id PK
        TEXT kullanici_no UK "M1003 / P1001"
        TEXT rol "MUSTERI | PERSONEL"
        TEXT ad
        TEXT soyad
        TEXT eposta UK
        TEXT telefon
        TEXT sifre_hash "salt:SHA-256"
        TEXT gorev "yalnizca personel"
        TEXT kayit_tarihi
    }
    ODALAR {
        INTEGER id PK
        TEXT oda_no UK
        TEXT tip "STANDART | DELUXE | SUIT"
        INTEGER kapasite "> 0"
        REAL gecelik_fiyat "> 0"
        TEXT ozellikler
        TEXT durum "MUSAIT | REZERVE | DOLU | TEMIZLIKTE | BAKIMDA"
    }
    REZERVASYONLAR {
        INTEGER id PK
        INTEGER musteri_id FK "ON DELETE RESTRICT"
        INTEGER oda_id FK "ON DELETE RESTRICT"
        TEXT giris_tarihi
        TEXT cikis_tarihi "CHECK cikis > giris"
        INTEGER kisi_sayisi "> 0"
        REAL toplam_tutar
        TEXT durum "ONAYLANDI | GIRIS_YAPILDI | TAMAMLANDI | IPTAL_EDILDI"
        INTEGER olusturan_id FK "ON DELETE SET NULL"
        TEXT olusturma_zamani
        TEXT check_in_zamani
        TEXT check_out_zamani
    }
    ODEMELER {
        INTEGER id PK
        INTEGER rezervasyon_id FK "ON DELETE CASCADE"
        REAL tutar "borctan dusulen"
        REAL tahsil_edilen "indirim sonrasi"
        TEXT yontem
        TEXT aciklama
        TEXT odeme_zamani
        INTEGER personel_id FK "ON DELETE SET NULL"
    }
    BILDIRIMLER {
        INTEGER id PK
        INTEGER kullanici_id FK "ON DELETE CASCADE"
        INTEGER rezervasyon_id FK "ON DELETE SET NULL"
        TEXT olay
        TEXT mesaj
        TEXT zaman
        INTEGER okundu "0 | 1"
    }
```

- Müşteri ve personel aynı `kullanicilar` tablosunda tutulur (tek tablo kalıtımı);
  `rol` sütunu okunurken `KullaniciFactory` doğru alt sınıfı üretir.
- `odalar.tip` sütunu okunurken `OdaFactory` doğru `Oda` alt sınıfını üretir.
- `rezervasyonlar.durum` sütunu okunurken `RezervasyonDurumu.koddanOlustur` ilgili State nesnesini üretir.
- `PRAGMA foreign_keys = ON` açıktır; rezervasyonu olan müşteri veya oda silinemez (RESTRICT).
- İndeksler: `ix_rez_oda_tarih (oda_id, giris_tarihi, cikis_tarihi)`, `ix_rez_musteri`, `ix_odeme_rez`, `ix_bildirim_kullanici`.

---

## 3. Sınıf Diyagramları

Tek bir dev diyagram okunaksız olacağı için sınıf diyagramı katman ve desen
bazında bölünmüştür. 3.1 tüm parçaların nasıl bağlandığını, 3.2 - 3.6 ise
üyeleriyle birlikte ayrıntıyı gösterir.

### 3.1 Genel bakış ve katmanlar

```mermaid
classDiagram
    direction LR

    class GirisEkrani
    class MusteriPaneli
    class PersonelPaneli
    class OtelYonetimFacade
    class Kullanici {
        <<abstract>>
    }
    class Oda {
        <<abstract>>
    }
    class Rezervasyon
    class RezervasyonDurumu {
        <<abstract>>
    }
    class RezervasyonOlayYoneticisi
    class IRezervasyonGozlemcisi {
        <<interface>>
    }
    class OdemeIslemcisi
    class IOdemeStratejisi {
        <<interface>>
    }
    class OdaFactory
    class KullaniciFactory
    class TemelDAO~T~ {
        <<abstract>>
    }
    class VeritabaniYoneticisi

    GirisEkrani --> OtelYonetimFacade
    MusteriPaneli --> OtelYonetimFacade
    PersonelPaneli --> OtelYonetimFacade
    MusteriPaneli ..|> IRezervasyonGozlemcisi
    PersonelPaneli ..|> IRezervasyonGozlemcisi

    OtelYonetimFacade *-- RezervasyonOlayYoneticisi : Observer
    OtelYonetimFacade *-- OdemeIslemcisi : Strategy
    OtelYonetimFacade *-- TemelDAO : DAO'lar
    OtelYonetimFacade ..> OdaFactory : Factory
    OtelYonetimFacade --> Kullanici : aktifKullanici

    RezervasyonOlayYoneticisi o-- IRezervasyonGozlemcisi
    OdemeIslemcisi o-- IOdemeStratejisi
    Rezervasyon *-- RezervasyonDurumu : State

    TemelDAO ..> VeritabaniYoneticisi : Singleton getInstance()
    TemelDAO ..> OdaFactory
    TemelDAO ..> KullaniciFactory
    OdaFactory ..> Oda : üretir
    KullaniciFactory ..> Kullanici : üretir

    note for OtelYonetimFacade "FACADE: arayüzün konuştuğu tek sınıf"
    note for VeritabaniYoneticisi "SINGLETON: tek veritabanı bağlantısı"
```

Paket / katman yapısı:

| Katman | Paket | Sorumluluk |
|---|---|---|
| Sunum | `arayuz` | Swing ekranları; yalnızca `OtelYonetimFacade` ile konuşur |
| İş (servis) | `servis` | `OtelYonetimFacade`: iş kuralları, rol kontrolü, desenlerin koordinasyonu |
| Desenler | `factory`, `durum`, `gozlemci`, `odeme` | Factory, State, Observer, Strategy |
| Model | `model` | `Kullanici`, `Oda` soyut sınıfları ve alt sınıfları, `Rezervasyon`, `Odeme`... |
| Veri erişimi | `dao` | `TemelDAO<T>` ve tablo başına bir DAO (SQL burada) |
| Altyapı | `veritabani` | `VeritabaniYoneticisi` (Singleton), şema ve örnek veri |

### 3.2 Soyut sınıflar Kullanici ve Oda + Factory

```mermaid
classDiagram
    direction TB

    class Kullanici {
        <<abstract>>
        -int id
        -String kullaniciNo
        -String ad
        -String soyad
        -String eposta
        -String telefon
        -String sifreHash
        -LocalDate kayitTarihi
        #Kullanici()
        +getRol()* String
        +getRolAdi()* String
        #getYetkiler()* Set~Yetki~
        +numaraOnEki()* String
        +yetkiliMi(Yetki yetki) boolean
        +sifreDogruMu(String sifre) boolean
        +getAdSoyad() String
        +numaraUret() String
    }
    class Musteri {
        +String ROL$
        +getRol() String
        +getRolAdi() String
        #getYetkiler() Set~Yetki~
        +numaraOnEki() String
    }
    class Personel {
        +String ROL$
        -String gorev
        +getRol() String
        +getRolAdi() String
        #getYetkiler() Set~Yetki~
        +numaraOnEki() String
        +getGorev() String
    }
    class Yetki {
        <<enumeration>>
        PROFIL_YONET
        ODA_ARA
        KENDI_REZERVASYONU
        MUSTERI_YONET
        ODA_YONET
        REZERVASYON_YONET
        KONAKLAMA_YONET
        ODEME_YONET
    }

    class Oda {
        <<abstract>>
        -int id
        -String odaNo
        -int kapasite
        -double gecelikFiyat
        -String ozellikler
        -OdaDurumu durum
        #Oda()
        +getTip()* OdaTipi
        +maksimumKapasite()* int
        +varsayilanOzellikler()* String
        +geceSayisi(LocalDate giris, LocalDate cikis) long
        +toplamTutarHesapla(LocalDate giris, LocalDate cikis) double
        +kapasiteYeterliMi(int kisiSayisi) boolean
        +rezervasyonaAcikMi() boolean
    }
    class StandartOda {
        +getTip() OdaTipi
        +maksimumKapasite() int
        +varsayilanOzellikler() String
    }
    class DeluxeOda {
        +getTip() OdaTipi
        +maksimumKapasite() int
        +varsayilanOzellikler() String
    }
    class SuitOda {
        +getTip() OdaTipi
        +maksimumKapasite() int
        +varsayilanOzellikler() String
    }
    class OdaTipi {
        <<enumeration>>
        STANDART
        DELUXE
        SUIT
    }
    class OdaDurumu {
        <<enumeration>>
        MUSAIT
        REZERVE
        DOLU
        TEMIZLIKTE
        BAKIMDA
    }

    class OdaFactory {
        +odaOlustur(String tipKodu)$ Oda
        +odaOlustur(OdaTipi tip)$ Oda
        +odaOlustur(OdaTipi tip, String odaNo, int kapasite, double gecelikFiyat, String ozellikler)$ Oda
    }
    class KullaniciFactory {
        +kullaniciOlustur(String rol)$ Kullanici
    }

    Kullanici <|-- Musteri
    Kullanici <|-- Personel
    Kullanici ..> Yetki
    Oda <|-- StandartOda
    Oda <|-- DeluxeOda
    Oda <|-- SuitOda
    Oda --> OdaDurumu
    Oda ..> OdaTipi

    OdaFactory ..> StandartOda : üretir
    OdaFactory ..> DeluxeOda : üretir
    OdaFactory ..> SuitOda : üretir
    KullaniciFactory ..> Musteri : üretir
    KullaniciFactory ..> Personel : üretir

    note for OdaFactory "FACTORY: tip koduna göre doğru Oda alt sınıfı"
```

- `StandartOda.maksimumKapasite()` = 2, `DeluxeOda` = 3, `SuitOda` = 6. Oda eklenirken
  girilen kapasite bu sınırı aşamaz; sınır alt sınıftan polimorfik olarak okunur.
- Müşteri numarası `M` + (1000 + id), personel numarası `P` + (1000 + id) olarak
  `numaraUret()` ile üretilir; ön eki alt sınıf verir (`numaraOnEki()`).

### 3.3 State deseni

```mermaid
classDiagram
    direction TB

    class Rezervasyon {
        -int id
        -int musteriId
        -int odaId
        -LocalDate girisTarihi
        -LocalDate cikisTarihi
        -int kisiSayisi
        -double toplamTutar
        -RezervasyonDurumu durum
        -LocalDateTime checkInZamani
        -LocalDateTime checkOutZamani
        +checkIn() void
        +checkOut() void
        +iptalEt() void
        +setDurum(RezervasyonDurumu durum) void
        +geceSayisi() long
        +kalanTutar() double
        +odemeDurumu() String
    }
    class RezervasyonDurumu {
        <<abstract>>
        -Map~String,Supplier~ KAYITLI_DURUMLAR$
        +koddanOlustur(String kod)$ RezervasyonDurumu
        +tumDurumlar()$ List~RezervasyonDurumu~
        +aktifDurumKodlari()$ List~String~
        +getKod()* String
        +getAd()* String
        +odaDurumunuBelirle(OdaDurumu mevcut, boolean odadaBaskaAktifRezervasyonVar)* OdaDurumu
        +checkIn(Rezervasyon r) void
        +checkOut(Rezervasyon r) void
        +iptalEt(Rezervasyon r) void
        +guncellemeyiDogrula() void
        +odemeKabulEder() boolean
        +odemeKaydiSilinebilir() boolean
        +odayiMesgulEder() boolean
        #gecersizIslem(String islem) IsKuraliIstisnasi
    }
    class OnaylandiDurumu {
        +String KOD$
        +checkIn(Rezervasyon r) void
        +checkOut(Rezervasyon r) void
        +iptalEt(Rezervasyon r) void
        +guncellemeyiDogrula() void
        +odemeKabulEder() boolean
        +odemeKaydiSilinebilir() boolean
        +odayiMesgulEder() boolean
        +odaDurumunuBelirle(OdaDurumu mevcut, boolean baskaAktif) OdaDurumu
    }
    class GirisYapildiDurumu {
        +String KOD$
        +checkIn(Rezervasyon r) void
        +checkOut(Rezervasyon r) void
        +iptalEt(Rezervasyon r) void
        +odemeKabulEder() boolean
        +odemeKaydiSilinebilir() boolean
        +odayiMesgulEder() boolean
        +odaDurumunuBelirle(OdaDurumu mevcut, boolean baskaAktif) OdaDurumu
    }
    class TamamlandiDurumu {
        +String KOD$
        +iptalEt(Rezervasyon r) void
        +odaDurumunuBelirle(OdaDurumu mevcut, boolean baskaAktif) OdaDurumu
    }
    class IptalEdildiDurumu {
        +String KOD$
        +checkIn(Rezervasyon r) void
        +iptalEt(Rezervasyon r) void
        +odemeKaydiSilinebilir() boolean
        +odaDurumunuBelirle(OdaDurumu mevcut, boolean baskaAktif) OdaDurumu
    }

    Rezervasyon *-- RezervasyonDurumu : durum
    RezervasyonDurumu <|-- OnaylandiDurumu
    RezervasyonDurumu <|-- GirisYapildiDurumu
    RezervasyonDurumu <|-- TamamlandiDurumu
    RezervasyonDurumu <|-- IptalEdildiDurumu
    OnaylandiDurumu ..> GirisYapildiDurumu : checkIn geçişi
    OnaylandiDurumu ..> IptalEdildiDurumu : iptal geçişi
    GirisYapildiDurumu ..> TamamlandiDurumu : checkOut geçişi

    note for RezervasyonDurumu "STATE: geçersiz işlemler varsayılan olarak istisna fırlatır"
```

Hangi durumda hangi işleme izin verildiği (her hücre ilgili sınıfın metodu tarafından belirlenir):

Üst sınıftaki varsayılan davranış "bu durumda bu işlem yapılamaz" istisnasıdır;
alt sınıf yalnızca izin verdiği ya da özel mesaj vermek istediği metodu ezer.

| İşlem / Sorgu | Onaylandı | Konaklıyor (GirisYapildi) | Tamamlandı | İptal Edildi |
|---|---|---|---|---|
| `checkIn()` | ✅ → Konaklıyor | ❌ | ❌ | ❌ |
| `checkOut()` | ❌ | ✅ → Tamamlandı | ❌ | ❌ |
| `iptalEt()` | ✅ → İptal Edildi | ❌ | ❌ | ❌ |
| `guncellemeyiDogrula()` | ✅ | ❌ | ❌ | ❌ |
| `odemeKabulEder()` | true | true | false | false |
| `odayiMesgulEder()` | true | true | false | false |
| `odaDurumunuBelirle()` | Müsait → Rezerve | Dolu | Temizlikte | Rezerve → Müsait (odada başka aktif rezervasyon yoksa) |

### 3.4 Observer deseni

```mermaid
classDiagram
    direction LR

    class IRezervasyonGozlemcisi {
        <<interface>>
        +guncelle(RezervasyonOlayi olay) void
    }
    class RezervasyonOlayYoneticisi {
        -List~IRezervasyonGozlemcisi~ gozlemciler
        +gozlemciEkle(IRezervasyonGozlemcisi gozlemci) void
        +gozlemciCikar(IRezervasyonGozlemcisi gozlemci) void
        +gozlemciSayisi() int
        +bildir(RezervasyonOlayi olay) void
    }
    class RezervasyonOlayi {
        -OlayTipi tip
        -Rezervasyon rezervasyon
        -Kullanici islemYapan
        -LocalDateTime zaman
    }
    class OlayTipi {
        <<enumeration>>
        REZERVASYON_OLUSTURULDU
        REZERVASYON_GUNCELLENDI
        CHECK_IN
        CHECK_OUT
        IPTAL
        ODEME_ALINDI
        ODEME_SILINDI
    }
    class OdaDurumGozlemcisi {
        -OdaDAO odaDAO
        -RezervasyonDAO rezervasyonDAO
        +guncelle(RezervasyonOlayi olay) void
    }
    class BildirimGozlemcisi {
        -BildirimDAO bildirimDAO
        +guncelle(RezervasyonOlayi olay) void
    }
    class IslemGunluguGozlemcisi {
        +guncelle(RezervasyonOlayi olay) void
    }
    class MusteriPaneli {
        +guncelle(RezervasyonOlayi olay) void
    }
    class PersonelPaneli {
        +guncelle(RezervasyonOlayi olay) void
    }
    class OtelYonetimFacade {
        -RezervasyonOlayYoneticisi olayYoneticisi
        +gozlemciEkle(IRezervasyonGozlemcisi g) void
        +gozlemciCikar(IRezervasyonGozlemcisi g) void
        -olayYayinla(OlayTipi tip, Rezervasyon r) void
    }

    RezervasyonOlayYoneticisi o-- "0..*" IRezervasyonGozlemcisi : gozlemciler
    IRezervasyonGozlemcisi <|.. OdaDurumGozlemcisi
    IRezervasyonGozlemcisi <|.. BildirimGozlemcisi
    IRezervasyonGozlemcisi <|.. IslemGunluguGozlemcisi
    IRezervasyonGozlemcisi <|.. MusteriPaneli
    IRezervasyonGozlemcisi <|.. PersonelPaneli
    RezervasyonOlayYoneticisi ..> RezervasyonOlayi : bildirir
    RezervasyonOlayi --> OlayTipi
    OtelYonetimFacade *-- RezervasyonOlayYoneticisi : Subject

    note for RezervasyonOlayYoneticisi "OBSERVER Subject: olay olunca tüm gözlemcilere haber verir"
```

| Gözlemci | Olaya tepkisi |
|---|---|
| `OdaDurumGozlemcisi` | Rezervasyonun durum nesnesine `odaDurumunuBelirle(...)` sorar, odanın durumunu günceller (Rezerve / Dolu / Temizlikte / Müsait) |
| `BildirimGozlemcisi` | Müşteriye `bildirimler` tablosuna kalıcı bildirim yazar |
| `IslemGunluguGozlemcisi` | Konsola işlem günlüğü yazar |
| `MusteriPaneli`, `PersonelPaneli` | Açık ekranı (tablolar, özet bilgiler, bildirim sayısı) yeniler; pencere kapanınca `gozlemciCikar` ile ayrılır |

### 3.5 Strategy deseni

```mermaid
classDiagram
    direction TB

    class IOdemeStratejisi {
        <<interface>>
        +getAd() String
        +detayEtiketi() String
        +detayDogrula(String detay) void
        +tahsilEdilecekTutar(double tutar) double
        +aciklamaOlustur(double tutar, double tahsilEdilen, String detay) String
    }
    class KrediKartiOdeme {
        +detayDogrula(String detay) void
        +tahsilEdilecekTutar(double tutar) double
    }
    class NakitOdeme {
        +detayDogrula(String detay) void
        +tahsilEdilecekTutar(double tutar) double
    }
    class HavaleOdeme {
        +detayDogrula(String detay) void
        +tahsilEdilecekTutar(double tutar) double
    }
    class OdemeIslemcisi {
        -IOdemeStratejisi strateji
        +setStrateji(IOdemeStratejisi strateji) void
        +getStrateji() IOdemeStratejisi
        +odemeOlustur(Rezervasyon r, double tutar, String detay, Kullanici personel) Odeme
    }
    class Odeme {
        -int id
        -int rezervasyonId
        -double tutar
        -double tahsilEdilen
        -String yontem
        -String aciklama
        -LocalDateTime odemeZamani
        -Integer personelId
    }

    IOdemeStratejisi <|.. KrediKartiOdeme
    IOdemeStratejisi <|.. NakitOdeme
    IOdemeStratejisi <|.. HavaleOdeme
    OdemeIslemcisi o-- IOdemeStratejisi : strateji
    OdemeIslemcisi ..> Odeme : oluşturur

    note for OdemeIslemcisi "STRATEGY Context: yönteme özgü kuralı bilmez, stratejiye devreder"
```

| Strateji | İstenen bilgi ve doğrulama | Tahsil edilen tutar | Açıklama |
|---|---|---|---|
| `KrediKartiOdeme` | 16 haneli kart numarası | Borçtan düşülen tutarın aynısı | Maskeli kart no + onay kodu |
| `NakitOdeme` | Yok | %5 indirimli (ör. 1.000 ₺ borç → 950 ₺ tahsil) | İndirim bilgisi |
| `HavaleOdeme` | `TR` + 24 haneli IBAN | Aynısı | IBAN + `HV-xxxxxx` referans no |

### 3.6 Facade + Singleton + DAO katmanı

```mermaid
classDiagram
    direction TB

    class OtelYonetimFacade {
        -KullaniciDAO kullaniciDAO
        -OdaDAO odaDAO
        -RezervasyonDAO rezervasyonDAO
        -OdemeDAO odemeDAO
        -BildirimDAO bildirimDAO
        -RezervasyonOlayYoneticisi olayYoneticisi
        -OdemeIslemcisi odemeIslemcisi
        -Kullanici aktifKullanici
        +girisYap(String kimlik, String sifre) Kullanici
        +musteriKaydiOl(...) Musteri
        +musaitOdaAra(LocalDate giris, LocalDate cikis, int kisi, OdaTipi tip) List~OdaAramaSonucu~
        +rezervasyonOlustur(int odaId, LocalDate giris, LocalDate cikis, int kisi) Rezervasyon
        +musteriAdinaRezervasyonOlustur(int musteriId, int odaId, LocalDate giris, LocalDate cikis, int kisi) Rezervasyon
        +rezervasyonGuncelle(int id, int odaId, LocalDate giris, LocalDate cikis, int kisi) Rezervasyon
        +rezervasyonIptal(int id) void
        +checkIn(int rezervasyonId) Rezervasyon
        +checkOut(int rezervasyonId) Rezervasyon
        +odemeAl(int rezervasyonId, double tutar, IOdemeStratejisi yontem, String detay) Odeme
        +odemeSil(int odemeId) void
        +odaEkle(...) Oda
        +musterileriAra(String metin) List~Musteri~
        -yetkiGerekli(Yetki yetki) Kullanici
        -tarihleriDogrula(LocalDate giris, LocalDate cikis) void
        -odaUygunlugunuDogrula(Oda oda, LocalDate giris, LocalDate cikis, int kisi, int haricId) void
    }
    class VeritabaniYoneticisi {
        -VeritabaniYoneticisi instance$
        -Connection baglanti
        -String dosyaYolu
        -VeritabaniYoneticisi()
        +getInstance()$ VeritabaniYoneticisi
        +getBaglanti() Connection
        +getDosyaYolu() String
        +kapat() void
    }
    class TemelDAO~T~ {
        <<abstract>>
        #baglanti() Connection
        #satirdanNesneye(ResultSet rs)* T
        #liste(String sql, Object... p) List~T~
        #tekil(String sql, Object... p) T
        #guncelle(String sql, Object... p) int
        #ekleVeIdAl(String sql, Object... p) int
        #sayi(String sql, Object... p) int
    }
    class KullaniciDAO
    class OdaDAO
    class RezervasyonDAO {
        +cakismaVarMi(int odaId, LocalDate giris, LocalDate cikis, int haricId) boolean
        +cakisanOdaIdleri(LocalDate giris, LocalDate cikis) Set~Integer~
        +filtrele(RezervasyonFiltresi f) List~Rezervasyon~
    }
    class OdemeDAO
    class BildirimDAO
    class SemaOlusturucu
    class OrnekVeriYukleyici

    TemelDAO <|-- KullaniciDAO
    TemelDAO <|-- OdaDAO
    TemelDAO <|-- RezervasyonDAO
    TemelDAO <|-- OdemeDAO
    TemelDAO <|-- BildirimDAO
    OtelYonetimFacade *-- KullaniciDAO
    OtelYonetimFacade *-- OdaDAO
    OtelYonetimFacade *-- RezervasyonDAO
    OtelYonetimFacade *-- OdemeDAO
    OtelYonetimFacade *-- BildirimDAO
    TemelDAO ..> VeritabaniYoneticisi : getInstance()
    VeritabaniYoneticisi ..> SemaOlusturucu : ilk açılışta
    VeritabaniYoneticisi ..> OrnekVeriYukleyici : tablo boşsa

    note for VeritabaniYoneticisi "SINGLETON: private constructor + static getInstance()"
    note for OtelYonetimFacade "FACADE: DAO, Factory, State, Observer, Strategy alt sistemlerini tek arayüzde toplar"
```

---

## 4. Durum (State Machine) Diyagramı

Rezervasyonun yaşam döngüsü ve her geçişte odanın (Observer ile) aldığı durum:

```mermaid
stateDiagram-v2
    state "Onaylandı" as Onaylandi
    state "Konaklıyor (GirisYapildi)" as GirisYapildi
    state "Tamamlandı" as Tamamlandi
    state "İptal Edildi" as IptalEdildi

    [*] --> Onaylandi : rezervasyon oluşturuldu / oda REZERVE
    Onaylandi --> GirisYapildi : checkIn() [giriş günü geldi] / oda DOLU
    Onaylandi --> IptalEdildi : iptalEt() / oda MÜSAİT
    GirisYapildi --> Tamamlandi : checkOut() [kalan borç = 0] / oda TEMİZLİKTE
    Tamamlandi --> [*]
    IptalEdildi --> [*]
```

Oda durumları da kendi aralarında şöyle değişir (Temizlikte → Müsait ve Bakımda
geçişlerini personel elle yapar):

```mermaid
stateDiagram-v2
    state "Müsait" as MUSAIT
    state "Rezerve" as REZERVE
    state "Dolu" as DOLU
    state "Temizlikte" as TEMIZLIKTE
    state "Bakımda" as BAKIMDA

    [*] --> MUSAIT
    MUSAIT --> REZERVE : rezervasyon oluşturuldu
    REZERVE --> MUSAIT : son aktif rezervasyon iptal edildi
    REZERVE --> DOLU : check-in
    DOLU --> TEMIZLIKTE : check-out
    TEMIZLIKTE --> MUSAIT : personel (temizlik bitti)
    MUSAIT --> BAKIMDA : personel
    BAKIMDA --> MUSAIT : personel (aktif rezervasyon varsa REZERVE)
```

---

## 5. Sequence (Ardışıl) Diyagramları

### 5.1 Müşterinin oda arayıp rezervasyon oluşturması (Facade + Factory + State + Observer)

```mermaid
sequenceDiagram
    autonumber
    actor M as Müşteri
    participant UI as MusteriPaneli / OdaAramaPaneli
    participant F as OtelYonetimFacade
    participant OD as OdaDAO
    participant OF as OdaFactory
    participant RD as RezervasyonDAO
    participant O as Oda
    participant S as RezervasyonOlayYoneticisi
    participant G1 as OdaDurumGozlemcisi
    participant G2 as BildirimGozlemcisi

    M->>UI: Tarih, kişi sayısı, oda tipi seçer ve "Müsait Odaları Ara"
    UI->>F: musaitOdaAra(giris, cikis, kisi, tip)
    F->>RD: cakisanOdaIdleri(giris, cikis)
    F->>OD: ara(null, tip, null)
    OD->>OF: odaOlustur(tip) (her satır için)
    OF-->>OD: StandartOda / DeluxeOda / SuitOda
    F-->>UI: OdaAramaSonucu listesi (Müsait / Bu tarihlerde dolu / Bakımda)
    M->>UI: Odayı seçer, "Seçili Odayı Rezerve Et"
    UI->>F: rezervasyonOlustur(odaId, giris, cikis, kisi)
    F->>F: yetkiGerekli(KENDI_REZERVASYONU)
    F->>F: tarihleriDogrula(giris, cikis)
    F->>OD: idIleBul(odaId)
    F->>O: rezervasyonaAcikMi(), kapasiteYeterliMi(kisi)
    F->>RD: cakismaVarMi(odaId, giris, cikis, 0)
    alt Kural ihlali (çakışma, kapasite, bakım, geçmiş tarih)
        F-->>UI: IsKuraliIstisnasi
        UI-->>M: Uyarı penceresi
    else Uygun
        F->>O: toplamTutarHesapla(giris, cikis)
        F->>RD: ekle(r) — durum: OnaylandiDurumu
        F->>S: bildir(REZERVASYON_OLUSTURULDU)
        S->>G1: guncelle(olay)
        G1->>OD: durumGuncelle(odaId, REZERVE)
        S->>G2: guncelle(olay)
        G2->>G2: BildirimDAO.ekle(bildirim)
        S->>UI: guncelle(olay) — tablo ve bildirim sayısı yenilenir
        F-->>UI: Rezervasyon
        UI-->>M: "Rezervasyon oluşturuldu"
    end
```

### 5.2 Personelin check-in yapması (State + Observer)

```mermaid
sequenceDiagram
    autonumber
    actor P as Personel
    participant UI as PersonelPaneli
    participant F as OtelYonetimFacade
    participant RD as RezervasyonDAO
    participant R as Rezervasyon
    participant D as OnaylandiDurumu
    participant S as RezervasyonOlayYoneticisi
    participant G as OdaDurumGozlemcisi
    participant OD as OdaDAO

    P->>UI: Rezervasyonu seçer, "Check-in"
    UI->>F: checkIn(rezervasyonId)
    F->>F: yetkiGerekli(KONAKLAMA_YONET)
    F->>RD: idIleBul(id)
    RD-->>F: Rezervasyon (durum = koddanOlustur("ONAYLANDI"))
    F->>R: checkIn()
    R->>D: checkIn(this)
    alt Durum "Onaylandı" değil
        D-->>F: IsKuraliIstisnasi (ör. "Tamamlandı durumunda check-in yapılamaz")
    else Onaylandı
        D->>R: setCheckInZamani(şimdi)
        D->>R: setDurum(new GirisYapildiDurumu())
    end
    F->>F: giriş günü geldi mi, oda bakımda mı, odada başka misafir var mı
    F->>RD: guncelle(r)
    F->>S: bildir(CHECK_IN)
    S->>G: guncelle(olay)
    G->>R: getDurum().odaDurumunuBelirle(mevcut, baskaAktifVar)
    G->>OD: durumGuncelle(odaId, DOLU)
    F-->>UI: Rezervasyon
    UI-->>P: "Check-in yapıldı"
```

### 5.3 Ödeme alma ve check-out (Strategy + State)

```mermaid
sequenceDiagram
    autonumber
    actor P as Personel
    participant UI as OdemeDialog
    participant F as OtelYonetimFacade
    participant R as Rezervasyon
    participant OI as OdemeIslemcisi
    participant ST as NakitOdeme (IOdemeStratejisi)
    participant OdD as OdemeDAO
    participant S as RezervasyonOlayYoneticisi

    P->>UI: Yöntem olarak "Nakit" ve tutar seçer
    UI->>ST: tahsilEdilecekTutar(tutar) — anlık önizleme (%5 indirim)
    P->>UI: "Ödemeyi Kaydet"
    UI->>F: odemeAl(rezervasyonId, tutar, strateji, detay)
    F->>R: getDurum().odemeKabulEder()
    F->>R: kalanTutar() — tutar kalan borcu aşamaz
    F->>OI: setStrateji(strateji)
    F->>OI: odemeOlustur(r, tutar, detay, personel)
    OI->>ST: detayDogrula(detay)
    OI->>ST: tahsilEdilecekTutar(tutar)
    OI->>ST: aciklamaOlustur(tutar, tahsil, detay)
    OI-->>F: Odeme
    F->>OdD: ekle(odeme)
    F->>S: bildir(ODEME_ALINDI)
    F-->>UI: Odeme

    Note over P,S: Kalan borç 0 olduktan sonra

    P->>F: checkOut(rezervasyonId)
    F->>R: kalanTutar() (geçişten önce okunur)
    F->>R: checkOut() → GirisYapildiDurumu.checkOut → setDurum(new TamamlandiDurumu())
    alt Kalan borç > 0
        F-->>P: IsKuraliIstisnasi ("Check-out öncesinde kalan ... tahsil edilmelidir")
    else Borç yok
        F->>S: bildir(CHECK_OUT) → oda TEMİZLİKTE
        F-->>P: "Check-out yapıldı"
    end
```
