package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.dao.JdbcPeminjamanDAO;
import id.ac.upb.asetpinjam.dao.PeminjamanDAO;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.Optional;

/**
 * Implementasi PeminjamanDAO yang mendelegasikan ke JdbcPeminjamanDAO dari modul core.
 * Didaftarkan sebagai Bean manual di AsetPinjamApplication saat DB_URL tersedia.
 */
public class JdbcPeminjamanRepository implements PeminjamanDAO {

    private final JdbcPeminjamanDAO dao;

    public JdbcPeminjamanRepository(JdbcPeminjamanDAO dao) {
        this.dao = dao;
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        dao.simpan(peminjaman);
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        return dao.cariById(id);
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        return dao.perbaruiStatus(id, status);
    }
}
