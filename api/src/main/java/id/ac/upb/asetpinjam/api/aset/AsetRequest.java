package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.JenisAset;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Badan permintaan untuk membuat aset. Atribut yang dipakai bergantung pada jenis:
 * RUANG: kapasitas; LAPTOP: spesifikasi, nomorInventaris; ALAT_LAB: laboratorium, tingkatRisiko.
 *
 * <p>Validasi Jakarta memastikan kode dan nama tidak kosong, serta jenis tidak null.
 * Validasi atribut per jenis (mis. kapasitas > 0) diserahkan ke AsetFactory (domain rule).
 */
public record AsetRequest(
        @NotNull(message = "jenis tidak boleh null")
        JenisAset jenis,

        @NotBlank(message = "kode tidak boleh kosong")
        String kode,

        @NotBlank(message = "nama tidak boleh kosong")
        String nama,

        Integer kapasitas,
        String spesifikasi,
        String nomorInventaris,
        String laboratorium,
        String tingkatRisiko) {
}
