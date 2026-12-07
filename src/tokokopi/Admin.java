package tokokopi;

/** Akun admin: mengelola barang dan menerima transaksi. */
public class Admin extends Akun {

    public Admin(String id, String username, String password, String nama) {
        super(id, username, password, nama);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
