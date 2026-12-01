import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Pembaca dan parser tiga berkas input sistem rekomendasi (Tugas Orang 2):
 * 1. matakuliah.csv (Kode;Nama;sks;semester;ganjil/genap)
 * 2. prasyarat.csv (prasyarat;matakuliah)
 * 3. mhs_xx.txt (semester_berikutnya=... dan lulus=...)
 *
 * Data hasil parsing dimasukkan langsung ke struktur data Graph dan LinkedList buatan Orang 1
 * tanpa menggunakan struktur data koleksi bawaan Java.
 */
public class FileParser {

    /**
     * Menyimpan hasil parsing berkas mhs_xx.txt:
     * target semester berikutnya, daftar kode MK lulus, serta objek MataKuliah lulus dalam LinkedList.
     */
    public static class DataMahasiswa {
        private final String semesterBerikutnya;
        private final String[] kodeLulus;
        private final LinkedList mkLulus;

        public DataMahasiswa(String semesterBerikutnya, String[] kodeLulus, LinkedList mkLulus) {
            this.semesterBerikutnya = semesterBerikutnya;
            this.kodeLulus = kodeLulus;
            this.mkLulus = mkLulus;
        }

        public String getSemesterBerikutnya() {
            return semesterBerikutnya;
        }

        public String[] getKodeLulus() {
            return kodeLulus;
        }

        public LinkedList getMkLulus() {
            return mkLulus;
        }
    }

    /**
     * Memuat seluruh mata kuliah dan relasi prasyarat ke dalam satu objek Graph baru.
     */
    public static Graph loadGraph(String fileMatakuliah, String filePrasyarat) throws IOException {
        Graph graph = new Graph();
        parseMataKuliah(fileMatakuliah, graph);
        parsePrasyarat(filePrasyarat, graph);
        return graph;
    }

    /**
     * Membaca matakuliah.csv dan memasukkan setiap simpul MataKuliah ke Graph.
     */
    public static void parseMataKuliah(String filePath, Graph graph) throws IOException {
        if (graph == null) {
            throw new IllegalArgumentException("Graph tidak boleh null.");
        }
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            String header = br.readLine();
            if (header == null) {
                throw new IOException("Berkas mata kuliah kosong: " + filePath);
            }

            int lineNum = 1;
            String line;
            while ((line = br.readLine()) != null) {
                lineNum++;
                String clean = stripBom(line).trim();
                if (clean.isEmpty()) {
                    continue;
                }

                String[] parts = clean.split(";");
                if (parts.length < 5) {
                    throw new IOException("Format baris tidak valid pada " + filePath + " baris " + lineNum);
                }

                String kode = parts[0].trim();
                String nama = parts[1].trim();
                int sks = Integer.parseInt(parts[2].trim());
                int semester = Integer.parseInt(parts[3].trim());
                String penawaran = parts[4].trim();

                graph.addMataKuliah(new MataKuliah(kode, nama, sks, semester, penawaran));
            }
        }
    }

    /**
     * Membaca prasyarat.csv dan menambahkan sisi prasyarat (prasyarat -> matakuliah) ke Graph.
     */
    public static void parsePrasyarat(String filePath, Graph graph) throws IOException {
        if (graph == null) {
            throw new IllegalArgumentException("Graph tidak boleh null.");
        }
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            String header = br.readLine();
            if (header == null) {
                throw new IOException("Berkas prasyarat kosong: " + filePath);
            }

            int lineNum = 1;
            String line;
            while ((line = br.readLine()) != null) {
                lineNum++;
                String clean = stripBom(line).trim();
                if (clean.isEmpty()) {
                    continue;
                }

                String[] parts = clean.split(";");
                if (parts.length < 2) {
                    throw new IOException("Format baris tidak valid pada " + filePath + " baris " + lineNum);
                }

                String kodePrasyarat = parts[0].trim();
                String kodeMK = parts[1].trim();
                if (!graph.addPrasyarat(kodePrasyarat, kodeMK)) {
                    throw new IOException("Relasi prasyarat gagal ditambahkan (" + kodePrasyarat
                            + " -> " + kodeMK + ") pada " + filePath + " baris " + lineNum);
                }
            }
        }
    }

    /**
     * Membaca mhs_xx.txt tanpa Graph (hanya menghasilkan semester_berikutnya dan kode MK lulus).
     */
    public static DataMahasiswa parseMahasiswa(String filePath) throws IOException {
        return parseMahasiswa(filePath, null);
    }

    /**
     * Membaca mhs_xx.txt dan memetakan MK yang sudah lulus ke LinkedList milik Orang 1 berdasarkan Graph.
     */
    public static DataMahasiswa parseMahasiswa(String filePath, Graph graph) throws IOException {
        String semesterBerikutnya = null;
        String rawLulus = "";

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                String clean = stripBom(line).trim();
                if (clean.isEmpty()) {
                    continue;
                }
                if (clean.startsWith("semester_berikutnya=")) {
                    semesterBerikutnya = clean.substring("semester_berikutnya=".length()).trim();
                } else if (clean.startsWith("lulus=")) {
                    rawLulus = clean.substring("lulus=".length()).trim();
                }
            }
        }

        if (semesterBerikutnya == null
                || (!semesterBerikutnya.equalsIgnoreCase("Ganjil")
                && !semesterBerikutnya.equalsIgnoreCase("Genap"))) {
            throw new IOException("Nilai semester_berikutnya tidak valid pada berkas: " + filePath);
        }

        String[] kodeLulus = splitAndDeduplicateCodes(rawLulus);
        LinkedList mkLulus = new LinkedList();
        if (graph != null) {
            for (int i = 0; i < kodeLulus.length; i++) {
                MataKuliah mk = graph.findMataKuliah(kodeLulus[i]);
                if (mk != null) {
                    mkLulus.addIfAbsent(mk);
                }
            }
        }

        return new DataMahasiswa(semesterBerikutnya, kodeLulus, mkLulus);
    }

    private static String[] splitAndDeduplicateCodes(String rawLulus) {
        if (rawLulus == null || rawLulus.isEmpty()) {
            return new String[0];
        }
        String[] tokens = rawLulus.split(",");
        String[] temp = new String[tokens.length];
        int count = 0;
        for (int i = 0; i < tokens.length; i++) {
            String code = tokens[i].trim();
            if (!code.isEmpty() && !containsIgnoreCase(temp, count, code)) {
                temp[count++] = code;
            }
        }
        String[] result = new String[count];
        for (int i = 0; i < count; i++) {
            result[i] = temp[i];
        }
        return result;
    }

    private static boolean containsIgnoreCase(String[] arr, int count, String target) {
        for (int i = 0; i < count; i++) {
            if (arr[i].equalsIgnoreCase(target)) {
                return true;
            }
        }
        return false;
    }

    private static String stripBom(String s) {
        if (s != null && !s.isEmpty() && s.charAt(0) == '\uFEFF') {
            return s.substring(1);
        }
        return s;
    }
}
