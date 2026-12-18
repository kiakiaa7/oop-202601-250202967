package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.StatusAset;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Implementasi AsetDAO berbasis JDBC dengan satu tabel (single-table inheritance).
 * Kolom khusus jenis (kapasitas, spesifikasi, dll.) bernilai NULL untuk jenis lain.
 */
public class JdbcAsetDAO implements AsetDAO {

    private final Supplier<Connection> sumberKoneksi;

    public JdbcAsetDAO(Supplier<Connection> sumberKoneksi) {
        this.sumberKoneksi = sumberKoneksi;
    }

    @Override
    public void simpan(Aset aset) {
        String sql = """
                INSERT INTO aset
                    (kode, nama, jenis, status, kondisi,
                     kapasitas, spesifikasi, nomor_inventaris, laboratorium, tingkat_risiko)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection kon = sumberKoneksi.get();
             PreparedStatement ps = kon.prepareStatement(sql)) {

            ps.setString(1, aset.getKode());
            ps.setString(2, aset.getNama());
            ps.setString(3, aset.getJenis().name());
            ps.setString(4, aset.getStatus().name());
            ps.setString(5, aset.getKondisi().name());
            isiAtributJenis(ps, aset);
            ps.executeUpdate();

        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                throw new DataAksesException("Kode aset sudah ada: " + aset.getKode(), e);
            }
            throw new DataAksesException("Gagal menyimpan aset", e);
        }
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        String sql = "SELECT * FROM aset WHERE kode = ?";
        try (Connection kon = sumberKoneksi.get();
             PreparedStatement ps = kon.prepareStatement(sql)) {

            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(barisMenjadiAset(rs));
                }
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari aset dengan kode: " + kode, e);
        }
    }

    @Override
    public List<Aset> semua() {
        String sql = "SELECT * FROM aset";
        List<Aset> hasil = new ArrayList<>();
        try (Connection kon = sumberKoneksi.get();
             PreparedStatement ps = kon.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                hasil.add(barisMenjadiAset(rs));
            }
            return hasil;

        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengambil semua aset", e);
        }
    }

    @Override
    public void perbarui(Aset aset) {
        String sql = "UPDATE aset SET nama = ?, status = ?, kondisi = ? WHERE kode = ?";
        try (Connection kon = sumberKoneksi.get();
             PreparedStatement ps = kon.prepareStatement(sql)) {

            ps.setString(1, aset.getNama());
            ps.setString(2, aset.getStatus().name());
            ps.setString(3, aset.getKondisi().name());
            ps.setString(4, aset.getKode());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui aset: " + aset.getKode(), e);
        }
    }

    @Override
    public boolean hapus(String kode) {
        String sql = "DELETE FROM aset WHERE kode = ?";
        try (Connection kon = sumberKoneksi.get();
             PreparedStatement ps = kon.prepareStatement(sql)) {

            ps.setString(1, kode);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus aset: " + kode, e);
        }
    }

    // --- helper ---

    /** Mengisi parameter kolom khusus jenis pada PreparedStatement (indeks 6–10). */
    private void isiAtributJenis(PreparedStatement ps, Aset aset) throws SQLException {
        switch (aset.getJenis()) {
            case RUANG -> {
                id.ac.upb.asetpinjam.model.Ruang r = (id.ac.upb.asetpinjam.model.Ruang) aset;
                ps.setInt(6, r.getKapasitas());
                ps.setNull(7, java.sql.Types.VARCHAR);
                ps.setNull(8, java.sql.Types.VARCHAR);
                ps.setNull(9, java.sql.Types.VARCHAR);
                ps.setNull(10, java.sql.Types.VARCHAR);
            }
            case LAPTOP -> {
                id.ac.upb.asetpinjam.model.Laptop l = (id.ac.upb.asetpinjam.model.Laptop) aset;
                ps.setNull(6, java.sql.Types.INTEGER);
                ps.setString(7, l.getSpesifikasi());
                ps.setString(8, l.getNomorInventaris());
                ps.setNull(9, java.sql.Types.VARCHAR);
                ps.setNull(10, java.sql.Types.VARCHAR);
            }
            case ALAT_LAB -> {
                id.ac.upb.asetpinjam.model.AlatLab a = (id.ac.upb.asetpinjam.model.AlatLab) aset;
                ps.setNull(6, java.sql.Types.INTEGER);
                ps.setNull(7, java.sql.Types.VARCHAR);
                ps.setNull(8, java.sql.Types.VARCHAR);
                ps.setString(9, a.getLaboratorium());
                ps.setString(10, a.getTingkatRisiko().name());
            }
        }
    }

    /** Membuat objek Aset dari baris ResultSet menggunakan AsetFactory. */
    private Aset barisMenjadiAset(ResultSet rs) throws SQLException {
        JenisAset jenis  = JenisAset.valueOf(rs.getString("jenis"));
        String kode      = rs.getString("kode");
        String nama      = rs.getString("nama");
        StatusAset status = StatusAset.valueOf(rs.getString("status"));
        Kondisi kondisi  = Kondisi.valueOf(rs.getString("kondisi"));

        String[] atribut = switch (jenis) {
            case RUANG    -> new String[]{ String.valueOf(rs.getInt("kapasitas")) };
            case LAPTOP   -> new String[]{ rs.getString("spesifikasi"), rs.getString("nomor_inventaris") };
            case ALAT_LAB -> new String[]{ rs.getString("laboratorium"), rs.getString("tingkat_risiko") };
        };

        Aset aset = AsetFactory.buat(jenis, kode, nama, atribut);
        aset.setStatus(status);
        aset.setKondisi(kondisi);
        return aset;
    }
}
