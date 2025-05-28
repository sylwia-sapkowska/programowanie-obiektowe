public class InnerNode<T extends Comparable<T>> implements Node<T> {
    private T value;
    private Node<T> left;
    private Node<T> right;

    public InnerNode(T value) {
        this.value = value;
        this.left = new OuterNode<>();
        this.right = new OuterNode<>();
    }

    @Override
    public Node<T> insert(T value) {
        if (value.compareTo(this.value) < 0) {
            left = left.insert(value);
        } else if (value.compareTo(this.value) > 0) {
            right = right.insert(value);
        } 
        return this;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(left.toString());
        sb.append(value.toString());
        sb.append(" ");
        sb.append(right.toString());
        return sb.toString();
    }
}