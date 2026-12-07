package tokokopi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Akun pelanggan. Memiliki satu {@link Keranjang} dan daftar {@link Invoice}
 * dari transaksi yang sudah diterima admin (riwayat belanja).
 */
public class Customer extends Akun {

    private final Keranjang keranjang = new Keranjang();
    private final ArrayList<Invoice> invoiceSelesai = new ArrayList<>();

    public Customer(String id, String username, String password, String nama) {
        super(id, username, password, nama);
    }

    public Keranjang getKeranjang() {
        return keranjang;
    }

    /**
     * @return daftar invoice yang sudah selesai (hanya baca)
     */
    public List<Invoice> getInvoiceSelesai() {
        return Collections.unmodifiableList(invoiceSelesai);
    }

    /**
     * Menambahkan invoice ke riwayat belanja. Dipanggil setelah admin menerima transaksi.
     *
     * @param invoice invoice yang baru terbit
     */
    public void tambahInvoice(Invoice invoice) {
        invoiceSelesai.add(invoice);
    }

    @Override
    public String getRole() {
        return "PELANGGAN";
    }
}
