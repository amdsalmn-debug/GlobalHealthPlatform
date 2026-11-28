# Global Spor, Beslenme ve Sağlık Kontrol Platformu

Çoklu modül mimarisiyle (Kotlin, Jetpack Compose, MVVM + Clean Architecture) geliştirilen,
Android telefon/tablet ve Wear OS'u kapsayan spor, beslenme ve sağlık takip platformu.

## Modüller

- **`:shared`** — Ortak veri modelleri, BMR/TDEE/BMI/MET hesaplama motorları, Room entity/DAO'ları.
- **`:mobile`** — Telefon ve tablet uygulaması (tüm özellikler + AdMob).
- **`:wear`** — Wear OS uygulaması (Health Services API, Data Layer API). **AdMob içermez.**

## Faz Durumu

- [x] **Faz 1** — Temel çoklu modül mimarisi, Room DB, hesaplama motorları, GitHub Actions workflow
- [ ] Faz 2 — Besin veritabanı (Open Food Facts + USDA) ve AI kamera yemek analizi
- [ ] Faz 3 — Hava durumu, koşu uygunluk skoru, ev antrenmanı koçu
- [ ] Faz 4 — Sağlık/vücut analizi, tansiyon modülü, GPS spor takibi
- [ ] Faz 5 — Wear OS canlı nabız/koşu senkronizasyonu
- [ ] Faz 6 — Akıllı alarmlar, izin yönetimi
- [ ] Faz 7 — AdMob, UMP/GDPR, Play Store uyumluluğu

## Geliştirme

```bash
./gradlew test                              # Birim testleri (:shared hesaplama motorları)
./gradlew :mobile:assembleDebug              # Telefon debug APK
./gradlew :wear:assembleDebug                # Wear OS debug APK
```

## Lisans / Sorumluluk Reddi

Bu uygulama tıbbi bir cihaz değildir; teşhis, tedavi veya tıbbi tavsiye yerine geçmez.
