package tokokopi;

import java.util.List;

/**
 * Kelas abstrak metode pembayaran. Diturunkan menjadi {@link QRIS}, {@link Bank} dan {@link COD}.
 * Setiap metode punya biaya layanan dan instruksi pembayaran sendiri (<b>polymorphism</b>).
 */
public abstract class Pembayaran {

    private final String id;
    private final String nama;

    /**
     * @param id   kode metode, dipakai di file transaksi
     * @param nama nama yang ditampilkan di GUI
     */
    protected Pembayaran(String id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    /**
     * @param subtotal total harga barang
     * @return biaya layanan metode ini
     */
    public abstract long hitungBiaya(long subtotal);

    /**
     * @return petunjuk cara membayar
     */
    public abstract String getInstruksi();

    /**
     * @param subtotal total harga barang
     * @return subtotal ditambah biaya layanan
     */
    public final long hitungTotal(long subtotal) {
        return subtotal + hitungBiaya(subtotal);
    }

    /**
     * @return semua metode pembayaran yang tersedia
     */
    public static List<Pembayaran> semua() {
        return List.of(new QRIS(), new Bank(), new COD());
    }

    /**
     * Mencari metode pembayaran berdasarkan kode.
     *
     * @param id kode metode
     * @return metode yang cocok
     * @throws TokoException jika kode tidak dikenal
     */
    public static Pembayaran dariId(String id) throws TokoException {
        for (Pembayaran p : semua()) {
            if (p.getId().equalsIgnoreCase(id)) {
                return p;
            }
        }
        throw new TokoException("Metode pembayaran tidak dikenal: " + id);
    }

    @Override
    public String toString() {
        return nama;
    }
}
