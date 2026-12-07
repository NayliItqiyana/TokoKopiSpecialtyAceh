package tokokopi;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Jendela untuk pelanggan: melihat katalog, mengisi keranjang, checkout dengan metode pembayaran,
 * memantau status pesanan dan melihat riwayat belanja (invoice).
 */
public class CustomerDriver extends Driver {

    private final Database db;
    private final Customer akun;
    private final ListBarang barang;

    // Tab Katalog
    private final DefaultTableModel modelKatalog = modelTabel("ID", "Nama", "Kategori", "Detail", "Harga", "Stok");
    private final List<Barang> barisKatalog = new ArrayList<>();
    private final JTextField txtCari = new JTextField(22);
    private final JSpinner spJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private JTable tabelKatalog;

    // Tab Keranjang
    private final DefaultTableModel modelKeranjang = modelTabel("Barang", "Harga", "Jumlah", "Subtotal");
    private final JComboBox<Pembayaran> cmbBayar = new JComboBox<>(Pembayaran.semua().toArray(new Pembayaran[0]));
    private final JLabel lblSubtotal = new JLabel();
    private final JLabel lblBiaya = new JLabel();
    private final JLabel lblTotal = new JLabel();
    private JTable tabelKeranjang;

    // Tab Pesanan Saya
    private final DefaultTableModel modelPesanan = modelTabel("ID", "Tanggal", "Pembayaran", "Total", "Status");
    private final List<Transaksi> barisPesanan = new ArrayList<>();
    private final JTextArea areaPesanan = buatAreaStruk();
    private JTable tabelPesanan;

    // Tab Riwayat Belanja
    private final DefaultTableModel modelRiwayat = modelTabel("No. Invoice", "Tanggal Diterima", "Total");
    private final List<Invoice> barisRiwayat = new ArrayList<>();
    private final JTextArea areaRiwayat = buatAreaStruk();
    private JTable tabelRiwayat;

    /**
     * @param db       pusat data aplikasi
     * @param akun     pelanggan yang login
     * @param onLogout aksi saat logout
     */
    public CustomerDriver(Database db, Customer akun, Runnable onLogout) {
        super(onLogout);
        this.db = db;
        this.akun = akun;
        this.barang = db.getListBarang();
    }

    @Override
    public Akun getAkun() {
        return akun;
    }

    @Override
    protected String getJudul() {
        return "Toko Kopi Specialty Aceh - Pelanggan";
    }

    @Override
    protected JComponent buatKonten() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Katalog", buatTabKatalog());
        tabs.addTab("Keranjang", buatTabKeranjang());
        tabs.addTab("Pesanan Saya", buatTabPesanan());
        tabs.addTab("Riwayat Belanja", buatTabRiwayat());
        tabs.addChangeListener(e -> segarkan());
        segarkan();
        return tabs;
    }

    private void segarkan() {
        muatKatalog();
        muatKeranjang();
        muatPesanan();
        muatRiwayat();
    }

    private static JTable buatTabel(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(24);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    // ---------------------------------------------------------------- Katalog

    private JComponent buatTabKatalog() {
        tabelKatalog = buatTabel(modelKatalog);
        txtCari.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                muatKatalog();
            }
        });
        JButton btnTambah = Tema.tombol("Tambah ke Keranjang");
        btnTambah.addActionListener(e -> tambahKeKeranjang());

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(new JLabel("Cari barang:"));
        atas.add(txtCari);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(new JLabel("Jumlah:"));
        bawah.add(spJumlah);
        bawah.add(btnTambah);

        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        p.add(atas, BorderLayout.NORTH);
        p.add(new JScrollPane(tabelKatalog), BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    private void muatKatalog() {
        modelKatalog.setRowCount(0);
        barisKatalog.clear();
        for (Barang b : barang.filter(txtCari.getText())) {
            barisKatalog.add(b);
            modelKatalog.addRow(new Object[] {b.getId(), b.getNama(), b.getKategori(), b.getDetail(),
                Format.rupiah(b.getHarga()), b.getStok()});
        }
    }

    private void tambahKeKeranjang() {
        int r = tabelKatalog.getSelectedRow();
        if (r < 0) {
            pesanError("Pilih barang di tabel terlebih dahulu.");
            return;
        }
        Barang b = barisKatalog.get(r);
        int jumlah = (Integer) spJumlah.getValue();
        try {
            akun.getKeranjang().tambah(b, jumlah);
            muatKeranjang();
            pesanInfo(jumlah + " x " + b.getNama() + " masuk ke keranjang.");
        } catch (StokTidakCukupException ex) {
            pesanError(ex.getMessage());
        }
    }

    // -------------------------------------------------------------- Keranjang

    private JComponent buatTabKeranjang() {
        tabelKeranjang = buatTabel(modelKeranjang);

        JButton btnHapus = Tema.tombol("Hapus Item Terpilih", Tema.Gaya.SEKUNDER);
        btnHapus.addActionListener(e -> hapusItem());
        JButton btnKosong = Tema.tombol("Kosongkan Keranjang", Tema.Gaya.SEKUNDER);
        btnKosong.addActionListener(e -> {
            akun.getKeranjang().kosongkan();
            muatKeranjang();
        });
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(btnHapus);
        atas.add(btnKosong);

        cmbBayar.addActionListener(e -> hitungRingkasan());
        JButton btnCheckout = Tema.tombol("Checkout", Tema.Gaya.EMAS);
        btnCheckout.setFont(btnCheckout.getFont().deriveFont(Font.BOLD, 14f));
        btnCheckout.addActionListener(e -> checkout());
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 16f));

        JPanel ringkasan = new JPanel(new java.awt.GridLayout(0, 2, 8, 4));
        ringkasan.add(new JLabel("Metode pembayaran:"));
        ringkasan.add(cmbBayar);
        ringkasan.add(new JLabel("Subtotal:"));
        ringkasan.add(lblSubtotal);
        ringkasan.add(new JLabel("Biaya layanan:"));
        ringkasan.add(lblBiaya);
        ringkasan.add(new JLabel("TOTAL BAYAR:"));
        ringkasan.add(lblTotal);

        JPanel kanan = new JPanel(new BorderLayout(8, 8));
        kanan.add(ringkasan, BorderLayout.CENTER);
        kanan.add(btnCheckout, BorderLayout.SOUTH);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(kanan);

        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        p.add(atas, BorderLayout.NORTH);
        p.add(new JScrollPane(tabelKeranjang), BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    private void muatKeranjang() {
        modelKeranjang.setRowCount(0);
        for (ItemKeranjang i : akun.getKeranjang().getItems()) {
            modelKeranjang.addRow(new Object[] {i.getNama(), Format.rupiah(i.getHargaSatuan()), i.getJumlah(),
                Format.rupiah(i.getSubtotal())});
        }
        hitungRingkasan();
    }

    private void hitungRingkasan() {
        long sub = akun.getKeranjang().getTotal();
        Pembayaran p = (Pembayaran) cmbBayar.getSelectedItem();
        long biaya = (sub == 0 || p == null) ? 0 : p.hitungBiaya(sub);
        lblSubtotal.setText(Format.rupiah(sub));
        lblBiaya.setText(Format.rupiah(biaya));
        lblTotal.setText(Format.rupiah(sub + biaya));
    }

    private void hapusItem() {
        int r = tabelKeranjang.getSelectedRow();
        if (r < 0) {
            pesanError("Pilih item di keranjang terlebih dahulu.");
            return;
        }
        akun.getKeranjang().hapus(akun.getKeranjang().getItems().get(r).getBarangId());
        muatKeranjang();
    }

    private void checkout() {
        if (akun.getKeranjang().isKosong()) {
            pesanError("Keranjang masih kosong. Tambahkan barang dari tab Katalog.");
            return;
        }
        Pembayaran p = (Pembayaran) cmbBayar.getSelectedItem();
        if (!konfirmasi("Checkout dengan metode " + p.getNama() + "?\nTotal bayar: "
                + Format.rupiah(p.hitungTotal(akun.getKeranjang().getTotal())))) {
            return;
        }
        try {
            Transaksi t = db.checkout(akun, p);
            segarkan();
            pesanInfo("Checkout berhasil! Nomor transaksi: " + t.getId()
                    + "\nTotal bayar: " + Format.rupiah(t.getTotal())
                    + "\n\n" + p.getInstruksi()
                    + "\n\nMenunggu konfirmasi admin. Setelah diterima, invoice muncul di Riwayat Belanja.");
        } catch (TokoException ex) {
            pesanError(ex.getMessage());
        }
    }

    // ----------------------------------------------------------- Pesanan Saya

    private JComponent buatTabPesanan() {
        tabelPesanan = buatTabel(modelPesanan);
        tabelPesanan.getSelectionModel().addListSelectionListener(e -> {
            int r = tabelPesanan.getSelectedRow();
            areaPesanan.setText(r < 0 ? "" : barisPesanan.get(r).cetak());
            areaPesanan.setCaretPosition(0);
        });
        return bagiAtasBawah(tabelPesanan, areaPesanan);
    }

    private void muatPesanan() {
        modelPesanan.setRowCount(0);
        barisPesanan.clear();
        for (Transaksi t : db.getTransaksiMilik(akun)) {
            barisPesanan.add(t);
            modelPesanan.addRow(new Object[] {t.getId(), Format.tanggal(t.getWaktu()), t.getPembayaran().getNama(),
                Format.rupiah(t.getTotal()), t.getStatus()});
        }
        areaPesanan.setText("");
    }

    // -------------------------------------------------------- Riwayat Belanja

    private JComponent buatTabRiwayat() {
        tabelRiwayat = buatTabel(modelRiwayat);
        tabelRiwayat.getSelectionModel().addListSelectionListener(e -> {
            int r = tabelRiwayat.getSelectedRow();
            areaRiwayat.setText(r < 0 ? "" : barisRiwayat.get(r).cetak());
            areaRiwayat.setCaretPosition(0);
        });
        return bagiAtasBawah(tabelRiwayat, areaRiwayat);
    }

    private void muatRiwayat() {
        modelRiwayat.setRowCount(0);
        barisRiwayat.clear();
        for (Invoice inv : akun.getInvoiceSelesai()) {
            barisRiwayat.add(inv);
            modelRiwayat.addRow(new Object[] {inv.getNomor(), Format.tanggal(inv.getTransaksi().getWaktuDiterima()),
                Format.rupiah(inv.getTransaksi().getTotal())});
        }
        areaRiwayat.setText("");
    }

    private static JComponent bagiAtasBawah(JTable tabel, JTextArea area) {
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tabel), new JScrollPane(area));
        split.setResizeWeight(0.4);
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        p.add(split, BorderLayout.CENTER);
        return p;
    }
}
