/**
 * Model data untuk satu mata kuliah wajib.
 * Merepresentasikan data dari matakuliah.csv: kode, nama, SKS, semester, dan tipe semester (Ganjil/Genap/Keduanya).
 */
public class MataKuliah {
    private final String kode;
    private final String nama;
    private final int sks;
    private final int semester;
    private final String tipeSemester;

    public MataKuliah(String kode, String nama, int sks, int semester, String tipeSemester) {
        this.kode = kode;
        this.nama = nama;
        this.sks = sks;
        this.semester = semester;
        this.tipeSemester = tipeSemester;
    }

    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    public int getSks() {
        return sks;
    }

    public int getSemester() {
        return semester;
    }

    public String getTipeSemester() {
        return tipeSemester;
    }

    @Override
    public String toString() {
        return kode + " - " + nama + " (" + sks + " SKS, Sem " + semester + ", " + tipeSemester + ")";
    }
}
