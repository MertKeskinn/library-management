# Kütüphane Yönetim Sistemi

Java ve PostgreSQL kullanılarak geliştirilmiş, terminal üzerinden çalışan bir kütüphane yönetim uygulaması.

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat&logo=openjdk&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=flat&logo=postgresql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat&logo=apachemaven&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit-4-25A162?style=flat&logo=junit5&logoColor=white)

## Özellikler

- Kitapları listeleme, ekleme, silme, güncelleme ve arama
- Üyeleri listeleme, ekleme, silme ve güncelleme
- Kitap ödünç verme ve iade alma
- Aktif ödünçleri, geciken kitapları ve ödünç geçmişini listeleme

## Gereksinimler

- Java 21 veya üzeri
- Maven
- PostgreSQL

## Kurulum

### 1. Veritabanını oluşturun

PostgreSQL'e `postgres` kullanıcısıyla bağlanıp aşağıdaki veritabanını oluşturun:

```sql
CREATE DATABASE librarymanagement;
```

Ardından proje klasöründe veritabanı şemasını yükleyin:

```powershell
psql -U postgres -d librarymanagement -f database/schema.sql
```

### 2. Veritabanı parolasını ayarlayın

Uygulama, PostgreSQL parolasını `LIBRARY_DB_PASSWORD` ortam değişkeninden okur. PowerShell'de, uygulamayı çalıştıracağınız oturum için ayarlayın:

```powershell
$env:LIBRARY_DB_PASSWORD = "PostgreSQL parolanız"
```

Veritabanı bağlantısı `localhost:5432` adresini ve `postgres` kullanıcısını kullanır.

### 3. Uygulamayı çalıştırın

Proje klasöründe:

```powershell
mvn compile exec:java -Dexec.mainClass="com.library.App"
```

Terminaldeki menüden işlem seçebilirsiniz. Programdan çıkmak için `0` girin.

## Testler

Testleri çalıştırmak için:

```powershell
mvn test
```

## Proje yapısı

```text
library-management/
├── database/
│   └── schema.sql
├── src/
│   ├── main/java/com/library/
│   └── test/java/com/library/
├── .gitignore
└── pom.xml
```
