# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan

Minggu ini saya mengimplementasikan tiga hal: `ubahStatus()` di `Peminjaman`, `ajukan()` di `JadwalPeminjaman`, dan memperbaiki konstruktor ketiga exception domain (`StatusTidakSahException`, `PeminjamanBentrokException`, `KuotaHabisException`) agar pesannya jelas dan tidak lagi berisi "TODO". Saya juga memperbarui `minggu-aktif.txt` ke 9 dan melengkapi asumsi A-04 di `docs/asumsi.md`.

## Keputusan desain

Ada dua keputusan yang harus saya buat sendiri minggu ini.

Pertama, soal apakah status DIAJUKAN dihitung dalam kuota laptop. Saya putuskan **tidak dihitung**. Alasannya: peminjaman yang baru diajukan belum disetujui, jadi aset belum benar-benar "dipegang". Kalau DIAJUKAN ikut dihitung, peminjam bisa diblokir hanya karena pengajuan yang belum jelas nasibnya, yang terasa tidak adil. Kuota lebih masuk akal dihitung dari yang sudah pasti aktif: DISETUJUI dan DIPINJAM.

Kedua, desain `ubahStatus()`. Saya pakai `Map<StatusPeminjaman, Set<StatusPeminjaman>>` sebagai tabel transisi yang dideklarasikan sebagai konstanta statis. Ini lebih bersih dari pendekatan `switch` berlapis atau `if-else` panjang karena aturan transisi cukup terbaca sekaligus dari satu struktur data, dan mudah dimodifikasi kalau ada perubahan aturan bisnis. Penting juga: pelempar exception dilakukan **sebelum** mengubah `this.status`, sehingga objek tetap konsisten jika exception terjadi.

Untuk pesan exception, formatnya:
- `StatusTidakSahException`: `"Perpindahan status dari DIAJUKAN ke DIPINJAM tidak diizinkan"`
- `PeminjamanBentrokException`: `"Peminjaman bentrok untuk aset dengan kode: R-1"`
- `KuotaHabisException`: `"Peminjam P-BUDI sudah mencapai kuota maksimal 3 laptop aktif"`

Ketiga format ini memuat informasi yang spesifik dan dapat langsung dipakai untuk debugging.

## Kendala

Satu hal yang perlu diperhatikan di `ajukan()`: pemeriksaan bentrok dilakukan lebih dulu sebelum pemeriksaan kuota. Urutan ini penting karena test `ajukanBentrokMelemparExceptionDanTidakMenambahkan` mengharapkan `PeminjamanBentrokException`, bukan `KuotaHabisException`, ketika keduanya berlaku sekaligus. Kalau dibalik, test bisa gagal untuk kasus tepi tertentu.

## Penggunaan AI

- **Alat yang dipakai:** ChatGpt

- **Bagian yang dibantu AI:** Saya menggunakan AI untuk membantu memahami dan mengerjakan method ubahStatus() pada Peminjaman.java, method ajukan() pada JadwalPeminjaman.java

- **Prompt utama:** bisa bantu aku jelaskan maksudnya gimana dan aku harus mengubah bagian mana supaya menjadi benar
  
- **Yang saya ubah atau tolak dari saran AI, dan alasannya:** Saya mempertimbangkan penggunaan Map untuk mengatur perpindahan status peminjaman. Saya memilih cara tersebut karena aturan perubahan status menjadi lebih mudah dibaca dan diperiksa. Saya juga memastikan bahwa status hanya berubah setelah semua validasi berhasil dilakukan.

- **Satu hal yang saya pahami lebih baik sekarang:** Pola "lempar exception sebelum mutasi" adalah prinsip penting dalam exception handling. Kalau `this.status = baru` dipanggil dulu baru kemudian validasi gagal, objek sudah dalam keadaan tidak konsisten dan tidak ada cara untuk memulihkannya. Urutan: validasi dulu, baru mutasi — bukan sebaliknya.
