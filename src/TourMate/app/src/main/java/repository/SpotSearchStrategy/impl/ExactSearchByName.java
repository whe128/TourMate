package repository.SpotSearchStrategy.impl;

import java.util.ArrayList;
import java.util.List;
import model.Spot;
import repository.AVLTree;
import repository.SpotRepository;
import repository.SpotSearchStrategy.SearchStrategy;

/**
 * The ExactSearchByName class implements the SearchStrategy interface to enable
 * searching for a specific Spot by its exact name. It traverses an AVL tree
 * structure in the SpotRepository to locate the spot that matches the provided name.
 */
public class ExactSearchByName implements SearchStrategy {


    /**
     * Search based on name
     *
     * @param repository spotRepository singleton instance
     * @param query keyword string
     * @return return a target spot
     */
    @Override
    public List<Spot> search(SpotRepository repository, String query) {
        List<Spot> list = new ArrayList<>();
        Spot spot = exactSearchHelper(repository.getAvlTree().getRoot(), query);
        list.add(spot);
        return list;
    }


    /**
     * Helper method to perform the exact search
     *
     * @param node spot AVL tree root node
     * @param name keywords
     * @return result
     */
    private Spot exactSearchHelper(AVLTree<Spot>.AVLNode node, String name) {
        if (node == null) {
            return null;
        }

        int cmp = name.compareTo(node.value.getName());
        if (cmp < 0) {
            return exactSearchHelper(node.left, name);
        } else if (cmp > 0) {
            return exactSearchHelper(node.right, name);
        } else {
            return node.value;
        }
    }
}
