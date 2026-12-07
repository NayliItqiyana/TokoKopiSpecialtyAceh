package tokokopi;

/** Dilempar ketika jumlah yang diminta melebihi stok yang tersedia. */
public class StokTidakCukupException extends TokoException {

    private static final long serialVersionUID = 1L;

    /**
     * @param namaBarang nama barang yang stoknya kurang
     * @param diminta    jumlah yang diminta
     * @param tersedia   stok yang tersedia
     */
    public StokTidakCukupException(String namaBarang, int diminta, int tersedia) {
        super("Stok '" + namaBarang + "' tidak cukup. Diminta: " + diminta + ", tersedia: " + tersedia + ".");
    }
}
