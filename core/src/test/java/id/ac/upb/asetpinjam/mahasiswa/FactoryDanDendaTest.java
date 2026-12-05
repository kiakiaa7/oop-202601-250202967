package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import org.junit.jupiter.api.Test;

/**
 * Tes tambahan untuk AsetFactory (pola Factory) dan LayananDenda (pola Strategy).
 *
 * <p>Tes ini melengkapi BatasBentrokTest untuk memastikan total @Test di folder
 * mahasiswa/ mencukupi persyaratan minimal minggu 10.
 */
class FactoryDanDendaTest {

    // ── Factory: hasil yang dikembalikan ────────────────────────────────────

    @Test
    void factoryRuangMenyimpanKapasitasYangBenar() {
        Ruang r = (Ruang) AsetFactory.buat(JenisAset.RUANG, "R-99", "Aula Besar", "150");
        assertThat(r.getKapasitas()).isEqualTo(150);
    }

    @Test
    void factoryLaptopMenyimpanSpesifikasiDanInventaris() {
        Laptop l = (Laptop) AsetFactory.buat(JenisAset.LAPTOP, "L-99", "MacBook", "M2/16GB", "INV-999");
        assertThat(l.getSpesifikasi()).isEqualTo("M2/16GB");
        assertThat(l.getNomorInventaris()).isEqualTo("INV-999");
    }

    @Test
    void factoryAlatLabMenyimpanLaboratoriumDanRisiko() {
        AlatLab a = (AlatLab) AsetFactory.buat(JenisAset.ALAT_LAB, "T-99", "Osiloskop", "Lab Elektronika", "SEDANG");
        assertThat(a.getLaboratorium()).isEqualTo("Lab Elektronika");
        assertThat(a.getTingkatRisiko()).isEqualTo(TingkatRisiko.SEDANG);
    }

    @Test
    void factoryRuangKapasitasNolDitolak() {
        // Kapasitas 0 tidak valid — Ruang menolaknya
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Ruang", "0"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryAlatLabTingkatRisikoTidakDikenalDitolak() {
        // "SANGAT_TINGGI" bukan nilai enum TingkatRisiko yang valid
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab", "SANGAT_TINGGI"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ── LayananDenda: pola Strategy ─────────────────────────────────────────

    @Test
    void layananDendaFlatMenghasilkanNilaiSamaDenganAset() {
        Aset aset = new Ruang("R-1", "Aula", 50);
        LayananDenda layanan = new LayananDenda(new DendaFlat());
        // DendaFlat harus menghasilkan nilai yang sama dengan hitungDenda langsung
        assertThat(layanan.hitung(aset, 5)).isEqualTo(aset.hitungDenda(5));
    }

    @Test
    void layananDendaProgresifLebihMahalDariFlat() {
        Aset aset = new Laptop("L-1", "Laptop", "i5/8GB", "INV-1");
        LayananDenda flat = new LayananDenda(new DendaFlat());
        LayananDenda progresif = new LayananDenda(new DendaProgresif());
        // Progresif harus selalu >= flat untuk hari > 1
        assertThat(progresif.hitung(aset, 10)).isGreaterThan(flat.hitung(aset, 10));
    }

    @Test
    void layananDendaNolHariTidakKenaDenda() {
        Aset aset = new Ruang("R-1", "Ruang", 30);
        LayananDenda layanan = new LayananDenda(new DendaProgresif());
        assertThat(layanan.hitung(aset, 0)).isEqualTo(0L);
    }
}
