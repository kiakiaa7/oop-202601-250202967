package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import java.util.Optional;

/**
 * Implementasi AsetRepository yang mendelegasikan ke JdbcAsetDAO dari modul core.
 * Didaftarkan sebagai Bean manual di AsetPinjamApplication saat DB_URL tersedia.
 */
public class JdbcAsetRepository implements AsetRepository {

    private final JdbcAsetDAO dao;

    public JdbcAsetRepository(JdbcAsetDAO dao) {
        this.dao = dao;
    }

    @Override
    public void simpan(Aset aset) {
        dao.simpan(aset);
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        return dao.cariByKode(kode);
    }

    @Override
    public List<Aset> semua() {
        return dao.semua();
    }

    @Override
    public boolean hapus(String kode) {
        return dao.hapus(kode);
    }
}
