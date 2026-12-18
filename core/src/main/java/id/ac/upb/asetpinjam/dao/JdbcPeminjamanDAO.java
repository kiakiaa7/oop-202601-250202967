package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Implementasi PeminjamanDAO berbasis JDBC.
 * Peminjam disimpan/dimuat dari tabel peminjam via query terpisah (upsert saat simpan).
 * Aset dimuat lewat AsetDAO yang diberikan saat konstruksi.
 */
public class JdbcPeminjamanDAO implements PeminjamanDAO {

    private final Supplier<Connection> sumberKoneksi;
    private final AsetDAO asetDao;

    public JdbcPeminjamanDAO(Supplier<Connection> sumberKoneksi, AsetDAO asetDao) {
        this.sumberKoneksi = sumberKoneksi;
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        String sqlUpsertPeminjam = """
                INSERT INTO peminjam (id, nama)
                VALUES (?, ?)
                ON CONFLICT (id) DO NOTHING
                """;
        String sqlPeminjaman = """
                INSERT INTO peminjaman (id, peminjam_id, aset_kode, mulai, selesai, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection kon = sumberKoneksi.get()) {
            // Pastikan peminjam ada di tabel peminjam sebelum insert peminjaman (FK).
            try (PreparedStatement ps = kon.prepareStatement(sqlUpsertPeminjam)) {
                ps.setString(1, peminjaman.getPeminjam().id());
                ps.setString(2, peminjaman.getPeminjam().nama());
                ps.executeUpdate();
            }

            try (PreparedStatement ps = kon.prepareStatement(sqlPeminjaman)) {
                ps.setString(1, peminjaman.getId());
                ps.setString(2, peminjaman.getPeminjam().id());
                ps.setString(3, peminjaman.getAset().getKode());
                ps.setTimestamp(4, Timestamp.valueOf(peminjaman.getMulai()));
                ps.setTimestamp(5, Timestamp.valueOf(peminjaman.getSelesai()));
                ps.setString(6, peminjaman.getStatus().name());
                ps.executeUpdate();
            }

        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                throw new DataAksesException("ID peminjaman sudah ada: " + peminjaman.getId(), e);
            }
            throw new DataAksesException("Gagal menyimpan peminjaman", e);
        }
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        String sql = """
                SELECT p.id, p.mulai, p.selesai, p.status,
                       pm.id AS peminjam_id, pm.nama AS peminjam_nama,
                       p.aset_kode
                FROM peminjaman p
                JOIN peminjam pm ON pm.id = p.peminjam_id
                WHERE p.id = ?
                """;
        try (Connection kon = sumberKoneksi.get();
             PreparedStatement ps = kon.prepareStatement(sql)) {

            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }

                Peminjam peminjam = new Peminjam(
                        rs.getString("peminjam_id"),
                        rs.getString("peminjam_nama")
                );
                String asetKode = rs.getString("aset_kode");
                Aset aset = asetDao.cariByKode(asetKode)
                        .orElseThrow(() -> new DataAksesException(
                                "Aset tidak ditemukan: " + asetKode, null));

                Peminjaman hasil = new Peminjaman(
                        rs.getString("id"),
                        peminjam,
                        aset,
                        rs.getTimestamp("mulai").toLocalDateTime(),
                        rs.getTimestamp("selesai").toLocalDateTime()
                );
                hasil.setStatusDariPenyimpanan(StatusPeminjaman.valueOf(rs.getString("status")));
                return Optional.of(hasil);
            }

        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjaman dengan id: " + id, e);
        }
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        String sql = "UPDATE peminjaman SET status = ? WHERE id = ?";
        try (Connection kon = sumberKoneksi.get();
             PreparedStatement ps = kon.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setString(2, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui status peminjaman: " + id, e);
        }
    }
}
