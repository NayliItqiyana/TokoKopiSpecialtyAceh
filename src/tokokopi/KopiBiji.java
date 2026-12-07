package tokokopi;

/** Kopi dalam bentuk biji (green bean/roasted bean) dengan atribut berat dan tingkat roasting. */
public class KopiBiji extends Barang {

    private final int beratGram;
    private final String roast;

    public KopiBiji(String id, String nama, long harga, int stok, int beratGram, String roast) {
        super(id, nama, harga, stok);
        this.beratGram = beratGram;
        this.roast = periksaTeks(roast, "Tingkat roasting");
    }

    @Override
    public String getKategori() {
        return "Kopi Biji";
    }

    @Override
    public String getKode() {
        return "BIJI";
    }

    @Override
    public String getDetail() {
        return beratGram + " g, roast " + roast;
    }

    @Override
    public String[] getAtribut() {
        return new String[] {String.valueOf(beratGram), roast};
    }
}
