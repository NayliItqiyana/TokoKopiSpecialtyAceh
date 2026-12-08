package tokokopi;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Transaksi hasil checkout. Berstatus {@link Status#MENUNGGU} sampai diterima admin,
 * lalu menjadi {@link Status#DITERIMA}.
 */
public class Transaksi implements Cetakable {

    /** Status transaksi. */
    public enum Status {
        MENUNGGU, DITERIMA
    }

    private final String id;
    private final Customer akun;
    private final ArrayList<ItemKeranjang> item = new ArrayList<>();
    private final Pembayaran pembayaran;
    private final LocalDateTime waktu;
    private Status status;
    private LocalDateTime waktuDiterima;

    /**
     * Membuat transaksi baru (status MENUNGGU) dari isi keranjang.
     *
     * @param id         ID transaksi, misalnya TRX-0001
     * @param akun       pelanggan yang checkout
     * @param isi        item yang dibeli (disalin)
     * @param pembayaran metode pembayaran
     */
    public Transaksi(String id, Customer akun, List<ItemKeranjang> isi, Pembayaran pembayaran) {
        this(id, akun, isi, pembayaran, LocalDateTime.now(), Status.MENUNGGU, null);
    }

    /**
     * Membuat transaksi lengkap, dipakai saat membaca data dari file.
     */
    public Transaksi(String id, Customer akun, List<ItemKeranjang> isi, Pembayaran pembayaran,
            LocalDateTime waktu, Status status, LocalDateTime waktuDiterima) {
        this.id = id;
        this.akun = akun;
        for (ItemKeranjang i : isi) {
            this.item.add(i.salin());
        }
        this.pembayaran = pembayaran;
        this.waktu = waktu;
        this.status = status;
        this.waktuDiterima = waktuDiterima;
    }

    public String getId() {
        return id;
    }

    public Customer getAkun() {
        return akun;
    }

    public List<ItemKeranjang> getItem() {
        return Collections.unmodifiableList(item);
    }

    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public Status getStatus() {
        return status;
    }

    public LocalDateTime getWaktuDiterima() {
        return waktuDiterima;
    }

    /**
     * @return total harga barang tanpa biaya layanan
     */
    public long getSubtotal() {
        long total = 0;
        for (ItemKeranjang i : item) {
            total += i.getSubtotal();
        }
        return total;
    }

    /**
     * @return biaya layanan sesuai metode pembayaran
     */
    public long getBiaya() {
        return pembayaran.hitungBiaya(getSubtotal());
    }

    /**
     * @return total yang harus dibayar pelanggan
     */
    public long getTotal() {
        return pembayaran.hitungTotal(getSubtotal());
    }

    /** Menandai transaksi sudah diterima admin. */
    public void terima() {
        this.status = Status.DITERIMA;
        this.waktuDiterima = LocalDateTime.now();
    }

    @Override
    public String cetak() {
        String garis = "-".repeat(46) + "\n";
        StringBuilder sb = new StringBuilder();
        sb.append("Transaksi  : ").append(id).append('\n');
        sb.append("Pelanggan  : ").append(akun.getNama()).append('\n');
        sb.append("Tanggal    : ").append(Format.tanggal(waktu)).append('\n');
        sb.append("Status     : ").append(status).append('\n');
        sb.append("Pembayaran : ").append(pembayaran.getNama()).append('\n');
        sb.append(garis);
        for (ItemKeranjang i : item) {
            sb.append(i.getNama()).append('\n');
            sb.append(Format.baris("   " + i.getJumlah() + " x " + Format.rupiah(i.getHargaSatuan()),
                    Format.rupiah(i.getSubtotal()))).append('\n');
        }
        sb.append(garis);
        sb.append(Format.baris("Subtotal", Format.rupiah(getSubtotal()))).append('\n');
        sb.append(Format.baris("Biaya layanan", Format.rupiah(getBiaya()))).append('\n');
        sb.append(Format.baris("TOTAL", Format.rupiah(getTotal()))).append('\n');
        return sb.toString();
    }
}
