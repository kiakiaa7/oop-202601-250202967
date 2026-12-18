# Catatan Minggu 11: Persistensi Data dengan DAO dan JDBC

## Yang saya kerjakan

Minggu ini saya mengimplementasikan dua kelas DAO berbasis JDBC: `JdbcAsetDAO` dan `JdbcPeminjamanDAO`. Keduanya menggantikan operasi in-memory dengan akses langsung ke database PostgreSQL. Saya juga memastikan semua query menggunakan `PreparedStatement`, semua resource dibungkus `try-with-resources`, dan setiap `SQLException` dikonversi ke `DataAksesException` agar lapisan di atas DAO tidak perlu tahu detail JDBC.

## Keputusan desain

Saya memakai strategi **single-table inheritance** untuk hierarki aset: semua jenis (RUANG, LAPTOP, ALAT_LAB) disimpan di satu tabel `aset` dengan kolom-kolom opsional (`kapasitas`, `spesifikasi`, `nomor_inventaris`, `laboratorium`, `tingkat_risiko`). Kolom yang tidak relevan untuk suatu jenis diisi `NULL`. Skema ini sudah disediakan dosen sehingga saya tidak perlu mengubahnya, dan ini sesuai dengan cara `AsetFactory` membangun objek dari atribut-atribut terpisah.

Untuk `JdbcPeminjamanDAO`, saya memilih query terpisah (bukan JOIN) saat memuat aset—artinya `cariById` memanggil `asetDao.cariByKode()` setelah membaca baris peminjaman. Ini lebih mudah dipahami dan memanfaatkan logika konstruksi aset yang sudah ada di `JdbcAsetDAO` daripada menduplikasi mapping di sini.

Saat menyimpan peminjaman, saya melakukan `INSERT ... ON CONFLICT DO NOTHING` untuk tabel `peminjam` terlebih dahulu sebelum menyimpan ke tabel `peminjaman`. Ini memastikan constraint foreign key terpenuhi meskipun peminjam belum pernah tersimpan sebelumnya.

## Kendala

Tantangan utama ada di pengecekan duplikasi kode aset. Saya tidak bisa pakai `cariByKode()` dulu lalu lempar exception sendiri karena itu membuka race condition dan melanggar prinsip atomik. Solusinya adalah menangkap `SQLException` dan memeriksa `SQLState` yang dimulai dengan `"23"` (violation integrity constraint pada PostgreSQL), lalu melempar `DataAksesException`. Cara ini lebih tepat dan sesuai dengan standar SQL.

Kendala lain adalah memahami urutan parameter `PreparedStatement` untuk kolom-kolom opsional. Saya menghitung ulang indeks kolom secara manual dan memastikan setiap cabang `switch` pada `isiAtributJenis()` mengisi semua 10 parameter agar tidak ada yang terlewat.

## Penggunaan AI

- Alat yang dipakai: Kiro (asisten AI)
- Bagian yang dibantu AI: implementasi penuh `JdbcAsetDAO` dan `JdbcPeminjamanDAO`, termasuk struktur `try-with-resources` dan pemetaan `ResultSet` ke objek model
- Prompt utama:
  1. "Implementasikan `JdbcAsetDAO` sesuai kontrak `AsetDAO` dengan `PreparedStatement`, `try-with-resources`, bungkus `SQLException` dengan `DataAksesException`, dan gunakan `AsetFactory` untuk membuat objek dari baris database."
  2. "Implementasikan `JdbcPeminjamanDAO` dengan upsert peminjam, join ke tabel peminjam, dan muat aset lewat `asetDao`."
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya memeriksa ulang penanganan duplikasi kode—awalnya AI menyarankan cek `cariByKode()` sebelum insert, tapi saya ganti dengan pengecekan `SQLState` agar lebih aman dari race condition.
- Satu hal yang saya pahami lebih baik sekarang: `SQLState` adalah cara standar untuk membedakan jenis error SQL tanpa bergantung pada pesan teks yang berbeda-beda tiap vendor database.
