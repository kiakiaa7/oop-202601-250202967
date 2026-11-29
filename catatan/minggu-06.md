# Catatan Minggu 06: UML dan SOLID

## Yang saya kerjakan
Pada minggu keenam, saya membuat dua diagram UML, yaitu Class Diagram dan Sequence Diagram. Class Diagram menggambarkan hubungan antar kelas pada modul core dan api. Sementara itu, Sequence Diagram menggambarkan tiga proses peminjaman, yaitu peminjaman berhasil, bentrok jadwal, dan kuota laptop habis. Saya juga mempelajari tiga prinsip SOLID, yaitu SRP, OCP, dan DIP berdasarkan kode program yang sudah dibuat.

## Keputusan Desain

Saya memasukkan modul `core` dan `api` ke dalam Class Diagram supaya hubungan antar kelas terlihat lebih jelas. Diagram saya buat menggunakan Mermaid dalam file `.md` agar mudah dibuka di GitHub maupun editor lokal. Untuk Sequence Diagram, saya memilih dua alur, yaitu peminjaman berhasil dan peminjaman yang mengalami bentrok jadwal. Saya juga memilih prinsip SRP karena setiap kelas memiliki tugas masing-masing, OCP karena adanya pola Strategy pada perhitungan denda, dan DIP karena `AsetService` menggunakan `AsetRepository` melalui constructor.

## Kendala

Tantangan terbesar adalah memastikan diagram konsisten dengan kode yang sebenarnya, bukan sketsa ideal. Beberapa metode masih bertanda `TODO` (seperti `ajukan()` di `JadwalPeminjaman`), tapi struktur kelas, field, dan relasinya sudah jelas dari signature method yang ada. Saya tetap memasukkannya ke diagram karena tesnya sudah mengasumsikan keberadaan kelas-kelas tersebut.

## Penggunaan AI

- **Alat yang dipakai:** Kiro AI
- **Bagian yang dibantu AI:** Membantu membuat Diagram UML dan Menjelaskan Prinsip SOLID
- **Prompt utama:** maksudnya aku disuruh ngapain ini ? , terus gimana membuat diagramnya sama jelasin dong prinsip Solid itu gimana ?
- **Yang saya ubah atau tolak dari saran AI, dan alasannya:** Saya minta AI untuk memastikan diagram mencerminkan kode aktual, bukan desain ideal. AI sudah melakukan itu dengan membaca semua file sumber sebelum menulis diagram. Tidak ada perubahan besar yang perlu saya tolak.
- **Satu hal yang saya pahami lebih baik sekarang:** Perbedaan aggregation dan composition jadi lebih jelas ketika saya memodelkan `JadwalPeminjaman` yang menyimpan `List<Peminjaman>` (aggregation—objek bisa ada tanpa jadwal) versus `Peminjaman` yang menyimpan `Peminjam` dan `Aset` yang dibuat bersamaan dan tidak bisa berdiri sendiri tanpa konteks peminjaman (composition).
