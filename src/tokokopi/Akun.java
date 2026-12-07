package tokokopi;

/**
 * Kelas abstrak akun pengguna sistem. Diturunkan menjadi {@link Admin} dan {@link Customer}.
 * Menerapkan <b>encapsulation</b>: password disimpan private dan hanya bisa dicek lewat {@link #cekPassword(String)}.
 */
public abstract class Akun {

    private final String id;
    private final String username;
    private final String password;
    private final String nama;

    /**
     * @param id       ID unik akun
     * @param username username untuk login
     * @param password password untuk login
     * @param nama     nama lengkap yang ditampilkan
     */
    protected Akun(String id, String username, String password, String nama) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.nama = nama;
    }

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getNama() {
        return nama;
    }

    /**
     * @param input password yang diketik pengguna
     * @return true jika sama dengan password akun
     */
    public boolean cekPassword(String input) {
        return password.equals(input);
    }

    /**
     * @return nama peran akun, misalnya "ADMIN" atau "PELANGGAN"
     */
    public abstract String getRole();

    @Override
    public String toString() {
        return nama;
    }
}
