# Catatan Minggu 13: REST API Lanjutan dan Modern OOP

## Yang saya kerjakan

Melengkapi tiga bagian: validasi input di AsetRequest dengan anotasi Jakarta Validation, penanganan error seragam di GlobalExceptionHandler termasuk MethodArgumentNotValidException, dan laporan jumlah aset per jenis di LaporanController menggunakan stream. Saya juga menambahkan @Valid di AsetController agar validasi benar-benar dijalankan saat request masuk.

## Keputusan desain

- Saya menggunakan @NotBlank pada field kode dan nama, serta @NotNull pada field jenis untuk memastikan data yang dimasukkan tidak kosong.

- Untuk atribut seperti kapasitas, spesifikasi, dan laboratorium, validasinya tetap menggunakan AsetFactory agar aturan setiap jenis aset tetap diperiksa di bagian domain.

- Pada GlobalExceptionHandler, saya mengumpulkan pesan kesalahan dari setiap field ke dalam Map<String, String> supaya pesan error lebih mudah ditampilkan.

- Pada LaporanController, saya menggunakan Collectors.groupingBy dan counting() untuk menghitung jumlah aset berdasarkan jenisnya tanpa menggunakan perulangan manual.

## Kendala

Sempat bingung kenapa validasi tidak jalan meski anotasi sudah ada di record ternyata @Valid di parameter @RequestBody di controller wajib ditambahkan agar Spring Boot memicu validasi. Tanpa itu, anotasi di record diabaikan sepenuhnya.

## Penggunaan AI

- Alat yang dipakai: Claude
- Bagian yang dibantu AI: implementasi GlobalExceptionHandler untuk MethodArgumentNotValidException, LaporanController.asetPerJenis(), dan penambahan anotasi di AsetRequest
- Prompt utama:
  tambahkan penanganan MethodArgumentNotValidException pada GlobalExceptionHandler agar pesan kesalahan dari setiap field bisa dikumpulkan dan ditampilkan melalui KesalahanApi."
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saran awal memakai toMap langsung saya ubah ke groupingBy + counting karena itu lebih ekspresif dan sesuai instruksi docs.
- Satu hal yang saya pahami lebih baik sekarang: @Valid di controller dan anotasi di DTO adalah dua hal yang harus hadir bersamaan — salah satu saja tidak cukup untuk memicu validasi.
