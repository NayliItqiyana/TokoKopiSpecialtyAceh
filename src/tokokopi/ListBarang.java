package tokokopi;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Daftar semua barang di toko. Data dibaca dari dan disimpan ke file teks (data/barang.txt).
 * Menggunakan {@link ArrayList} sebagai Collection utama.
 */
public class ListBarang {

    private static final String HEADER = "# id|nama|kategori(BIJI/BUBUK/ALAT)|harga|stok|atribut1|atribut2";

    private final ArrayList<Barang> barang = new ArrayList<>();

    /**
     * Membaca barang dari file. Baris kosong dan baris berawalan '#' diabaikan;
     * baris yang formatnya salah dilewati dengan peringatan di console.
     *
     * @param file lokasi barang.txt
     * @throws IOException jika file tidak bisa dibaca
     */
    public void muat(Path file) throws IOException {
        barang.clear();
        for (String baris : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (baris.trim().isEmpty() || baris.startsWith("#")) {
                continue;
            }
            try {
                barang.add(Barang.dariBaris(baris));
            } catch (IllegalArgumentException e) {
                System.err.println("Baris barang dilewati: " + e.getMessage());
            }
        }
    }

    /**
     * Menyimpan seluruh barang ke file.
     *
     * @param file lokasi barang.txt
     * @throws IOException jika file tidak bisa ditulis
     */
    public void simpan(Path file) throws IOException {
        List<String> baris = new ArrayList<>();
        baris.add(HEADER);
        for (Barang b : barang) {
            baris.add(b.toDataLine());
        }
        Files.write(file, baris, StandardCharsets.UTF_8);
    }

    /**
     * @return daftar barang (hanya baca)
     */
    public List<Barang> getSemua() {
        return Collections.unmodifiableList(barang);
    }

    /**
     * Menambah barang baru.
     *
     * @param b barang baru
     * @throws IllegalArgumentException jika ID sudah dipakai
     */
    public void tambah(Barang b) {
        for (Barang ada : barang) {
            if (ada.getId().equalsIgnoreCase(b.getId())) {
                throw new IllegalArgumentException("ID '" + b.getId() + "' sudah dipakai");
            }
        }
        barang.add(b);
    }

    /**
     * Mencari barang berdasarkan ID.
     *
     * @param id ID barang
     * @return barang yang ditemukan
     * @throws BarangTidakDitemukanException jika tidak ada
     */
    public Barang cari(String id) throws BarangTidakDitemukanException {
        for (Barang b : barang) {
            if (b.getId().equalsIgnoreCase(id)) {
                return b;
            }
        }
        throw new BarangTidakDitemukanException(id);
    }

    /**
     * Menghapus barang berdasarkan ID.
     *
     * @param id ID barang
     * @throws BarangTidakDitemukanException jika tidak ada
     */
    public void hapus(String id) throws BarangTidakDitemukanException {
        barang.remove(cari(id));
    }

    /**
     * Mengubah data barang. Kategori tidak bisa diubah. Semua nilai divalidasi dulu
     * sebelum menggantikan barang lama, sehingga data tidak setengah berubah jika ada yang salah.
     *
     * @throws BarangTidakDitemukanException jika ID tidak ada
     * @throws IllegalArgumentException      jika ada nilai yang tidak valid
     */
    public void edit(String id, String nama, long harga, int stok, String a1, String a2)
            throws BarangTidakDitemukanException {
        Barang lama = cari(id);
        Barang baru = Barang.buat(lama.getKode(), lama.getId(), nama, harga, stok, a1, a2);
        barang.set(barang.indexOf(lama), baru);
    }

    /**
     * Mencari barang yang namanya, ID, kategori atau detailnya memuat kata kunci.
     *
     * @param kata kata kunci (boleh kosong untuk semua barang)
     * @return daftar barang yang cocok
     */
    public List<Barang> filter(String kata) {
        String k = kata == null ? "" : kata.trim().toLowerCase();
        List<Barang> hasil = new ArrayList<>();
        for (Barang b : barang) {
            String gabungan = (b.getId() + " " + b.getNama() + " " + b.getKategori() + " " + b.getDetail())
                    .toLowerCase();
            if (gabungan.contains(k)) {
                hasil.add(b);
            }
        }
        return hasil;
    }

    /**
     * @return ID baru berformat K001, K002, ... yang belum dipakai
     */
    public String idBaru() {
        int maks = 0;
        for (Barang b : barang) {
            String id = b.getId();
            if (id.length() > 1 && (id.charAt(0) == 'K' || id.charAt(0) == 'k')) {
                try {
                    maks = Math.max(maks, Integer.parseInt(id.substring(1)));
                } catch (NumberFormatException e) {
                    // ID lain yang bukan pola K###, abaikan
                }
            }
        }
        return String.format("K%03d", maks + 1);
    }
}
