# Catatan Minggu 14: JDBC Repository, API Peminjaman, dan Docker

## Yang saya kerjakan

Saya menghubungkan layer API ke database sungguhan lewat JDBC. Ada dua bagian besar: pertama membuat JdbcAsetRepository yang mendelegasikan ke JdbcAsetDAO dari modul core, dan kedua membangun seluruh package peminjaman mulai dari request/response record, InMemoryPeminjamanRepository untuk tes, sampai PeminjamanService dan PeminjamanController yang melayani tiga endpoint REST (POST, GET, PATCH status). Di luar kode Java, saya juga menyiapkan Dockerfile multi-stage dan menambahkan service api ke docker-compose.yml supaya aplikasi bisa dijalankan sebagai container.

## Keputusan desain

- Pada PeminjamanService, saya menggunakan AsetRepository untuk mencari data aset, bukan AsetDAO. Hal ini karena saat pengujian tanpa database, program menggunakan InMemoryAsetRepository. Jika menggunakan AsetDAO, Spring Boot tidak bisa menemukan bean yang dibutuhkan saat tes dijalankan.

- Tidak menambahkan anotasi @Repository pada JdbcAsetRepository dan JdbcPeminjamanRepository karena keduanya digunakan ketika aplikasi terhubung dengan database. Sementara itu, repository in-memory tetap menggunakan @Repository agar bisa digunakan saat pengujian tanpa database.

- Mendaftarkan JadwalPeminjaman sebagai @Bean di AsetPinjamApplication. Nilai kuotaLaptop diambil dari Varian.aktif() karena jumlah kuota disesuaikan dengan digit terakhir NIM masing-masing mahasiswa.

- Menambahkan healthcheck menggunakan pg_isready pada service database di docker-compose.yml. Tujuannya supaya aplikasi API baru dijalankan setelah PostgreSQL benar-benar siap menerima koneksi.

## Kendala

- Waktu pertama kali mencoba, PeminjamanService saya inject AsetDAO seperti yang tertulis di instruksi. Build kompilasi berhasil, tapi begitu test runner naik, Spring gagal karena tidak menemukan bean AsetDAO di konteks test yang hanya punya InMemoryAsetRepository. Solusinya adalah mengganti dependensi ke AsetRepository yang memang sudah ada implementasi in-memory-nya.

- Selain itu, penulisan healthcheck di docker-compose lebih sensitif format daripada yang saya kira. Format list (["CMD-SHELL", ...]) wajib dipakai kalau salah kurung atau tab, docker compose config langsung menolak.

- Satu lagi hal yang awalnya tidak jelas: bagaimana Dockerfile menemukan JAR yang dihasilkan Maven. Setelah saya cek pom.xml, nama artefaknya adalah asetpinjam-api-0.1.0.jar, jadi saya tulis path tersebut secara eksplisit di instruksi COPY --from=build.

## Penggunaan AI

- Alat yang dipakai: Claude 
- Bagian yang dibantu AI: menggunakan bantuan AI untuk membuat file-file baru pada package peminjaman, membuat JdbcAsetRepository, menyusun Dockerfile, dan memperbarui konfigurasi docker-compose.yml.
- Prompt utama: bantu implementasikan bagian repository JDBC, API peminjaman, dan konfigurasi Docker sesuai instruksi dosen. Sesuaikan dengan struktur project dan kelas yang sudah ada, serta pastikan fitur minggu sebelumnya tetap bisa berjalan.
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Awalnya, AI menyarankan penggunaan AsetDAO pada PeminjamanService. Namun, setelah dicoba, pengujian mengalami masalah karena bean AsetDAO tidak tersedia saat menggunakan repository in-memory. Oleh karena itu, saya menggantinya dengan AsetRepository agar pengujian tetap bisa berjalan tanpa harus terhubung ke database.
- Satu hal yang saya pahami lebih baik sekarang: Spring Boot memilih bean berdasarkan tipe yang persis sama kalau dua interface berbeda (AsetDAO vs AsetRepository) masing-masing punya implementasinya sendiri, inject yang salah membuat konteks gagal meski kodenya secara logis setara.

---

## Laporan Singkat Minggu 14

### 1. Tujuan dan ruang lingkup

Minggu ini bertujuan menghubungkan aplikasi Spring Boot ke PostgreSQL lewat JDBC dan membuat API peminjaman yang lengkap. Ruang lingkupnya: JdbcAsetRepository, package peminjaman (enam file baru), modifikasi AsetPinjamApplication, Dockerfile, dan pembaruan docker-compose.yml.

### 2. Desain

Layer API mempertahankan dua jalur: in-memory untuk tes, JDBC untuk produksi dengan Docker. PeminjamanService berada di tengah sebagai satu-satunya titik yang menyentuh PeminjamanDAO ,AsetRepository, dan JadwalPeminjaman. Controller hanya meneruskan request ke service dan mengatur kode HTTP.

Dockerfile menggunakan multi-stage build: tahap pertama (maven:3.9-eclipse-temurin-21) mengkompilasi dan mengemas JAR, tahap kedua (eclipse-temurin:21-jre-alpine) hanya memuat JRE kecil untuk runtime — image akhir lebih ringan karena tidak menyertakan Maven dan source.

### 3. Hasil

Kompilasi bersih (mvn compile -pl api -am) dan seluruh tes minggu 12-13 tetap hijau (mvn test -pl api -am).

### 4. Keputusan dan asumsi

Keputusan yang saya ambil dalam pengerjaan minggu ini sudah dicatat pada bagian A-11 di docs/asumsi.md. Keputusan terpenting: PeminjamanService inject AsetRepository bukan AsetDAO, dan kedua implementasi JDBC tidak diberi @Repository supaya tidak bentrok dengan in-memory saat tes.

### 5. Kendala dan solusi

1. Bean AsetDAO tidak tersedia saat tes: Solusi ganti dependensi PeminjamanService ke AsetRepository yang implementasi in-memory-nya sudah ada.
2. Format healthcheck di docker-compose: Harus pakai format array YAML; format string satu baris tidak dikenali docker compose config. Solusi ikuti format ["CMD-SHELL", "pg_isready -U asetpinjam"].
3. Nama JAR di Dockerfile: Maven menghasilkan asetpinjam-api-0.1.0.jar; harus eksplisit ditulis di COPY --from=build karena tidak ada symlink app.jar default. Solusi cek artifactId dan version di api/pom.xml lalu tulis nama lengkap.

### 6. Refleksi

Kalau mengulang, saya akan mulai dengan membuat tes integrasi sederhana untuk PeminjamanController lebih awal, bukan menunggu semua kelas selesai. Dengan begitu masalah seperti pemilihan bean yang salah akan ketahuan lebih cepat sebelum ada banyak kode yang perlu diubah.
