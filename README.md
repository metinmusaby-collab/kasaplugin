# KasaPlugin

Menüden yönetilen, animasyonlu kasa (crate) eklentisi. Paper/Spigot 1.21.11 için yazılmıştır (Java 25).

## Derleme (Build)

### Yöntem A — GitHub Actions (senin için otomatik derler)

Projede `.github/workflows/build.yml` hazır. Yapman gereken:

1. GitHub'da yeni (boş) bir repo oluştur.
2. Bu klasörü o repoya push'la:
   ```bash
   cd KasaPlugin
   git init
   git add .
   git commit -m "İlk sürüm"
   git branch -M main
   git remote add origin https://github.com/<kullanıcı-adın>/<repo-adın>.git
   git push -u origin main
   ```
3. GitHub'da repo sayfasında **Actions** sekmesine git — push sonrası "Build KasaPlugin"
   iş akışı otomatik başlar (birkaç dakika sürer).
4. İş bitince açılan çalıştırmanın (workflow run) altındaki **Artifacts** bölümünden
   `KasaPlugin-jar` adlı zip'i indir — içinde derlenmiş `KasaPlugin.jar` var.
5. O jar'ı sunucunun `plugins/` klasörüne koy.

İstersen elle de tetikleyebilirsin: Actions sekmesi → "Build KasaPlugin" → **Run workflow**.

### Yöntem B — Kendi bilgisayarında Maven ile

Bende Maven Central / PaperMC deposuna internet erişimi olmadığı için jar dosyasını
burada derleyemedim, ama kod build almaya hazır.

```bash
cd KasaPlugin
mvn clean package
```

Gereksinimler: **Java 25** ve **Maven** kurulu olmalı. Derleme bitince
`target/KasaPlugin.jar` dosyasını sunucunun `plugins/` klasörüne koy ve sunucuyu
yeniden başlat (ya da `/reload` — önerilmez, tam restart daha güvenli).

> Not: `pom.xml` içinde PaperMC deposu zaten tanımlı, `mvn package` ilk çalıştığında
> bağımlılığı otomatik indirir.

## Komutlar

| Komut | Açıklama |
|---|---|
| `/kasa oluştur <isim>` | Yeni bir kasa türü oluşturur ve düzenleme menüsünü otomatik açar |
| `/kasa ayarla <isim>` | Var olan kasanın menüsünü açar (içerik/anahtar/animasyon) |
| `/kasa ver <isim> [oyuncu]` | Yerleştirilebilir kasa bloğu (sandık) verir |
| `/kasa sil <isim>` | Kasa türünü siler |
| `/kasa listele` | Tüm kasaları listeler |
| `/kasa anahtar ver <oyuncu> <isim> [miktar]` | Belirli oyuncuya anahtar verir |
| `/kasa anahtar herkeseVer <isim> [miktar]` | Sunucudaki herkese anahtar verir |
| `/kasa anahtar ayarla <isim>` | Elindeki eşyayı o kasanın anahtarı yapar |

## Menüden Kasa İçini Doldurma

1. `/kasa oluştur elmas` yaz → menü otomatik açılır.
2. Kendi envanterindeki eşyaları üst kısımdaki boş slotlara **sürükle** —
   her eşya otomatik olarak %50 çıkma şansıyla kasaya eklenir (eşya senin
   envanterinden kasaya "dönüşür").
3. Bir eşyaya **sol tıkla** → çıkma şansı %5 artar (100'ü geçince tekrar %5'e döner).
4. Bir eşyaya **sağ tıkla** → eşyayı kasadan çıkarıp envanterine geri verir.
5. Alt sıradaki butonlar:
   - **Anahtarı Ayarla**: elinde tuttuğun eşyayı bu kasanın anahtarı yapar
   - **Animasyon**: tıkladıkça sırayla değişir → Normal, Alevli, Yıldız Yağmuru, Patlama
   - **Bilgi**: toplam şans yüzdesini gösterir
   - **Kaydet ve Kapat**: menüyü kaydedip kapatır (menüyü ESC ile kapatsan da otomatik kaydedilir)

## Kasayı Dünyaya Yerleştirme ve Açma

1. `/kasa ver elmas` → sana "Kasa: elmas" yazan bir sandık eşyası verir.
2. Onu yere koy → o blok artık gerçek bir "elmas" kasası.
3. Doğru anahtara sahip bir oyuncu sağ tıkladığında animasyon oynar
   (alevler/parçacıklar, ayarladığın animasyon tipine göre), anahtar tükenir
   ve kasa içeriğinden şansa göre rastgele bir ödül verilir.

## Yetkiler (permissions)

- `kasa.komut` – `/kasa` komutunu kullanma (varsayılan: op)
- `kasa.yonet` – kasa oluşturma/silme/düzenleme (varsayılan: op)
- `kasa.anahtarver` – anahtar dağıtma (varsayılan: op)
- `kasa.ac` – kasayı anahtarla açabilme (varsayılan: herkes)

## Ayarlar (config.yml)

```yaml
animasyon-suresi: 30       # animasyon süresi, tick cinsinden (20 tick = 1sn)
varsayilan-animasyon: ALEV
odul-envantere-eklensin: true
```

## Notlar / Genişletme Fikirleri

- Şu an ödül seçimi, her eşyanın kendi yüzdesi toplam yüzdeye oranlanarak
  ağırlıklı rastgelelikle yapılıyor (yüzdelerin toplamı 100 olmak zorunda değil,
  aralarındaki oran önemli).
- İstersen `AnimationRunner.java` içine yeni `AnimationType` (örn. `BUZ`, `ZEHIR`)
  ekleyip kendi parçacık kombinasyonunu yazabilirsin — `model/AnimationType.java`
  içine enum değerini eklemen yeterli, menüdeki "sonraki()" metodu otomatik
  döngüye dahil eder.
