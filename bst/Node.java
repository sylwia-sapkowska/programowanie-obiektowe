public interface Node<T extends Comparable<T>> {
    public Node<T> insert(T value);
    
    @Override
    public String toString();  
}