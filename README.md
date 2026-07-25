# 🐍 Engerek - Türkçe Programlama Dili

<p align="center">
  <img src="src/engerek/ui/logo.png" alt="Engerek Logo" width="150"/>
</p>

<p align="center">
  <strong>Türkçe sözdizimi ile programlama!</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-11+-orange?style=flat-square&logo=openjdk" alt="Java 11+"/>
  <img src="https://img.shields.io/badge/UI-Taray%C4%B1c%C4%B1%20Tabanl%C4%B1-blue?style=flat-square&logo=html5" alt="Tarayıcı Tabanlı IDE"/>
  <img src="https://img.shields.io/badge/Demo-Render-blueviolet?style=flat-square&logo=render" alt="Render Demo"/>
  <img src="https://img.shields.io/badge/Ba%C4%9F%C4%B1ml%C4%B1l%C4%B1k-Yok-success?style=flat-square" alt="Sıfır Bağımlılık"/>
  <img src="https://img.shields.io/badge/License-MIT-green?style=flat-square" alt="MIT License"/>
</p>

<p align="center">
  <a href="https://engerek.onrender.com/"><strong>🌐 Canlı Demo: engerek.onrender.com</strong></a>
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

Engerek'i denemek için lokal kurulum yapmanız gerekmez. Tarayıcı üzerinden
canlı demoyu kullanabilirsiniz:

👉 **[https://engerek.onrender.com/](https://engerek.onrender.com/)**

> Not: Canlı demo Render Free üzerinde çalışır. Bir süre kullanılmazsa uykuya
> geçebilir; ilk açılış bu yüzden kısa süre bekletebilir.

### Lokalde Çalıştırma (Opsiyonel)

Engerek'i kendi makinenizde çalıştırmak veya geliştirmek isterseniz:

#### Gereksinimler

- **Java 11+** ([OpenJDK](https://adoptium.net/) önerilir) — **başka hiçbir şey gerekmez!**

> Engerek tamamen **sıfır harici bağımlılıkla** çalışır. Arayüz tarayıcı
> tabanlıdır ve JDK'nın yerleşik HTTP sunucusuyla servis edilir; JavaFX SDK,
> native kütüphane veya paket yöneticisi gerekmez.

#### Kurulum (Windows)

```powershell
# 1. Repoyu klonla
git clone https://github.com/ardacagankeser/engerek.git
cd engerek

# 2. Derle
.\scripts\setup.ps1

# 3. IDE'yi başlat (tarayıcıda açılır)
.\scripts\run.ps1
```

> Diğer platformlar (Linux/macOS): `javac -d out src/engerek/**/*.java` ile
> derleyip `java -cp out engerek.Engerek` ile çalıştırın; IDE
> `http://localhost:8080` adresinde açılır.

---

## 📝 Dil Özellikleri

### Değişkenler

```
değişken isim = "Engerek"
değişken yas = 20
değişken pi = 3.14
// "değişken" yerine "tanım" da yazabilirsiniz — ikisi de aynıdır
```

### Aritmetik İşlemler

```
değişken a = 10
değişken b = 3

yazdır(a + b)    // Toplama: 13
yazdır(a - b)    // Çıkarma: 7
yazdır(a * b)    // Çarpma: 30
yazdır(a / b)    // Bölme: 3.33...
yazdır(a % b)    // Mod (kalan): 1
yazdır(-a)       // Tekli eksi: -10
```

### Yorum Satırları

```
// Bu bir yorum satırıdır, çalıştırılmaz
değişken x = 5    // satır sonunda da yorum yazılabilir
```

### Koşullu İfadeler

> Not: Koşul parantez içinde yazılır ve blok `son` ile kapatılır.

```
değişken puan = 85

eğer (puan >= 90) ise
    yazdır("Mükemmel!")
yoksa (puan >= 70) ise
    yazdır("Başarılı")
değilse
    yazdır("Çalışmalısın")
son
```

### While Döngüsü

```
değişken sayac = 1

iken (sayac <= 5)
    yazdır(sayac)
    sayac = sayac + 1
son
```

### For Döngüsü

> Not: Sayaç değişkeni döngüden önce tanımlanmalıdır. Söz dizimi:
> `için(başlangıç, koşul, güncelleme)`

```
değişken i = 0

için(i = 1, i <= 10, i = i + 1)
    yazdır(i)
son
```

### String İşlemleri

```
değişken ad = "Mustafa Kemal"
değişken soyad = "Atatürk"
yazdır(ad + " " + soyad)    // "Mustafa Kemal Atatürk"
```

---

## 🗝️ Anahtar Kelimeler

| Türkçe | İngilizce Karşılığı | Açıklama |
|--------|---------------------|----------|
| `tanım` / `değişken` | `var` / `let` | Değişken tanımlama (ikisi de geçerli) |
| `yazdır` | `print` | Çıktı yazdırma |
| `eğer` | `if` | Koşul başlangıcı |
| `ise` | `then` | Koşul devamı |
| `yoksa` | `else if` | Ara koşul dalı |
| `değilse` | `else` | Alternatif dal |
| `son` | `end` | Blok sonu |
| `iken` | `while` | While döngüsü |
| `için` | `for` | For döngüsü |

### Operatörler

| Operatör | Açıklama |
|----------|----------|
| `+` `-` `*` `/` `%` | Aritmetik (toplama, çıkarma, çarpma, bölme, mod) |
| `==` `!=` `<` `>` `<=` `>=` | Karşılaştırma |
| `-x` | Tekli eksi (negatif) |
| `//` | Yorum satırı |

---

## 🏗️ Mimari

Engerek, **3 katmanlı mimari** ile tasarlanmıştır:

```
┌─────────────────────────────────────────────────────────┐
│                      UI KATMANI                         │
│        Tarayıcı Tabanlı IDE (JDK HTTP Sunucusu)         │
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
| **UI** | `WebServer` + `index.html` | HTTP sunucusu + tarayıcı arayüzü (editör, çıktı) |
| **Interpreter** | `Interpreter`, `Value` | AST'yi çalıştırma, değişken yönetimi |
| **Language** | `LexicalAnalyzer`, `SyntaxAnalyzer`, `*Node` | Tokenize, parse, AST oluşturma |

---

## 🛠️ Kullanılan Teknolojiler

| Teknoloji | Versiyon | Kullanım Amacı |
|-----------|----------|----------------|
| **Java** | 11+ | Yorumlayıcı ve sunucu |
| **`com.sun.net.httpserver`** | JDK yerleşik | Hafif HTTP sunucusu (UI servisi) |
| **HTML / CSS / JS** | - | Tarayıcı tabanlı IDE arayüzü |
| **Visitor Pattern** | - | AST traversal için tasarım deseni |

### Tasarım Kararları

- **Sıfır Harici Bağımlılık**: Yalnızca saf JDK — JavaFX/SDK/native kütüphane yok
- **Tarayıcı Tabanlı UI**: Her platformda çalışır, kurulumu kolay
- **Modüler Yapı**: Her katman bağımsız test edilebilir (15 JUnit testi)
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
│       ├── 📄 WebServer.java        # JDK tabanlı HTTP sunucusu
│       ├── 📄 index.html            # Tarayıcı IDE (HTML/CSS/JS)
│       └── 🖼️ logo.png              # Uygulama logosu
│
├── 📂 scripts/
│   ├── 📄 setup.ps1                 # Kurulum scripti
│   └── 📄 run.ps1                   # Çalıştırma scripti
│
├── 📂 lib/                          # Yerel test kütüphanesi (JUnit jar, opsiyonel)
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
