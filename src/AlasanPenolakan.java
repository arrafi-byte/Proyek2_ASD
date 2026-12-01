/**
 * Menyimpan informasi mata kuliah yang belum dapat diambil beserta alasan penolakannya
 * (daftar kode MK prasyarat berantai yang belum lulus, atau keterangan aturan khusus Skripsi).
 */
public class AlasanPenolakan {
    private final MataKuliah mataKuliah;
    private final LinkedList prasyaratBelumLulus;
    private final boolean aturanKhususSkripsi;

    public AlasanPenolakan(MataKuliah mataKuliah, LinkedList prasyaratBelumLulus, boolean aturanKhususSkripsi) {
        this.mataKuliah = mataKuliah;
        this.prasyaratBelumLulus = prasyaratBelumLulus;
        this.aturanKhususSkripsi = aturanKhususSkripsi;
    }

    public MataKuliah getMataKuliah() {
        return mataKuliah;
    }

    public LinkedList getPrasyaratBelumLulus() {
        return prasyaratBelumLulus;
    }

    public boolean isAturanKhususSkripsi() {
        return aturanKhususSkripsi;
    }

    /**
     * Menghasilkan ringkasan alasan penolakan sesuai format output instruksi.
     * Contoh: "belum lulus SO, IMK" atau "belum lulus semua MK wajib (kurang 9 MK)".
     */
    public String getRingkasanAlasan() {
        if (aturanKhususSkripsi) {
            return "belum lulus semua MK wajib (" + prasyaratBelumLulus.size + " MK belum lulus)";
        }

        String[] kodePrasyarat = new String[prasyaratBelumLulus.size];
        Node curr = prasyaratBelumLulus.getHead();
        int idx = 0;
        while (curr != null) {
            kodePrasyarat[idx++] = curr.data.getKode();
            curr = curr.next;
        }
        return OutputFormatter.formatAlasanPrasyarat(kodePrasyarat);
    }
}
