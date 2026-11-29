# Class Diagram – AsetPinjam

Diagram ini menggambarkan seluruh kelas yang ada di modul `core` dan `api` beserta atribut, method, visibilitas, tipe, relasi, dan multiplicity-nya.

---

## Mermaid Class Diagram

```mermaid
classDiagram
    %% ───────────────────────────────
    %% INTERFACES / CONTRACTS
    %% ───────────────────────────────
    class DapatDipinjam {
        <<interface>>
        +bisaDipinjam() boolean
    }

    class AturanDenda {
        <<interface>>
        +hitung(aset: Aset, hariTerlambat: int) long
    }

    class AsetDAO {
        <<interface>>
        +simpan(aset: Aset) void
        +cariByKode(kode: String) Optional~Aset~
        +semua() List~Aset~
        +perbarui(aset: Aset) void
        +hapus(kode: String) boolean
    }

    class PeminjamanDAO {
        <<interface>>
        +simpan(p: Peminjaman) void
        +cariById(id: String) Optional~Peminjaman~
        +perbaruiStatus(id: String, status: StatusPeminjaman) boolean
    }

    class AsetRepository {
        <<interface>>
        +simpan(aset: Aset) void
        +cariByKode(kode: String) Optional~Aset~
        +semua() List~Aset~
        +hapus(kode: String) boolean
    }

    %% ───────────────────────────────
    %% MODEL – Aset hierarchy
    %% ───────────────────────────────
    class Aset {
        <<abstract>>
        -kode: String
        -nama: String
        -status: StatusAset
        -kondisi: Kondisi
        +Aset(kode: String, nama: String)
        +getKode() String
        +getNama() String
        +getStatus() StatusAset
        +getKondisi() Kondisi
        +setNama(nama: String) void
        +setStatus(status: StatusAset) void
        +setKondisi(kondisi: Kondisi) void
        +bisaDipinjam() boolean
        +getJenis() JenisAset
        +hitungDenda(hariTerlambat: int) long
        #validasiHariTerlambat(hariTerlambat: int) void
    }

    class Ruang {
        -kapasitas: int
        +Ruang(kode: String, nama: String, kapasitas: int)
        +getKapasitas() int
        +getJenis() JenisAset
        +hitungDenda(hariTerlambat: int) long
    }

    class Laptop {
        -spesifikasi: String
        -nomorInventaris: String
        +Laptop(kode: String, nama: String, spesifikasi: String, nomorInventaris: String)
        +getSpesifikasi() String
        +getNomorInventaris() String
        +getJenis() JenisAset
        +hitungDenda(hariTerlambat: int) long
    }

    class AlatLab {
        -laboratorium: String
        -tingkatRisiko: TingkatRisiko
        +AlatLab(kode: String, nama: String, laboratorium: String, tingkatRisiko: TingkatRisiko)
        +getLaboratorium() String
        +getTingkatRisiko() TingkatRisiko
        +getJenis() JenisAset
        +hitungDenda(hariTerlambat: int) long
    }

    %% ───────────────────────────────
    %% MODEL – Peminjaman
    %% ───────────────────────────────
    class Peminjam {
        <<record>>
        +id: String
        +nama: String
    }

    class Peminjaman {
        -id: String
        -peminjam: Peminjam
        -aset: Aset
        -mulai: LocalDateTime
        -selesai: LocalDateTime
        -status: StatusPeminjaman
        +Peminjaman(id, peminjam, aset, mulai, selesai)
        +getId() String
        +getPeminjam() Peminjam
        +getAset() Aset
        +getMulai() LocalDateTime
        +getSelesai() LocalDateTime
        +getStatus() StatusPeminjaman
        +setStatusDariPenyimpanan(status: StatusPeminjaman) void
        +ubahStatus(baru: StatusPeminjaman) void
    }

    %% ───────────────────────────────
    %% ENUMS
    %% ───────────────────────────────
    class StatusAset {
        <<enumeration>>
        TERSEDIA
        DIPINJAM
        RUSAK
    }

    class Kondisi {
        <<enumeration>>
        BAIK
        RUSAK_RINGAN
        RUSAK_BERAT
    }

    class JenisAset {
        <<enumeration>>
        RUANG
        LAPTOP
        ALAT_LAB
    }

    class StatusPeminjaman {
        <<enumeration>>
        DIAJUKAN
        DISETUJUI
        DITOLAK
        DIBATALKAN
        DIPINJAM
        TERLAMBAT
        DIKEMBALIKAN
    }

    class TingkatRisiko {
        <<enumeration>>
        RENDAH
        SEDANG
        TINGGI
    }

    %% ───────────────────────────────
    %% DENDA – Strategy Pattern
    %% ───────────────────────────────
    class DendaFlat {
        +hitung(aset: Aset, hariTerlambat: int) long
    }

    class DendaProgresif {
        +hitung(aset: Aset, hariTerlambat: int) long
    }

    class LayananDenda {
        -aturan: AturanDenda
        +LayananDenda(aturan: AturanDenda)
        +hitung(aset: Aset, hariTerlambat: int) long
    }

    %% ───────────────────────────────
    %% DOMAIN SERVICES
    %% ───────────────────────────────
    class JadwalPeminjaman {
        -daftar: List~Peminjaman~
        -kuotaLaptop: int
        +JadwalPeminjaman(kuotaLaptop: int)
        +tambah(p: Peminjaman) void
        +bentrok(baru: Peminjaman) boolean
        +semuaUrutMulai() List~Peminjaman~
        +perAset() Map~String, List~Peminjaman~~
        +hapus(id: String) boolean
        +ajukan(baru: Peminjaman) void
        #kuotaLaptop() int
        #daftarMutable() List~Peminjaman~
    }

    class KatalogAset {
        -daftar: List~Aset~
        +tambah(aset: Aset) void
        +semua() List~Aset~
        +cari(kata: String) List~Aset~
        +cari(kata: String, jenis: JenisAset) List~Aset~
    }

    class AsetFactory {
        <<utility>>
        +buat(jenis: JenisAset, kode: String, nama: String, atribut: String...) Aset$
    }

    %% ───────────────────────────────
    %% CONFIG
    %% ───────────────────────────────
    class Varian {
        +nim: String
        +nama: String
        +dendaPerHari: int
        +batasDurasiJam: int
        +kuotaLaptop: int
        +aktif() Varian$
    }

    %% ───────────────────────────────
    %% DAO IMPLEMENTATIONS
    %% ───────────────────────────────
    class JdbcAsetDAO {
        -sumberKoneksi: Supplier~Connection~
        +JdbcAsetDAO(sumberKoneksi: Supplier~Connection~)
        +simpan(aset: Aset) void
        +cariByKode(kode: String) Optional~Aset~
        +semua() List~Aset~
        +perbarui(aset: Aset) void
        +hapus(kode: String) boolean
    }

    class JdbcPeminjamanDAO {
        -sumberKoneksi: Supplier~Connection~
        -asetDao: AsetDAO
        +JdbcPeminjamanDAO(sumberKoneksi: Supplier~Connection~, asetDao: AsetDAO)
        +simpan(p: Peminjaman) void
        +cariById(id: String) Optional~Peminjaman~
        +perbaruiStatus(id: String, status: StatusPeminjaman) boolean
    }

    %% ───────────────────────────────
    %% EXCEPTIONS
    %% ───────────────────────────────
    class AsetPinjamException {
        +AsetPinjamException(pesan: String)
        +AsetPinjamException(pesan: String, sebab: Throwable)
    }

    class DataAksesException
    class PeminjamanBentrokException
    class KuotaHabisException
    class StatusTidakSahException
    class AsetSudahAdaException
    class AsetTidakDitemukanException

    %% ───────────────────────────────
    %% API LAYER
    %% ───────────────────────────────
    class AsetRequest {
        <<record>>
        +jenis: JenisAset
        +kode: String
        +nama: String
        +kapasitas: Integer
        +spesifikasi: String
        +nomorInventaris: String
        +laboratorium: String
        +tingkatRisiko: String
    }

    class AsetResponse {
        <<record>>
        +kode: String
        +nama: String
        +jenis: JenisAset
        +status: StatusAset
        +kondisi: Kondisi
        +dari(aset: Aset) AsetResponse$
    }

    class InMemoryAsetRepository {
        -data: Map~String, Aset~
        +simpan(aset: Aset) void
        +cariByKode(kode: String) Optional~Aset~
        +semua() List~Aset~
        +hapus(kode: String) boolean
    }

    class AsetService {
        -repository: AsetRepository
        +AsetService(repository: AsetRepository)
        +buat(permintaan: AsetRequest) AsetResponse
        +cari(kode: String) AsetResponse
        +semua() List~AsetResponse~
        +hapus(kode: String) void
    }

    class AsetController {
        -service: AsetService
        +AsetController(service: AsetService)
        +buat(permintaan: AsetRequest) ResponseEntity~AsetResponse~
        +semua() List~AsetResponse~
        +cari(kode: String) AsetResponse
        +hapus(kode: String) ResponseEntity~Void~
    }

    class KesalahanApi {
        <<record>>
        +status: int
        +pesan: String
        +kesalahan: Map~String, String~
    }

    class GlobalExceptionHandler

    %% ───────────────────────────────
    %% RELASI
    %% ───────────────────────────────

    %% Inheritance – Aset hierarchy
    Aset <|-- Ruang
    Aset <|-- Laptop
    Aset <|-- AlatLab
    DapatDipinjam <|.. Aset

    %% Inheritance – Exception hierarchy
    RuntimeException <|-- AsetPinjamException
    AsetPinjamException <|-- DataAksesException
    AsetPinjamException <|-- PeminjamanBentrokException
    AsetPinjamException <|-- KuotaHabisException
    AsetPinjamException <|-- StatusTidakSahException
    AsetPinjamException <|-- AsetSudahAdaException
    AsetPinjamException <|-- AsetTidakDitemukanException

    %% Strategy Pattern – Denda
    AturanDenda <|.. DendaFlat
    AturanDenda <|.. DendaProgresif
    LayananDenda o-- AturanDenda : menggunakan

    %% DAO implementations
    AsetDAO <|.. JdbcAsetDAO
    PeminjamanDAO <|.. JdbcPeminjamanDAO
    AsetRepository <|.. InMemoryAsetRepository
    JdbcPeminjamanDAO o-- AsetDAO : bergantung pada

    %% Peminjaman compositions
    Peminjaman *-- Peminjam : berisi 1
    Peminjaman *-- Aset : berisi 1
    Peminjaman -- StatusPeminjaman : menggunakan

    %% Aset uses enums
    Aset -- StatusAset : memiliki
    Aset -- Kondisi : memiliki
    AlatLab -- TingkatRisiko : memiliki

    %% Domain service compositions
    JadwalPeminjaman o-- Peminjaman : menyimpan 0..*
    KatalogAset o-- Aset : menyimpan 0..*

    %% Factory and config
    AsetFactory ..> Ruang : membuat
    AsetFactory ..> Laptop : membuat
    AsetFactory ..> AlatLab : membuat
    AsetFactory ..> Varian : membaca

    %% API layer
    AsetController o-- AsetService : menggunakan
    AsetService o-- AsetRepository : menggunakan
    AsetService ..> AsetFactory : memanggil
    AsetResponse ..> Aset : memetakan dari

    %% Denda depends on Aset
    DendaFlat ..> Aset : memanggil hitungDenda
    DendaProgresif ..> Aset : memanggil hitungDenda
```

---

## Ringkasan Paket

| Paket | Isi |
|---|---|
| `model` | `Aset` (abstract), `Ruang`, `Laptop`, `AlatLab`, `Peminjaman`, `Peminjam` (record), semua enum |
| `kontrak` | `DapatDipinjam`, `AturanDenda` (interfaces) |
| `denda` | `DendaFlat`, `DendaProgresif`, `LayananDenda` |
| `jadwal` | `JadwalPeminjaman` |
| `katalog` | `KatalogAset` |
| `factory` | `AsetFactory` |
| `dao` | `AsetDAO`, `PeminjamanDAO`, `JdbcAsetDAO`, `JdbcPeminjamanDAO`, `Koneksi` |
| `exception` | `AsetPinjamException` dan turunannya |
| `config` | `Varian` |
| `api.aset` | `AsetController`, `AsetService`, `AsetRepository`, `InMemoryAsetRepository`, `AsetRequest`, `AsetResponse`, `AsetSudahAdaException`, `AsetTidakDitemukanException` |
| `api.error` | `GlobalExceptionHandler`, `KesalahanApi` |
| `api.laporan` | `LaporanController` |
