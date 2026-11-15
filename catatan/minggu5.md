# Catatan Minggu 05 : Abstraction

## Yang saya kerjakan
Saya mempelajari konsep abstraction dengan menerapkan interface `AturanDenda`. Saya mengimplementasikan dua kelas, yaitu `DendaFlat` dan `DendaProgresif`, yang memiliki cara perhitungan denda berbeda. DendaFlat menghitung denda berdasarkan jumlah hari keterlambatan, sedangkan DendaProgresif memberikan tambahan denda berdasarkan lamanya keterlambatan.

## Keputusan desain
untuk DendaProgresif, saya memilih rumus:
Denda Progresif = Denda Flat × (1 + 0,1 × (hari keterlambatan - 1))
Artinya, denda meningkat sebesar 10% untuk setiap hari keterlambatan setelah hari pertama. Jika keterlambatan 0 hari atau kurang, maka denda adalah 0.

## Kendala
saya masih bingung bagaimana cara menentukan dendanya

## Penggunaan AI
- Alat yang dipakai: ChatGPt
- Bagian yang dibantu AI: rumus
- Prompt utama: " ini maksud dendanya gimana bisa jelasin "
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya menggunakan rumus progresif dengan kenaikan 10% setiap hari setelah hari pertama karena rumus tersebut mudah dipahami dan memenuhi ketentuan pengujian.
- Satu hal yang saya pahami lebih baik sekarang: lumayan memahami konsep abstraction, yaitu menggunakan interface sebagai aturan umum yang dapat diterapkan oleh beberapa kelas dengan implementasi yang berbeda.

