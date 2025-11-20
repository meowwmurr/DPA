package dsa;

import java.util.ArrayList;
import java.util.List;

public class AVLTree<K extends Comparable<? super K>> {

    public static class Node<K> {
        K key;
        List<Integer> ids;
        Node<K> left;
        Node<K> right;
        Node<K> parent;
        int height;

        Node(K key, int id, Node<K> parent) {
            this.key = key;
            this.ids = new ArrayList<>();
            this.ids.add(id);
            this.parent = parent;
            this.height = 1;
        }
    }

    private Node<K> root;

    private int height(Node<K> n) {
        return n == null ? 0 : n.height;
    }

    private void updateHeight(Node<K> n) {
        n.height = Math.max(height(n.left), height(n.right)) + 1;
    }

    private int balanceFactor(Node<K> n) {
        return (n == null) ? 0 : height(n.left) - height(n.right);
    }

    private Node<K> rotateRight(Node<K> y) {
        Node<K> x = y.left;
        Node<K> T2 = x.right;

        x.right = y;
        y.left = T2;

        x.parent = y.parent;
        y.parent = x;
        if (T2 != null) {
            T2.parent = y;
        }

        updateHeight(y);
        updateHeight(x);

        if (x.parent == null) {
            root = x;
        } else if (x.parent.left == y) {
            x.parent.left = x;
        } else if (x.parent.right == y) {
            x.parent.right = x;
        }

        return x;
    }

    private Node<K> rotateLeft(Node<K> x) {
        Node<K> y = x.right;
        Node<K> T2 = y.left;

        y.left = x;
        x.right = T2;

        y.parent = x.parent;
        x.parent = y;
        if (T2 != null) {
            T2.parent = x;
        }

        updateHeight(x);
        updateHeight(y);

        if (y.parent == null) {
            root = y;
        } else if (y.parent.left == x) {
            y.parent.left = y;
        } else if (y.parent.right == x) {
            y.parent.right = y;
        }

        return y;
    }

    private Node<K> rebalance(Node<K> node) {
        updateHeight(node);
        int bf = balanceFactor(node);

        if (bf > 1) {
            if (balanceFactor(node.left) < 0) {
                rotateLeft(node.left);
            }
            return rotateRight(node);
        }

        if (bf < -1) {
            if (balanceFactor(node.right) > 0) {
                rotateRight(node.right);
            }
            return rotateLeft(node);
        }

        return node;
    }

    public void insert(K key, int id) {
        if (root == null) {
            root = new Node<>(key, id, null);
        } else {
            root = insert(root, key, id, null);
        }
    }

    private Node<K> insert(Node<K> node, K key, int id, Node<K> parent) {
        if (node == null) {
            Node<K> created = new Node<>(key, id, parent);
            if (parent == null) {
                root = created;
            }
            return created;
        }

        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = insert(node.left, key, id, node);
        } else if (cmp > 0) {
            node.right = insert(node.right, key, id, node);
        } else {
            node.ids.add(id);
            return node;
        }

        return rebalance(node);
    }

    public List<Integer> find(K key) {
        Node<K> n = root;
        while (n != null) {
            int cmp = key.compareTo(n.key);
            if (cmp == 0) {
                return new ArrayList<>(n.ids);
            } else if (cmp < 0) {
                n = n.left;
            } else {
                n = n.right;
            }
        }
        return new ArrayList<>();
    }

    public Node<K> lowerBound(K fromKey) {
        Node<K> curr = root;
        Node<K> candidate = null;

        while (curr != null) {
            int cmp = fromKey.compareTo(curr.key);
            if (cmp <= 0) {
                candidate = curr;
                curr = curr.left;
            } else {
                curr = curr.right;
            }
        }

        return candidate;
    }

    public Node<K> successor(Node<K> node) {
        if (node == null) return null;

        if (node.right != null) {
            Node<K> curr = node.right;
            while (curr.left != null) {
                curr = curr.left;
            }
            return curr;
        }

        Node<K> curr = node;
        Node<K> p = curr.parent;
        while (p != null && p.right == curr) {
            curr = p;
            p = p.parent;
        }
        return p;
    }

    public List<Integer> rangeQuery(K fromKey, K toKey) {
        List<Integer> result = new ArrayList<>();
        if (fromKey == null || toKey == null) return result;

        Node<K> node = lowerBound(fromKey);
        while (node != null && node.key.compareTo(toKey) <= 0) {
            result.addAll(node.ids);
            node = successor(node);
        }
        return result;
    }
}
