package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.dao.PeminjamanDAO;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** Logika aplikasi peminjaman: ajukan, ubah status, dan cari. */
@Service
public class PeminjamanService {

    private final PeminjamanDAO peminjamanDao;
    private final AsetRepository asetRepository;
    private final JadwalPeminjaman jadwalPeminjaman;

    public PeminjamanService(PeminjamanDAO peminjamanDao, AsetRepository asetRepository, JadwalPeminjaman jadwalPeminjaman) {
        this.peminjamanDao = peminjamanDao;
        this.asetRepository = asetRepository;
        this.jadwalPeminjaman = jadwalPeminjaman;
    }

    /**
     * Buat dan ajukan peminjaman baru.
     * Melempar IllegalArgumentException jika aset tidak ditemukan.
     * Melempar PeminjamanBentrokException atau KuotaHabisException dari jadwalPeminjaman.ajukan().
     */
    public PeminjamanResponse ajukan(PeminjamanRequest req) {
        Aset aset = asetRepository.cariByKode(req.asetKode())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Aset dengan kode " + req.asetKode() + " tidak ditemukan"));

        Peminjam peminjam = new Peminjam(req.peminjamId(), req.peminjamNama());
        String id = UUID.randomUUID().toString();
        Peminjaman peminjaman = new Peminjaman(id, peminjam, aset, req.mulai(), req.selesai());

        jadwalPeminjaman.ajukan(peminjaman);
        peminjamanDao.simpan(peminjaman);
        return PeminjamanResponse.dari(peminjaman);
    }

    /**
     * Ubah status peminjaman yang ada.
     * Melempar IllegalArgumentException jika id tidak ditemukan atau statusBaru tidak valid.
     * Melempar StatusTidakSahException jika perpindahan status tidak diizinkan.
     */
    public PeminjamanResponse ubahStatus(String id, String statusBaru) {
        Peminjaman peminjaman = peminjamanDao.cariById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Peminjaman dengan id " + id + " tidak ditemukan"));

        StatusPeminjaman status;
        try {
            status = StatusPeminjaman.valueOf(statusBaru);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Status tidak valid: " + statusBaru);
        }

        peminjaman.ubahStatus(status);
        peminjamanDao.perbaruiStatus(id, status);
        return PeminjamanResponse.dari(peminjaman);
    }

    /**
     * Cari satu peminjaman berdasarkan id.
     * Melempar IllegalArgumentException jika tidak ditemukan.
     */
    public PeminjamanResponse cari(String id) {
        return peminjamanDao.cariById(id)
                .map(PeminjamanResponse::dari)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Peminjaman dengan id " + id + " tidak ditemukan"));
    }
}
