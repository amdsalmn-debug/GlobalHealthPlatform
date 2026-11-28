# Play Store / Play Console Hazırlık Dosyaları

Bu klasör, uygulamayı Google Play Console'a yüklerken ihtiyaç duyacağın yasal ve
mağaza listeleme belgelerini içerir. Hiçbiri otomatik olarak yayınlanmaz — aşağıdaki
adımları sen (veya ben, senin onayınla bir sonraki oturumda) tamamlamalı.

## 1. Gizlilik politikasını yayınla

`privacy-policy.html` dosyasını kendi hostingine (projeindir.com.tr, PHP destekliyor,
statik `.html` sunmak için de sorun yok) herkese açık bir adrese yükle, örneğin:

```
https://www.projeindir.com.tr/saglik-platformu/gizlilik.html
```

Bu URL'yi:
- Play Console → "Politika → Uygulama içeriği → Gizlilik Politikası" alanına,
- Play Console → "Mağaza varlığı → Ana mağaza listesi" sayfasındaki gizlilik politikası
  bağlantısına ekle.

(İstersen bir sonraki oturumda bu linki `AboutScreen.kt` içine de ekleyebilirim —
şu an uygulama koduna sabit bir URL koymadım çünkü henüz yayınlanmamıştı.)

## 2. Veri Güvenliği (Data Safety) formu — Play Console

Play Console'daki "Uygulama içeriği → Veri güvenliği" formunu doldururken
aşağıdaki eşleme kullanılabilir (uygulamanın gerçekte topladığı/işlediği veriler
baz alınarak hazırlanmıştır — bkz. `privacy-policy.html` Bölüm 2):

| Kategori | Toplanıyor mu? | Paylaşılıyor mu? | Amaç |
|---|---|---|---|
| Yaklaşık konum | Hayır | — | — |
| Kesin konum | Evet | Hayır | Uygulama işlevselliği (GPS koşu takibi, hava durumu) |
| Fotoğraflar | Evet (geçici, saklanmaz) | Evet (AI görsel analiz servisine, yalnızca analiz için) | Uygulama işlevselliği |
| Sağlık bilgileri (kilo, tansiyon, kalp atışı, egzersiz) | Evet | Hayır (Health Connect'e yazma kullanıcı onayına bağlı) | Uygulama işlevselliği |
| Reklam Kimliği | Evet (yalnızca telefon sürümü) | Evet (Google AdMob) | Reklam, analiz |
| Uygulama etkileşimleri / tanılama | Hayır (Firebase/Analytics/Crashlytics entegre değil) | — | — |
| Hesap bilgisi | Hayır (uygulamada kullanıcı hesabı/girişi yok) | — | — |

Notlar:
- Tüm sağlık verileri şifrelenmiş aktarım (HTTPS) ve cihaz içi depolama ile korunur.
- Kullanıcılar verilerini silebilir: uygulamayı kaldırmak yerel veritabanını siler;
  Health Connect verileri ayrıca Health Connect uygulamasından silinmelidir.
- "Veriler şifrelenerek aktarılıyor mu?" → Evet (tüm ağ istekleri HTTPS).
- "Kullanıcılar veri silme talep edebilir mi?" → Evet.

## 3. Mağaza listeleme metni (taslak)

**Uygulama adı (30 karakter sınırı):** `Global Sağlık Platformu`

**Kısa açıklama (80 karakter sınırı):**
`Beslenme, spor, tansiyon ve nabız takibi — Wear OS destekli global sağlık asistanı.`

**Tam açıklama (4000 karakter sınırı) — taslak:**

```
Global Sağlık Platformu, günlük beslenme, spor ve sağlık takibinizi tek bir
uygulamada birleştirir.

🍽️ AKILLI BESLENME TAKİBİ
Yemeğinizin fotoğrafını çekin, yapay zekâ destekli analiz size kalori ve
besin değerlerini saniyeler içinde göstersin. İsterseniz Open Food Facts ve
USDA FoodData Central'daki milyonlarca ürün arasından manuel olarak da
öğün ekleyebilirsiniz.

🏃 HAVA DURUMUNA DUYARLI KOŞU KOÇU
Bulunduğunuz konuma göre koşu için uygunluk skoru, kıyafet önerisi alın;
hava kötüyse uygulama otomatik olarak ev içi antrenman programına geçer.
GPS ile mesafe, süre ve tempo takibi yapın.

❤️ VÜCUT VE SAĞLIK ANALİZİ
BMI, BMR, TDEE ve günlük su ihtiyacınızı hesaplayın. Tansiyonunuzu kaydedin,
geçmişinizi grafiklerle görün ve doktorunuzla paylaşmak üzere PDF rapor
olarak dışa aktarın.

⌚ WEAR OS DESTEĞİ
Saatinizden canlı nabız verisini telefonunuza anında senkronize edin.

🔔 AKILLI HATIRLATICILAR
Su içme, öğün ve egzersiz hatırlatıcıları kurun; uygulama arka planda
sizin için zamanlasın.

🔗 ANDROID HEALTH CONNECT ENTEGRASYONU
Verileriniz Health Connect standardına uygun şekilde diğer sağlık
uygulamalarıyla senkronize olabilir.

⚠️ Bu uygulama tıbbi tavsiye yerine geçmez; yalnızca bilgilendirme ve
kişisel takip amaçlıdır. Sağlık kararlarınız için lütfen bir hekime danışın.
```

**Kategori:** Sağlık ve Fitness

**İçerik derecelendirmesi anketi:** Tıbbi/sağlık içeriği barındırdığı ve
kullanıcı tarafından oluşturulan içerik (fotoğraf) işlendiği belirtilmeli;
şiddet, müstehcenlik gibi kategoriler için "Hayır" işaretlenebilir (uygulamada
böyle bir içerik yok).

## 4. Hedef kitle ve içerik

- Hedef yaş aralığı: 18+ öneri (tıbbi/sağlık verisi içerdiği için; Play Console
  "Hedef kitle" formunda çocuklara yönelik olmadığını işaretle).
- "Sağlık uygulaması" bildirimini Play Console'da işaretlemeyi unutma — bu,
  ek bir tıbbi uyumluluk beyanı gerektirebilir (ülkene göre değişir).

## 5. İmzalama ve yayın

CI workflow'u (`.github/workflows/android-build.yml`) her push'ta debug APK/AAB
üretir. Play Console'a yüklemeden önce bir **release keystore** oluşturulup
GitHub Secrets'a eklenmeli (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`,
`KEY_ALIAS`, `KEY_PASSWORD`) ve workflow'a imzalı release derlemesi için ayrı
bir adım eklenmesi gerekir — bu, sonraki bir fazda otomatik olarak
tamamlanacaktır.
