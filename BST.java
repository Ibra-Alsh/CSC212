// Linked implementation of ADT Binary Search Tree (Lecture 25-27), with a generic key.
// It is the BST from class, but the key can be any Comparable type (Integer, String,
// VehicleType, IDateTime, ITimeSlot), so keys are compared only with compareTo.
// For every node N: keys in N's left subtree are smaller than N's key, keys in its right
// subtree are bigger. Keys are unique. Like the other ADTs, there is a "current" node.
public class BST<K extends Comparable<K>, T> implements IBST<K, T> {
    BSTNode<K, T> root, current;
    int size; // number of keys, changed by insert and removeKey

    /** Creates a new instance of BST */
    public BST() {
        root = current = null;
        size = 0;
    }

    public boolean empty() {
        return root == null;
    }

    // The number of keys is kept in a field, so the tree is not traversed. O(1)
    public int size() {
        return size;
    }

    // requires: not empty. Returns the data of current.
    public T retrieve() {
        return current.data;
    }

    // Search for tkey from the root: go left if tkey is smaller than the node's key, right if bigger.
    // Found: current = that node, return true.
    // Not found: current = q, the last node visited, return false. O(h)
    public boolean findKey(K tkey) {
        BSTNode<K, T> p = root, q = root;
        if (empty())
            return false;
        while (p != null) {
            q = p;
            if (tkey.compareTo(p.key) == 0) {
                current = p;
                return true;
            }
            else if (tkey.compareTo(p.key) < 0)
                p = p.left;
            else
                p = p.right;
        }
        current = q;
        return false;
    }

    // Duplicate key: return false, and the tree and current stay as they were.
    // Otherwise the new node is added as a leaf under the node findKey stopped at,
    // and becomes current. O(h)
    public boolean insert(K k, T val) {
        BSTNode<K, T> p, q = current;
        if (findKey(k)) {
            current = q;   // findKey() modified current
            return false;  // key already in the BST
        }
        p = new BSTNode<K, T>(k, val);
        if (empty()) {
            root = current = p;
        }
        else {
            // current is pointing to parent of the new key
            if (k.compareTo(current.key) < 0)
                current.left = p;
            else
                current.right = p;
            current = p;
        }
        size++;
        return true;
    }

    // Remove the node with key k. Not found: return false, nothing changes.
    // Found: return true, and current = root.
    //   Case 1, no children:   unlink it from its parent.
    //   Case 2, one child:     the child (with its whole subtree) takes its place.
    //   Case 3, two children:  copy the key and data of the in-order SUCCESSOR (the smallest
    //                          key in the right subtree) into it, then delete the successor's node.
    // O(h)
    public boolean removeKey(K k) {
        BSTNode<K, T> p = root;
        BSTNode<K, T> q = null; // Parent of p
        boolean found = false;
        // Search for k
        while ((p != null) && (!found)) {
            int res = k.compareTo(p.key);
            if (res < 0) {
                q = p;
                p = p.left;
            } else if (res > 0) {
                q = p;
                p = p.right;
            } else // Found the key
                found = true;
        }
        if (found) {
            // Check the three cases
            if ((p.left != null) && (p.right != null)) { // Case 3: two children
                // Search for the min in the right subtree
                BSTNode<K, T> min = p.right;
                q = p;
                while (min.left != null) {
                    q = min;
                    min = min.left;
                }
                p.key = min.key;
                p.data = min.data;
                deleteNode(min, q);
            }
            else // case 1 and 2
                deleteNode(p, q);
            size--;
            current = root;
            return true;
        }
        return false; // Not found
    }

    // Deletes n, which has at most one child (case 1 or 2). parent is n's parent, null if n is
    // the root. n's child (or null, for a leaf) takes n's place.
    private void deleteNode(BSTNode<K, T> n, BSTNode<K, T> parent) {
        BSTNode<K, T> child;
        if (n.left != null)
            child = n.left;
        else
            child = n.right;
        if (parent == null) { // No parent for n, root must change
            root = child;
        } else {
            // In case 3, when the successor is p's right child, parent.key was just
            // overwritten with n.key. compareTo gives 0, so this correctly goes right.
            if (n.key.compareTo(parent.key) < 0)
                parent.left = child;
            else
                parent.right = child;
        }
    }

    // Returns the data of all nodes in in-order (left subtree, node, right subtree),
    // which in a BST is increasing order of key. O(n)
    public LinkedList<T> inOrder() {
        LinkedList<T> list = new LinkedList<T>();
        inOrder(root, list);
        return list;
    }

    // list.insert adds after current, and current is always the last node, so it adds at the end.
    private void inOrder(BSTNode<K, T> p, LinkedList<T> list) {
        if (p == null)
            return;
        inOrder(p.left, list);
        list.insert(p.data);
        inOrder(p.right, list);
    }

    // Returns, in increasing order of key, the data of every node with low <= key <= high.
    // Like inOrder, but the left subtree is visited only if the node's key is bigger than low,
    // and the right subtree only if the node's key is smaller than high. O(h + k)
    public LinkedList<T> rangeSearch(K low, K high) {
        LinkedList<T> list = new LinkedList<T>();
        rangeSearch(root, low, high, list);
        return list;
    }

    private void rangeSearch(BSTNode<K, T> p, K low, K high, LinkedList<T> list) {
        if (p == null)
            return;
        if (p.key.compareTo(low) > 0)
            rangeSearch(p.left, low, high, list);
        if (p.key.compareTo(low) >= 0 && p.key.compareTo(high) <= 0)
            list.insert(p.data);
        if (p.key.compareTo(high) < 0)
            rangeSearch(p.right, low, high, list);
    }

    // The number of nodes on the longest root-to-leaf path (0 if empty). O(n)
    public int height() {
        return height(root);
    }

    private int height(BSTNode<K, T> p) {
        if (p == null)
            return 0;
        return 1 + Math.max(height(p.left), height(p.right));
    }

    // The number of nodes visited by a search for tkey (one comparison per node, 0 if empty).
    // Same walk as findKey, but with its own pointer, so current does not move. O(h)
    public int nbKeyComp(K tkey) {
        int count = 0;
        BSTNode<K, T> p = root;
        while (p != null) {
            count++;
            if (tkey.compareTo(p.key) == 0)
                return count;
            else if (tkey.compareTo(p.key) < 0)
                p = p.left;
            else
                p = p.right;
        }
        return count;
    }
}
