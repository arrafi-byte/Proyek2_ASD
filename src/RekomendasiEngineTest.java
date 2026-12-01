import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Pengujian mandiri untuk RekomendasiEngine (Orang 3).
 * Menguji seluruh file mhs_01.txt, mhs_02.txt, mhs_03.txt serta skenario ekstrem (Fase 3).
 */
public class RekomendasiEngineTest {

    public static void main(String[] args) throws IOException {
        CustomGraph graph = loadGraph("matakuliah.csv", "prasyarat.csv");
        RekomendasiEngine engine = new RekomendasiEngine();

        // 1. Uji dengan mhs_01.txt, mhs_02.txt, mhs_03.txt
        String[] sampleFiles = {"mhs_01.txt", "mhs_02.txt", "mhs_03.txt"};
        for (String file : sampleFiles) {
            System.out.println("==================================================");
            System.out.println("PENGUJIAN BERKAS: " + file);
            System.out.println("==================================================");
            MahasiswaInput mhs = loadMahasiswa(file);
            HasilRekomendasi hasil = engine.prosesRekomendasi(graph, mhs.mkLulus, mhs.semesterBerikutnya);
            cetakHasil(hasil);
        }

        // 2. Uji Edge Cases (Fase 3)
        ujiMahasiswaBaru(graph, engine);
        ujiPrasyaratBerantai(graph, engine);
        ujiAturanKhususSkripsi(graph, engine);

        System.out.println("\nSEMUA PENGUJIAN & ASSERTION BERHASIL!");
    }

    private static void ujiMahasiswaBaru(CustomGraph graph, RekomendasiEngine engine) {
        System.out.println("\n==================================================");
        System.out.println("EDGE CASE 1: Mahasiswa Baru (Belum Ada MK Lulus, Ganjil)");
        System.out.println("==================================================");
        CustomLinkedList<String> kosong = new CustomLinkedList<>();
        HasilRekomendasi hasil = engine.prosesRekomendasi(graph, kosong, "Ganjil");

        assertTrue(hasil.getBisaDiambil().contains(graph.getMataKuliah("PDAS")), "PDAS harus bisa diambil");
        assertTrue(hasil.getBisaDiambil().contains(graph.getMataKuliah("KAL")), "KAL harus bisa diambil");
        assertFalse(hasil.getBisaDiambil().contains(graph.getMataKuliah("ASD")), "ASD tidak boleh bisa diambil");
        assertFalse(hasil.getBisaDiambil().contains(graph.getMataKuliah("SKR")), "SKR tidak boleh bisa diambil");

        cetakHasil(hasil);
    }

    private static void ujiPrasyaratBerantai(CustomGraph graph, RekomendasiEngine engine) throws IOException {
        System.out.println("\n==================================================");
        System.out.println("EDGE CASE 2: Validasi Prasyarat Berantai (mhs_01.txt)");
        System.out.println("==================================================");
        MahasiswaInput mhs1 = loadMahasiswa("mhs_01.txt");
        HasilRekomendasi hasil = engine.prosesRekomendasi(graph, mhs1.mkLulus, mhs1.semesterBerikutnya);

        assertAlasan(hasil, "PAW", "belum lulus SO, IMK");
        assertAlasan(hasil, "KI", "belum lulus SO, JK");
        assertAlasan(hasil, "KALJ", "belum lulus AL, KA");
        assertAlasan(hasil, "DAA", "belum lulus PLAN, ASD");
        System.out.println("Assertion prasyarat berantai PAW, KI, KALJ, DAA: OK");
    }

    private static void ujiAturanKhususSkripsi(CustomGraph graph, RekomendasiEngine engine) {
        System.out.println("\n==================================================");
        System.out.println("EDGE CASE 3: Aturan Khusus Skripsi (Kurang 1 MK vs Lulus Semua)");
        System.out.println("==================================================");
        CustomLinkedList<MataKuliah> semuaMK = graph.getAllMataKuliah();

        // 3a. Kurang 1 MK wajib (PKL belum lulus)
        CustomLinkedList<String> kurangSatu = new CustomLinkedList<>();
        CustomLinkedList.Node<MataKuliah> curr = semuaMK.getHead();
        while (curr != null) {
            String kode = curr.data.getKode();
            if (!kode.equalsIgnoreCase("SKR") && !kode.equalsIgnoreCase("PKL")) {
                kurangSatu.add(kode);
            }
            curr = curr.next;
        }
        HasilRekomendasi hasilKurang = engine.prosesRekomendasi(graph, kurangSatu, "Ganjil");
        assertFalse(hasilKurang.getBisaDiambil().contains(graph.getMataKuliah("SKR")),
                "SKR tidak boleh bisa diambil jika masih kurang 1 MK wajib");
        assertAlasan(hasilKurang, "SKR", "belum lulus semua MK wajib (1 MK belum lulus)");
        System.out.println("3a (Kurang 1 MK wajib -> SKR ditolak): OK");

        // 3b. Lulus semua MK wajib (seluruh MK selain SKR lulus)
        kurangSatu.add("PKL");
        HasilRekomendasi hasilLengkapGanjil = engine.prosesRekomendasi(graph, kurangSatu, "Ganjil");
        HasilRekomendasi hasilLengkapGenap = engine.prosesRekomendasi(graph, kurangSatu, "Genap");
        assertTrue(hasilLengkapGanjil.getBisaDiambil().contains(graph.getMataKuliah("SKR")),
                "SKR harus bisa diambil di semester Ganjil jika semua MK wajib lulus");
        assertTrue(hasilLengkapGenap.getBisaDiambil().contains(graph.getMataKuliah("SKR")),
                "SKR harus bisa diambil di semester Genap jika semua MK wajib lulus");
        System.out.println("3b (Lulus semua MK wajib -> SKR bisa diambil di Ganjil/Genap): OK");
    }

    private static void assertAlasan(HasilRekomendasi hasil, String kodeMK, String expectedAlasan) {
        CustomLinkedList.Node<AlasanPenolakan> curr = hasil.getBelumBisaDiambil().getHead();
        while (curr != null) {
            if (curr.data.getMataKuliah().getKode().equalsIgnoreCase(kodeMK)) {
                String actual = curr.data.getRingkasanAlasan();
                if (!expectedAlasan.equals(actual)) {
                    throw new AssertionError("Alasan untuk " + kodeMK + " diharapkan '" + expectedAlasan + "', tetapi '" + actual + "'");
                }
                return;
            }
            curr = curr.next;
        }
        throw new AssertionError("MK " + kodeMK + " tidak ditemukan di daftar belum bisa diambil");
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError(msg);
        }
    }

    private static void assertFalse(boolean cond, String msg) {
        if (cond) {
            throw new AssertionError(msg);
        }
    }

    private static void cetakHasil(HasilRekomendasi hasil) {
        System.out.println("Daftar MK yang bisa diambil:");
        CustomLinkedList.Node<MataKuliah> nodeBisa = hasil.getBisaDiambil().getHead();
        int no = 1;
        while (nodeBisa != null) {
            MataKuliah mk = nodeBisa.data;
            System.out.printf("%2d. %-5s %-42s %d SKS%n", no++, mk.getKode(), mk.getNama(), mk.getSks());
            nodeBisa = nodeBisa.next;
        }

        System.out.println("\nDaftar MK yang belum bisa diambil semester depan:");
        CustomLinkedList.Node<AlasanPenolakan> nodeBelum = hasil.getBelumBisaDiambil().getHead();
        while (nodeBelum != null) {
            AlasanPenolakan ap = nodeBelum.data;
            System.out.println(ap.getMataKuliah().getKode() + ": " + ap.getRingkasanAlasan());
            nodeBelum = nodeBelum.next;
        }
    }

    private static CustomGraph loadGraph(String mkFile, String prasyaratFile) throws IOException {
        CustomGraph graph = new CustomGraph();
        try (BufferedReader br = new BufferedReader(new FileReader(mkFile))) {
            String line = br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(";");
                MataKuliah mk = new MataKuliah(
                        parts[0].trim(),
                        parts[1].trim(),
                        Integer.parseInt(parts[2].trim()),
                        Integer.parseInt(parts[3].trim()),
                        parts[4].trim()
                );
                graph.addMataKuliah(mk);
            }
        }
        try (BufferedReader br = new BufferedReader(new FileReader(prasyaratFile))) {
            String line = br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(";");
                graph.addPrasyarat(parts[0].trim(), parts[1].trim());
            }
        }
        return graph;
    }

    private static class MahasiswaInput {
        String semesterBerikutnya;
        CustomLinkedList<String> mkLulus = new CustomLinkedList<>();
    }

    private static MahasiswaInput loadMahasiswa(String path) throws IOException {
        MahasiswaInput mhs = new MahasiswaInput();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("semester_berikutnya=")) {
                    mhs.semesterBerikutnya = line.substring("semester_berikutnya=".length()).trim();
                } else if (line.startsWith("lulus=")) {
                    String listStr = line.substring("lulus=".length()).trim();
                    if (!listStr.isEmpty()) {
                        String[] codes = listStr.split(",");
                        for (String code : codes) {
                            String trimmed = code.trim();
                            if (!trimmed.isEmpty()) {
                                mhs.mkLulus.add(trimmed);
                            }
                        }
                    }
                }
            }
        }
        return mhs;
    }
}
