package tokokopi;

/**
 * Exception dasar untuk semua kesalahan yang berkaitan dengan aturan toko
 * (login gagal, stok kurang, barang tidak ditemukan, gagal membaca/menulis data).
 */
public class TokoException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * @param pesan penjelasan kesalahan yang akan ditampilkan ke pengguna
     */
    public TokoException(String pesan) {
        super(pesan);
    }

    /**
     * @param pesan penjelasan kesalahan
     * @param sebab exception asli penyebab kesalahan
     */
    public TokoException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}
