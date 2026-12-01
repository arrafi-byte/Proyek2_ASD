/**
 * Menampung hasil proses rekomendasi mata kuliah dari RekomendasiEngine:
 * - daftar MK yang bisa diambil pada semester berikutnya
 * - daftar MK yang belum bisa diambil beserta alasannya
 */
public class HasilRekomendasi {
    private final CustomLinkedList<MataKuliah> bisaDiambil;
    private final CustomLinkedList<AlasanPenolakan> belumBisaDiambil;

    public HasilRekomendasi() {
        this.bisaDiambil = new CustomLinkedList<>();
        this.belumBisaDiambil = new CustomLinkedList<>();
    }

    public void tambahBisaDiambil(MataKuliah mk) {
        bisaDiambil.add(mk);
    }

    public void tambahBelumBisaDiambil(AlasanPenolakan alasan) {
        belumBisaDiambil.add(alasan);
    }

    public CustomLinkedList<MataKuliah> getBisaDiambil() {
        return bisaDiambil;
    }

    public CustomLinkedList<AlasanPenolakan> getBelumBisaDiambil() {
        return belumBisaDiambil;
    }
}
