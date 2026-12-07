package tokokopi;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Kelas abstrak untuk jendela utama setiap peran. Menggunakan pola <b>template method</b>:
 * kerangka jendela (header, tombol logout) dibuat di sini, sedangkan isinya
 * ({@link #buatKonten()}) diisi oleh {@link AdminDriver} dan {@link CustomerDriver}.
 */
public abstract class Driver {

    private final Runnable onLogout;
    private JFrame frame;

    /**
     * @param onLogout aksi yang dijalankan saat tombol Logout ditekan (kembali ke halaman login)
     */
    protected Driver(Runnable onLogout) {
        this.onLogout = onLogout;
    }

    /** @return akun yang sedang login */
    public abstract Akun getAkun();

    /** @return judul jendela */
    protected abstract String getJudul();

    /** @return komponen isi jendela (biasanya JTabbedPane) */
    protected abstract JComponent buatKonten();

    /** Membuat dan menampilkan jendela. */
    public final void tampilkan() {
        frame = new JFrame(getJudul());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setIconImage(Tema.ikon(64));
        frame.setContentPane(Tema.panelLatar(new BorderLayout()));

        JLabel merek = new JLabel("Toko Kopi Specialty Aceh");
        merek.setFont(new Font(Font.SERIF, Font.BOLD, 20));
        merek.setForeground(Tema.GOLD);
        JLabel sapa = new JLabel("Halo, " + getAkun().getNama() + "  ·  " + getAkun().getRole());
        sapa.setForeground(Tema.CREAM);
        JPanel teks = new JPanel(new GridLayout(2, 1, 0, 2));
        teks.setOpaque(false);
        teks.add(merek);
        teks.add(sapa);
        JLabel logo = new JLabel(new ImageIcon(Tema.ikon(46)));
        logo.setBorder(new EmptyBorder(0, 0, 0, 12));

        JButton logout = Tema.tombol("Logout", Tema.Gaya.GARIS_EMAS);
        logout.addActionListener(e -> {
            frame.dispose();
            onLogout.run();
        });
        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setOpaque(false);
        kiri.add(logo, BorderLayout.WEST);
        kiri.add(teks, BorderLayout.CENTER);

        JPanel header = new Tema.PanelHeader(new BorderLayout());
        header.add(kiri, BorderLayout.WEST);
        header.add(logout, BorderLayout.EAST);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(header, BorderLayout.CENTER);
        atas.add(Tema.pita(), BorderLayout.SOUTH);

        JComponent konten = buatKonten();
        Tema.rapikan(konten);

        frame.add(atas, BorderLayout.NORTH);
        frame.add(konten, BorderLayout.CENTER);
        frame.setSize(1040, 660);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    protected JFrame getFrame() {
        return frame;
    }

    /**
     * @param kolom nama-nama kolom
     * @return model tabel yang selnya tidak bisa diedit langsung
     */
    protected static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /**
     * @return area teks monospace yang tidak bisa diedit, untuk menampilkan struk/invoice
     */
    protected static JTextArea buatAreaStruk() {
        JTextArea area = new JTextArea(10, 40);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setBorder(new EmptyBorder(6, 6, 6, 6));
        return area;
    }

    protected void pesanError(String pesan) {
        JOptionPane.showMessageDialog(frame, pesan, "Terjadi kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    protected void pesanInfo(String pesan) {
        JOptionPane.showMessageDialog(frame, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    protected boolean konfirmasi(String pesan) {
        return JOptionPane.showConfirmDialog(frame, pesan, "Konfirmasi", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }
}
