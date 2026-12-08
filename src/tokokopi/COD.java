package tokokopi;

/** Bayar di tempat (Cash On Delivery) dengan biaya layanan tetap Rp 5.000. */
public class COD extends Pembayaran {

    private static final long BIAYA = 5000;

    public COD() {
        super("COD", "Bayar di Tempat (COD)");
    }

    @Override
    public long hitungBiaya(long subtotal) {
        return BIAYA;
    }

    @Override
    public String getInstruksi() {
        return "Siapkan uang pas sesuai total pembayaran.\n"
                + "Pembayaran dilakukan langsung kepada kurir saat pesanan tiba.";
    }
}
