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
            CustomGraph graph,
            CustomLinkedList<String> mkLulus,
            String semesterBerikutnya) {

        HasilRekomendasi hasil = new HasilRekomendasi();
        if (graph == null || semesterBerikutnya == null) {
            return hasil;
        }

        CustomLinkedList<String> daftarLulus = mkLulus != null ? mkLulus : new CustomLinkedList<>();
        CustomLinkedList<MataKuliah> semuaMK = graph.getAllMataKuliah();

        CustomLinkedList.Node<MataKuliah> curr = semuaMK.getHead();
        while (curr != null) {
            MataKuliah mk = curr.data;
            curr = curr.next;

            // 1. Abaikan MK yang sudah lulus
            if (sudahLulus(mk.getKode(), daftarLulus)) {
                continue;
            }

            // 2. Filter MK yang ditawarkan pada semester berikutnya (Ganjil/Genap atau Keduanya)
            if (!ditawarkanDiSemester(mk, semesterBerikutnya)) {
                continue;
            }

            // 3. Aturan khusus Skripsi: wajib lulus seluruh MK wajib lainnya
            if (isSkripsi(mk)) {
                CustomLinkedList<String> mkWajibBelumLulus = cariMkWajibBelumLulus(semuaMK, daftarLulus, mk.getKode());
                if (mkWajibBelumLulus.isEmpty()) {
                    hasil.tambahBisaDiambil(mk);
                } else {
                    hasil.tambahBelumBisaDiambil(new AlasanPenolakan(mk, mkWajibBelumLulus, true));
                }
                continue;
            }

            // 4. Validasi prasyarat berantai (DFS post-order agar prasyarat paling awal tercatat lebih dulu)
            CustomLinkedList<String> prasyaratBelumLulus = new CustomLinkedList<>();
            CustomLinkedList<String> visited = new CustomLinkedList<>();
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

    private boolean ditawarkanDiSemester(MataKuliah mk, String semesterBerikutnya) {
        String tipe = mk.getTipeSemester();
        if (tipe == null) {
            return false;
        }
        return tipe.equalsIgnoreCase(semesterBerikutnya.trim()) || tipe.equalsIgnoreCase("Keduanya");
    }

    private boolean sudahLulus(String kodeMK, CustomLinkedList<String> daftarLulus) {
        CustomLinkedList.Node<String> curr = daftarLulus.getHead();
        while (curr != null) {
            if (curr.data != null && curr.data.equalsIgnoreCase(kodeMK)) {
                return true;
            }
            curr = curr.next;
        }
        return false;
    }

    /**
     * Menelusuri seluruh rantai prasyarat dari kodeMK secara rekursif (DFS post-order).
     * Prasyarat yang lebih awal dalam rantai akan dimasukkan terlebih dahulu ke daftar belumLulus.
     */
    private void kumpulkanPrasyaratBelumLulus(
            CustomGraph graph,
            String kodeMK,
            CustomLinkedList<String> daftarLulus,
            CustomLinkedList<String> visited,
            CustomLinkedList<String> belumLulus) {

        CustomLinkedList<String> prasyaratLangsung = graph.getPrasyarat(kodeMK);
        CustomLinkedList.Node<String> curr = prasyaratLangsung.getHead();

        while (curr != null) {
            String kodePrasyarat = curr.data;
            curr = curr.next;

            if (!sudahDikunjungi(kodePrasyarat, visited)) {
                visited.add(kodePrasyarat);

                // Telusuri prasyarat dari kodePrasyarat terlebih dahulu (berantai)
                kumpulkanPrasyaratBelumLulus(graph, kodePrasyarat, daftarLulus, visited, belumLulus);

                // Catat jika kodePrasyarat belum lulus
                if (!sudahLulus(kodePrasyarat, daftarLulus)) {
                    belumLulus.add(kodePrasyarat);
                }
            }
        }
    }

    private boolean sudahDikunjungi(String kode, CustomLinkedList<String> visited) {
        CustomLinkedList.Node<String> curr = visited.getHead();
        while (curr != null) {
            if (curr.data != null && curr.data.equalsIgnoreCase(kode)) {
                return true;
            }
            curr = curr.next;
        }
        return false;
    }

    /**
     * Mengumpulkan seluruh kode MK wajib (selain Skripsi) yang belum lulus.
     */
    private CustomLinkedList<String> cariMkWajibBelumLulus(
            CustomLinkedList<MataKuliah> semuaMK,
            CustomLinkedList<String> daftarLulus,
            String kodeSkripsi) {

        CustomLinkedList<String> belumLulus = new CustomLinkedList<>();
        CustomLinkedList.Node<MataKuliah> curr = semuaMK.getHead();
        while (curr != null) {
            MataKuliah mk = curr.data;
            curr = curr.next;

            if (!mk.getKode().equalsIgnoreCase(kodeSkripsi) && !sudahLulus(mk.getKode(), daftarLulus)) {
                belumLulus.add(mk.getKode());
            }
        }
        return belumLulus;
    }
}
