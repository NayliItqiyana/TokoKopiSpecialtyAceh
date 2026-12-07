package tokokopi;

/** Kopi bubuk siap seduh dengan atribut berat dan jenis gilingan. */
public class KopiBubuk extends Barang {

    private final int beratGram;
    private final String gilingan;

    public KopiBubuk(String id, String nama, long harga, int stok, int beratGram, String gilingan) {
        super(id, nama, harga, stok);
        this.beratGram = beratGram;
        this.gilingan = periksaTeks(gilingan, "Gilingan/jenis");
    }

    @Override
    public String getKategori() {
        return "Kopi Bubuk";
    }

    @Override
    public String getKode() {
        return "BUBUK";
    }

    @Override
    public String getDetail() {
        return beratGram + " g, gilingan " + gilingan;
    }

    @Override
    public String[] getAtribut() {
        return new String[] {String.valueOf(beratGram), gilingan};
    }
}
