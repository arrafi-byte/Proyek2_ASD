/**
 * Menampung hasil proses rekomendasi mata kuliah dari RekomendasiEngine:
 * - daftar MK yang bisa diambil pada semester berikutnya
 * - daftar MK yang belum bisa diambil beserta alasannya
 */
public class HasilRekomendasi {

    private static class NodeAlasan {
        AlasanPenolakan data;
        NodeAlasan next;

        NodeAlasan(AlasanPenolakan data) {
            this.data = data;
            this.next = null;
        }
    }

    private final LinkedList bisaDiambil;
    private NodeAlasan headAlasan;
    private NodeAlasan tailAlasan;
    private int jumlahBelumBisa;

    public HasilRekomendasi() {
        this.bisaDiambil = new LinkedList();
        this.headAlasan = null;
        this.tailAlasan = null;
        this.jumlahBelumBisa = 0;
    }

    public void tambahBisaDiambil(MataKuliah mk) {
        bisaDiambil.addIfAbsent(mk);
    }

    public void tambahBelumBisaDiambil(AlasanPenolakan alasan) {
        if (alasan == null) {
            return;
        }
        NodeAlasan baru = new NodeAlasan(alasan);
        if (headAlasan == null) {
            headAlasan = baru;
            tailAlasan = baru;
        } else {
            tailAlasan.next = baru;
            tailAlasan = baru;
        }
        jumlahBelumBisa++;
    }

    public LinkedList getBisaDiambil() {
        return bisaDiambil;
    }

    public int getJumlahBelumBisa() {
        return jumlahBelumBisa;
    }

    /**
     * Mengembalikan array kode MK yang belum bisa diambil
     */
    public String[] getKodeBelumBisa() {
        String[] hasil = new String[jumlahBelumBisa];
        NodeAlasan curr = headAlasan;
        int i = 0;
        while (curr != null) {
            hasil[i++] = curr.data.getMataKuliah().getKode();
            curr = curr.next;
        }
        return hasil;
    }

    /**
     * Mengembalikan array ringkasan alasan penolakan
     */
    public String[] getAlasanBelumBisa() {
        String[] hasil = new String[jumlahBelumBisa];
        NodeAlasan curr = headAlasan;
        int i = 0;
        while (curr != null) {
            hasil[i++] = curr.data.getRingkasanAlasan();
            curr = curr.next;
        }
        return hasil;
    }
}