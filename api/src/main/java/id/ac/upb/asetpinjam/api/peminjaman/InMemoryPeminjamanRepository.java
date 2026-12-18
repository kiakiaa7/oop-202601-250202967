package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.dao.PeminjamanDAO;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

/** Penyimpanan peminjaman di memori untuk konteks tanpa database (tes dan development). */
@Repository
public class InMemoryPeminjamanRepository implements PeminjamanDAO {

    private final Map<String, Peminjaman> data = new ConcurrentHashMap<>();

    @Override
    public void simpan(Peminjaman peminjaman) {
        data.put(peminjaman.getId(), peminjaman);
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        Peminjaman peminjaman = data.get(id);
        if (peminjaman == null) {
            return false;
        }
        peminjaman.setStatusDariPenyimpanan(status);
        return true;
    }
}
