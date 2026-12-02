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

    public void clear() {
        root = null;
        size = 0;
    }

    //untuk menentukan besar kecil atau kiri kanan dari si parent sekaligus membuat node    
    public void insert(SlangEntry entry) {
        if (entry == null || entry.getSlang() == null || entry.getSlang().isBlank()) {
            return;
        }
        String key = entry.getSlang().trim().toLowerCase();

        //kalau node baru pertamakali ditambahkan (menambahkan root)
        if (root == null) {
            root = new Node(key, entry, BLACK, null);
            size = 1;
            return;
        }

        //mendeklarasikan variable
        Node current = root; //Pasti node paling atas
        Node parent = null;
        int cmp = 0;

        //buat menentukan abjad besar atau kecil dan menentukan parent yang mau diisi anaknya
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

        //Ngenaro anaknya dikiri atau kanan + membuat node baru untuk element yang baru diisi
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
        Node current = root; //Baper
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

    //untuk menyeimbangkan treenya dan memberikan warna merah dan hitam
    private void fixInsert(Node node) {
        while (node != null && node != root && colorOf(node.parent) == RED) { //melanggar aturan ortu merah anak merah
            Node parent = node.parent;
            Node grandParent = parent.parent;
            if (grandParent == null) {
                break;
            }

            if (parent == grandParent.left) { //apakah si BAPER = anak kiri dari MAGER?
                Node uncle = grandParent.right; //null
                if (colorOf(uncle) == RED) { //kalau paman merah
                    setColor(parent, BLACK);
                    setColor(uncle, BLACK);
                    setColor(grandParent, RED);
                    node = grandParent;
                } else { // kalau paman black atau null
                    if (node == parent.right) { //apakah si GHOSTING = anak kanan dari BAPER? (alias berbentuk zig-zag)
                        node = parent; // berubah jadi si BAPER
                        rotateLeft(node); //yang di rotate BAPER
                        parent = node.parent;
                        grandParent = parent != null ? parent.parent : null; //apakah parent dari BAPER = NULL?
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
    
    private void rotateLeft(Node x){
        if (x == null || x.right == null) {
            return;
        }
        Node y = x.right; //GHOSTING
        x.right = y.left; //kanannya si BAPER diubah jadi kirinya GHOSTING (tapi sekarang masih null)
        
        if (y.left != null) { 
            y.left.parent = x;
        }
        
        y.parent = x.parent; //Mengubah ortu dari GHOSTING jadi ortu dari BAPER yang dimana saat ini itu adalah MAGER
        if (x.parent == null) {
            root = y;
        } else if (x == x.parent.left) { // BAPER = anak kiri dari ortu BAPER? benar
            x.parent.left = y; //mengubah anak kiri MAGER jadi GHOSTING
        } else {
            x.parent.right = y;
        }
        y.left = x; //kirinya GHOSTING jadi si BAPER
        x.parent = y; //ortu BAPER jadi GHOSTING
    }

    private void rotateRight(Node y) {
        if (y == null || y.left == null) {
            return;
        }
        Node x = y.left; //X itu dijadikan kirinya si MAGER (dalam hal ini berupa GHOSTING)
        y.left = x.right; //kirinya MAGER GHOSTING diubah menjadi NULL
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