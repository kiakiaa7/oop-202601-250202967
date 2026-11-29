# Catatan Minggu 07: Koleksi

## Yang saya kerjakan

Saya mengerjakan empat method pada kelas JadwalPeminjaman, yaitu bentrok(), semuaUrutMulai(), perAset(), dan hapus(). Saya juga membuat BatasBentrokTest.java yang berisi 9 pengujian untuk memastikan fungsi berjalan sesuai keputusan yang saya buat. Selain itu, saya mengisi docs/asumsi.md dan mengubah minggu-aktif.txt menjadi angka 7 agar pengujian minggu ketujuh bisa dijalankan.

## Keputusan desain

Saat mengerjakan fitur bentrok jadwal, saya sempat mempertimbangkan apakah dua peminjaman yang waktunya berurutan harus dianggap bentrok atau tidak. Contohnya, peminjaman pukul 09.00–11.00 dan 11.00–13.00. Saya memutuskan bahwa kedua jadwal tersebut tidak bentrok karena waktu peminjaman pertama sudah selesai saat peminjaman kedua dimulai. Dengan begitu, peminjaman bisa dilakukan secara berurutan tanpa harus memberikan jeda waktu.

Untuk penyimpanan data, saya tetap menggunakan List<Peminjaman> karena menurut saya sudah cukup untuk menampung data peminjaman dalam proyek ini. Saya tidak menambahkan Map atau Set agar kode tidak menjadi terlalu rumit.

## Kendala

Tantangan yang saya alami adalah menentukan aturan batas waktu agar tidak terjadi kesalahan saat sistem memeriksa jadwal peminjaman. Saya harus memastikan bahwa jadwal yang waktunya berurutan tidak dianggap bentrok, sedangkan jadwal yang waktunya saling bertumpuk tetap dianggap bentrok. Selain itu, saya juga perlu memastikan hasil dari method bentrok() sesuai dengan semua pengujian yang dibuat. Dari proses ini, saya jadi lebih memahami penggunaan isBefore() untuk membandingkan waktu di Java.

## Penggunaan AI

- **Alat yang dipakai:** Kiro AI
- **Bagian yang dibantu AI:** Memahami alur method JadwalPeminjaman, menentukan kondisi untuk memeriksa bentrok jadwal
- **Prompt utama:** ini gimana alurnya dan cara menentukan kondisi untuk memeriksa bentrok jadwal gimana?
  
- **Yang saya ubah atau tolak dari saran AI, dan alasannya:** Saya meminta AI menambahkan beberapa pengujian untuk memastikan fungsi bentrok jadwal berjalan dengan benar, terutama ketika waktu peminjaman saling berdekatan.

- **Satu hal yang saya pahami lebih baik sekarang:** Saya jadi lebih memahami cara membandingkan waktu menggunakan isBefore() dan menentukan kapan dua jadwal dianggap bentrok.
