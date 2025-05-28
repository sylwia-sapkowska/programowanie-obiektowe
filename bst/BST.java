public class BST<T extends Comparable<T>> {
    private Node<T> root;

    public BST() {
        this.root = new OuterNode<>();
    }

    public void insert(T value) {
        root = root.insert(value);
    }

    @Override
    public String toString() {
        return root.toString().trim();
    }
}