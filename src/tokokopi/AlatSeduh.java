package tokokopi;

/** Alat seduh kopi (dripper, french press, grinder, dll) dengan atribut bahan dan kapasitas. */
public class AlatSeduh extends Barang {

    private final String bahan;
    private final String kapasitas;

    public AlatSeduh(String id, String nama, long harga, int stok, String bahan, String kapasitas) {
        super(id, nama, harga, stok);
        this.bahan = periksaTeks(bahan, "Bahan");
        this.kapasitas = periksaTeks(kapasitas, "Kapasitas");
    }

    @Override
    public String getKategori() {
        return "Alat Seduh";
    }

    @Override
    public String getKode() {
        return "ALAT";
    }

    @Override
    public String getDetail() {
        return bahan + ", " + kapasitas;
    }

    @Override
    public String[] getAtribut() {
        return new String[] {bahan, kapasitas};
    }
}
