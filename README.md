
# 🐔 Preemptive EDF Tavuk Çiftliği Simülasyonu (Real-Time Multi-Threaded Simulation)

Sınırlı kaynak paylaşımı altında çalışan çok iş parçacıklı (multi-threaded) görevlerin, **Kesintili Erken Son Tarih Öncelikli (Preemptive Earliest Deadline First — EDF)** algoritması ile gerçek zamanlı olarak çizelgelenmesini ve görselleştirilmesini sağlayan Java simülasyon uygulaması.

---

## 📌 Proje Özeti ve Problem Tanımı

Gerçek zamanlı sistemlerde kısıtlı kapasiteye sahip ortak kaynakların (CPU çekirdekleri, I/O kanalları vb.) sıkı son tarihlere (deadline) sahip eşzamanlı görevler arasında paylaştırılması kritik bir mühendislik problemidir. Bu projede söz konusu problem **Tavuk Çiftliği Simülasyonu** modeli ile somutlaştırılmıştır:

* **Görevler (Threads):** Her biri bağımsız bir `Thread` olarak çalışan **10 tavuk**.
* **Paylaşılan Sınırlı Kaynak:** Aynı anda en fazla **3 tavuğun** beslenebildiği tek bir ortak yemlik.
* **Simülasyon Süresi:** **90 saniye** boyunca gerçek zamanlı takip ve canlı görselleştirme.

Her tavuk üç temel zaman parametresi ile tanımlanır:

* **$C_i$ (`maxEatTime`):** Tam doygunluk için gereken yeme süresi (saniye).
* **$T_i$ (`maxFullTime`):** Tam doygunluk sonrası tokluk süresi (saniye).
* **$S_i$ (`maxStarveTime`):** Acıktıktan sonra yemliğe ulaşamaması hâlinde ölümle sonuçlanan maksimum açlık eşiği (saniye).

---

## ⚙️ Temel Özellikler ve Algoritma Tasarımı

* **Preemptive EDF Çizelgeleyici (`FeederMonitor`):** Bekleme kuyruğundaki tavuklar kalan açlık sürelerine (`absoluteDeadlineMs`) göre dinamik olarak önceliklendirilir; ölüm eşiğine yaklaşan kritik bir tavuk geldiğinde yemlikteki uygun bir tavuk kesintiye uğratılır (*preemption*).
* **Merkezi ve Adil Senkronizasyon:** Kilitlenme (*deadlock*), meşgul bekleme (*busy-waiting*) ve kilitsiz yazma yarışını (*race condition*) önlemek için adil `ReentrantLock(true)` ve `Condition.await()` tabanlı monitör mimarisi kullanılmıştır.
* **Thrashing ve Mikro-Yeme Koruması:** Yemlikte `%40`'tan az süre geçirmiş tavuklar (rakip `< 3 sn` kritik eşikte değilse) korunur; `150 ms` altında kovulan tavukların açlık son tarihleri sıfırlanmadan bekleme listesine geri döndürülür.
* **Orantılı Tokluk Hesabı:** Kesintiye uğrayan tavuklar, yemlikte kaldıkları süre oranında ($\text{eatenMs} / \text{maxEatMs} \times T_i$) kısmi tokluk kazanır.
* **Canlı Arayüz ve Analiz Grafiği:**
  * `FarmGUI` & `ChickenPanel`: Her tavuğun anlık durumunu (`TOK`, `ACIKTI`, `YIYOR`, `ÖLÜ`) ve 3 ayrı ilerleme çubuğunu 100 ms aralıklarla günceller.
  * `SaturationGraphPanel`: 90 saniye sonunda tüm tavukların `-%100` (açlık) ile `+%100` (doygunluk) arası zaman serisi grafiğini çizer.

---

## 🏗️ Proje Yapısı

```text
├── Main.java                   # Uygulama giriş noktası ve senaryo parametreleri (Senaryo 1 & 2)
├── SimulationController.java   # 90 saniyelik ana zamanlayıcı ve saniyelik veri kaydedici thread
├── FeederMonitor.java          # ReentrantLock/Condition tabanlı Preemptive EDF çizelgeleyici monitör
├── Chicken.java                # Tavuk iş parçacığı modeli ve zaman/doygunluk hesaplamaları
├── ChickenState.java           # Tavuk durumları (TOK, ACIKTI, YIYOR, OLU) ve arayüz renkleri
├── FarmGUI.java                # Ana Swing simülasyon penceresi ve canlı istatistik paneli
├── ChickenPanel.java           # Bireysel tavuk durum kartı ve ilerleme çubukları
└── SaturationGraphPanel.java   # 90 saniyelik doygunluk-açlık eğrisi çizim bileşeni
```
