/**
 * Engine utama Algoritma Rekomendasi Pengambilan Mata Kuliah (Tugas Orang 3).
 *
 * Fitur utama:
 * 1. Filter mata kuliah berdasarkan status kelulusan (belum lulus) dan penawaran semester berikutnya (Ganjil/Genap/Keduanya).
 * 2. Validasi prasyarat berantai (transitive prerequisite check) menggunakan DFS pada graf prasyarat
 *    dan mencatat seluruh prasyarat dalam rantai yang belum lulus sebagai alasan penolakan.
 * 3. Validasi aturan khusus Skripsi (SKR): hanya dapat diambil jika seluruh MK wajib lainnya sudah lulus.
 */
public class RekomendasiEngine {

    private static final String KODE_SKRIPSI = "SKR";

    /**
     * Menghasilkan rekomendasi MK yang bisa diambil dan belum bisa diambil untuk semester berikutnya.
     *
     * @param graph              Graf mata kuliah dan prasyarat (CustomGraph)
     * @param mkLulus            Daftar kode MK yang telah lulus ditempuh mahasiswa
     * @param semesterBerikutnya Target semester berikutnya ("Ganjil" atau "Genap")
     * @return HasilRekomendasi berisi daftar MK bisa diambil dan belum bisa diambil beserta alasannya
     */
    public HasilRekomendasi prosesRekomendasi(
            Graph graph,
            LinkedList mkLulus,
            String semesterBerikutnya) {

        HasilRekomendasi hasil = new HasilRekomendasi();
        if (graph == null || semesterBerikutnya == null) {
            return hasil;
        }

        LinkedList daftarLulus = mkLulus != null ? mkLulus : new LinkedList();
        LinkedList semuaMK = graph.getAllMataKuliah();

        Node curr = semuaMK.getHead();
        while (curr != null) {
            MataKuliah mk = curr.data;
            curr = curr.next;

            // 1. Abaikan MK yang sudah lulus
            if (daftarLulus.containsByKode(mk.getKode())) {
                continue;
            }

            // 2. Filter MK yang ditawarkan pada semester berikutnya (Ganjil/Genap atau Keduanya)
            if (!mk.ditawarkanDi(semesterBerikutnya)) {
                continue;
            }

            // 3. Aturan khusus Skripsi: wajib lulus seluruh MK wajib lainnya
            if (isSkripsi(mk)) {
                LinkedList mkWajibBelumLulus = cariMkWajibBelumLulus(semuaMK, daftarLulus, mk.getKode());
                if (mkWajibBelumLulus.isEmpty()) {
                    hasil.tambahBisaDiambil(mk);
                } else {
                    hasil.tambahBelumBisaDiambil(new AlasanPenolakan(mk, mkWajibBelumLulus, true));
                }
                continue;
            }

            // 4. Validasi prasyarat berantai (DFS post-order agar prasyarat paling awal tercatat lebih dulu)
            LinkedList prasyaratBelumLulus = new LinkedList();
            LinkedList visited = new LinkedList();
            kumpulkanPrasyaratBelumLulus(graph, mk.getKode(), daftarLulus, visited, prasyaratBelumLulus);

            if (prasyaratBelumLulus.isEmpty()) {
                hasil.tambahBisaDiambil(mk);
            } else {
                hasil.tambahBelumBisaDiambil(new AlasanPenolakan(mk, prasyaratBelumLulus, false));
            }
        }

        return hasil;
    }

    private boolean isSkripsi(MataKuliah mk) {
        return KODE_SKRIPSI.equalsIgnoreCase(mk.getKode());
    }


    /**
     * Menelusuri seluruh rantai prasyarat dari kodeMK secara rekursif (DFS post-order).
     * Prasyarat yang lebih awal dalam rantai akan dimasukkan terlebih dahulu ke daftar belumLulus.
     */
    private void kumpulkanPrasyaratBelumLulus(
            Graph graph,
            String kodeMK,
            LinkedList daftarLulus,
            LinkedList visited,
            LinkedList belumLulus) {

        LinkedList prasyaratLangsung = graph.getPrasyarat(kodeMK);
        Node curr = prasyaratLangsung.getHead();

        while (curr != null) {
            MataKuliah mkPrasyarat = curr.data;
            curr = curr.next;

            if (!visited.containsByKode(mkPrasyarat.getKode())) {
                visited.addLast(mkPrasyarat);

                // Telusuri prasyarat dari mkPrasyarat terlebih dahulu (berantai)
                kumpulkanPrasyaratBelumLulus(graph, mkPrasyarat.getKode(), daftarLulus, visited, belumLulus);

                // Catat jika mkPrasyarat belum lulus
                if (!daftarLulus.containsByKode(mkPrasyarat.getKode())) {
                    belumLulus.addIfAbsent(mkPrasyarat);
                }
            }
        }
    }

    /**
     * Mengumpulkan seluruh kode MK wajib (selain Skripsi) yang belum lulus.
     */
    private LinkedList cariMkWajibBelumLulus(
            LinkedList semuaMK,
            LinkedList daftarLulus,
            String kodeSkripsi) {

        LinkedList belumLulus = new LinkedList();
        Node curr = semuaMK.getHead();
        while (curr != null) {
            MataKuliah mk = curr.data;
            curr = curr.next;

            if (!mk.getKode().equalsIgnoreCase(kodeSkripsi) && !daftarLulus.containsByKode(mk.getKode())) {
                belumLulus.addLast(mk);
            }
        }
        return belumLulus;
    }
}
