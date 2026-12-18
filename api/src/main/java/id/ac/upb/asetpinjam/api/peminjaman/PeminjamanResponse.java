package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.LocalDateTime;

/** Bentuk JSON respons peminjaman: id, peminjamId, peminjamNama, asetKode, mulai, selesai, status. */
public record PeminjamanResponse(
        String id,
        String peminjamId,
        String peminjamNama,
        String asetKode,
        LocalDateTime mulai,
        LocalDateTime selesai,
        StatusPeminjaman status) {

    public static PeminjamanResponse dari(Peminjaman p) {
        return new PeminjamanResponse(
                p.getId(),
                p.getPeminjam().id(),
                p.getPeminjam().nama(),
                p.getAset().getKode(),
                p.getMulai(),
                p.getSelesai(),
                p.getStatus());
    }
}
