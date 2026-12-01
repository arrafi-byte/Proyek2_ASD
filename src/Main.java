import java.io.IOException;
import java.util.Scanner;

//Program utama Sistem Rekomendasi Pengambilan Mata Kuliah.
public class Main {

    private static final String DEFAULT_MATAKULIAH = "matakuliah.csv";
    private static final String DEFAULT_PRASYARAT = "prasyarat.csv";

    public static void main(String[] args) {
        try {
            if (args.length >= 1) {
                String fileMhs = args[0];
                String fileMk = args.length >= 2 ? args[1] : DEFAULT_MATAKULIAH;
                String filePrasyarat = args.length >= 3 ? args[2] : DEFAULT_PRASYARAT;
                jalankanRekomendasi(fileMk, filePrasyarat, fileMhs);
                return;
            }

            Graph graph = FileParser.loadGraph(DEFAULT_MATAKULIAH, DEFAULT_PRASYARAT);
            Scanner scanner = new Scanner(System.in);

            System.out.println("Sistem Rekomendasi Mata Kuliah");
            System.out.println("1. mhs_01.txt");
            System.out.println("2. mhs_02.txt");
            System.out.println("3. mhs_03.txt");
            System.out.println("4. Jalankan semua (mhs_01 - mhs_03)");
            System.out.print("Pilih menu (1-4): ");

            String pilihan = scanner.nextLine().trim();
            System.out.println();

            switch (pilihan) {
                case "1":
                    prosesDenganGraph(graph, "mhs_01.txt");
                    break;
                case "2":
                    prosesDenganGraph(graph, "mhs_02.txt");
                    break;
                case "3":
                    prosesDenganGraph(graph, "mhs_03.txt");
                    break;
                case "4":
                    String[] daftarFile = {"mhs_01.txt", "mhs_02.txt", "mhs_03.txt"};
                    for (int i = 0; i < daftarFile.length; i++) {
                        System.out.println("Hasil untuk: " + daftarFile[i]);
                        prosesDenganGraph(graph, daftarFile[i]);
                        System.out.println();
                    }
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
                    break;
            }
            scanner.close();
        } catch (IOException e) {
            System.err.println("Gagal membaca berkas: " + e.getMessage());
        }
    }

    public static void jalankanRekomendasi(String fileMk, String filePrasyarat, String fileMhs) throws IOException {
        Graph graph = FileParser.loadGraph(fileMk, filePrasyarat);
        prosesDenganGraph(graph, fileMhs);
    }

    private static void prosesDenganGraph(Graph graph, String fileMhs) throws IOException {
        FileParser.DataMahasiswa dataMhs = FileParser.parseMahasiswa(fileMhs, graph);
        RekomendasiEngine engine = new RekomendasiEngine();
        HasilRekomendasi hasil = engine.prosesRekomendasi(
                graph,
                dataMhs.getMkLulus(),
                dataMhs.getSemesterBerikutnya()
        );
        OutputFormatter.cetakOutput(
                hasil.getBisaDiambil(),
                hasil.getKodeBelumBisa(),
                hasil.getAlasanBelumBisa()
        );
    }
}