package tokokopi;

/**
 * Invoice yang terbit otomatis ketika admin menerima sebuah {@link Transaksi}.
 * Disimpan di {@link Customer#getInvoiceSelesai()} sebagai riwayat belanja.
 */
public class Invoice implements Cetakable {

    private final Transaksi transaksi;
    private final Pembayaran pembayaran;

    /**
     * @param transaksi transaksi yang sudah diterima
     */
    public Invoice(Transaksi transaksi) {
        this.transaksi = transaksi;
        this.pembayaran = transaksi.getPembayaran();
    }

    public Transaksi getTransaksi() {
        return transaksi;
    }

    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    /**
     * @return nomor invoice, misalnya INV-0001 untuk TRX-0001
     */
    public String getNomor() {
        return "INV-" + transaksi.getId().replace("TRX-", "");
    }

    @Override
    public String cetak() {
        String garis = "=".repeat(46) + "\n";
        StringBuilder sb = new StringBuilder();
        sb.append(garis);
        sb.append("       TOKO KOPI SPECIALTY ACEH\n");
        sb.append("       Kopi Gayo & Ulee Kareng\n");
        sb.append(garis);
        sb.append("INVOICE    : ").append(getNomor()).append('\n');
        sb.append("Diterima   : ").append(Format.tanggal(transaksi.getWaktuDiterima())).append('\n');
        sb.append(transaksi.cetak());
        sb.append(garis);
        sb.append("   Terima kasih sudah belanja kopi Aceh!\n");
        sb.append(garis);
        return sb.toString();
    }

    @Override
    public String toString() {
        return getNomor();
    }
}
