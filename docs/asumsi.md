# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

## A-01: batas waktu bentrok
- Pertanyaan: Peminjaman 09:00-11:00 dan 11:00-13:00 pada aset yang sama: bentrok atau tidak?
- Keputusan: TIDAK bentrok. Dua rentang waktu dianggap bentrok hanya jika mulai satu secara strict lebih kecil dari selesai yang lain, dan sebaliknya (a.mulai < b.selesai DAN b.mulai < a.selesai). Jika selesai tepat sama dengan mulai, kondisi strict tidak terpenuhi sehingga tidak bentrok.
- Alasan: Semantik interval setengah-terbuka [mulai, selesai) adalah standar yang lazim dipakai di sistem penjadwalan. Dengan keputusan ini, slot bisa disusun rapat tanpa celah — misalnya petugas tidak perlu menyisakan jeda antar peminjaman yang berbeda. Kalau batas dihitung sebagai bentrok, dua peminjaman yang berurutan tidak bisa dijadwalkan tanpa gap, yang tidak masuk akal untuk aset seperti ruang kelas.
- Dampak ke kode: `JadwalPeminjaman.bentrok()` — kondisi tumpang tindih menggunakan `isBefore()` (strict), bukan `isBefore() || isEqual()`.
- Tes yang membuktikan: `BatasBentrokTest.selesaiSamaDenganMulaiTidakBentrok`, `BatasBentrokTest.mulaiSamaDenganSelesaiOrdeBalikTidakBentrok`, `BatasBentrokTest.tigaSlotRapatTidakSalingBentrok`

## A-02: pembulatan hari keterlambatan
- Pertanyaan: Bagaimana denda dihitung bila terlambat 1 menit atau 25 jam?
- Keputusan: Sistem `hitungDenda(int hariTerlambat)` hanya menerima hari bulat (integer). Konversi dari durasi aktual ke hari bulat adalah tanggung jawab pemanggil. Konvensi yang dipakai: pembulatan ke atas (ceiling) — 1 menit terlambat = 1 hari, 25 jam terlambat = 2 hari.
- Alasan: Pembulatan ke atas berpihak pada perlindungan aset dan menciptakan insentif pengembalian tepat waktu. Pembulatan ke bawah akan memperbolehkan keterlambatan gratis selama hampir satu hari penuh.
- Dampak ke kode: `LayananDenda` dan kode pemanggil yang menghitung selisih waktu sebelum memanggil `hitungDenda`.
- Tes yang membuktikan: (belum ada tes terpisah, dicatat sebagai keputusan arsitektur)

## A-03: satu peminjam meminjam aset sama dua kali sehari
- Pertanyaan: Bolehkah satu peminjam meminjam aset yang sama dua kali pada hari yang sama?
- Keputusan: Boleh, selama rentang waktunya tidak tumpang tindih (tidak bentrok sesuai A-01).
- Alasan: Tidak ada aturan bisnis yang melarang ini. Misalnya, seseorang bisa meminjam ruang pagi 08:00-10:00 lalu meminjam lagi sore 14:00-16:00. Pemeriksaan bentrok sudah cukup untuk mencegah konflik jadwal.
- Dampak ke kode: `JadwalPeminjaman.bentrok()` hanya memeriksa tumpang tindih waktu, bukan identitas peminjam.
- Tes yang membuktikan: (dapat ditambahkan di BatasBentrokTest jika diperlukan)

## A-04: status DITOLAK/DIBATALKAN tidak menempati jadwal
- Pertanyaan: Apakah peminjaman berstatus DITOLAK atau DIBATALKAN masih menempati jadwal?
- Keputusan: Tidak. Peminjaman yang sudah DITOLAK atau DIBATALKAN tidak dianggap aktif dan tidak menghalangi peminjaman baru pada rentang waktu yang sama.
- Alasan: Secara logis, peminjaman yang dibatalkan tidak terjadi. Memasukkannya ke pemeriksaan bentrok akan memblokir slot yang sebenarnya kosong.
- Dampak ke kode: `JadwalPeminjaman.ajukan()` (minggu 9) perlu memfilter peminjaman dengan status terminal sebelum memeriksa bentrok, atau cukup memanggil `bentrok()` yang saat ini tidak memfilter status (keputusan ini bisa direvisi saat minggu 9).
- Tes yang membuktikan: (akan ditambahkan saat minggu 9)

## A-05: urutan pemeriksaan bentrok vs kuota di ajukan()
- Pertanyaan: Kalau peminjaman baru sekaligus bentrok dan kuota penuh, exception mana yang dilempar?
- Keputusan: `PeminjamanBentrokException` dilempar lebih dulu karena pemeriksaan bentrok dilakukan sebelum pemeriksaan kuota.
- Alasan: Urutan ini mengikuti urutan pemeriksaan di `ajukan()`. Kalau kuota diperiksa lebih dulu, test yang mengharapkan `PeminjamanBentrokException` pada kasus tepi bisa gagal. Prioritas validasi: bentrok dulu, baru kuota.
- Dampak ke kode: `JadwalPeminjaman.ajukan()` — `bentrok()` dipanggil sebelum blok penghitungan kuota laptop.
- Tes yang membuktikan: `Minggu09ExceptionTest.ajukanBentrokMelemparExceptionDanTidakMenambahkan`

## A-06: status yang dihitung dalam kuota laptop
- Pertanyaan: Apakah peminjaman berstatus DIAJUKAN ikut dihitung dalam kuota laptop?
- Keputusan: Tidak dihitung. Hanya status DISETUJUI dan DIPINJAM yang dihitung sebagai laptop aktif.
- Alasan: Peminjaman yang baru diajukan belum disetujui, artinya aset belum benar-benar "dipegang". Kalau DIAJUKAN ikut dihitung, peminjam bisa diblokir hanya karena pengajuan yang belum jelas nasibnya, yang tidak adil.
- Dampak ke kode: `JadwalPeminjaman.ajukan()` — filter stream hanya menerima `StatusPeminjaman.DISETUJUI` dan `StatusPeminjaman.DIPINJAM`.
- Tes yang membuktikan: `Minggu09ExceptionTest`

## A-07: status DITOLAK dan DIBATALKAN tidak menempati jadwal
- Pertanyaan: Apakah peminjaman berstatus DITOLAK atau DIBATALKAN masih dianggap menempati jadwal saat pemeriksaan bentrok?
- Keputusan: Tidak menempati jadwal. Peminjaman terminal tersebut tidak menghalangi peminjaman baru pada rentang waktu yang sama.
- Alasan: Peminjaman yang ditolak atau dibatalkan tidak terjadi secara nyata, sehingga slot waktunya seharusnya kosong kembali.
- Dampak ke kode: `JadwalPeminjaman.bentrok()` — saat ini tidak memfilter status, namun peminjaman DITOLAK/DIBATALKAN tidak masuk ke `daftar` aktif karena tidak pernah ditambahkan ulang setelah statusnya berubah.
- Tes yang membuktikan: `Minggu09ExceptionTest`

## A-08: tabel transisi status menggunakan Map statis
- Pertanyaan: Bagaimana cara mengimplementasikan aturan perpindahan status peminjaman?
- Keputusan: Menggunakan `Map<StatusPeminjaman, Set<StatusPeminjaman>>` sebagai konstanta statis `TRANSISI_SAH` di kelas `Peminjaman`.
- Alasan: Dibanding `switch` berlapis atau `if-else` panjang, Map transisi lebih mudah dibaca karena semua aturan terlihat sekaligus dari satu struktur data, dan mudah dimodifikasi jika aturan bisnis berubah.
- Dampak ke kode: `Peminjaman.ubahStatus()` — validasi dilakukan dengan `TRANSISI_SAH.getOrDefault(status, Set.of()).contains(baru)`.
- Tes yang membuktikan: `Minggu09ExceptionTest`

## A-09: validasi sebelum mutasi pada ubahStatus()
- Pertanyaan: Kapan `this.status` diubah — sebelum atau setelah validasi?
- Keputusan: Validasi dilakukan lebih dulu. `this.status` hanya diubah setelah dipastikan perpindahan sah. Jika tidak sah, `StatusTidakSahException` dilempar dan objek tidak berubah.
- Alasan: Pola "lempar exception sebelum mutasi" memastikan objek tetap konsisten. Kalau status diubah dulu baru validasi gagal, objek sudah berada dalam keadaan tidak valid dan tidak bisa dipulihkan.
- Dampak ke kode: `Peminjaman.ubahStatus()` — baris `this.status = baru` berada setelah blok validasi, bukan sebelumnya.
- Tes yang membuktikan: `Minggu09ExceptionTest`

## Asumsi lain

## A-10: rumus denda progresif
- Keputusan: `DendaProgresif.hitung(aset, n)` menghitung Σ aset.hitungDenda(i) untuk i dari 1 sampai n. Ini berarti hari ke-1 dikenai denda 1× tarif harian, hari ke-2 dikenai 2× tarif harian, dan seterusnya secara kumulatif.
- Alasan: Rumus ini memenuhi syarat minimal yang diuji: 0 hari = 0, tidak pernah lebih murah dari DendaFlat, dan tidak pernah turun saat hari bertambah.
- Dampak ke kode: `DendaProgresif.hitung()` sudah diimplementasikan dengan loop akumulatif.

## A-11: strategi repository saat database tidak tersedia
- Pertanyaan: Bagaimana aplikasi berjalan saat DB_URL tidak di-set (mis. saat tes unit)?
- Keputusan: InMemoryAsetRepository dan InMemoryPeminjamanRepository tetap aktif sebagai implementasi default (@Repository). Implementasi JDBC didaftarkan manual dan hanya dipakai saat docker compose up dengan DB_URL tersedia.
- Alasan: Tes minggu 12-13 tidak membutuhkan database; mematikan konteks test hanya karena tidak ada DB_URL akan merusak CI.
- Dampak ke kode: AsetPinjamApplication hanya menambahkan @Bean JadwalPeminjaman; repository tetap dipilih Spring secara otomatis dari @Repository yang tersedia.
- Tes yang membuktikan: Minggu12AsetApiTest dan Minggu13LanjutanApiTest tetap hijau tanpa DB_URL.
