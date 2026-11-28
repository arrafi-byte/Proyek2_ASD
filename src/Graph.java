public class Graph {
    /**
     * Simpul graf (Adjacency List) yang menyimpan satu MataKuliah,
     * daftar prasyarat langsungnya, serta pointer ke Vertex berikutnya.
     */
    public static class Vertex {
        public MataKuliah mataKuliah;
        public LinkedList prasyarat;
        public Vertex next;

        public Vertex(MataKuliah mataKuliah) {
            this.mataKuliah = mataKuliah;
            this.prasyarat = new LinkedList();
            this.next = null;
        }
    }
    
    private Vertex head;
    private Vertex tail;
    private int jumlahVertex;
    
    public Graph() {
        this.head = null;
        this.tail = null;
        this.jumlahVertex = 0;
    }
    
    public int getJumlahMataKuliah() {
        return jumlahVertex;
    }

    private Vertex findVertex(String kode) {
        if (kode == null) {
            return null;
        }
        String target = kode.trim();
        Vertex current = head;
        while (current != null) {
            if (current.mataKuliah.getKode().equalsIgnoreCase(target)) {
                return current;
            }
            current = current.next;
        }
        return null;
    }
    /**
     * Menambahkan simpul MataKuliah baru di akhir daftar Vertex (diabaikan jika kode sudah ada).
     */
    public void addMataKuliah(MataKuliah mk) {
        if (mk == null || findVertex(mk.getKode()) != null) {
            return;
        }
        Vertex newVertex = new Vertex(mk);
        if (head == null) {
            head = newVertex;
            tail = newVertex;
        } else {
            tail.next = newVertex;
            tail = newVertex;
        }
        jumlahVertex++;
    }

    /**
     * Menambahkan relasi prasyarat sesuai urutan kolom prasyarat.csv (prasyarat;matakuliah).
     * Di dalam graf, edge disimpan dengan arah: kodeMK -> kodePrasyarat
     * agar penelusuran prasyarat berantai (seperti PAW -> IMK -> SO) mudah dilakukan dengan BFS.
     */
    public boolean addPrasyarat(String kodePrasyarat, String kodeMK) {
        Vertex vertexMK = findVertex(kodeMK);
        Vertex vertexPrasyarat = findVertex(kodePrasyarat);

        if (vertexMK == null || vertexPrasyarat == null) {
            return false;
        }

        vertexMK.prasyarat.addIfAbsent(vertexPrasyarat.mataKuliah);
        return true;
    }

    //Mencari objek MataKuliah berdasarkan kode (case-insensitive).
    public MataKuliah findMataKuliah(String kode) {
        Vertex vertex = findVertex(kode);
        return vertex != null ? vertex.mataKuliah : null;
    }

    public LinkedList getPrasyarat(String kodeMK) {
        Vertex vertex = findVertex(kodeMK);
        if (vertex == null) {
            return new LinkedList();
        }
        return vertex.prasyarat;
    }

    public LinkedList getAllMataKuliah() {
        LinkedList semuaMK = new LinkedList();
        Vertex current = head;
        while (current != null) {
            semuaMK.addLast(current.mataKuliah);
            current = current.next;
        }
        return semuaMK;
    }
}
