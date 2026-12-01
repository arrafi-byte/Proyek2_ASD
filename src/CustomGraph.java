/**
 * Directed Graph menggunakan Adjacency List berbasis CustomLinkedList (dibangun dari nol).
 * Menyimpan simpul MataKuliah beserta daftar kode MK prasyarat langsungnya.
 */
public class CustomGraph {

    private static class Vertex {
        final MataKuliah mataKuliah;
        final CustomLinkedList<String> prasyarat;

        Vertex(MataKuliah mataKuliah) {
            this.mataKuliah = mataKuliah;
            this.prasyarat = new CustomLinkedList<>();
        }
    }

    private final CustomLinkedList<Vertex> vertices;

    public CustomGraph() {
        this.vertices = new CustomLinkedList<>();
    }

    public void addMataKuliah(MataKuliah mk) {
        if (mk == null || findVertex(mk.getKode()) != null) {
            return;
        }
        vertices.add(new Vertex(mk));
    }

    /**
     * Menambahkan sisi prasyarat: kodePrasyarat -> kodeMK.
     */
    public void addPrasyarat(String kodePrasyarat, String kodeMK) {
        Vertex targetVertex = findVertex(kodeMK);
        if (targetVertex == null || kodePrasyarat == null) {
            return;
        }
        if (!targetVertex.prasyarat.contains(kodePrasyarat)) {
            targetVertex.prasyarat.add(kodePrasyarat);
        }
    }

    public MataKuliah getMataKuliah(String kodeMK) {
        Vertex v = findVertex(kodeMK);
        return v != null ? v.mataKuliah : null;
    }

    public CustomLinkedList<String> getPrasyarat(String kodeMK) {
        Vertex v = findVertex(kodeMK);
        return v != null ? v.prasyarat : new CustomLinkedList<>();
    }

    public CustomLinkedList<MataKuliah> getAllMataKuliah() {
        CustomLinkedList<MataKuliah> result = new CustomLinkedList<>();
        CustomLinkedList.Node<Vertex> curr = vertices.getHead();
        while (curr != null) {
            result.add(curr.data.mataKuliah);
            curr = curr.next;
        }
        return result;
    }

    private Vertex findVertex(String kodeMK) {
        if (kodeMK == null) {
            return null;
        }
        CustomLinkedList.Node<Vertex> curr = vertices.getHead();
        while (curr != null) {
            if (curr.data.mataKuliah.getKode().equalsIgnoreCase(kodeMK)) {
                return curr.data;
            }
            curr = curr.next;
        }
        return null;
    }
}
