package tokokopi;

/**
 * Satu baris isi keranjang atau transaksi: barang, harga saat dipesan, dan jumlah.
 * Harga dan nama disalin saat item dibuat sehingga riwayat tidak berubah
 * walaupun admin mengubah atau menghapus barang di kemudian hari.
 */
public class ItemKeranjang {

    private final String barangId;
    private final String nama;
    private final long hargaSatuan;
    private int jumlah;

    /**
     * @param b      barang yang dipesan
     * @param jumlah jumlah, harus lebih dari 0
     */
    public ItemKeranjang(Barang b, int jumlah) {
        this(b.getId(), b.getNama(), b.getHarga(), jumlah);
    }

    /**
     * @param barangId    ID barang
     * @param nama        nama barang saat dipesan
     * @param hargaSatuan harga satuan saat dipesan
     * @param jumlah      jumlah, harus lebih dari 0
     */
    public ItemKeranjang(String barangId, String nama, long hargaSatuan, int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        this.barangId = barangId;
        this.nama = nama;
        this.hargaSatuan = hargaSatuan;
        this.jumlah = jumlah;
    }

    public String getBarangId() {
        return barangId;
    }

    public String getNama() {
        return nama;
    }

    public long getHargaSatuan() {
        return hargaSatuan;
    }

    public int getJumlah() {
        return jumlah;
    }

    /**
     * @param tambahan jumlah yang ditambahkan
     */
    public void tambahJumlah(int tambahan) {
        jumlah += tambahan;
    }

    /**
     * @return harga satuan dikali jumlah
     */
    public long getSubtotal() {
        return hargaSatuan * jumlah;
    }

    /**
     * @return salinan item ini
     */
    public ItemKeranjang salin() {
        return new ItemKeranjang(barangId, nama, hargaSatuan, jumlah);
    }
}
