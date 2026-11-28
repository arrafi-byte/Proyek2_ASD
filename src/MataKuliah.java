public class MataKuliah {
    private String kode;
    private String nama;
    private int sks;
    private int semester;
    private String penawaran;// ganjil/ genap

    public MataKuliah(String kode, String nama, int sks, int semester, String penawaran){
        this.kode = kode;
        this.nama=nama;
        this.sks=sks;
        this.semester=semester;
        this.penawaran=penawaran;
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

    public String getPenawaran() {
        return penawaran;
    }

    /**
     * Mengecek apakah MK ditawarkan pada semester target ("ganjil"/"genap"),
     * termasuk menangani MK dengan penawaran "Keduanya" (seperti Skripsi).
     */
    public boolean ditawarkanDi(String semesterTarget) {
        if (semesterTarget == null) {
            return false;
        }
        return penawaran.equalsIgnoreCase("Keduanya")
                || penawaran.equalsIgnoreCase(semesterTarget.trim());
    }
}
