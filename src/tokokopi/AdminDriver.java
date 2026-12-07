package tokokopi;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Jendela untuk admin: menambah, mengedit dan menghapus barang, serta melihat
 * dan menerima transaksi dari pelanggan.
 */
public class AdminDriver extends Driver {

    private final Database db;
    private final Admin akun;
    private final ListBarang listBarang;
    private final List<Transaksi> listTransaksi;

    private final DefaultTableModel modelBarang = modelTabel("ID", "Nama", "Kategori", "Detail", "Harga", "Stok");
    private final List<Barang> barisBarang = new ArrayList<>();
    private JTable tabelBarang;

    private final DefaultTableModel modelTransaksi =
            modelTabel("ID", "Pelanggan", "Tanggal", "Pembayaran", "Total", "Status");
    private final List<Transaksi> barisTransaksi = new ArrayList<>();
    private final JTextArea areaTransaksi = buatAreaStruk();
    private JTable tabelTransaksi;

    /**
     * @param db       pusat data aplikasi
     * @param akun     admin yang login
     * @param onLogout aksi saat logout
     */
    public AdminDriver(Database db, Admin akun, Runnable onLogout) {
        super(onLogout);
        this.db = db;
        this.akun = akun;
        this.listBarang = db.getListBarang();
        this.listTransaksi = db.getTransaksi();
    }

    @Override
    public Akun getAkun() {
        return akun;
    }

    @Override
    protected String getJudul() {
        return "Toko Kopi Specialty Aceh - Admin";
    }

    @Override
    protected JComponent buatKonten() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Kelola Barang", buatTabBarang());
        tabs.addTab("Transaksi Masuk", buatTabTransaksi());
        tabs.addChangeListener(e -> {
            muatBarang();
            muatTransaksi();
        });
        muatBarang();
        muatTransaksi();
        return tabs;
    }

    private static JTable buatTabel(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(24);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    // ----------------------------------------------------------- Kelola Barang

    private JComponent buatTabBarang() {
        tabelBarang = buatTabel(modelBarang);
        JButton btnTambah = Tema.tombol("Tambah Barang");
        btnTambah.addActionListener(e -> tambahBarang());
        JButton btnEdit = Tema.tombol("Edit Barang", Tema.Gaya.SEKUNDER);
        btnEdit.addActionListener(e -> editBarang());
        JButton btnHapus = Tema.tombol("Hapus Barang", Tema.Gaya.BAHAYA);
        btnHapus.addActionListener(e -> hapusBarang());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(btnTambah);
        tombol.add(btnEdit);
        tombol.add(btnHapus);

        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        p.add(tombol, BorderLayout.NORTH);
        p.add(new JScrollPane(tabelBarang), BorderLayout.CENTER);
        return p;
    }

    private void muatBarang() {
        modelBarang.setRowCount(0);
        barisBarang.clear();
        for (Barang b : listBarang.getSemua()) {
            barisBarang.add(b);
            modelBarang.addRow(new Object[] {b.getId(), b.getNama(), b.getKategori(), b.getDetail(),
                Format.rupiah(b.getHarga()), b.getStok()});
        }
    }

    private Barang barangTerpilih() {
        int r = tabelBarang.getSelectedRow();
        if (r < 0) {
            pesanError("Pilih barang di tabel terlebih dahulu.");
            return null;
        }
        return barisBarang.get(r);
    }

    private void tambahBarang() {
        FormBarang form = new FormBarang(null);
        if (JOptionPane.showConfirmDialog(getFrame(), form, "Tambah Barang", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            listBarang.tambah(form.buatBarang(listBarang.idBaru()));
            db.simpanBarang();
            muatBarang();
        } catch (IllegalArgumentException | TokoException ex) {
            pesanError(ex.getMessage());
        }
    }

    private void editBarang() {
        Barang b = barangTerpilih();
        if (b == null) {
            return;
        }
        FormBarang form = new FormBarang(b);
        if (JOptionPane.showConfirmDialog(getFrame(), form, "Edit Barang " + b.getId(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            Barang baru = form.buatBarang(b.getId());
            String[] a = baru.getAtribut();
            listBarang.edit(b.getId(), baru.getNama(), baru.getHarga(), baru.getStok(), a[0], a[1]);
            db.simpanBarang();
            muatBarang();
        } catch (IllegalArgumentException | TokoException ex) {
            pesanError(ex.getMessage());
        }
    }

    private void hapusBarang() {
        Barang b = barangTerpilih();
        if (b == null || !konfirmasi("Hapus barang '" + b.getNama() + "'?")) {
            return;
        }
        try {
            listBarang.hapus(b.getId());
            db.simpanBarang();
            muatBarang();
        } catch (TokoException ex) {
            pesanError(ex.getMessage());
        }
    }

    // ---------------------------------------------------------- Transaksi Masuk

    private JComponent buatTabTransaksi() {
        tabelTransaksi = buatTabel(modelTransaksi);
        tabelTransaksi.getSelectionModel().addListSelectionListener(e -> {
            int r = tabelTransaksi.getSelectedRow();
            areaTransaksi.setText(r < 0 ? "" : barisTransaksi.get(r).cetak());
            areaTransaksi.setCaretPosition(0);
        });
        JButton btnTerima = Tema.tombol("Terima Transaksi Terpilih", Tema.Gaya.EMAS);
        btnTerima.addActionListener(e -> terimaTransaksi());
        JButton btnSegarkan = Tema.tombol("Segarkan", Tema.Gaya.SEKUNDER);
        btnSegarkan.addActionListener(e -> muatTransaksi());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(btnTerima);
        tombol.add(btnSegarkan);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tabelTransaksi),
                new JScrollPane(areaTransaksi));
        split.setResizeWeight(0.4);

        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        p.add(tombol, BorderLayout.NORTH);
        p.add(split, BorderLayout.CENTER);
        return p;
    }

    private void muatTransaksi() {
        modelTransaksi.setRowCount(0);
        barisTransaksi.clear();
        for (Transaksi t : listTransaksi) {
            barisTransaksi.add(t);
            modelTransaksi.addRow(new Object[] {t.getId(), t.getAkun().getNama(), Format.tanggal(t.getWaktu()),
                t.getPembayaran().getNama(), Format.rupiah(t.getTotal()), t.getStatus()});
        }
        areaTransaksi.setText("");
    }

    private void terimaTransaksi() {
        int r = tabelTransaksi.getSelectedRow();
        if (r < 0) {
            pesanError("Pilih transaksi di tabel terlebih dahulu.");
            return;
        }
        Transaksi t = barisTransaksi.get(r);
        if (!konfirmasi("Terima transaksi " + t.getId() + " dari " + t.getAkun().getNama() + "?")) {
            return;
        }
        try {
            Invoice inv = db.terima(t);
            muatTransaksi();
            muatBarang();
            pesanInfo("Transaksi diterima.\nInvoice " + inv.getNomor() + " sudah masuk ke riwayat belanja "
                    + t.getAkun().getNama() + ".");
        } catch (TokoException ex) {
            pesanError(ex.getMessage());
        }
    }

    // ------------------------------------------------------------ Form barang

    /** Panel isian untuk menambah atau mengedit barang. */
    private static class FormBarang extends JPanel {

        private static final long serialVersionUID = 1L;

        private final JComboBox<String> cmbKategori = new JComboBox<>(Barang.NAMA_KATEGORI);
        private final JTextField txtNama = new JTextField(22);
        private final JTextField txtHarga = new JTextField();
        private final JTextField txtStok = new JTextField();
        private final JTextField txtA1 = new JTextField();
        private final JTextField txtA2 = new JTextField();
        private final JLabel lblA1 = new JLabel();
        private final JLabel lblA2 = new JLabel();

        /**
         * @param ada barang yang diedit, atau null untuk barang baru
         */
        FormBarang(Barang ada) {
            super(new GridLayout(0, 2, 8, 6));
            add(new JLabel("Kategori"));
            add(cmbKategori);
            add(new JLabel("Nama"));
            add(txtNama);
            add(new JLabel("Harga (Rp)"));
            add(txtHarga);
            add(new JLabel("Stok"));
            add(txtStok);
            add(lblA1);
            add(txtA1);
            add(lblA2);
            add(txtA2);

            cmbKategori.addActionListener(e -> perbaruiLabel());
            if (ada != null) {
                for (int i = 0; i < Barang.KODE.length; i++) {
                    if (Barang.KODE[i].equals(ada.getKode())) {
                        cmbKategori.setSelectedIndex(i);
                    }
                }
                cmbKategori.setEnabled(false); // kategori tidak boleh berubah saat edit
                txtNama.setText(ada.getNama());
                txtHarga.setText(String.valueOf(ada.getHarga()));
                txtStok.setText(String.valueOf(ada.getStok()));
                txtA1.setText(ada.getAtribut()[0]);
                txtA2.setText(ada.getAtribut()[1]);
            }
            perbaruiLabel();
        }

        private void perbaruiLabel() {
            String[] label = Barang.labelAtribut(Barang.KODE[cmbKategori.getSelectedIndex()]);
            lblA1.setText(label[0]);
            lblA2.setText(label[1]);
        }

        /**
         * @param id ID barang
         * @return barang dari isian form
         * @throws IllegalArgumentException jika ada isian yang tidak valid
         */
        Barang buatBarang(String id) {
            long harga;
            int stok;
            try {
                harga = Long.parseLong(txtHarga.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Harga harus berupa angka");
            }
            try {
                stok = Integer.parseInt(txtStok.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Stok harus berupa angka");
            }
            return Barang.buat(Barang.KODE[cmbKategori.getSelectedIndex()], id, txtNama.getText(), harga, stok,
                    txtA1.getText(), txtA2.getText());
        }
    }
}
