package id.ac.upb.asetpinjam.api.peminjaman;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * Badan permintaan untuk membuat peminjaman baru.
 * peminjamId dan asetKode wajib diisi; mulai dan selesai tidak boleh null.
 */
public record PeminjamanRequest(
        @NotBlank(message = "peminjamId tidak boleh kosong")
        String peminjamId,

        @NotBlank(message = "peminjamNama tidak boleh kosong")
        String peminjamNama,

        @NotBlank(message = "asetKode tidak boleh kosong")
        String asetKode,

        @NotNull(message = "mulai tidak boleh null")
        LocalDateTime mulai,

        @NotNull(message = "selesai tidak boleh null")
        LocalDateTime selesai) {
}
