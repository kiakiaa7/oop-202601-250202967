# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan

Pada minggu ini saya mengerjakan dua design pattern, yaitu Factory dan Strategy. Pada bagian Factory, saya melengkapi AsetFactory.buat() agar bisa membuat objek Ruang, Laptop, dan AlatLab melalui satu method saja. Jadi, pemanggil tidak perlu membuat objek secara langsung menggunakan konstruktor masing-masing kelas.

Selanjutnya, pada bagian Strategy, saya melengkapi LayananDenda agar aturan denda bisa dimasukkan melalui konstruktor. Dengan begitu, aturan denda bisa diganti tanpa harus mengubah isi kelas LayananDenda.

Saya juga membuat 8 tes tambahan pada file FactoryDanDendaTest.java untuk menguji hasil pengerjaan. Tes tersebut melengkapi 9 tes yang sebelumnya sudah ada di BatasBentrokTest.java.

## Keputusan desain

**AsetFactory : Memeriksa jumlah atribut.**
Saya membuat Factory untuk memeriksa jumlah atribut yang diberikan sesuai dengan jenis asetnya. Jika jumlahnya tidak sesuai, program akan menampilkan IllegalArgumentException dengan pesan yang menjelaskan kesalahannya. Saya tidak menggunakan nilai default karena ingin memastikan setiap aset dibuat dengan data yang benar.

**Parsing TingkatRisiko dari String.**
Untuk mengubah teks menjadi TingkatRisiko, saya menggunakan TingkatRisiko.valueOf(atribut[1]). Jika teks yang dimasukkan tidak sesuai dengan pilihan enum, program akan menampilkan pesan error yang lebih mudah dipahami.

**LayananDenda : Memeriksa nilai null**.
Saya menambahkan pengecekan agar aturan denda tidak boleh bernilai null saat objek LayananDenda dibuat. Menurut saya, lebih baik kesalahan diketahui sejak awal daripada baru muncul ketika metode perhitungan denda dijalankan.

**Pemilihan tes mahasiswa.**
Saya membuat tes untuk tiga bagian utama. Pertama, memastikan Factory bisa membuat setiap jenis aset dengan benar. Kedua, memastikan input yang salah bisa ditolak oleh program. Ketiga, menguji perhitungan denda menggunakan aturan yang berbeda.
Saya juga menguji bahwa denda progresif lebih besar daripada denda flat jika jumlah hari lebih dari satu, serta memastikan denda tetap 0 jika jumlah hari peminjaman 0.

## Kendala

Saat mengerjakan AsetFactory, saya sempat bingung apakah kapasitas Ruang yang bernilai 0 harus diperiksa di Factory atau di konstruktor Ruang.
Akhirnya, saya memutuskan bahwa pemeriksaan kapasitas tetap dilakukan di konstruktor Ruang. Jadi, tugas Factory hanya membuat objek berdasarkan atribut yang diberikan, sedangkan pemeriksaan aturan setiap jenis aset dilakukan oleh kelasnya masing-masing. Menurut saya, cara ini lebih rapi karena setiap kelas memiliki tanggung jawabnya sendiri.

## Penggunaan AI

- Alat yang dipakai: Claude
- Bagian yang dibantu AI: implementasi `AsetFactory.buat()`
- Prompt utama: apa saja yang harus dilakukan di aset factory?
- Yang saya ubah dari saran AI: Saya tetap menggunakan logika switch-case yang diberikan AI karena sudah sesuai dengan kebutuhan Factory. Namun, saya memastikan pesan error dibuat lebih jelas, terutama untuk menunjukkan jumlah atribut yang dimasukkan dan jumlah yang seharusnya.
- Satu hal yang saya pahami lebih baik sekarang: perbedaan nyata antara Factory dan Strategy — Factory menyembunyikan *cara membuat* objek, Strategy menyembunyikan *cara melakukan* operasi. Keduanya mengurangi coupling tapi dari sudut yang berbeda.
