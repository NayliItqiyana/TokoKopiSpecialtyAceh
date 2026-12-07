package tokokopi;

/** Dilempar ketika barang dengan ID tertentu tidak ada di daftar barang. */
public class BarangTidakDitemukanException extends TokoException {

    private static final long serialVersionUID = 1L;

    /**
     * @param id ID barang yang dicari
     */
    public BarangTidakDitemukanException(String id) {
        super("Barang dengan ID '" + id + "' tidak ditemukan.");
    }
}
