# 🌱 SmartGreen — Smart Greenhouse Automation

**SmartGreen**, Java ile geliştirilmiş konsol tabanlı ve çok bölgeli bir akıllı sera otomasyon simülasyonudur. **Domates, Salatalık, Marul ve Biber** olmak üzere 4 farklı bitki bölgesini kendi sensörleri, aktüatörleri ve ideal ortam değerleriyle bağımsız olarak yönetir.

## 🚀 Öne Çıkan Özellikler
* **4 Bağımsız Bölge Yönetimi (`ZoneData`):** Her bölgenin sıcaklık, nem, ışık ve toprak nemi verileri birbirinden izole tutulur.
* **Otomatik Eşik ve Güvenlik Kontrolü:** İdeal aralığın dışına çıkan değerlerde ilgili aktüatörler otomatik tetiklenir; ısıtıcı ve soğutucunun aynı anda çalışması engellenir.
* **Sensör Simülasyonu ve Toplu Okuma:** Bölge bazlı sensör listeleme, simülasyon adımı ilerletme ve olay günlüğü / uyarı raporlama.
* **Manuel Müdahale:** Kullanıcı menü üzerinden bölge seçerek aktüatörleri ve ortam değerlerini elle güncelleyebilir.

## 🧠 Kullanılan OOP ve Yazılım Prensipleri
* **Polimorfizm (Polymorphism):** Tüm sensörler ortak `Sensor` üst sınıfı altında `List<Sensor>` yapısında tutulur ve alt sınıflarda `calculateNextValue()` metodu `@Override` edilerek çalışma zamanında kendi mantığına göre hesaplanır.
* **Kapsülleme (Encapsulation):** `ConsoleMenu` içindeki yardımcı metotlar (`readInt`, `readDouble`, alt menüler) ve `scanner` nesnesi `private` olarak gizlenmiştir. Aktüatör ve ortam verilerine `GreenhouseContext` ve `setActuator()` gibi metotlar üzerinden kontrollü erişim sağlanır.
* **Soyutlama ve Modülerlik:** Arayüz (`ConsoleMenu`) ile iş mantığı `GreenhouseContext` arayüzüyle ayrılmıştır.
* **Hata Yönetimi (Exception Handling):** `ConsoleMenu.java` içindeki `readInt()` ve `readDouble()` metotlarında `try-catch (NumberFormatException)` ve `while(true)` döngüleriyle geçersiz kullanıcı girişlerinde programın çökmesi engellenmiştir.

## 🛠️ Kurulum ve Çalıştırma
1. Repoyu klonlayın veya ZIP olarak indirin.
2. Projeyi **IntelliJ IDEA** (veya herhangi bir Java IDE) ile açın.
3. `src` klasörü altındaki `Main.java` dosyasını çalıştırın.

## 🤝 Katkım
Proje ekip çalışmasıyla modüler olarak geliştirilmiştir. Kendi sorumluluğum: **sensör sınıfları (`Sensor` hiyerarşisi), sensör repository katmanı ve konsol menüsünün 4 bölgeye göre entegrasyonu.**
