/**
 * Formatter tampilan output rekomendasi mata kuliah sesuai contoh pada Instruksi.pdf (Tugas Orang 2).
 * Menampilkan:
 * 1. Daftar MK yang bisa diambil lengkap dengan nomor, kode MK, nama MK, dan SKS.
 * 2. Daftar MK yang belum bisa diambil semester depan beserta alasannya.
 */
public class OutputFormatter {

    /**
     * Membentuk teks daftar MK yang bisa diambil dari LinkedList buatan Orang 1.
     */
    public static String formatBisaDiambil(LinkedList bisaDiambil) {
        StringBuilder sb = new StringBuilder();
        sb.append("Daftar MK yang bisa diambil:\n");
        if (bisaDiambil == null || bisaDiambil.isEmpty()) {
            sb.append("(tidak ada)\n");
            return sb.toString();
        }

        int no = 1;
        Node curr = bisaDiambil.head;
        while (curr != null) {
            MataKuliah mk = curr.data;
            sb.append(String.format("%d. %-5s %-42s %d SKS\n",
                    no++, mk.getKode(), mk.getNama(), mk.getSks()));
            curr = curr.next;
        }
        return sb.toString();
    }

    /**
     * Membentuk kalimat alasan dari daftar kode prasyarat yang belum lulus.
     * Contoh hasil: "belum lulus SO, IMK".
     */
    public static String formatAlasanPrasyarat(String[] prasyaratBelumLulus) {
        if (prasyaratBelumLulus == null || prasyaratBelumLulus.length == 0) {
            return "belum lulus prasyarat";
        }
        StringBuilder sb = new StringBuilder("belum lulus ");
        for (int i = 0; i < prasyaratBelumLulus.length; i++) {
            sb.append(prasyaratBelumLulus[i]);
            if (i < prasyaratBelumLulus.length - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    /**
     * Membentuk teks daftar MK yang belum bisa diambil semester depan beserta alasannya.
     */
    public static String formatBelumBisaDiambil(String[] kodeBelumBisa, String[] alasanBelumBisa) {
        StringBuilder sb = new StringBuilder();
        sb.append("Daftar MK yang belum bisa diambil semester depan:\n");
        if (kodeBelumBisa == null || kodeBelumBisa.length == 0) {
            sb.append("(tidak ada)\n");
            return sb.toString();
        }

        for (int i = 0; i < kodeBelumBisa.length; i++) {
            String alasan = (alasanBelumBisa != null && i < alasanBelumBisa.length)
                    ? alasanBelumBisa[i]
                    : "belum memenuhi prasyarat";
            sb.append(kodeBelumBisa[i]).append(": ").append(alasan).append('\n');
        }
        return sb.toString();
    }

    /**
     * Menggabungkan output daftar MK yang bisa diambil dan belum bisa diambil.
     */
    public static String formatOutput(LinkedList bisaDiambil, String[] kodeBelumBisa, String[] alasanBelumBisa) {
        StringBuilder sb = new StringBuilder();
        sb.append(formatBisaDiambil(bisaDiambil));
        sb.append('\n');
        sb.append(formatBelumBisaDiambil(kodeBelumBisa, alasanBelumBisa));
        return sb.toString();
    }

    /**
     * Mencetak hasil format rekomendasi ke konsol.
     */
    public static void cetakOutput(LinkedList bisaDiambil, String[] kodeBelumBisa, String[] alasanBelumBisa) {
        System.out.print(formatOutput(bisaDiambil, kodeBelumBisa, alasanBelumBisa));
    }
}
