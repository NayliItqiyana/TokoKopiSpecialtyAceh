package tokokopi;

import java.nio.file.Path;
import java.nio.file.Paths;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Titik masuk aplikasi. Memuat data, menampilkan login, lalu membuka
 * {@link AdminDriver} atau {@link CustomerDriver} sesuai jenis akun.
 */
public class Main {

    private final Database db;
    private Akun akun;
    private Driver driverAkun;

    /**
     * @param db data aplikasi yang sudah dimuat
     */
    public Main(Database db) {
        this.db = db;
    }

    /** Menampilkan jendela login dan membuka driver yang sesuai setelah berhasil. */
    public void login() {
        new LoginFrame(db, a -> {
            this.akun = a;
            if (a instanceof Admin) {
                driverAkun = new AdminDriver(db, (Admin) a, this::login);
            } else {
                driverAkun = new CustomerDriver(db, (Customer) a, this::login);
            }
            driverAkun.tampilkan();
        }).setVisible(true);
    }

    /**
     * @return akun yang sedang login, atau null jika belum ada yang login
     */
    public Akun getAkun() {
        return akun;
    }

    /**
     * @param args opsional: lokasi folder data (default "data")
     */
    public static void main(String[] args) {
        Tema.pasang();
        Path folder = Paths.get(args.length > 0 ? args[0] : "data");
        Database db = new Database(folder);
        try {
            db.muat();
        } catch (TokoException e) {
            JOptionPane.showMessageDialog(null,
                    e.getMessage() + "\n\nJalankan dari folder project (yang berisi folder 'data').",
                    "Gagal memuat data", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        SwingUtilities.invokeLater(() -> new Main(db).login());
    }
}
