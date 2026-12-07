package tokokopi;

/**
 * Kelas abstrak barang yang dijual. Diturunkan menjadi {@link KopiBiji}, {@link KopiBubuk}
 * dan {@link AlatSeduh}. Setiap subclass punya atribut khusus dan cara menampilkan detail sendiri
 * (<b>polymorphism</b>), sedangkan atribut umum disimpan private (<b>encapsulation</b>).
 */
public abstract class Barang {

    /** Kode kategori yang dipakai di file barang.txt. */
    public static final String[] KODE = {"BIJI", "BUBUK", "ALAT"};
    /** Nama kategori yang ditampilkan di GUI, urutannya sama dengan {@link #KODE}. */
    public static final String[] NAMA_KATEGORI = {"Kopi Biji", "Kopi Bubuk", "Alat Seduh"};

    private final String id;
    private String nama;
    private long harga;
    private int stok;

    /**
     * @param id    ID unik barang
     * @param nama  nama barang
     * @param harga harga satuan (rupiah), tidak boleh negatif
     * @param stok  jumlah stok, tidak boleh negatif
     * @throws IllegalArgumentException jika ada nilai yang tidak valid
     */
    protected Barang(String id, String nama, long harga, int stok) {
        this.id = periksaTeks(id, "ID");
        setNama(nama);
        setHarga(harga);
        setStok(stok);
    }

    // ---------- Method abstrak: wajib diisi subclass ----------

    /** @return nama kategori untuk ditampilkan, misalnya "Kopi Biji" */
    public abstract String getKategori();

    /** @return kode kategori untuk file, misalnya "BIJI" */
    public abstract String getKode();

    /** @return ringkasan atribut khusus barang, misalnya "250 g, roast Medium" */
    public abstract String getDetail();

    /** @return dua nilai atribut khusus (untuk disimpan ke file) */
    public abstract String[] getAtribut();

    // ---------- Getter dan setter ----------

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public final void setNama(String nama) {
        this.nama = periksaTeks(nama, "Nama");
    }

    public long getHarga() {
        return harga;
    }

    public final void setHarga(long harga) {
        if (harga < 0) {
            throw new IllegalArgumentException("Harga tidak boleh negatif");
        }
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public final void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
        this.stok = stok;
    }

    /**
     * Mengurangi stok ketika transaksi diterima.
     *
     * @param jumlah jumlah yang dikurangi
     * @throws StokTidakCukupException jika stok kurang dari jumlah
     */
    public void kurangiStok(int jumlah) throws StokTidakCukupException {
        if (jumlah > stok) {
            throw new StokTidakCukupException(nama, jumlah, stok);
        }
        stok -= jumlah;
    }

    /**
     * @return satu baris teks untuk disimpan ke barang.txt
     */
    public String toDataLine() {
        String[] a = getAtribut();
        return String.join("|", id, nama, getKode(), String.valueOf(harga), String.valueOf(stok), a[0], a[1]);
    }

    @Override
    public String toString() {
        return id + " - " + nama;
    }

    // ---------- Factory dan helper ----------

    /**
     * Membuat objek barang yang sesuai dengan kode kategori.
     *
     * @param kode  BIJI, BUBUK atau ALAT
     * @param a1    atribut khusus pertama
     * @param a2    atribut khusus kedua
     * @return objek subclass {@code Barang} yang sesuai
     * @throws IllegalArgumentException jika kode tidak dikenal atau ada nilai tidak valid
     */
    public static Barang buat(String kode, String id, String nama, long harga, int stok, String a1, String a2) {
        switch (kode == null ? "" : kode.trim().toUpperCase()) {
            case "BIJI":
                return new KopiBiji(id, nama, harga, stok, periksaAngka(a1, "Berat"), a2);
            case "BUBUK":
                return new KopiBubuk(id, nama, harga, stok, periksaAngka(a1, "Berat"), a2);
            case "ALAT":
                return new AlatSeduh(id, nama, harga, stok, a1, a2);
            default:
                throw new IllegalArgumentException("Kategori tidak dikenal: " + kode);
        }
    }

    /**
     * Membuat objek barang dari satu baris file barang.txt
     * dengan format {@code id|nama|kategori|harga|stok|atribut1|atribut2}.
     *
     * @param baris satu baris data
     * @return objek barang
     * @throws IllegalArgumentException jika format baris salah
     */
    public static Barang dariBaris(String baris) {
        String[] f = baris.split("\\|", -1);
        if (f.length < 7) {
            throw new IllegalArgumentException("Format baris salah (harus 7 kolom): " + baris);
        }
        try {
            return buat(f[2], f[0], f[1], Long.parseLong(f[3].trim()), Integer.parseInt(f[4].trim()), f[5], f[6]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Harga/stok harus angka: " + baris);
        }
    }

    /**
     * @param kode kode kategori
     * @return label untuk dua kolom atribut khusus pada form admin
     */
    public static String[] labelAtribut(String kode) {
        switch (kode) {
            case "BIJI":
                return new String[] {"Berat (gram)", "Tingkat Roasting"};
            case "BUBUK":
                return new String[] {"Berat (gram)", "Gilingan / Jenis"};
            default:
                return new String[] {"Bahan", "Kapasitas"};
        }
    }

    /**
     * Memastikan teks tidak kosong dan tidak memuat karakter pemisah file.
     *
     * @param nilai teks yang diperiksa
     * @param label nama kolom untuk pesan error
     * @return teks yang sudah di-trim
     */
    protected static String periksaTeks(String nilai, String label) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " tidak boleh kosong");
        }
        if (nilai.contains("|") || nilai.contains("~") || nilai.contains(";")) {
            throw new IllegalArgumentException(label + " tidak boleh mengandung karakter | ~ ;");
        }
        return nilai.trim();
    }

    /**
     * Mengubah teks menjadi angka bulat positif.
     *
     * @param nilai teks angka
     * @param label nama kolom untuk pesan error
     * @return angka hasil parsing
     */
    protected static int periksaAngka(String nilai, String label) {
        try {
            int n = Integer.parseInt(nilai == null ? "" : nilai.trim());
            if (n <= 0) {
                throw new IllegalArgumentException(label + " harus lebih dari 0");
            }
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " harus berupa angka");
        }
    }
}
