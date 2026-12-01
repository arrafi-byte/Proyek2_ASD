import java.io.IOException;

/**
 * Pengujian mandiri untuk FileParser dan OutputFormatter (Tugas Orang 2).
 * Menguji parsing matakuliah.csv, prasyarat.csv, dan mhs_01.txt..mhs_03.txt
 * ke dalam Graph dan LinkedList buatan Orang 1, serta memverifikasi tampilan output.
 */
public class TestFileParser {

    public static void main(String[] args) throws IOException {
        Graph graph = FileParser.loadGraph("matakuliah.csv", "prasyarat.csv");
        assertTrue(graph.getJumlahMataKuliah() == 37, "Jumlah MK wajib harus 37");
        int totalRelasi = 0;
        LinkedList semuaMK = graph.getAllMataKuliah();
        Node curr = semuaMK.head;
        while (curr != null) {
            totalRelasi += graph.getPrasyarat(curr.data.getKode()).size;
            curr = curr.next;
        }
        assertTrue(totalRelasi == 19, "Jumlah relasi prasyarat harus 19");
        assertTrue(graph.getPrasyarat("PAW").containsByKode("IMK"), "Prasyarat langsung PAW harus IMK");
        assertTrue(graph.getPrasyarat("IMK").containsByKode("SO"), "Prasyarat langsung IMK harus SO");
        assertTrue(graph.getPrasyarat("AL").containsByKode("KAL"), "Prasyarat langsung AL harus KAL");

        // Uji parsing seluruh berkas mhs_xx.txt ke struktur data Orang 1
        FileParser.DataMahasiswa mhs1 = FileParser.parseMahasiswa("mhs_01.txt", graph);
        assertTrue("genap".equalsIgnoreCase(mhs1.getSemesterBerikutnya()), "mhs_01 harus genap");
        assertTrue(mhs1.getMkLulus().size == 7, "mhs_01 harus memuat 7 MK lulus");

        FileParser.DataMahasiswa mhs2 = FileParser.parseMahasiswa("mhs_02.txt", graph);
        assertTrue("ganjil".equalsIgnoreCase(mhs2.getSemesterBerikutnya()), "mhs_02 harus ganjil");
        assertTrue(mhs2.getMkLulus().size == 20, "mhs_02 harus memuat 20 MK lulus");

        FileParser.DataMahasiswa mhs3 = FileParser.parseMahasiswa("mhs_03.txt", graph);
        assertTrue("ganjil".equalsIgnoreCase(mhs3.getSemesterBerikutnya()), "mhs_03 harus ganjil");
        assertTrue(mhs3.getMkLulus().size == 28, "mhs_03 harus memuat 28 MK lulus");

        // Simulasi dummy sementara (Fase 2) untuk memverifikasi format tampilan OutputFormatter
        tampilkanDemo("mhs_01.txt", mhs1,
                buildDummyList(graph, new String[]{
                        "BD", "PLAN", "SO", "MD", "AL", "EP", "BING", "PANC", "KWU", "KWN", "CAP"
                }),
                new String[]{"PAW", "DAA", "KI", "KALJ", "SKR"},
                new String[]{
                        OutputFormatter.formatAlasanPrasyarat(new String[]{"SO", "IMK"}),
                        OutputFormatter.formatAlasanPrasyarat(new String[]{"PLAN", "ASD"}),
                        OutputFormatter.formatAlasanPrasyarat(new String[]{"SO", "JK"}),
                        OutputFormatter.formatAlasanPrasyarat(new String[]{"AL", "KA"}),
                        "belum lulus semua MK wajib (29 MK belum lulus)"
                });

        tampilkanDemo("mhs_02.txt", mhs2,
                buildDummyList(graph, new String[]{"PAPB", "MPPI", "BIND", "PKL"}),
                new String[]{"JK", "IMK", "JN", "KG", "JST", "SI", "SKR"},
                new String[]{
                        OutputFormatter.formatAlasanPrasyarat(new String[]{"SO"}),
                        OutputFormatter.formatAlasanPrasyarat(new String[]{"SO"}),
                        OutputFormatter.formatAlasanPrasyarat(new String[]{"SO", "JK"}),
                        OutputFormatter.formatAlasanPrasyarat(new String[]{"SO", "IMK"}),
                        OutputFormatter.formatAlasanPrasyarat(new String[]{"KALJ"}),
                        OutputFormatter.formatAlasanPrasyarat(new String[]{"KALJ"}),
                        "belum lulus semua MK wajib (16 MK belum lulus)"
                });

        tampilkanDemo("mhs_03.txt", mhs3,
                buildDummyList(graph, new String[]{
                        "PAPB", "JN", "KG", "JST", "SI", "MPPI", "BIND", "PKL"
                }),
                new String[]{"SKR"},
                new String[]{"belum lulus semua MK wajib (8 MK belum lulus)"});

        System.out.println("SEMUA PENGUJIAN PARSER & FORMATTER (ORANG 2) BERHASIL!");
    }

    private static LinkedList buildDummyList(Graph graph, String[] codes) {
        LinkedList list = new LinkedList();
        for (int i = 0; i < codes.length; i++) {
            MataKuliah mk = graph.findMataKuliah(codes[i]);
            if (mk != null) {
                list.addIfAbsent(mk);
            }
        }
        return list;
    }

    private static void tampilkanDemo(
            String file,
            FileParser.DataMahasiswa mhs,
            LinkedList bisaDiambil,
            String[] kodeBelumBisa,
            String[] alasanBelumBisa) {
        System.out.println("==================================================");
        System.out.println("UJI PARSER & FORMATTER: " + file
                + " (semester=" + mhs.getSemesterBerikutnya()
                + ", lulus=" + mhs.getMkLulus().size + " MK)");
        System.out.println("==================================================");
        OutputFormatter.cetakOutput(bisaDiambil, kodeBelumBisa, alasanBelumBisa);
        System.out.println();
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError(msg);
        }
    }
}
