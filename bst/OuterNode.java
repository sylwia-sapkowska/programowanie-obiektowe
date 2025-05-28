public class OuterNode<T extends Comparable<T>> implements Node<T> {
    @Override
    public Node<T> insert(T value) {
        return new InnerNode<T>(value);
    }

    @Override
    public String toString() {
        return "";
    }
}