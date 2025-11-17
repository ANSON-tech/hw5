package problem1;

import java.util.*;

/**
 * CS526 - HW5 Problem 1
 * Binary Search Tree (BST) with ADTs:
 *  - Node ADT
 *  - BST ADT: add(value), delete(value), findNode(value), printTree()
 *
 * Demo:
 *  - Random input size in [5, 50], unique values in [1, 1000]
 *  - Print initial tree (structure + traversals)
 *  - Exercise add/delete with tree printed after each op
 *  - Exercise findNode with one positive + one negative case (guaranteed)
 *
 * How to run:
 *   javac HW5Problem1BST.java
 *   java HW5Problem1BST
 *   # or with deterministic seed:
 *   java HW5Problem1BST 1763129972934
 */
public class HW5Problem1BST {

    /** -------- Node ADT -------- */
    static class Node {
        int val;
        Node left, right;
        Node(int v) { this.val = v; }
    }

    /** -------- BST ADT -------- */
    static class BST {
        private Node root;

        /** Add Node(Value) */
        public void add(int value) {
            root = addRec(root, value);
        }
        private Node addRec(Node cur, int value) {
            if (cur == null) return new Node(value);
            if (value < cur.val) cur.left = addRec(cur.left, value);
            else if (value > cur.val) cur.right = addRec(cur.right, value);
            // duplicates ignored; could also store frequency if required
            return cur;
        }

        /** FindNode(Value): returns node or null */
        public Node findNode(int value) {
            Node cur = root;
            while (cur != null) {
                if (value == cur.val) return cur;
                cur = (value < cur.val) ? cur.left : cur.right;
            }
            return null;
        }

        /** Delete Node(Value) */
        public void delete(int value) {
            root = deleteRec(root, value);
        }
        private Node deleteRec(Node cur, int value) {
            if (cur == null) return null;

            if (value < cur.val) {
                cur.left = deleteRec(cur.left, value);
            } else if (value > cur.val) {
                cur.right = deleteRec(cur.right, value);
            } else {
                // found node
                if (cur.left == null && cur.right == null) {
                    return null; // leaf
                } else if (cur.left == null) {
                    return cur.right; // only right child
                } else if (cur.right == null) {
                    return cur.left; // only left child
                } else {
                    // two children: replace with inorder successor (min of right subtree)
                    Node succ = cur.right;
                    while (succ.left != null) succ = succ.left;
                    cur.val = succ.val;
                    cur.right = deleteRec(cur.right, succ.val);
                }
            }
            return cur;
        }

        /** PrintTree(): pretty print structure + traversals */
        public void printTree() {
            System.out.println("BST (sideways):");
            printRec(root, 0);
            System.out.println();
            System.out.println("In-order: " + inOrder());
            System.out.println("Pre-order: " + preOrder());
            System.out.println("Post-order: " + postOrder());
            System.out.println();
        }
        private void printRec(Node node, int depth) {
            if (node == null) return;
            printRec(node.right, depth + 1);
            System.out.println("  ".repeat(depth) + node.val);
            printRec(node.left, depth + 1);
        }

        private List<Integer> inOrder() {
            List<Integer> res = new ArrayList<>();
            inOrderRec(root, res);
            return res;
        }
        private void inOrderRec(Node n, List<Integer> out) {
            if (n == null) return;
            inOrderRec(n.left, out);
            out.add(n.val);
            inOrderRec(n.right, out);
        }

        private List<Integer> preOrder() {
            List<Integer> res = new ArrayList<>();
            preOrderRec(root, res);
            return res;
        }
        private void preOrderRec(Node n, List<Integer> out) {
            if (n == null) return;
            out.add(n.val);
            preOrderRec(n.left, out);
            preOrderRec(n.right, out);
        }

        private List<Integer> postOrder() {
            List<Integer> res = new ArrayList<>();
            postOrderRec(root, res);
            return res;
        }
        private void postOrderRec(Node n, List<Integer> out) {
            if (n == null) return;
            postOrderRec(n.left, out);
            postOrderRec(n.right, out);
            out.add(n.val);
        }

        public boolean isEmpty() { return root == null; }
    }

    /** -------- Demo Driver -------- */
    public static void main(String[] args) {
        // Optional deterministic seed via arg[0]; else use currentTimeMillis
        long seed = (args.length > 0) ? Long.parseLong(args[0]) : System.currentTimeMillis();
        Random rnd = new Random(seed);

        int n = 5 + rnd.nextInt(46); // [5, 50]
        int low = 1, high = 1000;

        // Use a LinkedHashSet to keep insertion order (helps reproducibility)
        Set<Integer> inputSet = new LinkedHashSet<>();
        while (inputSet.size() < n) {
            inputSet.add(low + rnd.nextInt(high));
        }

        System.out.println("Random seed: " + seed);
        System.out.println("Input size n = " + n + " (values in [1,1000])");
        System.out.println("Input set: " + inputSet);

        BST bst = new BST();
        for (int v : inputSet) bst.add(v);

        System.out.println("\n--- Initial Tree ---");
        bst.printTree();

        // --- Exercise add(value) ---
        System.out.println("--- Exercise add(value) ---");
        int adds = 2;
        for (int i = 0; i < adds; i++) {
            int toAdd;
            do { toAdd = low + rnd.nextInt(high); } while (inputSet.contains(toAdd));
            System.out.println("Add " + toAdd);
            bst.add(toAdd);
            inputSet.add(toAdd);
            bst.printTree();
        }

        // --- Exercise delete(value) ---
        System.out.println("--- Exercise delete(value) ---");
        int deletes = 2;
        List<Integer> current = new ArrayList<>(inputSet);
        Collections.shuffle(current, rnd);
        for (int i = 0; i < deletes && !current.isEmpty(); i++) {
            int toDel = current.get(i);
            System.out.println("Delete " + toDel);
            bst.delete(toDel);
            inputSet.remove(toDel);
            bst.printTree();
        }

        // --- Exercise findNode(value) ---
        // Guarantee one positive (in tree) and one negative (not in tree)
        System.out.println("--- Exercise findNode(value) ---");
        if (inputSet.isEmpty() || bst.isEmpty()) {
            System.out.println("Tree is empty; skip findNode demo.");
        } else {
            // Positive: pick a value guaranteed to be present
            int posTarget = inputSet.iterator().next();
            Node pos = bst.findNode(posTarget);
            System.out.println("Find " + posTarget + " => " + (pos != null ? "FOUND" : "NOT FOUND"));

            // Negative: pick a value guaranteed to be absent
            int negTarget;
            Random rnd2 = new Random(seed ^ 0x9E3779B97F4A7C15L); // separated PRNG for reproducibility
            do {
                negTarget = low + rnd2.nextInt(high);
            } while (inputSet.contains(negTarget));
            Node neg = bst.findNode(negTarget);
            System.out.println("Find " + negTarget + " => " + (neg != null ? "FOUND" : "NOT FOUND"));
        }
    }
}
