package repository;
import java.util.Stack;

/**
 * The AVLTree class represents a self-balancing binary search tree where the height difference
 * between left and right subtrees is maintained within a balance factor of 1. This class provides
 * methods to insert elements, check if the tree is empty, and obtain an iterator for in-order traversal.
 * The tree supports basic rotations (left and right) to ensure balance is maintained after each insertion.
 */
public class AVLTree<T extends Comparable<T>> {
    /**
     * Represents a node in the AVL tree.
     */
    public class AVLNode {
        public T value;
        public AVLNode left;
        public AVLNode right;
        int height;

        public AVLNode(T value) {
            this.value = value;
            this.height = 1; // Initial height of the new node is 1
        }
    }

    //the root node of the tree
    private AVLNode root;

    /**
     * Returns the height of a given node.
     *
     * @param node the node whose height is to be determined.
     * @return the height of the node, or 0 if the node is null.
     */
    private int height(AVLNode node) {
        return node == null ? 0 : node.height;
    }

    /**
     * Calculates the balance factor of a given node.
     *
     * @param node the node for which the balance factor is calculated.
     * @return the balance factor of the node, defined as the difference between
     *         the height of the left subtree and the height of the right subtree.
     */
    private int getBalance(AVLNode node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    /**
     * Performs a right rotation on the given node.
     *
     * @param node the node to rotate.
     * @return the new root of the rotated subtree.
     */
    private AVLNode rightRotate(AVLNode node) {
        AVLNode left = node.left;
        AVLNode lRight = left.right;

        left.right = node;
        node.left = lRight;

        node.height = Math.max(height(node.left), height(node.right)) + 1;
        left.height = Math.max(height(left.left), height(left.right)) + 1;

        return left;
    }

    /**
     * Performs a left rotation on the given node.
     *
     * @param node the node to rotate.
     * @return the new root of the rotated subtree.
     */
    private AVLNode leftRotate(AVLNode node) {
        AVLNode right = node.right;
        AVLNode rLeft = right.left;

        right.left = node;
        node.right = rLeft;

        node.height = Math.max(height(node.left), height(node.right)) + 1;
        right.height = Math.max(height(right.left), height(right.right)) + 1;

        return right;
    }


    /**
     * Inserts a new value into the AVL tree while maintaining the tree's balance.
     *
     * @param value the value to be inserted into the tree.
     */
    public void insert(T value) {
        root = insertNode(root, value);
    }

    /**
     * Inserts a new value into the AVL tree while maintaining the tree's balance.
     *
     * @param node the current node at which the value will be inserted. If the node is null,
     *             a new AVLNode will be created with the specified value.
     * @param value the value to be inserted into the AVL tree.
     * @return the updated node after insertion and balancing, which may be a new root if
     *         rotations are performed.
     */
    private AVLNode insertNode(AVLNode node, T value) {

        if (node == null) return new AVLNode(value);

        if (value.compareTo(node.value) < 0) {
            node.left = insertNode(node.left, value);
        }
        else if (value.compareTo(node.value) > 0) {
            node.right = insertNode(node.right, value);
        }
        else {
            return node;
        }

        node.height = 1 + Math.max(height(node.left), height(node.right));

        int balance = getBalance(node);

        if (balance > 1 && value.compareTo(node.left.value) < 0) {
            return rightRotate(node);
        }

        if (balance < -1 && value.compareTo(node.right.value) > 0) {
            return leftRotate(node);
        }

        if (balance > 1 && value.compareTo(node.left.value) > 0) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }

        if (balance < -1 && value.compareTo(node.right.value) < 0) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }

        return node;
    }


    /**
     * Checks if the AVL tree is empty.
     *
     * @return true if the tree is empty, false otherwise.
     */
    public boolean isEmpty() {
        return root == null;
    }

    /**
     * Returns the root node of the AVL tree.
     *
     * @return the root node.
     */
    // Get the root node (for external traversal)
    public AVLNode getRoot() {
        return root;
    }

    /**
     * Returns an iterator for in-order traversal of the AVL tree.
     *
     * @return an iterator that can be used to traverse the tree in in-order.
     */
    public Iterator<T> getIterator() {
        return new AVLTreeIterator();
    }


    /**
     * Iterator for traversing the AVL tree in in-order.
     */
    private class AVLTreeIterator implements Iterator{

        private Stack<AVLNode> stack = new Stack<>();
        private AVLNode currentNode = root;

        public AVLTreeIterator() {
            pushLeft(currentNode);
        }

        /**
         * Checks if there is a next element in the in-order traversal.
         *
         * @return true if there is a next element, false otherwise.
         */
        @Override
        public boolean hasNext() {
            return !stack.isEmpty();
        }

        /**
         * Returns the next element in the in-order traversal.
         *
         * @return the next element in the in-order traversal.
         */
        @Override
        public T next() {
            AVLNode node = stack.pop();
            if (node.right != null) {
                pushLeft(node.right);
            }
            return node.value;
        }

        /**
         * Pushes all left descendants of the given node onto the stack.
         *
         * @param node the node from which to push left descendants.
         */
        private void pushLeft(AVLNode node) {
            while (node != null) {
                stack.push(node);
                node = node.left;
            }
        }
    }
}


