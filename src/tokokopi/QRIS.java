package tokokopi;

/** Pembayaran lewat QRIS, tanpa biaya layanan. */
public class QRIS extends Pembayaran {

    public QRIS() {
        super("QRIS", "QRIS");
    }

    @Override
    public long hitungBiaya(long subtotal) {
        return 0;
    }

    @Override
    public String getInstruksi() {
        return "Scan kode QRIS toko melalui aplikasi e-wallet atau mobile banking,\n"
                + "lalu masukkan nominal sesuai total pembayaran.";
    }
}
