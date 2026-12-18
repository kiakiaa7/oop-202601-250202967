# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Yang saya kerjakan

saya mengerjakan pembuatan REST API dasar menggunakan Spring Boot. Ada dua kelas yang saya implementasikan, yaitu AsetController dan AsetService. Keduanya digunakan untuk mengatur proses pengelolaan data aset melalui REST API.
Saya membuat empat endpoint, yaitu POST untuk menambahkan aset baru, GET untuk menampilkan semua aset, GET untuk mencari aset berdasarkan kode, dan DELETE untuk menghapus aset. Selain itu, saya juga melengkapi GlobalExceptionHandler supaya kesalahan yang terjadi bisa ditangani dengan kode HTTP yang sesuai. Contohnya, jika aset tidak ditemukan akan menghasilkan status 404, sedangkan jika kode aset sudah digunakan akan menghasilkan status 409.

## Keputusan desain

Pada bagian AsetService, saya menggunakan method atributDari() untuk mengubah data dari AsetRequest menjadi array atribut yang nantinya digunakan oleh AsetFactory. Saya menggunakan switch expression agar proses pemilihan atribut bisa disesuaikan dengan jenis aset yang dimasukkan.

Jadi, setiap jenis aset hanya mengambil atribut yang dibutuhkan. Misalnya, aset jenis RUANG hanya menggunakan atribut yang berhubungan dengan ruang, sedangkan atribut untuk jenis aset lainnya tidak ikut dimasukkan. Dengan cara ini, proses pemetaan data menjadi lebih teratur dan tidak perlu ditulis berulang kali di kelas lain dan juga melengkapi GlobalExceptionHandler untuk menangani beberapa jenis kesalahan, yaitu AsetTidakDitemukanException dengan status 404, AsetSudahAdaException dengan status 409, dan IllegalArgumentException dengan status 400. Penanganan IllegalArgumentException diperlukan karena bisa terjadi ketika data yang dimasukkan tidak sesuai, misalnya jenis aset kosong atau kapasitas yang dimasukkan bukan angka.

## Kendala

Tantangan utama adalah memahami alur request dari controller ke service ke repository. Controller murni meneruskan panggilan ke service tanpa logika apapun, dan service yang menentukan apakah operasi boleh dilanjutkan. Ini berbeda dari pendekatan "tulis semua di controller" yang lebih mudah tapi sulit diuji.

## Penggunaan AI

- Alat yang dipakai: Claude AI
- Bagian yang dibantu AI: implementasi  `AsetController`
- Prompt utama:
  Buatkan AsetController menggunakan Spring Boot untuk menghubungkan request dari pengguna ke AsetService. Sediakan endpoint POST, GET, dan DELETE dengan status HTTP yang sesuai
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya memeriksa kembali kode dari AI dan menyesuaikannya dengan kelas yang sudah ada di project. Saya memastikan proses tambah, cari, tampilkan, dan hapus aset bisa berjalan dengan benar.
- Satu hal yang saya pahami lebih baik sekarang: `@RestControllerAdvice` adalah cara Spring Boot memusatkan penanganan exception di satu kelas, sehingga setiap controller tidak perlu punya try-catch sendiri-sendiri.
