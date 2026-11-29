# Prinsip SOLID di Kode AsetPinjam

Dokumen ini menunjukkan minimal dua prinsip SOLID yang terlihat jelas di kode, lengkap dengan kelas yang terlibat dan alasannya.

---

## 1. Single Responsibility Principle (SRP)

**Prinsip:** Setiap kelas punya satu alasan untuk berubah.

**Kelas yang menunjukkan:** `Peminjaman`, `JadwalPeminjaman`, dan `LayananDenda`

Ketiga kelas ini memiliki tanggung jawab yang benar-benar terpisah:

- `Peminjaman` hanya menyimpan data satu pengajuan (siapa meminjam apa, kapan, status saat ini) dan memvalidasi perpindahan status lewat `ubahStatus()`. Ia tidak tahu cara menyimpan ke database, tidak tahu cara menghitung denda, tidak tahu cara memeriksa jadwal.

- `JadwalPeminjaman` hanya mengurus jadwal keseluruhan: apakah ada bentrok, berapa laptop aktif peminjam tertentu, dan menambah/menghapus entri dari daftar. Ia tidak menyentuh kalkulasi denda sama sekali.

- `LayananDenda` hanya mendelegasikan kalkulasi denda ke `AturanDenda` yang diinjeksi. Ia tidak tahu cara menyimpan data, tidak memutuskan strategi penghitungan sendiri.

**Bukti konkret:**

```
Peminjaman     → ubahStatus(), getStatus(), getId(), …   (state machine satu entitas)
JadwalPeminjaman → ajukan(), bentrok(), hapus(), …        (manajemen jadwal kolektif)
LayananDenda   → hitung(aset, hariTerlambat)              (delegasi perhitungan denda)
```

Kalau aturan denda berubah, hanya `DendaFlat`/`DendaProgresif` yang disentuh. Kalau logika perpindahan status berubah, hanya `Peminjaman` yang disentuh. Masing-masing punya satu alasan untuk berubah.

---

## 2. Open/Closed Principle (OCP)

**Prinsip:** Kelas terbuka untuk diperluas, tertutup untuk dimodifikasi.

**Kelas yang menunjukkan:** `AturanDenda` (interface) + `DendaFlat` + `DendaProgresif` + `LayananDenda`

Sistem denda didesain dengan pola Strategy. Interface `AturanDenda` mendefinisikan kontrak:

```java
public interface AturanDenda {
    long hitung(Aset aset, int hariTerlambat);
}
```

`LayananDenda` menerima implementasi mana pun lewat konstruktor:

```java
public LayananDenda(AturanDenda aturan) { ... }
```

Kalau ada aturan denda baru—misalnya denda berdasarkan kondisi aset atau denda berbeda untuk hari libur—cukup buat kelas baru yang mengimplementasikan `AturanDenda`. Tidak perlu mengubah `LayananDenda`, `DendaFlat`, `DendaProgresif`, atau kelas mana pun yang sudah ada.

**Bukti konkret:**

```
DendaFlat implements AturanDenda      → aturan tetap per hari
DendaProgresif implements AturanDenda → aturan makin berat
DendaKhusus implements AturanDenda   → (bisa ditambah tanpa ubah kode lama)
```

Ini membuat sistem tertutup dari modifikasi tapi terbuka terhadap ekstensi — definisi tepat OCP.

---

## 3. Dependency Inversion Principle (DIP)

**Prinsip:** Modul tingkat tinggi tidak bergantung pada modul tingkat rendah secara langsung. Keduanya bergantung pada abstraksi.

**Kelas yang menunjukkan:** `AsetService` ↔ `AsetRepository`, dan `LayananDenda` ↔ `AturanDenda`

`AsetService` di modul `api` tidak bergantung pada `InMemoryAsetRepository` secara langsung. Ia bergantung pada interface `AsetRepository`:

```java
public class AsetService {
    private final AsetRepository repository;  // interface, bukan implementasi konkret

    public AsetService(AsetRepository repository) {
        this.repository = repository;
    }
}
```

Spring Boot menginjeksi `InMemoryAsetRepository` saat runtime. Kalau suatu hari implementasinya diganti ke `JdbcAsetRepository`, `AsetService` tidak perlu disentuh sama sekali.

Hal yang sama berlaku di `LayananDenda`: ia bergantung pada `AturanDenda` (abstraksi), bukan `DendaFlat` atau `DendaProgresif` secara langsung.

Ini juga meningkatkan testability: dalam unit test, kita bisa mengganti `AsetRepository` dengan mock/fake, sehingga `AsetService` bisa diuji tanpa database.

---

## Ringkasan

| Prinsip | Kelas Utama | Dampak |
|---|---|---|
| SRP | `Peminjaman`, `JadwalPeminjaman`, `LayananDenda` | Tiap kelas punya satu alasan berubah; mudah dilacak saat ada bug |
| OCP | `AturanDenda`, `DendaFlat`, `DendaProgresif`, `LayananDenda` | Aturan denda baru cukup tambah kelas baru, tanpa ubah yang lama |
| DIP | `AsetService` ↔ `AsetRepository`, `LayananDenda` ↔ `AturanDenda` | Mudah diganti implementasinya; unit test bisa pakai mock |
