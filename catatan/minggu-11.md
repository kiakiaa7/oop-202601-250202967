# Catatan Minggu 11: Persistensi Data dengan DAO dan JDBC

## Yang saya kerjakan

Saya mengerjakan implementasi dua kelas DAO menggunakan JDBC, yaitu JdbcAsetDAO dan JdbcPeminjamanDAO. Kedua kelas ini digunakan untuk menghubungkan program dengan database PostgreSQL. Jadi, data yang sebelumnya hanya disimpan sementara di dalam program sekarang bisa disimpan dan diambil langsung dari database.

Dalam pengerjaannya, saya menggunakan PreparedStatement untuk menjalankan query SQL dan try-with-resources supaya koneksi serta resource lainnya bisa tertutup secara otomatis setelah digunakan. Selain itu, setiap kesalahan yang berasal dari SQLException saya ubah menjadi DataAksesException agar penanganan error lebih mudah dilakukan oleh bagian program lainnya

## Keputusan desain

Untuk menyimpan data aset, saya menggunakan metode single-table inheritance. Artinya, semua jenis aset seperti RUANG, LAPTOP, dan ALAT_LAB disimpan dalam satu tabel yang bernama aset. Setiap jenis aset memiliki atribut masing-masing, sehingga kolom yang tidak digunakan akan diisi dengan NULL.
Saya menggunakan struktur tersebut karena skema database sudah disediakan oleh dosen, jadi saya mengikuti struktur yang sudah ada tanpa perlu mengubahnya. Selain itu, cara ini juga memudahkan proses pembuatan objek menggunakan AsetFactory.

Pada kelas JdbcPeminjamanDAO, saya memilih untuk mengambil data aset melalui asetDao.cariByKode() setelah data peminjaman ditemukan di database. Menurut saya, cara ini lebih mudah dipahami dan tidak perlu menuliskan ulang proses pembuatan objek aset yang sebelumnya sudah dibuat di JdbcAsetDAO.
Saat menyimpan data peminjaman, saya juga menambahkan proses penyimpanan data peminjam terlebih dahulu menggunakan INSERT ... ON CONFLICT DO NOTHING. Tujuannya agar data peminjam sudah tersedia sebelum data peminjaman dimasukkan ke database, sehingga tidak terjadi masalah pada foreign key.

## Kendala

Salah satu kendala yang saya temui adalah saat menangani kode aset yang duplikat. Awalnya, saya mempertimbangkan untuk mengecek kode aset terlebih dahulu sebelum menyimpan data. Namun, cara tersebut kurang aman karena masih memungkinkan terjadinya duplikasi apabila ada proses penyimpanan lain yang berjalan bersamaan.
Akhirnya, saya menggunakan penanganan SQLException dengan memeriksa nilai SQLState yang diawali dengan "23". Kode tersebut menunjukkan adanya pelanggaran constraint pada database. Dengan cara ini, kesalahan seperti kode aset yang sudah digunakan bisa ditangani dengan lebih tepat.

Kendala lainnya adalah menentukan urutan parameter pada PreparedStatement, terutama karena ada beberapa kolom yang bersifat opsional. Saya harus memeriksa kembali indeks setiap parameter agar tidak tertukar atau terlewat. Saya juga memastikan setiap bagian switch pada metode isiAtributJenis() mengisi seluruh 10 parameter yang sudah ditentukan.

## Penggunaan AI

- Alat yang dipakai: ChatGPT
- Bagian yang dibantu AI: implementasi `JdbcAsetDAO` dan `JdbcPeminjamanDAO`, termasuk struktur `try-with-resources` dan pemetaan `ResultSet` ke objek model
- Prompt utama:
  1. "Implementasikan `JdbcAsetDAO` sesuai kontrak `AsetDAO` dengan `PreparedStatement`, `try-with-resources`, bungkus `SQLException` dengan `DataAksesException`, dan gunakan `AsetFactory` untuk membuat objek dari baris database."
  2. "Implementasikan `JdbcPeminjamanDAO` dengan upsert peminjam, join ke tabel peminjam, dan muat aset lewat `asetDao`."
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya mengubah cara pengecekan kode aset yang duplikat. Awalnya, AI menyarankan untuk mengecek kode aset terlebih dahulu sebelum melakukan penyimpanan. Namun, saya menggantinya dengan pemeriksaan SQLState agar lebih aman jika ada proses penyimpanan yang berjalan secara bersamaan.
- Satu hal yang saya pahami lebih baik sekarang: `SQLState` adalah cara standar untuk membedakan jenis error SQL tanpa bergantung pada pesan teks yang berbeda-beda tiap vendor database.

