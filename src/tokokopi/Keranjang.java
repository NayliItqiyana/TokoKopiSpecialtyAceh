package tokokopi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Keranjang belanja milik satu {@link Customer}. */
public class Keranjang {

    private final ArrayList<ItemKeranjang> items = new ArrayList<>();

    /**
     * Menambahkan barang ke keranjang. Jika barang sudah ada, jumlahnya ditambah.
     *
     * @param b      barang yang dipilih
     * @param jumlah jumlah yang ditambahkan, harus lebih dari 0
     * @throws StokTidakCukupException jika total jumlah di keranjang melebihi stok
     */
    public void tambah(Barang b, int jumlah) throws StokTidakCukupException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        ItemKeranjang ada = cari(b.getId());
        int total = jumlah + (ada == null ? 0 : ada.getJumlah());
        if (total > b.getStok()) {
            throw new StokTidakCukupException(b.getNama(), total, b.getStok());
        }
        if (ada == null) {
            items.add(new ItemKeranjang(b, jumlah));
        } else {
            ada.tambahJumlah(jumlah);
        }
    }

    private ItemKeranjang cari(String barangId) {
        for (ItemKeranjang i : items) {
            if (i.getBarangId().equalsIgnoreCase(barangId)) {
                return i;
            }
        }
        return null;
    }

    /**
     * @param barangId ID barang yang dibuang dari keranjang
     */
    public void hapus(String barangId) {
        items.removeIf(i -> i.getBarangId().equalsIgnoreCase(barangId));
    }

    /** Mengosongkan keranjang. */
    public void kosongkan() {
        items.clear();
    }

    /**
     * @return isi keranjang (hanya baca)
     */
    public List<ItemKeranjang> getItems() {
        return Collections.unmodifiableList(items);
    }

    public boolean isKosong() {
        return items.isEmpty();
    }

    /**
     * @return total harga seluruh isi keranjang
     */
    public long getTotal() {
        long total = 0;
        for (ItemKeranjang i : items) {
            total += i.getSubtotal();
        }
        return total;
    }
}
