# Bora Games PS5-style Android Launcher — 0.1 experimental
Orijinal proje: https://github.com/arisqz/PS5-GameLauncher (MIT, Copyright (c) 2026 Aris). Bu paket Android uyarlama kaynaklarıdır, hazır APK değildir. Orijinal renderer (HTML/CSS/JS) derlemede GitHub'dan alınır, lisans APK içinde saklanır. Upstream Windows projesi değiştirilmez.

## GitHub ile APK (PC gerekmez)
1. ZIP'i çıkar. GitHub'da yeni, boş repository oluştur. Tüm dosyaları (gizli `.github` klasörü dahil) yükle. Kendi repo içeriğin olarak yükle; upstream'e yükleme.
2. Actions > Build Android APK > Run workflow. Push ile de otomatik tetiklenir. Başarılı çalışmada Artifacts > BoraGames-PS5-Launcher indir.
3. Artifact ZIP'ini aç; APK dosyasını Android'e kur. Debug imzalıdır. Yeni derlemeler farklı debug anahtarıyla imzalanabilir ve güncelleme yerine yeniden kurulum gerekebilir.

## Windows
JDK 17, Gradle 8.9, Python 3, Android SDK platform 35 ve build-tools 35.0.0 kurulu olmalı. ANDROID_HOME/ANDROID_SDK_ROOT ayarla. BUILD_WINDOWS.bat çalıştır. Alternatif: Android Studio'da açmadan önce `python tools/prepare.py` çalıştır ve Build APK seç.
Önceden indirilmiş orijinal GitHub ZIP: `python tools/prepare.py --source-zip path/to/original.zip` ardından `gradle assembleDebug`.

## Özellikler ve sınırlar
- Orijinal PS5 tarzı renderer, Android uygulama listesi ve uygulama başlatma köprüsü, yerel profil/ayar/favori saklama, yatay tam ekran.
- Android Apps düğmesi, orijinal arayüzde sorun çıksa bile yerel uygulama listesini açan bağımsız Android menüsüdür.
- Android WebView, yalnızca APK içindeki dosyaları ve yerel uygulama simgelerini yükler. INTERNET izni yok; GameSimu kullanılmaz, anket/doğrulama yok.
- PS5 emülatörü değildir. GTA VI veya başka oyun dosyası içermez. PS Remote Play / GameHub kuruluysa Android uygulama listesinde açılabilir; otomatik konsol bağlantısı yok.
- Windows güç işlemleri, Steam tarama, Discord, PC overlay, profil görseli seçimi, mağaza indirmeleri ve diğer Windows API'leri tam port edilmedi. Orijinal menüler görünse de işlevleri eksik olabilir.
- Kaynak upstream main dalından alınır; değişiklikler uyumu bozabilir. `--ref` ile sabit commit seçilebilir. Orijinal repo arşivi ve Android SDK bu ortamda yok; APK derlemesi ve cihaz testi yapılmadı. JavaScript/Python sözdizimi kontrolü yapıldıysa bu gerçek cihaz testinin yerine geçmez.
- Bağımsız topluluk uyarlaması, Sony/PlayStation ile ilişkili değil. Logo kişisel prototip içindir; kamuya dağıtımda markaları kullanma haklarını kontrol et.
