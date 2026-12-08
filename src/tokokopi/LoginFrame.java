package tokokopi;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;

/** Jendela login. Setelah login berhasil, akun diteruskan ke {@link Main}. */
public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient Database db;
    private final transient Consumer<Akun> onSukses;
    private final JTextField txtUsername = new JTextField(16);
    private final JPasswordField txtPassword = new JPasswordField(16);
    private final JLabel lblPesan = new JLabel(" ");

    /**
     * @param db       pusat data aplikasi
     * @param onSukses aksi yang dijalankan dengan akun yang berhasil login
     */
    public LoginFrame(Database db, Consumer<Akun> onSukses) {
        super("Login - Toko Kopi Specialty Aceh");
        this.db = db;
        this.onSukses = onSukses;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(Tema.ikon(64));

        JPanel kanan = Tema.panelLatar(new GridBagLayout());
        kanan.add(buatKartu());

        JPanel isi = new JPanel(new BorderLayout());
        isi.add(new Tema.PanelMerek(), BorderLayout.WEST);
        isi.add(kanan, BorderLayout.CENTER);
        setContentPane(isi);

        setSize(840, 500);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JComponent buatKartu() {
        JLabel judul = new JLabel("Selamat Datang");
        judul.setFont(new Font(Font.SERIF, Font.BOLD, 28));
        judul.setForeground(Tema.BROWN);
        JLabel sub = new JLabel("Masuk untuk mulai belanja kopi Aceh");
        sub.setForeground(Tema.MOCHA);

        JButton btnLogin = Tema.tombol("Masuk", Tema.Gaya.EMAS);
        btnLogin.addActionListener(e -> prosesLogin());
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        getRootPane().setDefaultButton(btnLogin);

        lblPesan.setForeground(Tema.RED);
        lblPesan.setFont(lblPesan.getFont().deriveFont(Font.BOLD, 13f));

        Tema.Kartu kartu = new Tema.Kartu(null);
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setPreferredSize(new Dimension(400, 400));
        rataKiri(kartu, judul);
        rataKiri(kartu, sub);
        kartu.add(Box.createVerticalStrut(22));
        rataKiri(kartu, labelKolom("Username"));
        kartu.add(Box.createVerticalStrut(4));
        rataKiri(kartu, hiasField(txtUsername));
        kartu.add(Box.createVerticalStrut(14));
        rataKiri(kartu, labelKolom("Password"));
        kartu.add(Box.createVerticalStrut(4));
        rataKiri(kartu, hiasField(txtPassword));
        kartu.add(Box.createVerticalStrut(8));
        rataKiri(kartu, lblPesan);
        kartu.add(Box.createVerticalStrut(10));
        rataKiri(kartu, btnLogin);
        return kartu;
    }

    private static void rataKiri(JPanel p, JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(c);
    }

    private static JLabel labelKolom(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 13f));
        l.setForeground(Tema.BROWN);
        return l;
    }

    private static JTextField hiasField(JTextField f) {
        f.setBorder(new CompoundBorder(BorderFactory.createLineBorder(Tema.CARAMEL, 1),
                new EmptyBorder(8, 10, 8, 10)));
        f.setBackground(java.awt.Color.WHITE);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return f;
    }

    private void prosesLogin() {
        try {
            Akun akun = db.login(txtUsername.getText(), new String(txtPassword.getPassword()));
            dispose();
            onSukses.accept(akun);
        } catch (LoginGagalException ex) {
            lblPesan.setText(ex.getMessage());
            txtPassword.setText("");
        }
    }
}
