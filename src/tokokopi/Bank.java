package tokokopi;

/** Pembayaran lewat transfer bank dengan biaya layanan tetap Rp 2.500. */
public class Bank extends Pembayaran {

    private static final long BIAYA = 2500;

    public Bank() {
        super("BANK", "Transfer Bank");
    }

    @Override
    public long hitungBiaya(long subtotal) {
        return BIAYA;
    }

    @Override
    public String getInstruksi() {
        return "Transfer ke rekening Bank Aceh Syariah 000-000-0000\n"
                + "a.n. Toko Kopi Specialty Aceh (nomor contoh, ganti dengan rekening asli).";
    }
}
