package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static id.ac.upb.asetpinjam.TestSupport.laptop;
import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Peminjam;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tes keputusan batas waktu bentrok (A-01 di docs/asumsi.md).
 *
 * <p>Keputusan: dua peminjaman yang salah satunya selesai tepat saat yang lain mulai
 * (misalnya 09:00-11:00 dan 11:00-13:00) TIDAK dianggap bentrok. Ini mengikuti semantik
 * interval setengah-terbuka [mulai, selesai), sehingga slot jadwal bisa disusun rapat tanpa celah.
 */
class BatasBentrokTest {

    private JadwalPeminjaman jadwal;

    @BeforeEach
    void siapkan() {
        jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
    }

    // ── Tes 1: keputusan utama batas waktu ──────────────────────────────────

    @Test
    void selesaiSamaDenganMulaiTidakBentrok() {
        // Peminjaman pertama selesai jam 11, peminjaman kedua mulai jam 11 — tidak bentrok
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 11, 13);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    // ── Tes 2: kebalikan urutan juga tidak bentrok ───────────────────────────

    @Test
    void mulaiSamaDenganSelesaiOrdeBalikTidakBentrok() {
        // Peminjaman baru selesai jam 9, peminjaman yang ada mulai jam 9 — tidak bentrok
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 13));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 7, 9);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    // ── Tes 3: satu menit setelah batas juga tidak bentrok ──────────────────

    @Test
    void satuMenitSetelahBatasTidakBentrok() {
        // Ada: 09:00-11:00, Baru: 11:01-13:00 — tidak bentrok
        jadwal.tambah(new Peminjaman("1", peminjam("P1"), ruang("R-1"),
                LocalDateTime.of(2026, 3, 2, 9, 0),
                LocalDateTime.of(2026, 3, 2, 11, 0)));
        Peminjaman baru = new Peminjaman("2", peminjam("P2"), ruang("R-1"),
                LocalDateTime.of(2026, 3, 2, 11, 1),
                LocalDateTime.of(2026, 3, 2, 13, 0));
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    // ── Tes 4: satu menit sebelum batas = bentrok ───────────────────────────

    @Test
    void satuMenitSebelumBatasBentrok() {
        // Ada: 09:00-11:00, Baru: 10:59-13:00 — tumpang tindih 1 menit, bentrok
        jadwal.tambah(new Peminjaman("1", peminjam("P1"), ruang("R-1"),
                LocalDateTime.of(2026, 3, 2, 9, 0),
                LocalDateTime.of(2026, 3, 2, 11, 0)));
        Peminjaman baru = new Peminjaman("2", peminjam("P2"), ruang("R-1"),
                LocalDateTime.of(2026, 3, 2, 10, 59),
                LocalDateTime.of(2026, 3, 2, 13, 0));
        assertThat(jadwal.bentrok(baru)).isTrue();
    }

    // ── Tes 5: tiga slot berurutan rapat tidak saling bentrok ────────────────

    @Test
    void tigaSlotRapatTidakSalingBentrok() {
        // 08:00-10:00, 10:00-12:00, 12:00-14:00 pada aset yang sama — tidak ada yang bentrok
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 8, 10));
        jadwal.tambah(pinjam("2", peminjam("P2"), ruang("R-1"), 10, 12));
        Peminjaman baru = pinjam("3", peminjam("P3"), ruang("R-1"), 12, 14);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    // ── Tes 6: peminjaman yang persis sama waktunya = bentrok ────────────────

    @Test
    void waktupersisSamaBentrok() {
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11);
        assertThat(jadwal.bentrok(baru)).isTrue();
    }

    // ── Tes 7: aset berbeda pada waktu yang sama tidak bentrok ──────────────

    @Test
    void asetBerbedaBatasSamaTidakBentrok() {
        // R-1 dan R-2 adalah aset berbeda, meskipun waktunya identik
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-2"), 9, 11);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    // ── Tes 8: laptop dengan batas tepat tidak bentrok ──────────────────────

    @Test
    void laptopBatasTepat_tidakBentrok() {
        // Laptop berbeda dari Ruang — pastikan logika aset-kode berlaku untuk semua jenis
        jadwal.tambah(pinjam("1", peminjam("P1"), laptop("L-01"), 10, 12));
        Peminjaman baru = pinjam("2", peminjam("P2"), laptop("L-01"), 12, 14);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    // ── Tes 9: jadwal kosong selalu tidak bentrok ────────────────────────────

    @Test
    void jadwalKosongTidakBentrokUntukApapun() {
        Peminjaman baru = pinjam("1", peminjam("P1"), ruang("R-1"), 8, 20);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }
}
