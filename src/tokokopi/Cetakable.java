package tokokopi;

/**
 * Interface untuk objek yang dapat dicetak menjadi teks (struk, invoice, ringkasan transaksi).
 */
public interface Cetakable {

    /**
     * @return representasi teks siap cetak dari objek ini
     */
    String cetak();
}
