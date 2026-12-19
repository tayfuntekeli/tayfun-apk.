# Tayfun — Android APK + Ana Ekran Widget Paketi

Bu sürümde **Tayfun** uygulamasına gerçek bir **Android Ana Ekran Widget'ı** eklendi!

## Widget'ta Neler Var?
- **Dolar (USD/TRY)** ve **Euro (EUR/TRY)** anlık kur (Frankfurter API üzerinden canlı güncellenir)
- **Gram Altın** fiyatı
- **Tarsus, Mersin** anlık hava durumu ve sıcaklık (Open-Meteo API üzerinden canlı güncellenir)
- **↻ Yenile** butonu (dokunarak anında günceller)
- Widget'ın herhangi bir yerine dokununca **Tayfun** uygulaması açılır

## GitHub'a Yükleme ve APK Alma
1. Zip'i açın ve içindeki `package.json`, `capacitor.config.json`, `README.md`, `www` klasörü ve `android-widget` klasörünü GitHub deponuza yükleyin.
2. **Add file → Create new file** diyerek `.github/workflows/build-apk.yml` dosyasını oluşturup bu zip içindeki `build-apk.yml` içeriğini yapıştırıp **Commit changes** yapın.
3. **Actions** sekmesinde yeşil onay işareti çıkınca **Artifacts → Tayfun-Android-APK-Widget** üzerinden `Tayfun.apk` dosyasını indirin ve telefonunuza kurun.

## Android Ana Ekrana Widget Ekleme
1. Kurulumdan sonra telefonun ana ekranında boş bir yere **uzun basın**.
2. **Widget'lar (Widgets)** menüsüne girin.
3. **Tayfun** widget'ını bulun ve ana ekrana sürükleyip bırakın!
