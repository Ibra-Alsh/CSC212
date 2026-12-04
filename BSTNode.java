// A BST node (Lecture 25-27): a key, its data, and links to the left and right children.
// The key can be any Comparable type.
public class BSTNode<K extends Comparable<K>, T> {
    public K key;
    public T data;
    public BSTNode<K, T> left, right;

    /** Creates a new instance of BSTNode */
    public BSTNode(K k, T val) {
        key = k;
        data = val;
        left = right = null;
    }
}
