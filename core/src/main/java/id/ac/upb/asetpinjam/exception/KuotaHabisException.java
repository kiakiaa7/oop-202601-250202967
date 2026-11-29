package id.ac.upb.asetpinjam.exception;

/** Minggu 9: kuota laptop peminjam sudah habis. Pesan menyebut id peminjam dan angka kuota. */
public class KuotaHabisException extends AsetPinjamException {

    public KuotaHabisException(String idPeminjam, int kuota) {
        super("Peminjam " + idPeminjam + " sudah mencapai kuota maksimal " + kuota + " laptop aktif");
    }
}
