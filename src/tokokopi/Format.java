package tokokopi;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Kumpulan fungsi bantu untuk memformat uang dan tanggal. */
public final class Format {

    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", ID);

    private Format() {
    }

    /**
     * @param nilai jumlah uang
     * @return teks seperti "Rp 95.000"
     */
    public static String rupiah(long nilai) {
        return "Rp " + String.format(ID, "%,d", nilai);
    }

    /**
     * @param waktu waktu yang diformat (boleh null)
     * @return teks tanggal, atau "-" jika null
     */
    public static String tanggal(LocalDateTime waktu) {
        return waktu == null ? "-" : waktu.format(TANGGAL);
    }

    /**
     * Membuat satu baris struk dengan teks kiri dan kanan rata.
     *
     * @param kiri  teks sisi kiri
     * @param kanan teks sisi kanan
     * @return satu baris selebar 46 karakter
     */
    public static String baris(String kiri, String kanan) {
        return String.format("%-26s%20s", kiri, kanan);
    }
}
