/**
 * Menyimpan informasi mata kuliah yang belum dapat diambil beserta alasan penolakannya
 * (daftar kode MK prasyarat berantai yang belum lulus, atau keterangan aturan khusus Skripsi).
 */
public class AlasanPenolakan {
    private final MataKuliah mataKuliah;
    private final CustomLinkedList<String> prasyaratBelumLulus;
    private final boolean aturanKhususSkripsi;

    public AlasanPenolakan(MataKuliah mataKuliah, CustomLinkedList<String> prasyaratBelumLulus, boolean aturanKhususSkripsi) {
        this.mataKuliah = mataKuliah;
        this.prasyaratBelumLulus = prasyaratBelumLulus;
        this.aturanKhususSkripsi = aturanKhususSkripsi;
    }

    public MataKuliah getMataKuliah() {
        return mataKuliah;
    }

    public CustomLinkedList<String> getPrasyaratBelumLulus() {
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
            return "belum lulus semua MK wajib (" + prasyaratBelumLulus.size() + " MK belum lulus)";
        }
        StringBuilder sb = new StringBuilder("belum lulus ");
        CustomLinkedList.Node<String> curr = prasyaratBelumLulus.getHead();
        while (curr != null) {
            sb.append(curr.data);
            if (curr.next != null) {
                sb.append(", ");
            }
            curr = curr.next;
        }
        return sb.toString();
    }
}
