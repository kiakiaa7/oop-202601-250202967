package id.ac.upb.asetpinjam.jadwal;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Jadwal peminjaman di memori.
 *
 * <p>Minggu 7: bentrok, semuaUrutMulai, perAset, hapus. Minggu 9: ajukan (melempar exception).
 * tambah() DISEDIAKAN dan sengaja TIDAK memeriksa apa pun.
 */
public class JadwalPeminjaman {

    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    /** Menambah apa adanya tanpa pemeriksaan. */
    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    /**
     * Mengembalikan true jika {@code baru} bentrok dengan peminjaman yang sudah ada untuk ASET YANG SAMA.
     *
     * <p>Dua rentang [a.mulai, a.selesai) dan [b.mulai, b.selesai) dianggap bentrok jika
     * a.mulai < b.selesai DAN b.mulai < a.selesai (strict less-than di kedua sisi).
     * Artinya: jika selesai satu peminjaman tepat sama dengan mulai peminjaman lain,
     * keduanya TIDAK bentrok — keputusan ini dicatat di docs/asumsi.md (A-01).
     */
    public boolean bentrok(Peminjaman baru) {
        for (Peminjaman ada : daftar) {
            if (!ada.getAset().getKode().equals(baru.getAset().getKode())) {
                continue;
            }
            // Dua interval [a, b) dan [c, d) tumpang tindih jika a < d DAN c < b
            boolean tumpangTindih = ada.getMulai().isBefore(baru.getSelesai())
                    && baru.getMulai().isBefore(ada.getSelesai());
            if (tumpangTindih) {
                return true;
            }
        }
        return false;
    }

    /** Mengembalikan semua peminjaman, diurutkan menaik menurut waktu mulai. */
    public List<Peminjaman> semuaUrutMulai() {
        return daftar.stream()
                .sorted(Comparator.comparing(Peminjaman::getMulai))
                .collect(Collectors.toList());
    }

    /** Mengembalikan peminjaman yang dikelompokkan menurut kode aset. */
    public Map<String, List<Peminjaman>> perAset() {
        return daftar.stream()
                .collect(Collectors.groupingBy(p -> p.getAset().getKode()));
    }

    /** Menghapus peminjaman berdasarkan id. Mengembalikan true jika ada yang terhapus. */
    public boolean hapus(String id) {
        return daftar.removeIf(p -> p.getId().equals(id));
    }

    /**
     * Periksa lalu tambahkan peminjaman baru ke jadwal.
     *
     * <p>Melempar {@link PeminjamanBentrokException} jika waktu bertabrakan dengan peminjaman
     * yang sudah ada untuk aset yang sama. Melempar {@link KuotaHabisException} jika aset
     * bertipe LAPTOP dan peminjam yang sama sudah memiliki {@link #kuotaLaptop()} laptop
     * dengan status DISETUJUI atau DIPINJAM.
     *
     * <p>Status DIAJUKAN tidak dihitung dalam kuota (keputusan A-04 di docs/asumsi.md).
     * Peminjaman DITOLAK atau DIBATALKAN tidak menempati jadwal untuk pemeriksaan bentrok.
     */
    public void ajukan(Peminjaman baru) {
        if (bentrok(baru)) {
            throw new PeminjamanBentrokException(baru.getAset().getKode());
        }

        if (baru.getAset().getJenis() == JenisAset.LAPTOP) {
            long laptopAktif = daftar.stream()
                    .filter(p -> p.getPeminjam().id().equals(baru.getPeminjam().id()))
                    .filter(p -> p.getAset().getJenis() == JenisAset.LAPTOP)
                    .filter(p -> p.getStatus() == StatusPeminjaman.DISETUJUI
                              || p.getStatus() == StatusPeminjaman.DIPINJAM)
                    .count();
            if (laptopAktif >= kuotaLaptop) {
                throw new KuotaHabisException(baru.getPeminjam().id(), kuotaLaptop);
            }
        }

        tambah(baru);
    }
}
