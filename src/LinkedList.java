public class LinkedList {
    Node head, tail;
    int size;

    public LinkedList(){
        head=tail=null;
        size=0;
    }
    public boolean isEmpty(){
        return size==0;
    }
    public Node getHead(){
        return head;
    }
    public void addLast(MataKuliah data){
        Node baru = new Node(data);
        if(isEmpty()){
            head=baru;
            tail=baru;
        }else{
            tail.next=baru;
            tail=baru;
        }
        size++;
    }

    /**
     * Menambahkan MataKuliah di akhir list hanya jika belum ada (mencegah duplikasi).
     */
    public boolean addIfAbsent(MataKuliah data) {
        if (data == null || contains(data)) {
            return false;
        }
        addLast(data);
        return true;
    }
    
    public MataKuliah removeFirst(){
        if(!isEmpty()){
            MataKuliah hapus = head.data;
            head=head.next;
            size--;
            return hapus;
        }else{
            tail=null;
            return null;
        }
    }

    public boolean contains(MataKuliah data) {
        if (data == null) {
            return false;
        }
        Node current = head;
        while (current != null) {
            if (current.data.equals(data)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    public boolean containsByKode(String kode) {
        if (kode == null) {
            return false;
        }
        String target = kode.trim();
        Node current = head;
        while (current != null) {
            if (current.data.getKode().equalsIgnoreCase(target)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    public MataKuliah get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        Node current = head;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        return current.data;
    }
}
