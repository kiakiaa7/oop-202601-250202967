package id.ac.upb.asetpinjam.model;

import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.Map;

/**
 * Satu pengajuan peminjaman aset oleh seorang peminjam pada rentang waktu tertentu.
 * Konstruktor dan getter DISEDIAKAN dosen. Anda mengerjakan ubahStatus (minggu 9).
 */
public class Peminjaman {

    private final String id;
    private final Peminjam peminjam;
    private final Aset aset;
    private final LocalDateTime mulai;
    private final LocalDateTime selesai;
    private StatusPeminjaman status = StatusPeminjaman.DIAJUKAN;

    public Peminjaman(String id, Peminjam peminjam, Aset aset, LocalDateTime mulai, LocalDateTime selesai) {
        if (id == null || id.isBlank() || peminjam == null || aset == null || mulai == null || selesai == null) {
            throw new IllegalArgumentException("semua data peminjaman wajib diisi");
        }
        if (!selesai.isAfter(mulai)) {
            throw new IllegalArgumentException("waktu selesai harus setelah waktu mulai");
        }
        this.id = id;
        this.peminjam = peminjam;
        this.aset = aset;
        this.mulai = mulai;
        this.selesai = selesai;
    }

    public String getId() {
        return id;
    }

    public Peminjam getPeminjam() {
        return peminjam;
    }

    public Aset getAset() {
        return aset;
    }

    public LocalDateTime getMulai() {
        return mulai;
    }

    public LocalDateTime getSelesai() {
        return selesai;
    }

    public StatusPeminjaman getStatus() {
        return status;
    }

    /** Dipakai DAO saat memuat data dari database. Tidak memvalidasi perpindahan. */
    public void setStatusDariPenyimpanan(StatusPeminjaman status) {
        this.status = status;
    }

    // Peta transisi status yang diizinkan: setiap status memetakan ke set status tujuan yang sah.
    private static final Map<StatusPeminjaman, Set<StatusPeminjaman>> TRANSISI_SAH = Map.of(
            StatusPeminjaman.DIAJUKAN,  Set.of(StatusPeminjaman.DISETUJUI, StatusPeminjaman.DITOLAK),
            StatusPeminjaman.DISETUJUI, Set.of(StatusPeminjaman.DIPINJAM, StatusPeminjaman.DIBATALKAN),
            StatusPeminjaman.DIPINJAM,  Set.of(StatusPeminjaman.DIKEMBALIKAN, StatusPeminjaman.TERLAMBAT),
            StatusPeminjaman.TERLAMBAT, Set.of(StatusPeminjaman.DIKEMBALIKAN),
            StatusPeminjaman.DITOLAK,     Set.of(),
            StatusPeminjaman.DIBATALKAN,  Set.of(),
            StatusPeminjaman.DIKEMBALIKAN, Set.of()
    );

    /**
     * Pindahkan ke status baru hanya jika perpindahan sah menurut docs/aturan-bisnis.md.
     * Jika tidak sah, melempar StatusTidakSahException dan status tidak berubah.
     */
    public void ubahStatus(StatusPeminjaman baru) {
        Set<StatusPeminjaman> tujuanSah = TRANSISI_SAH.getOrDefault(status, Set.of());
        if (!tujuanSah.contains(baru)) {
            throw new StatusTidakSahException(status, baru);
        }
        this.status = baru;
    }
}
