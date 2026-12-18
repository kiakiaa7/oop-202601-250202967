package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Logika aplikasi di antara controller dan repository.
 * Pembuatan objek aset dilakukan lewat AsetFactory dari modul core.
 */
@Service
public class AsetService {

    private final AsetRepository repository;

    public AsetService(AsetRepository repository) {
        this.repository = repository;
    }

    /** Buat aset dari permintaan lalu simpan. Kode yang sudah ada melempar AsetSudahAdaException. */
    public AsetResponse buat(AsetRequest permintaan) {
        if (repository.cariByKode(permintaan.kode()).isPresent()) {
            throw new AsetSudahAdaException(permintaan.kode());
        }

        String[] atribut = atributDari(permintaan);
        Aset aset = AsetFactory.buat(permintaan.jenis(), permintaan.kode(), permintaan.nama(), atribut);
        repository.simpan(aset);
        return AsetResponse.dari(aset);
    }

    /** Ambil satu aset. Tidak ketemu melempar AsetTidakDitemukanException. */
    public AsetResponse cari(String kode) {
        return repository.cariByKode(kode)
                .map(AsetResponse::dari)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
    }

    /** Kembalikan semua aset. */
    public List<AsetResponse> semua() {
        return repository.semua().stream()
                .map(AsetResponse::dari)
                .toList();
    }

    /** Hapus aset. Tidak ketemu melempar AsetTidakDitemukanException. */
    public void hapus(String kode) {
        if (!repository.hapus(kode)) {
            throw new AsetTidakDitemukanException(kode);
        }
    }

    // --- helper ---

    /**
     * Petakan field AsetRequest ke array atribut yang dipakai AsetFactory.
     * Field null pada jenis lain diabaikan; hanya atribut relevan yang diteruskan.
     */
    private String[] atributDari(AsetRequest r) {
        return switch (r.jenis()) {
            case RUANG    -> new String[]{ String.valueOf(r.kapasitas()) };
            case LAPTOP   -> new String[]{ r.spesifikasi(), r.nomorInventaris() };
            case ALAT_LAB -> new String[]{ r.laboratorium(), r.tingkatRisiko() };
        };
    }
}
