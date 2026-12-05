package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

/** Minggu 10: pola Factory. Satu pintu untuk membuat aset dari jenisnya. */
public final class AsetFactory {

    private AsetFactory() {
    }

    /**
     * Buat aset sesuai jenis. Urutan atribut:
     * RUANG    : [kapasitas]
     * LAPTOP   : [spesifikasi, nomorInventaris]
     * ALAT_LAB : [laboratorium, tingkatRisiko (nama enum TingkatRisiko)]
     * Jumlah atribut salah, angka tidak valid, atau jenis null: IllegalArgumentException.
     */
    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis aset tidak boleh null");
        }
        switch (jenis) {
            case RUANG: {
                if (atribut.length != 1) {
                    throw new IllegalArgumentException(
                            "RUANG membutuhkan tepat 1 atribut (kapasitas), diberikan: " + atribut.length);
                }
                int kapasitas;
                try {
                    kapasitas = Integer.parseInt(atribut[0]);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Kapasitas harus berupa angka bulat: " + atribut[0], e);
                }
                return new Ruang(kode, nama, kapasitas);
            }
            case LAPTOP: {
                if (atribut.length != 2) {
                    throw new IllegalArgumentException(
                            "LAPTOP membutuhkan tepat 2 atribut (spesifikasi, nomorInventaris), diberikan: " + atribut.length);
                }
                return new Laptop(kode, nama, atribut[0], atribut[1]);
            }
            case ALAT_LAB: {
                if (atribut.length != 2) {
                    throw new IllegalArgumentException(
                            "ALAT_LAB membutuhkan tepat 2 atribut (laboratorium, tingkatRisiko), diberikan: " + atribut.length);
                }
                TingkatRisiko risiko;
                try {
                    risiko = TingkatRisiko.valueOf(atribut[1]);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("TingkatRisiko tidak valid: " + atribut[1], e);
                }
                return new AlatLab(kode, nama, atribut[0], risiko);
            }
            default:
                throw new IllegalArgumentException("Jenis aset tidak dikenal: " + jenis);
        }
    }
}
