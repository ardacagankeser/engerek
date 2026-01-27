# 🐍 Engerek - Türkçe Programlama Dili

<p align="center">
  <img src="src/engerek/ui/logo.png" alt="Engerek Logo" width="150"/>
</p>

<p align="center">
  <strong>Türkçe sözdizimi ile programlama!</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-11+-orange?style=flat-square&logo=openjdk" alt="Java 11+"/>
  <img src="https://img.shields.io/badge/JavaFX-17-blue?style=flat-square" alt="JavaFX 17"/>
  <img src="https://img.shields.io/badge/Platform-Windows-lightgrey?style=flat-square&logo=windows" alt="Windows"/>
  <img src="https://img.shields.io/badge/License-MIT-green?style=flat-square" alt="MIT License"/>
</p>

---

## 📖 Nedir?

**Engerek**, Türkçe anahtar kelimeler ve sözdizimi kullanan, eğitim amaçlı tasarlanmış bir programlama dilidir. Adını Anadolu'nun zehirli yılanı **Engerek**'ten alır — tıpkı yılanın zarif ve güçlü yapısı gibi, bu dil de basit ama etkili bir programlama deneyimi sunar.

### 🎯 Neden Engerek?

| Özellik | Açıklama |
|---------|----------|
| 🇹🇷 **Türkçe Sözdizimi** | `if` yerine `eğer`, `print` yerine `yazdır` — ana dilinizde kodlayın |
| 📚 **Eğitim Odaklı** | Programlama kavramlarını öğrenmek için ideal |
| 🖥️ **Entegre IDE** | Kod editörü ve çıktı paneli ile kullanıma hazır arayüz |
| ⚡ **Anında Çalıştırma** | Derleme beklemeyin, kodunuzu hemen çalıştırın |
| 🛡️ **Güvenli** | Sonsuz döngü koruması ve anlaşılır Türkçe hata mesajları |

---

## 🚀 Hızlı Başlangıç

### Gereksinimler

- **Java 11+** ([OpenJDK](https://adoptium.net/) önerilir)
- **JavaFX 17 SDK** ([Gluon](https://gluonhq.com/products/javafx/))

### Kurulum (Windows)

```powershell
# 1. Repoyu klonla
git clone https://github.com/ardacagankeser/engerek.git
cd engerek

# 2. JavaFX 17 SDK indir ve C:\javafx-sdk-17 klasörüne çıkart

# 3. Kurulum scriptini çalıştır
.\scripts\setup.ps1

# 4. Uygulamayı başlat
.\scripts\run.ps1
```

---

## 📝 Dil Özellikleri

### Değişkenler

```
değişken isim = "Engerek"
değişken yas = 20
değişken pi = 3.14
```

### Aritmetik İşlemler

```
değişken a = 10
değişken b = 3

yazdır a + b    // Toplama: 13
yazdır a - b    // Çıkarma: 7
yazdır a * b    // Çarpma: 30
yazdır a / b    // Bölme: 3.33...
```

### Koşullu İfadeler

```
değişken puan = 85

eğer puan >= 90 ise
    yazdır "Mükemmel!"
değilse
    eğer puan >= 70 ise
        yazdır "Başarılı"
    değilse
        yazdır "Çalışmalısın"
    son
son
```

### While Döngüsü

```
değişken sayac = 1

iken sayac <= 5 yap
    yazdır sayac
    sayac = sayac + 1
son
```

### For Döngüsü

```
için i = 1, 10 yap
    yazdır i
son
```

### String İşlemleri

```
değişken ad = "Mustafa Kemal"
değişken soyad = "Atatürk"
yazdır ad + " " + soyad    // "Mustafa Kemal Atatürk"
```

---

## 🗝️ Anahtar Kelimeler

| Türkçe | İngilizce Karşılığı | Açıklama |
|--------|---------------------|----------|
| `değişken` | `var` / `let` | Değişken tanımlama |
| `yazdır` | `print` | Çıktı yazdırma |
| `eğer` | `if` | Koşul başlangıcı |
| `ise` | `then` | Koşul devamı |
| `değilse` | `else` | Alternatif dal |
| `son` | `end` | Blok sonu |
| `iken` | `while` | While döngüsü |
| `için` | `for` | For döngüsü |
| `yap` | `do` | Döngü gövdesi başlangıcı |

---

## 🏗️ Mimari

Engerek, **3 katmanlı mimari** ile tasarlanmıştır:

```
┌─────────────────────────────────────────────────────────┐
│                      UI KATMANI                         │
│              JavaFX Tabanlı IDE Arayüzü                 │
│         Kod Editörü • Çıktı Paneli • Toolbar            │
└────────────────────────┬────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────┐
│                 YORUMLAYICI KATMANI                     │
│            AST Traversal • Değer Sistemi                │
│      Değişken Yönetimi • Çalışma Zamanı Hataları        │
└────────────────────────┬────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────┐
│                 DİL İŞLEME KATMANI                      │
│                                                         │
│  ┌──────────────┐    ┌──────────────┐    ┌──────────┐   │
│  │   Lexer      │ -> │   Parser     │ -> │   AST    │   │
│  │ (Tokenizer)  │    │ (Sözdizimi)  │    │  (Ağaç)  │   │
│  └──────────────┘    └──────────────┘    └──────────┘   │
└─────────────────────────────────────────────────────────┘
```

### Katman Sorumlulukları

| Katman | Sınıflar | Görev |
|--------|----------|-------|
| **UI** | `MainWindow` | Kullanıcı arayüzü, kod editörü, çıktı paneli |
| **Interpreter** | `Interpreter`, `Value` | AST'yi çalıştırma, değişken yönetimi |
| **Language** | `LexicalAnalyzer`, `SyntaxAnalyzer`, `*Node` | Tokenize, parse, AST oluşturma |

---

## 🛠️ Kullanılan Teknolojiler

| Teknoloji | Versiyon | Kullanım Amacı |
|-----------|----------|----------------|
| **Java** | 11+ | Ana programlama dili |
| **JavaFX** | 17 LTS | Masaüstü UI framework |
| **Visitor Pattern** | - | AST traversal için tasarım deseni |

### Tasarım Kararları

- **FXML Yok**: Tüm UI kod tabanlı — öğrenmesi ve değiştirmesi kolay
- **External Dependency Yok**: Sadece Java ve JavaFX — basit kurulum
- **Modüler Yapı**: Her katman bağımsız test edilebilir
- **Türkçe Hata Mesajları**: Kullanıcı dostu deneyim

---

## 📁 Proje Yapısı

```
engerek/
├── 📂 src/engerek/
│   ├── 📄 Engerek.java              # Ana giriş noktası
│   ├── 📄 LexicalAnalyzer.java      # Lexer - Token üretimi
│   ├── 📄 SyntaxAnalyzer.java       # Parser - AST oluşturma
│   │
│   ├── 📂 ast/                      # Abstract Syntax Tree
│   │   ├── 📄 Node.java             # Temel düğüm sınıfı
│   │   ├── 📄 NodeVisitor.java      # Visitor interface
│   │   ├── 📄 ProgramNode.java      # Program kök düğümü
│   │   ├── 📂 expressions/          # İfade düğümleri
│   │   │   ├── NumberNode.java
│   │   │   ├── StringNode.java
│   │   │   ├── IdentifierNode.java
│   │   │   └── BinaryOpNode.java
│   │   └── 📂 statements/           # Deyim düğümleri
│   │       ├── VarDeclNode.java
│   │       ├── AssignmentNode.java
│   │       ├── PrintNode.java
│   │       ├── IfNode.java
│   │       ├── WhileNode.java
│   │       └── ForNode.java
│   │
│   ├── 📂 interpreter/              # Yorumlayıcı
│   │   ├── 📄 Interpreter.java      # Ana yorumlayıcı
│   │   └── 📄 Value.java            # Çalışma zamanı değerler
│   │
│   └── 📂 ui/                       # Kullanıcı Arayüzü
│       ├── 📄 MainWindow.java       # Ana pencere
│       ├── 📄 style.css             # Tema stilleri
│       └── 🖼️ logo.png              # Uygulama logosu
│
├── 📂 scripts/
│   ├── 📄 setup.ps1                 # Kurulum scripti
│   └── 📄 run.ps1                   # Çalıştırma scripti
│
├── 📂 lib/                          # JavaFX kütüphaneleri (local)
│
├── 📄 README.md
├── 📄 ARCHITECTURE.md               # Mimari dokümantasyonu
├── 📄 DOMAIN.md                     # Domain terimleri
├── 📄 STYLEGUIDE.md                 # Kod stil rehberi
└── 📄 TASKS.md                      # Geliştirme görevleri
```

---

## 🔮 Gelecek Özellikler

- [ ] Fonksiyon tanımlama (`işlev`)
- [ ] Diziler ve listeler
- [ ] Dosya okuma/yazma
- [ ] Syntax highlighting
- [ ] Hata satırı vurgulama
- [ ] Dark/Light tema desteği

---

## 🤝 Katkıda Bulunma

Katkılarınıza açığız! Lütfen:

1. Repoyu forklayın
2. Feature branch oluşturun
3. Değişikliklerinizi commitleyin
4. Branch'i pushlayın
5. Pull Request açın

---

## 📄 Lisans

MIT License - Detaylar için [LICENSE](LICENSE) dosyasına bakın.

---

<p align="center">
  <strong>🐍 Engerek ile Türkçe kodlamaya başlayın!</strong>
</p>
