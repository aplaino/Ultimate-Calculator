package com.example.app;

import java.util.*;

public class StringTree {
    public static final class Node {
        public final String value;
        public Node left;
        public Node right;

        Node(String v) {
            this.value = v;
        }
    }

    private final Node root;

    StringTree(Node root) {
        this.root = root;
    }

    public Node root() {
        return root;
    }

    public static StringTree fromLevelOrder(List<String> values) {
        if (values == null || values.isEmpty())
            throw new IllegalArgumentException("values is empty");
        if (values.get(0) == null)
            throw new IllegalArgumentException("root value cannot be null");

        Iterator<String> it = values.iterator();
        Node root = new Node(it.next());
        Queue<Node> q = new ArrayDeque<>();
        q.add(root);

        while (it.hasNext() && !q.isEmpty()) {
            Node cur = q.poll();

            // left child
            if (it.hasNext()) {
                String lv = it.next();
                if (lv != null) {
                    cur.left = new Node(lv);
                    q.add(cur.left);
                }
            }

            // right child
            if (it.hasNext()) {
                String rv = it.next();
                if (rv != null) {
                    cur.right = new Node(rv);
                    q.add(cur.right);
                }
            }
        }
        return new StringTree(root);
    }

    // Retrival
    public List<String> postorder() {
        List<String> out = new ArrayList<>();
        postorder(root, out);
        return out;
    }

    private void postorder(Node n, List<String> out) {
        if (n == null)
            return;
        postorder(n.left, out);
        postorder(n.right, out);
        out.add(n.value);
    }

    public List<String> levelOrder() {
        List<String> out = new ArrayList<>();
        Queue<Node> q = new ArrayDeque<>();
        if (root != null)
            q.add(root);
        while (!q.isEmpty()) {
            Node n = q.poll();
            out.add(n.value);
            if (n.left != null)
                q.add(n.left);
            if (n.right != null)
                q.add(n.right);
        }
        return out;
    }
}
