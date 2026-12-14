# Tasarım Desenleri ve Soyut Sınıflar

Projede **6 tasarım deseni** ve **5 soyut sınıf** kullanılmıştır. Yönergede zorunlu
olanlar Singleton, Factory, Observer ve State'tir; ek olarak **Strategy** ve
**Facade** seçilmiştir. Her desen gerçek bir ihtiyaçtan doğmuştur ve sınıf
diyagramları [UML.md](UML.md) içinde ayrı ayrı gösterilmiştir.

| # | Desen | Tür | Sınıflar | Hangi sorunu çözüyor? |
|---|---|---|---|---|
| 1 | Singleton | Yaratımsal | `veritabani.VeritabaniYoneticisi` | Uygulama boyunca tek bir SQLite bağlantısı |
| 2 | Factory | Yaratımsal | `factory.OdaFactory`, `factory.KullaniciFactory` | Veritabanındaki tip/rol metninden doğru alt sınıfı üretmek |
| 3 | Observer | Davranışsal | `gozlemci.*`, `MusteriPaneli`, `PersonelPaneli` | Rezervasyon olayında oda durumu, bildirim, günlük ve ekranların kendiliğinden güncellenmesi |
| 4 | State | Davranışsal | `durum.*`, `model.Rezervasyon` | Rezervasyonun durumuna göre check-in / check-out / iptal / ödeme kurallarının değişmesi |
| 5 | Strategy (ek) | Davranışsal | `odeme.*` | Ödeme yöntemine göre farklı doğrulama, indirim ve makbuz kuralları |
| 6 | Facade (ek) | Yapısal | `servis.OtelYonetimFacade` | Arayüzün DAO'lara ve desen sınıflarına doğrudan bağımlı olmaması |

---

## 1. Singleton — `VeritabaniYoneticisi`

**Sorun:** Her DAO kendi bağlantısını açsaydı aynı SQLite dosyasına birden fazla
bağlantı açılır, şema her seferinde yeniden kontrol edilir ve kilitlenme
(`database is locked`) hataları oluşabilirdi.

**Çözüm:** Kurucu `private`, örnek `private static` bir alanda tutulur ve yalnızca
`getInstance()` ile alınır. İlk çağrıda bağlantı açılır, `PRAGMA foreign_keys = ON`
yapılır, tablolar oluşturulur ve tablo boşsa örnek veri yüklenir.

```java
private static VeritabaniYoneticisi instance;

private VeritabaniYoneticisi() { ... bağlantı + şema + örnek veri ... }

public static synchronized VeritabaniYoneticisi getInstance() {
    if (instance == null) {
        instance = new VeritabaniYoneticisi();
    }
    return instance;
}
```

- **Kullanıldığı yer:** `TemelDAO.baglanti()` → `VeritabaniYoneticisi.getInstance().getBaglanti()`;
  `Main` kapanırken `kapat()`.
- `synchronized`: iki iş parçacığı aynı anda ilk kez çağırırsa iki örnek oluşmasını engeller.
- Test: `IsKurallariTest.singleton_herZamanAyniOrnek` iki çağrının aynı nesneyi döndürdüğünü doğrular.

## 2. Factory — `OdaFactory` ve `KullaniciFactory`

**Sorun:** Veritabanında oda tipi yalnızca `STANDART / DELUXE / SUIT` metni, kullanıcı
rolü `MUSTERI / PERSONEL` metni olarak tutulur. Okurken hangi alt sınıfın
oluşturulacağı bilgisi her yere dağılsaydı, yeni bir oda tipi eklemek birçok
dosyayı değiştirmeyi gerektirirdi.

**Çözüm:** Üretim bilgisi tek bir sınıfta toplanır. İstemci (DAO, Facade) yalnızca
soyut `Oda` / `Kullanici` tipini bilir; `new StandartOda()` gibi somut sınıflara
bağımlı değildir.

| Rol | Sınıf |
|---|---|
| Product (soyut ürün) | `Oda`, `Kullanici` |
| Concrete Product | `StandartOda`, `DeluxeOda`, `SuitOda`; `Musteri`, `Personel` |
| Factory | `OdaFactory.odaOlustur(...)`, `KullaniciFactory.kullaniciOlustur(rol)` |
| Client | `OdaDAO.satirdanNesneye`, `KullaniciDAO.satirdanNesneye`, `OtelYonetimFacade.odaEkle / odaGuncelle / odaSablonu` |

```java
Oda oda = OdaFactory.odaOlustur(rs.getString("tip")); // OdaDAO
// döner: StandartOda / DeluxeOda / SuitOda — ama değişken tipi soyut Oda
```

Fabrikadan çıkan nesne **gerçekten farklı davranır**: `maksimumKapasite()` Standart
için 2, Deluxe için 3, Suit için 6 döner; `varsayilanOzellikler()` de tipe göre
değişir. Oda ekleme ekranı (`OdaFormDialog`) bu değerleri fabrikadan aldığı şablon
nesneden okur. Yani `if` yalnızca *hangi nesnenin üretileceğine* karar verir; sonraki
tüm davranış polimorfizmle yürür.

## 3. Observer — `RezervasyonOlayYoneticisi` + gözlemciler

**Sorun:** Bir rezervasyon oluşturulduğunda, check-in / check-out yapıldığında,
iptal edildiğinde veya ödeme alındığında birden fazla şeyin değişmesi gerekir:
odanın durumu, müşteriye giden bildirim, işlem günlüğü ve açık olan ekranlar.
Bunlar Facade içine tek tek yazılsaydı her yeni tepki için iş kodunu değiştirmek gerekirdi.

**Çözüm:**

| Rol | Sınıf |
|---|---|
| Subject | `RezervasyonOlayYoneticisi` (`gozlemciEkle`, `gozlemciCikar`, `bildir`) |
| Observer arayüzü | `IRezervasyonGozlemcisi.guncelle(RezervasyonOlayi)` |
| Concrete Observer | `OdaDurumGozlemcisi`, `BildirimGozlemcisi`, `IslemGunluguGozlemcisi`, `MusteriPaneli`, `PersonelPaneli` |
| Olay nesnesi | `RezervasyonOlayi` (`OlayTipi`, rezervasyon, işlemi yapan, zaman) |

```java
// OtelYonetimFacade kurucusu
olayYoneticisi.gozlemciEkle(new OdaDurumGozlemcisi(odaDAO, rezervasyonDAO));
olayYoneticisi.gozlemciEkle(new BildirimGozlemcisi(bildirimDAO));
olayYoneticisi.gozlemciEkle(new IslemGunluguGozlemcisi());

// Her iş işleminden sonra
olayYayinla(OlayTipi.CHECK_IN, r);   // → tüm gözlemcilerin guncelle() metodu çağrılır
```

- Paneller açıldığında `facade.gozlemciEkle(this)`, kapanırken `gozlemciCikar(this)` çağırır.
- Bir gözlemcide hata olursa diğerleri yine çalışır (`bildir` içinde gözlemci başına `try/catch`).
- Liste `CopyOnWriteArrayList`: bildirim sırasında ekleme/çıkarma güvenlidir.
- Test: `observer_musteriyeBildirimUretir` ve `yasamDongusu_...` (oda durumu gözlemci ile değişir).

## 4. State — `RezervasyonDurumu` ve alt sınıfları

**Sorun:** Bir rezervasyona hangi işlemin yapılabileceği durumuna bağlıdır:
"Tamamlandı" rezervasyon iptal edilemez, "İptal Edildi" rezervasyona check-in yapılamaz,
"Onaylandı" rezervasyon check-out edilemez, kapanmış rezervasyona ödeme alınamaz...
Bunlar `if (durum.equals("ONAYLANDI")) ... else if ...` zincirleriyle yazılsaydı her
işlemde aynı zincir tekrar ederdi.

**Çözüm:** Her durum ayrı bir sınıftır. `Rezervasyon` (Context) isteği o anki durum
nesnesine devreder; geçişi de durum nesnesinin kendisi yapar.

| Rol | Sınıf |
|---|---|
| Context | `Rezervasyon` (`checkIn()`, `checkOut()`, `iptalEt()` → `durum.xxx(this)`) |
| State (soyut) | `RezervasyonDurumu` |
| Concrete State | `OnaylandiDurumu`, `GirisYapildiDurumu`, `TamamlandiDurumu`, `IptalEdildiDurumu` |

```java
// Rezervasyon (Context)
public void checkIn() { durum.checkIn(this); }

// RezervasyonDurumu (varsayılan: işlem geçersiz)
public void checkIn(Rezervasyon r) { throw gecersizIslem("check-in"); }

// OnaylandiDurumu (yalnızca burada izin var)
public void checkIn(Rezervasyon r) {
    r.setCheckInZamani(LocalDateTime.now().withNano(0));
    r.setDurum(new GirisYapildiDurumu());
}
```

Durum nesneleri yalnızca işlem izni vermez, başka kararları da verir:

- `odemeKabulEder()` → Facade ödeme almadan önce sorar.
- `odemeKaydiSilinebilir()` → ödeme kaydı iptal edilmeden önce sorulur.
- `guncellemeyiDogrula()` → yalnızca "Onaylandı" rezervasyon güncellenebilir.
- `odayiMesgulEder()` → tarih çakışması sorgusunda hangi durumların sayılacağı (`aktifDurumKodlari()`).
- `odaDurumunuBelirle(...)` → Observer bu sonuca göre odayı Rezerve / Dolu / Temizlikte / Müsait yapar.

Veritabanından okurken `RezervasyonDurumu.koddanOlustur("GIRIS_YAPILDI")` ilgili durum
nesnesini kayıt tablosundan (`Map<String, Supplier<RezervasyonDurumu>>`) üretir;
burada da `switch` yoktur.

## 5. Strategy (Ek Desen 1) — Ödeme yöntemleri

**Sorun:** Kredi kartı 16 haneli kart numarası, havale geçerli bir IBAN ister, nakit
hiçbir bilgi istemez ama %5 indirim uygular. Her yöntemin makbuz açıklaması da
farklıdır. Yeni bir yöntem (ör. sanal POS) eklemek mevcut kodu bozmamalıdır.

**Çözüm:** Her yöntem `IOdemeStratejisi` arayüzünü uygulayan ayrı bir sınıftır.
`OdemeIslemcisi` (Context) yöntemi bilmez; çalışma zamanında verilen stratejiye devreder.

| Rol | Sınıf |
|---|---|
| Strategy | `IOdemeStratejisi` |
| Concrete Strategy | `KrediKartiOdeme`, `NakitOdeme`, `HavaleOdeme` |
| Context | `OdemeIslemcisi` (`setStrateji`, `odemeOlustur`) |

```java
odemeIslemcisi.setStrateji(yontem);   // kullanıcının seçtiği nesne
Odeme odeme = odemeIslemcisi.odemeOlustur(r, tutar, detay, personel);
// içeride: strateji.detayDogrula(detay); strateji.tahsilEdilecekTutar(tutar); strateji.aciklamaOlustur(...)
```

Ödeme ekranındaki açılır liste doğrudan strateji nesnelerini listeler; seçim değişince
istenen bilgi etiketi (`detayEtiketi()`) ve tahsil edilecek tutar önizlemesi
(`tahsilEdilecekTutar()`) yine stratejiden okunur.

## 6. Facade (Ek Desen 2) — `OtelYonetimFacade`

**Sorun:** Bir rezervasyon oluşturmak için yetki kontrolü, tarih doğrulama, oda
uygunluğu, çakışma sorgusu, tutar hesabı, kayıt ve olay yayınlama gerekir; bu işlem
5 DAO'ya, Factory'ye, State'e, Observer'a ve Strategy'ye dokunur. Arayüz bunların
hepsini bilseydi ekran kodu iş kurallarıyla iç içe geçerdi.

**Çözüm:** Arayüz yalnızca `OtelYonetimFacade` ile konuşur. Örneğin
`facade.rezervasyonOlustur(odaId, giris, cikis, kisi)` tek bir çağrıdır; tüm alt
sistem koordinasyonu Facade içindedir. Oturumdaki kullanıcı ve rol tabanlı yetki
kontrolü (`yetkiGerekli(Yetki)`) da burada yapılır, bu yüzden bir müşteri arayüzü
atlayıp personel metodunu çağırsa bile `YetkisizIslemIstisnasi` alır.

---

## Soyut Sınıflar

| Soyut sınıf | Alt sınıflar | Soyut metotlar | Ortak (somut) davranış |
|---|---|---|---|
| **`model.Kullanici`** | `Musteri`, `Personel` | `getRol()`, `getRolAdi()`, `getYetkiler()`, `numaraOnEki()` | `yetkiliMi(Yetki)`, `sifreDogruMu`, `getAdSoyad`, `numaraUret` |
| **`model.Oda`** | `StandartOda`, `DeluxeOda`, `SuitOda` | `getTip()`, `maksimumKapasite()`, `varsayilanOzellikler()` | `geceSayisi`, `toplamTutarHesapla`, `kapasiteYeterliMi`, `rezervasyonaAcikMi` |
| `durum.RezervasyonDurumu` | 4 durum sınıfı | `getKod()`, `getAd()`, `odaDurumunuBelirle(...)` | Varsayılan "geçersiz işlem" davranışları |
| `dao.TemelDAO<T>` | 5 DAO | `satirdanNesneye(ResultSet)` | `liste`, `tekil`, `guncelle`, `ekleVeIdAl`, `sayi` (PreparedStatement) |
| `arayuz.FormDialog` | `MusteriFormDialog`, `OdaFormDialog` | `kaydet()` | Kaydet / Vazgeç düğmeleri, hata gösterimi |

Yönergede istenen iki soyut sınıf `Kullanici` ve `Oda`'dır; ikisi de doğrudan
örneklenemez (`protected` kurucu + `abstract`), alt sınıflar soyut metotları kendi
kurallarıyla doldurur ve iş kodu yalnızca soyut tiple çalışır.

## Desen kullanımı neden "if-else taklidi" değildir?

- **State:** Durum kontrolü için hiçbir yerde `if (durum == ...)` zinciri yoktur;
  işlem `durum.checkIn(this)` gibi polimorfik çağrıyla durum nesnesine gider.
- **Strategy:** Ödeme yöntemi için `if (yontem.equals("Nakit"))` yoktur; seçilen nesnenin metodu çağrılır.
- **Observer:** Facade, kimin dinlediğini bilmez; yalnızca `bildir()` çağırır. Yeni bir tepki eklemek için yeni bir gözlemci sınıfı yazmak yeterlidir.
- **Factory:** `if / else if` yalnızca hangi nesnenin üretileceğine karar verir (dersteki
  `PaymentFactory` örneğiyle aynı yapı); üretilen nesneler farklı davranışa sahip gerçek
  alt sınıflardır ve istemci yalnızca soyut tipi kullanır.
