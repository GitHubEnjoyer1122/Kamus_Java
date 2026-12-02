package com.mycompany.kamus;

import java.util.ArrayList;
import java.util.List;

public class RedBlackTree {

    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private static class Node {
        String key; // slang dalam lowercase untuk pengurutan & pencarian konsisten
        SlangEntry value;
        Node left;
        Node right;
        Node parent;
        boolean color;

        Node(String key, SlangEntry value, boolean color, Node parent) {
            this.key = key;
            this.value = value;
            this.color = color;
            this.parent = parent;
        }
    }

    private Node root;
    private int size;

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return root == null;
    }
//tes no tis
    public void clear() {
        root = null;
        size = 0;
    }

    public void insert(SlangEntry entry) {
        if (entry == null || entry.getSlang() == null || entry.getSlang().isBlank()) {
            return;
        }
        String key = entry.getSlang().trim().toLowerCase();

        if (root == null) {
            root = new Node(key, entry, BLACK, null);
            size = 1;
            return;
        }

        Node current = root;
        Node parent = null;
        int cmp = 0;

        while (current != null) {
            parent = current;
            cmp = key.compareTo(current.key);
            if (cmp < 0) {
                current = current.left;
            } else if (cmp > 0) {
                current = current.right;
            } else {
                // Jika kunci slang sudah ada, perbarui nilainya
                current.value = entry;
                return;
            }
        }

        Node newNode = new Node(key, entry, RED, parent);
        if (cmp < 0) {
            parent.left = newNode;
        } else {
            parent.right = newNode;
        }
        size++;
        fixInsert(newNode);
    }

    public SlangEntry search(String slangKey) {
        if (slangKey == null) {
            return null;
        }
        String key = slangKey.trim().toLowerCase();
        Node current = root;
        while (current != null) {
            int cmp = key.compareTo(current.key);
            if (cmp < 0) {
                current = current.left;
            } else if (cmp > 0) {
                current = current.right;
            } else {
                return current.value;
            }
        }
        return null;
    }

    public List<SlangEntry> inOrderTraversal() {
        List<SlangEntry> result = new ArrayList<>();
        inOrderHelper(root, result);
        return result;
    }

    private void inOrderHelper(Node node, List<SlangEntry> out) {
        if (node == null) {
            return;
        }
        inOrderHelper(node.left, out);
        out.add(node.value);
        inOrderHelper(node.right, out);
    }

    private void fixInsert(Node node) {
        while (node != null && node != root && colorOf(node.parent) == RED) {
            Node parent = node.parent;
            Node grandParent = parent.parent;
            if (grandParent == null) {
                break;
            }

            if (parent == grandParent.left) {
                Node uncle = grandParent.right;
                if (colorOf(uncle) == RED) {
                    setColor(parent, BLACK);
                    setColor(uncle, BLACK);
                    setColor(grandParent, RED);
                    node = grandParent;
                } else {
                    if (node == parent.right) {
                        node = parent;
                        rotateLeft(node);
                        parent = node.parent;
                        grandParent = parent != null ? parent.parent : null;
                    }
                    setColor(parent, BLACK);
                    if (grandParent != null) {
                        setColor(grandParent, RED);
                        rotateRight(grandParent);
                    }
                }
            } else {
                Node uncle = grandParent.left;
                if (colorOf(uncle) == RED) {
                    setColor(parent, BLACK);
                    setColor(uncle, BLACK);
                    setColor(grandParent, RED);
                    node = grandParent;
                } else {
                    if (node == parent.left) {
                        node = parent;
                        rotateRight(node);
                        parent = node.parent;
                        grandParent = parent != null ? parent.parent : null;
                    }
                    setColor(parent, BLACK);
                    if (grandParent != null) {
                        setColor(grandParent, RED);
                        rotateLeft(grandParent);
                    }
                }
            }
        }
        if (root != null) {
            root.color = BLACK;
        }
    }

    private void rotateLeft(Node x) {
        if (x == null || x.right == null) {
            return;
        }
        Node y = x.right;
        x.right = y.left;
        if (y.left != null) {
            y.left.parent = x;
        }
        y.parent = x.parent;
        if (x.parent == null) {
            root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }
        y.left = x;
        x.parent = y;
    }

    private void rotateRight(Node y) {
        if (y == null || y.left == null) {
            return;
        }
        Node x = y.left;
        y.left = x.right;
        if (x.right != null) {
            x.right.parent = y;
        }
        x.parent = y.parent;
        if (y.parent == null) {
            root = x;
        } else if (y == y.parent.right) {
            y.parent.right = x;
        } else {
            y.parent.left = x;
        }
        x.right = y;
        y.parent = x;
    }

    private boolean colorOf(Node node) {
        return node == null ? BLACK : node.color;
    }

    private void setColor(Node node, boolean color) {
        if (node != null) {
            node.color = color;
        }
    }
}