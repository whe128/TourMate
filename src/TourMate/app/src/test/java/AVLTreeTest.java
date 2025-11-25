import org.junit.Before;
import org.junit.Test;
import repository.AVLTree;
import repository.Iterator;

import static org.junit.Assert.*;

/**
 * mainly test the function of AVL tree, insert, balance, traverse
 */
public class AVLTreeTest {
    AVLTree<Integer> avlTree;

    /**
     * set the new instance for each test
     */
    @Before
    public void before() {
        avlTree = new AVLTree<>();
    }

    /**
     * test the empty avl tree and test non-empty after insert
     */
    @Test
    public void testInsertAndIsEmpty() {
        assertTrue(avlTree.isEmpty());
        avlTree.insert(1);
        assertFalse(avlTree.isEmpty());
    }

    /**
     * test the order for traversal, is in ascending order
     */
    @Test
    public void testIterator() {
        //expected order
        int[] expect = {1, 2, 14, 44, 66, 72};
        avlTree.insert(1);
        avlTree.insert(66);
        avlTree.insert(2);
        avlTree.insert(44);
        avlTree.insert(72);
        avlTree.insert(14);


        Iterator<Integer> iterator = avlTree.getIterator();
        int i = 0;
        while (iterator.hasNext()) {
            int element = iterator.next();
            int expected = expect[i];
            i++;
            assertEquals(expected, element);
        }
    }

    /**
     * test add the same value into the tree (multiple), should ignore
     */
    @Test
    public void testInsertMultipleInsert() {
        //expected order, only has two
        int[] expect = {1, 2};

        avlTree.insert(1);
        avlTree.insert(1);
        avlTree.insert(2);

        Iterator<Integer> iterator = avlTree.getIterator();
        int i = 0;
        while (iterator.hasNext()) {
            int element = iterator.next();
            int expected = expect[i];
            i++;
            assertEquals(expected, element);
        }
    }

    /**
     * test the balancing of the tree, it will cause rotate. we can take the node
     * after rotate
     */
    @Test
    public void testBalance() {
        avlTree.insert(1);
        avlTree.insert(2);
        avlTree.insert(3);

        AVLTree<Integer>.AVLNode avlNode = avlTree.getRoot();

        assertEquals(Integer.valueOf(2),avlNode.value);
    }
}
