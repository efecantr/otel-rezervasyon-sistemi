# Otel Rezervasyon ve Müşteri Takip Sistemi

**Yazılım Mimarisi ve Tasarımı — Dönem Projesi (PRJ-4) · EKİP.11**

Bir otelin oda, müşteri, rezervasyon, konaklama (check-in / check-out) ve ödeme
süreçlerini yöneten; **Java Swing** masaüstü arayüzüne ve **SQLite** veritabanına sahip,
katmanlı mimaride yazılmış bir uygulamadır. Projede **Singleton, Factory, Observer,
State** desenlerine ek olarak **Strategy** ve **Facade** desenleri ile **Kullanici** ve
**Oda** soyut sınıfları kullanılmıştır.

---

## İçindekiler

1. [Projenin Amacı](#1-projenin-amacı)
2. [Kapsam ve Kullanıcı Rolleri](#2-kapsam-ve-kullanıcı-rolleri)
3. [Özellikler](#3-özellikler)
4. [İş Kuralları](#4-i̇ş-kuralları)
5. [Kullanılan Teknolojiler](#5-kullanılan-teknolojiler)
6. [Mimari](#6-mimari)
7. [Tasarım Desenleri](#7-tasarım-desenleri)
8. [Soyut Sınıflar](#8-soyut-sınıflar)
9. [Veritabanı](#9-veritabanı)
10. [Kurulum ve Çalıştırma](#10-kurulum-ve-çalıştırma)
11. [Demo Hesapları ve Örnek Veriler](#11-demo-hesapları-ve-örnek-veriler)
12. [Testler](#12-testler)
13. [Proje Yapısı](#13-proje-yapısı)
14. [Ekran Görüntüleri](#14-ekran-görüntüleri)
15. [Dokümantasyon (UML)](#15-dokümantasyon-uml)
16. [Ekip Üyeleri](#16-ekip-üyeleri)

---

## 1. Projenin Amacı

Küçük ve orta ölçekli bir otelin günlük işleyişini tek bir uygulamada toplamak:

- Müşterinin tarih, kişi sayısı ve oda tipine göre **müsait odaları görüp kendi
  rezervasyonunu oluşturabilmesi** ve rezervasyonlarını takip edebilmesi,
- Personelin **müşteri, oda, rezervasyon, check-in / check-out ve ödeme** işlemlerini
  tek panelden yönetebilmesi,
- Aynı odanın aynı tarihlerde iki kez satılması, kapasite aşımı, ödenmemiş
  konaklamanın kapatılması gibi **hataların sistem tarafından engellenmesi**,
- Tüm verilerin **kalıcı olarak** veritabanında saklanması.

## 2. Kapsam ve Kullanıcı Rolleri

Sistemde iki rol vardır. İkisi de `Kullanici` soyut sınıfından türer ve yetkilerini
kendi sınıfı belirler (`Yetki` enum).

| Rol | Sınıf | Yapabildikleri |
|---|---|---|
| **Müşteri** | `Musteri` | Kayıt olma, giriş, oda arama, kendi adına rezervasyon, kendi rezervasyonlarını görme/iptal etme, geçmiş konaklamalar, bildirimler, profil ve şifre güncelleme |
| **Personel** | `Personel` | Müşteri, oda, rezervasyon ve ödeme yönetimi; müşteri adına rezervasyon; check-in / check-out; oda durumlarını değiştirme |

Bir müşteri yalnızca **kendi** kayıtlarını görebilir; başka bir müşterinin
rezervasyonuna erişmeye çalışırsa `YetkisizIslemIstisnasi` alır. Yetki kontrolü
arayüzde değil iş katmanında (`OtelYonetimFacade`) yapılır.

## 3. Özellikler

### Müşteri paneli
- **Oda Ara & Rezervasyon:** giriş-çıkış tarihi, kişi sayısı ve oda tipine göre arama;
  her oda için gece sayısı, toplam tutar ve uygunluk (Müsait / Bu tarihlerde dolu / Bakımda)
- **Rezervasyonlarım:** aktif rezervasyonlar, detay, ödeme durumu, iptal
- **Geçmiş Konaklamalarım**
- **Bildirimlerim:** rezervasyon, check-in/out, iptal ve ödeme olaylarında otomatik bildirim (Observer)
- **Profilim:** ad, soyad, e-posta, telefon güncelleme ve şifre değiştirme

### Personel paneli
- Üst bantta canlı özet: odaların durum sayıları, bugün giriş / çıkış bekleyen misafir sayısı
- **Rezervasyonlar:** tarih aralığı, müşteri, oda no, oda tipi ve duruma göre filtreleme;
  yeni rezervasyon (müşteri adına), detay, güncelleme, ödeme alma, check-in, check-out, iptal
- **Müşteriler:** ad, soyad, telefon, e-posta veya müşteri no ile arama; ekleme, düzenleme,
  silme, müşteri detayı (rezervasyonlar, geçmiş konaklamalar, ödemeler, açık bakiye)
- **Odalar:** oda no, tip, kapasiteye göre arama; ekleme, düzenleme, silme, durum değiştirme
  (Müsait / Temizlikte / Bakımda)
- **Ödemeler:** tüm ödeme kayıtları, arama, ödeme kaydını iptal etme

## 4. İş Kuralları

| Kural | Nerede uygulanır |
|---|---|
| Çıkış tarihi giriş tarihinden sonra olmalı, giriş tarihi geçmiş olamaz, en fazla 60 gece | `OtelYonetimFacade.tarihleriDogrula` |
| Kişi sayısı oda kapasitesini aşamaz | `Oda.kapasiteYeterliMi` |
| Aynı oda aynı tarihlerde iki aktif rezervasyona verilemez (çıkış günü yeni giriş yapılabilir) | `RezervasyonDAO.cakismaVarMi` |
| Bakımdaki oda rezerve edilemez ve check-in alamaz | `Oda.rezervasyonaAcikMi`, `OdaDurumu` |
| Toplam tutar = gece sayısı × gecelik fiyat | `Oda.toplamTutarHesapla` |
| Oda kapasitesi oda tipinin üst sınırını aşamaz (Standart 2, Deluxe 3, Suit 6) | `Oda.maksimumKapasite` (alt sınıflar) |
| Check-in yalnızca "Onaylandı" rezervasyonda ve giriş günü geldiğinde yapılır | `OnaylandiDurumu.checkIn` + Facade |
| Check-out yalnızca "Konaklıyor" durumunda ve **kalan borç 0 ise** yapılır | `GirisYapildiDurumu.checkOut` + Facade |
| Tamamlanan veya iptal edilen rezervasyona ödeme alınamaz; ödeme kalan borcu aşamaz | `RezervasyonDurumu.odemeKabulEder` |
| Müşteri yalnızca giriş tarihi gelmemiş rezervasyonunu iptal edebilir | `OtelYonetimFacade.rezervasyonIptal` |
| Rezervasyonu olan müşteri veya oda silinemez | Facade + `ON DELETE RESTRICT` |
| İçinde misafir olan odanın durumu elle değiştirilemez | `OtelYonetimFacade.odaDurumuDegistir` |
| E-posta benzersiz ve geçerli olmalı, telefon 10-11 hane, şifre en az 6 karakter | `Dogrulayici` |
| Şifreler düz metin değil, tuzlu SHA-256 özeti olarak saklanır | `SifreYardimcisi` |

## 5. Kullanılan Teknolojiler

| Teknoloji | Sürüm | Kullanım amacı |
|---|---|---|
| Java | 8 ve üzeri (bytecode hedefi Java 8) | Programlama dili |
| Java Swing + [FlatLaf](https://www.formdev.com/flatlaf/) | 3.5.4 | Masaüstü arayüz ve modern tema |
| SQLite ([sqlite-jdbc](https://github.com/xerial/sqlite-jdbc)) | 3.46.1.3 | Gömülü ilişkisel veritabanı (`otel.db`), kurulum gerektirmez |
| JDBC (`PreparedStatement`) | — | Veri erişimi, SQL enjeksiyonuna karşı parametreli sorgular |
| Maven | 3.6+ | Bağımlılık yönetimi, derleme, test ve tek dosya (fat) jar |
| JUnit | 4.13.2 | İş kuralı testleri |
| Mermaid | — | UML diyagramları (GitHub üzerinde doğrudan çizilir) |

## 6. Mimari

Uygulama **katmanlı mimari** ile yazılmıştır; her katman yalnızca altındaki katmanı bilir.

```mermaid
flowchart TB
    UI["<b>Sunum katmanı</b> — arayuz<br/>GirisEkrani, MusteriPaneli, PersonelPaneli, diyaloglar"]
    F["<b>İş katmanı</b> — servis<br/>OtelYonetimFacade (FACADE)<br/>iş kuralları + rol tabanlı yetki"]
    P["<b>Desen paketleri</b><br/>factory (FACTORY) · durum (STATE)<br/>gozlemci (OBSERVER) · odeme (STRATEGY)"]
    M["<b>Model</b> — model<br/>Kullanici, Oda (abstract) · Rezervasyon · Odeme · Bildirim"]
    D["<b>Veri erişim katmanı</b> — dao<br/>TemelDAO&lt;T&gt; → KullaniciDAO, OdaDAO, RezervasyonDAO, OdemeDAO, BildirimDAO"]
    V["<b>Altyapı</b> — veritabani<br/>VeritabaniYoneticisi (SINGLETON) · SemaOlusturucu · OrnekVeriYukleyici"]
    DB[("SQLite<br/>otel.db")]

    UI -->|"yalnızca Facade metotları"| F
    UI -. "gözlemci olarak abone olur" .-> P
    F --> P
    F --> D
    F --> M
    P --> M
    D --> M
    D --> V
    V --> DB
```

## 7. Tasarım Desenleri

| Desen | Sınıflar | Neden kullanıldı? |
|---|---|---|
| **Singleton** | `VeritabaniYoneticisi` | Uygulama boyunca **tek** veritabanı bağlantısı; şema ve örnek veri yalnızca bir kez hazırlanır |
| **Factory** | `OdaFactory`, `KullaniciFactory` | Veritabanındaki `tip` / `rol` metninden doğru alt sınıfı (`StandartOda`, `DeluxeOda`, `SuitOda` / `Musteri`, `Personel`) üretmek; istemci somut sınıflara bağımlı olmaz |
| **Observer** | `RezervasyonOlayYoneticisi`, `IRezervasyonGozlemcisi`, `OdaDurumGozlemcisi`, `BildirimGozlemcisi`, `IslemGunluguGozlemcisi`, paneller | Bir rezervasyon olayında oda durumunun, müşteri bildiriminin, işlem günlüğünün ve açık ekranların kendiliğinden güncellenmesi |
| **State** | `RezervasyonDurumu`, `OnaylandiDurumu`, `GirisYapildiDurumu`, `TamamlandiDurumu`, `IptalEdildiDurumu`, `Rezervasyon` (context) | Check-in / check-out / iptal / güncelleme / ödeme izinlerinin rezervasyonun durumuna göre değişmesi — `if (durum == ...)` zincirleri yerine |
| **Strategy** *(ek)* | `IOdemeStratejisi`, `KrediKartiOdeme`, `NakitOdeme`, `HavaleOdeme`, `OdemeIslemcisi` (context) | Her ödeme yönteminin farklı doğrulama (kart no / IBAN), indirim (nakitte %5) ve makbuz kuralı |
| **Facade** *(ek)* | `OtelYonetimFacade` | Arayüzün 5 DAO'ya ve tüm desen sınıflarına doğrudan bağımlı olmaması; iş kuralları ve yetki kontrolünün tek yerde toplanması |

Ayrıntılı açıklamalar, rol tabloları ve kod örnekleri:
**[docs/TASARIM_DESENLERI.md](docs/TASARIM_DESENLERI.md)**

## 8. Soyut Sınıflar

| Soyut sınıf | Alt sınıflar | Soyut metotlar |
|---|---|---|
| **`Kullanici`** | `Musteri`, `Personel` | `getRol()`, `getRolAdi()`, `getYetkiler()`, `numaraOnEki()` |
| **`Oda`** | `StandartOda`, `DeluxeOda`, `SuitOda` | `getTip()`, `maksimumKapasite()`, `varsayilanOzellikler()` |
| `RezervasyonDurumu` | 4 durum sınıfı | `getKod()`, `getAd()`, `odaDurumunuBelirle(...)` |
| `TemelDAO<T>` | 5 DAO sınıfı | `satirdanNesneye(ResultSet)` |
| `FormDialog` | `MusteriFormDialog`, `OdaFormDialog` | `kaydet()` |

## 9. Veritabanı

SQLite dosyası (`otel.db`) uygulama ilk açıldığında **çalışma klasöründe** otomatik
oluşturulur ve tablolar boşsa örnek verilerle doldurulur. Uygulama kapatılıp açıldığında
tüm kayıtlar korunur. Tablolar: `kullanicilar`, `odalar`, `rezervasyonlar`, `odemeler`,
`bildirimler` (yabancı anahtarlar ve `CHECK` kısıtları açık).

ER diyagramı: [docs/UML.md → ER Diyagramı](docs/UML.md#2-er-varlık-i̇lişki-diyagramı)

> Veritabanını sıfırlamak için uygulamayı kapatıp `otel.db` dosyasını silmeniz yeterlidir;
> bir sonraki açılışta örnek verilerle yeniden oluşturulur. Farklı bir dosya kullanmak için:
> `java -Dotel.db=baska.db -jar target/otel-rezervasyon.jar`

## 10. Kurulum ve Çalıştırma

### Gereksinimler
- **JDK 8 veya üzeri** (JDK 17 / 21 önerilir)
- **Maven 3.6+** — IntelliJ IDEA kullanılıyorsa ayrıca kurmaya gerek yoktur (IDE içinde gelir)
- İnternet bağlantısı yalnızca ilk derlemede bağımlılıkları indirmek için gerekir

### Seçenek A — IntelliJ IDEA
1. `File → Open` ile proje klasöründeki `pom.xml` dosyasını açın, *Open as Project* deyin.
2. Maven bağımlılıkları indirilince `src/main/java/com/ekip11/otel/Main.java` dosyasını açın.
3. `main` metodunun yanındaki ▶ düğmesine basın.

### Seçenek B — Komut satırı (Maven)

```bash
git clone https://github.com/efecantr/otel-rezervasyon-sistemi.git
cd otel-rezervasyon-sistemi

# Derle, testleri çalıştır ve tek dosya jar üret
mvn clean package

# Çalıştır
java -jar target/otel-rezervasyon.jar
```

Derlemeden doğrudan çalıştırmak için: `mvn compile exec:java`

## 11. Demo Hesapları ve Örnek Veriler

Giriş ekranındaki **Demo müşteri / Demo personel** düğmeleri bilgileri otomatik doldurur.
Giriş, kullanıcı numarası **veya** e-posta ile yapılabilir.

| Rol | Kullanıcı no | E-posta | Şifre |
|---|---|---|---|
| Personel (Resepsiyon) | `P1001` | `personel@otel.com` | `personel123` |
| Personel (Müdür) | `P1002` | `mudur@otel.com` | `mudur123` |
| Müşteri | `M1003` | `ali@ornek.com` | `musteri123` |
| Müşteri | `M1004` | `zeynep@ornek.com` | `musteri123` |
| Müşteri | `M1005` | `can@ornek.com` | `musteri123` |

Örnek veriler, uygulamanın açıldığı güne göre tarihlenir; böylece her açılışta
denenebilecek senaryolar hazır olur:

- 9 oda (Standart / Deluxe / Suit), her durumdan en az bir oda (Müsait, Rezerve, Dolu, Temizlikte, Bakımda)
- **Bugün giriş bekleyen** bir rezervasyon (check-in denemesi için)
- **Şu an konaklayan ve kısmi ödemeli** bir rezervasyon (ödeme al → check-out denemesi için)
- İleri tarihli, tamamlanmış ve iptal edilmiş rezervasyonlar, ödemeler ve bildirimler

## 12. Testler

```bash
mvn test
```

`src/test/java/com/ekip11/otel/IsKurallariTest.java` içindeki **18 JUnit testi** ayrı bir
test veritabanı (`target/test-otel.db`) üzerinde çalışır ve şunları doğrular:

- Singleton'ın tek örnek döndürmesi, Factory'nin doğru alt sınıfı üretmesi, oda tipine göre kapasite sınırı
- Tutar hesabı, tarih kuralları, kapasite kontrolü, tarih çakışması (çıkış günü yeniden kiralanabilir)
- Bakımdaki odanın rezerve edilememesi
- Tam yaşam döngüsü: rezervasyon → check-in → ödeme → check-out ve her adımda oda durumu (State + Observer)
- İptalin odayı ve tarihleri serbest bırakması, giriş günü gelmeden check-in yapılamaması
- Rezervasyon güncelleme kuralları, Strategy ile ödeme yöntemlerinin farklı kuralları
- Müşterinin başkasının kaydına erişememesi, kayıt / giriş / şifre değiştirme
- İlişkili kaydı olan müşteri ve odanın silinememesi, verilerin dosyaya kalıcı yazılması

## 13. Proje Yapısı

```
otel-rezervasyon-sistemi/
├── pom.xml
├── README.md
├── docs/
│   ├── UML.md                    # Use-Case, ER, Sınıf, Durum ve Sequence diyagramları
│   ├── TASARIM_DESENLERI.md      # Desen ve soyut sınıf açıklamaları
│   └── ekran-goruntuleri/
└── src/
    ├── main/java/com/ekip11/otel/
    │   ├── Main.java
    │   ├── arayuz/       # Swing ekranları (GirisEkrani, MusteriPaneli, PersonelPaneli, diyaloglar)
    │   ├── servis/       # OtelYonetimFacade                     ← FACADE
    │   ├── factory/      # OdaFactory, KullaniciFactory          ← FACTORY
    │   ├── durum/        # RezervasyonDurumu + 4 durum sınıfı    ← STATE
    │   ├── gozlemci/     # Olay yöneticisi + gözlemciler         ← OBSERVER
    │   ├── odeme/        # Ödeme stratejileri + OdemeIslemcisi   ← STRATEGY
    │   ├── model/        # Kullanici, Oda (abstract) ve diğer varlıklar
    │   ├── dao/          # TemelDAO<T> ve tablo başına DAO
    │   ├── veritabani/   # VeritabaniYoneticisi                  ← SINGLETON
    │   ├── istisna/      # IsKuraliIstisnasi, YetkisizIslemIstisnasi, VeriErisimIstisnasi
    │   └── yardimci/     # Doğrulama, tarih/para biçimleri, şifre özeti
    └── test/java/com/ekip11/otel/IsKurallariTest.java
```

## 14. Ekran Görüntüleri

| Giriş | Müşteri — Oda arama |
|---|---|
| ![Giriş ekranı](docs/ekran-goruntuleri/01-giris.png) | ![Oda arama](docs/ekran-goruntuleri/02-musteri-oda-arama.png) |

| Personel — Rezervasyonlar | Personel — Odalar |
|---|---|
| ![Rezervasyonlar](docs/ekran-goruntuleri/05-personel-rezervasyonlar.png) | ![Odalar](docs/ekran-goruntuleri/07-personel-odalar.png) |

| Ödeme alma (Strategy) | Müşteri detayı |
|---|---|
| ![Ödeme alma](docs/ekran-goruntuleri/09-odeme-alma.png) | ![Müşteri detayı](docs/ekran-goruntuleri/10-musteri-detay.png) |

Diğer ekranlar: [docs/ekran-goruntuleri](docs/ekran-goruntuleri)

## 15. Dokümantasyon (UML)

[docs/UML.md](docs/UML.md) içinde (hepsi kaynak koddaki sınıf ve metot adlarıyla birebir):

- **Use-Case diyagramı** — Müşteri ve Personel aktörleri
- **ER diyagramı** — 5 tablo, anahtarlar ve ilişkiler
- **Sınıf diyagramları** — genel bakış, `Kullanici` / `Oda` soyut sınıfları + Factory, State, Observer, Strategy, Facade + Singleton + DAO
- **Durum diyagramları** — rezervasyon yaşam döngüsü ve oda durumları
- **Sequence diyagramları** — oda arama + rezervasyon oluşturma, check-in, ödeme alma + check-out

## 16. Ekip Üyeleri

| Ad Soyad | Öğrenci No | GitHub | Sorumluluk |
|---|---|---|---|
| Efe Can Erarslan | 1240505078 | [@efecantr](https://github.com/efecantr) | Veritabanı ve Singleton, model / soyut sınıflar, Factory, DAO katmanı |
| Mustafa Güler | 1240505071 | [@birbmusti](https://github.com/birbmusti) | State, Observer, Strategy, Facade ve iş kuralları, testler |
| Kerem Holoğlu | 1240505003 | [@kreholo](https://github.com/kreholo) | Swing arayüzü, UML diyagramları, README ve dokümantasyon |
