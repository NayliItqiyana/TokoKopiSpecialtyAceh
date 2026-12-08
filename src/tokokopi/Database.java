package tokokopi;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pusat data aplikasi. Menyimpan daftar barang, akun dan transaksi, serta
 * membaca/menulisnya ke file teks di folder data
 * ({@code barang.txt}, {@code akun.txt}, {@code transaksi.txt}).
 */
public class Database {

    private final Path folder;
    private final ListBarang listBarang = new ListBarang();
    private final Map<String, Akun> daftarAkun = new LinkedHashMap<>();
    private final ArrayList<Transaksi> transaksi = new ArrayList<>();

    /**
     * @param folder folder yang berisi file-file data
     */
    public Database(Path folder) {
        this.folder = folder;
    }

    /**
     * Membaca semua data dari file.
     *
     * @throws TokoException jika file tidak ditemukan atau tidak bisa dibaca
     */
    public void muat() throws TokoException {
        try {
            listBarang.muat(folder.resolve("barang.txt"));
            muatAkun(folder.resolve("akun.txt"));
            muatTransaksi(folder.resolve("transaksi.txt"));
        } catch (IOException e) {
            throw new TokoException("Gagal membaca data dari folder '" + folder.toAbsolutePath()
                    + "': " + e.getMessage(), e);
        }
    }

    private static boolean lewati(String baris) {
        return baris.trim().isEmpty() || baris.startsWith("#");
    }

    private void muatAkun(Path file) throws IOException {
        daftarAkun.clear();
        for (String baris : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (lewati(baris)) {
                continue;
            }
            String[] f = baris.split("\\|", -1);
            if (f.length < 5) {
                System.err.println("Baris akun dilewati: " + baris);
                continue;
            }
            Akun a = "ADMIN".equalsIgnoreCase(f[0].trim())
                    ? new Admin(f[1].trim(), f[2].trim(), f[3], f[4].trim())
                    : new Customer(f[1].trim(), f[2].trim(), f[3], f[4].trim());
            daftarAkun.put(a.getUsername(), a);
        }
    }

    private void muatTransaksi(Path file) throws IOException {
        transaksi.clear();
        if (!Files.exists(file)) {
            return;
        }
        for (String baris : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (lewati(baris)) {
                continue;
            }
            try {
                String[] f = baris.split("\\|", -1);
                Akun a = daftarAkun.get(f[1]);
                if (!(a instanceof Customer)) {
                    continue;
                }
                Customer c = (Customer) a;
                Pembayaran p = Pembayaran.dariId(f[2]);
                Transaksi.Status st = Transaksi.Status.valueOf(f[3]);
                LocalDateTime waktu = LocalDateTime.parse(f[4]);
                LocalDateTime terima = "-".equals(f[5]) ? null : LocalDateTime.parse(f[5]);
                List<ItemKeranjang> isi = new ArrayList<>();
                for (String it : f[6].split(";")) {
                    String[] x = it.split("~");
                    isi.add(new ItemKeranjang(x[0], x[1], Long.parseLong(x[2]), Integer.parseInt(x[3])));
                }
                Transaksi t = new Transaksi(f[0], c, isi, p, waktu, st, terima);
                transaksi.add(t);
                if (st == Transaksi.Status.DITERIMA) {
                    c.tambahInvoice(new Invoice(t));
                }
            } catch (RuntimeException | TokoException e) {
                System.err.println("Baris transaksi dilewati (" + e.getMessage() + "): " + baris);
            }
        }
    }

    /**
     * Menyimpan daftar barang ke barang.txt.
     *
     * @throws TokoException jika gagal menulis file
     */
    public void simpanBarang() throws TokoException {
        try {
            listBarang.simpan(folder.resolve("barang.txt"));
        } catch (IOException e) {
            throw new TokoException("Gagal menyimpan barang.txt: " + e.getMessage(), e);
        }
    }

    private void simpanTransaksi() throws TokoException {
        List<String> baris = new ArrayList<>();
        baris.add("# id|username|pembayaran|status|waktu|waktuDiterima|item(idBarang~nama~harga~jumlah;...)");
        for (Transaksi t : transaksi) {
            List<String> items = new ArrayList<>();
            for (ItemKeranjang i : t.getItem()) {
                items.add(i.getBarangId() + "~" + i.getNama() + "~" + i.getHargaSatuan() + "~" + i.getJumlah());
            }
            baris.add(String.join("|", t.getId(), t.getAkun().getUsername(), t.getPembayaran().getId(),
                    t.getStatus().name(), t.getWaktu().toString(),
                    t.getWaktuDiterima() == null ? "-" : t.getWaktuDiterima().toString(),
                    String.join(";", items)));
        }
        try {
            Files.write(folder.resolve("transaksi.txt"), baris, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new TokoException("Gagal menyimpan transaksi.txt: " + e.getMessage(), e);
        }
    }

    /**
     * Memeriksa username dan password.
     *
     * @param username username yang diketik
     * @param password password yang diketik
     * @return akun yang cocok
     * @throws LoginGagalException jika username tidak ada atau password salah
     */
    public Akun login(String username, String password) throws LoginGagalException {
        Akun a = daftarAkun.get(username == null ? "" : username.trim());
        if (a == null || !a.cekPassword(password)) {
            throw new LoginGagalException();
        }
        return a;
    }

    public ListBarang getListBarang() {
        return listBarang;
    }

    /**
     * @return semua transaksi (tampilan hanya baca, ikut berubah jika ada transaksi baru)
     */
    public List<Transaksi> getTransaksi() {
        return Collections.unmodifiableList(transaksi);
    }

    /**
     * @param c pelanggan
     * @return transaksi milik pelanggan tersebut
     */
    public List<Transaksi> getTransaksiMilik(Customer c) {
        List<Transaksi> hasil = new ArrayList<>();
        for (Transaksi t : transaksi) {
            if (t.getAkun() == c) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    private String idTransaksiBaru() {
        int maks = 0;
        for (Transaksi t : transaksi) {
            try {
                maks = Math.max(maks, Integer.parseInt(t.getId().substring(4)));
            } catch (NumberFormatException | IndexOutOfBoundsException e) {
                // ID tidak berpola TRX-####, abaikan
            }
        }
        return String.format("TRX-%04d", maks + 1);
    }

    /**
     * Mengubah isi keranjang pelanggan menjadi transaksi berstatus MENUNGGU.
     *
     * @param c          pelanggan yang checkout
     * @param pembayaran metode pembayaran yang dipilih
     * @return transaksi baru
     * @throws TokoException jika keranjang kosong, barang sudah dihapus admin, stok kurang,
     *                       atau data gagal disimpan
     */
    public Transaksi checkout(Customer c, Pembayaran pembayaran) throws TokoException {
        Keranjang k = c.getKeranjang();
        if (k.isKosong()) {
            throw new TokoException("Keranjang masih kosong.");
        }
        periksaStok(k.getItems());
        Transaksi t = new Transaksi(idTransaksiBaru(), c, k.getItems(), pembayaran);
        transaksi.add(t);
        k.kosongkan();
        simpanTransaksi();
        return t;
    }

    /**
     * Admin menerima transaksi: stok dikurangi, status menjadi DITERIMA, dan invoice
     * terbit ke riwayat belanja pelanggan.
     *
     * @param t transaksi yang diterima
     * @return invoice yang terbit
     * @throws TokoException jika transaksi sudah diterima, stok kurang, atau data gagal disimpan
     */
    public Invoice terima(Transaksi t) throws TokoException {
        if (t.getStatus() == Transaksi.Status.DITERIMA) {
            throw new TokoException("Transaksi " + t.getId() + " sudah diterima sebelumnya.");
        }
        periksaStok(t.getItem());
        for (ItemKeranjang i : t.getItem()) {
            listBarang.cari(i.getBarangId()).kurangiStok(i.getJumlah());
        }
        t.terima();
        Invoice invoice = new Invoice(t);
        t.getAkun().tambahInvoice(invoice);
        simpanBarang();
        simpanTransaksi();
        return invoice;
    }

    /** Memeriksa semua item masih ada dan stoknya cukup, tanpa mengubah apa pun. */
    private void periksaStok(List<ItemKeranjang> items) throws TokoException {
        for (ItemKeranjang i : items) {
            Barang b = listBarang.cari(i.getBarangId());
            if (i.getJumlah() > b.getStok()) {
                throw new StokTidakCukupException(b.getNama(), i.getJumlah(), b.getStok());
            }
        }
    }
}
