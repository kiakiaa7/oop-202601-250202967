# Sequence Diagram – Pengajuan Peminjaman

Diagram ini menggambarkan alur pengajuan peminjaman aset dari dua skenario: **sukses** dan **bentrok jadwal**.

---

## Skenario 1: Pengajuan Sukses

Peminjam mengajukan peminjaman aset yang tersedia dan waktunya tidak bertabrakan dengan peminjaman lain.

```mermaid
sequenceDiagram
    actor Peminjam
    participant JadwalPeminjaman
    participant Peminjaman
    participant Aset

    Peminjam->>+JadwalPeminjaman: ajukan(baru: Peminjaman)
    JadwalPeminjaman->>+JadwalPeminjaman: bentrok(baru)

    loop untuk setiap peminjaman di daftar
        JadwalPeminjaman->>Peminjaman: getAset().getKode()
        JadwalPeminjaman->>Peminjaman: getMulai(), getSelesai()
    end

    JadwalPeminjaman-->>JadwalPeminjaman: return false (tidak ada bentrok)

    alt Aset adalah LAPTOP
        JadwalPeminjaman->>Peminjaman: getPeminjam().id()
        JadwalPeminjaman->>Peminjaman: getStatus()
        Note right of JadwalPeminjaman: Hitung laptop aktif peminjam yang sama<br/>(status DISETUJUI atau DIPINJAM)
        JadwalPeminjaman-->>JadwalPeminjaman: jumlah < kuotaLaptop → aman
    end

    JadwalPeminjaman->>JadwalPeminjaman: tambah(baru)
    JadwalPeminjaman-->>-Peminjam: (berhasil, tidak ada exception)
```

---

## Skenario 2: Pengajuan Bentrok (fragmen `alt`)

Peminjam mengajukan peminjaman aset yang sama, pada rentang waktu yang tumpang tindih dengan peminjaman yang sudah ada.

```mermaid
sequenceDiagram
    actor Peminjam
    participant JadwalPeminjaman
    participant Peminjaman
    participant PeminjamanBentrokException

    Peminjam->>+JadwalPeminjaman: ajukan(baru: Peminjaman)
    JadwalPeminjaman->>+JadwalPeminjaman: bentrok(baru)

    loop untuk setiap peminjaman di daftar
        JadwalPeminjaman->>Peminjaman: getAset().getKode()
        JadwalPeminjaman->>Peminjaman: getMulai(), getSelesai()

        alt kode sama DAN waktu tumpang tindih
            JadwalPeminjaman-->>JadwalPeminjaman: return true
        else kode berbeda atau waktu tidak tumpang tindih
            JadwalPeminjaman-->>JadwalPeminjaman: lanjut iterasi
        end
    end

    JadwalPeminjaman-->>-JadwalPeminjaman: return true (ada bentrok)

    JadwalPeminjaman->>PeminjamanBentrokException: new PeminjamanBentrokException(pesan)
    JadwalPeminjaman-->>-Peminjam: throws PeminjamanBentrokException
```

---

## Skenario 3: Pengajuan Kuota Laptop Habis

Peminjam sudah memegang sejumlah laptop sesuai kuota dan mencoba meminjam laptop lagi.

```mermaid
sequenceDiagram
    actor Peminjam
    participant JadwalPeminjaman
    participant Peminjaman
    participant KuotaHabisException

    Peminjam->>+JadwalPeminjaman: ajukan(baru: Peminjaman) [aset=Laptop]
    JadwalPeminjaman->>JadwalPeminjaman: bentrok(baru) → false (tidak bentrok)

    JadwalPeminjaman->>JadwalPeminjaman: hitung laptop aktif peminjam yang sama
    loop untuk setiap peminjaman di daftar
        JadwalPeminjaman->>Peminjaman: getPeminjam().id()
        JadwalPeminjaman->>Peminjaman: getAset().getJenis()
        JadwalPeminjaman->>Peminjaman: getStatus()
        Note right of JadwalPeminjaman: Status DISETUJUI atau DIPINJAM dihitung
    end

    alt jumlah >= kuotaLaptop
        JadwalPeminjaman->>KuotaHabisException: new KuotaHabisException(pesan)
        JadwalPeminjaman-->>-Peminjam: throws KuotaHabisException
    end
```

---

## Catatan Desain

- `JadwalPeminjaman.ajukan()` memanggil `bentrok()` terlebih dahulu sebelum memeriksa kuota.
- Pemeriksaan kuota hanya berlaku untuk aset bertipe `JenisAset.LAPTOP`.
- Dua peminjaman dianggap **tidak bentrok** jika salah satu berakhir tepat saat yang lain dimulai (`selesai == mulai` adalah batas tidak-bentrok, sesuai `docs/asumsi.md`).
- Jika lolos semua pemeriksaan, `tambah(baru)` dipanggil untuk memasukkan ke daftar tanpa pemeriksaan tambahan.
