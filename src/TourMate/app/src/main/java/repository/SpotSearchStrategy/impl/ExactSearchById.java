package repository.SpotSearchStrategy.impl;

import java.util.ArrayList;
import java.util.List;

import model.Spot;
import repository.AVLTree;
import repository.SpotRepository;
import repository.SpotSearchStrategy.SearchStrategy;

/**
 * The ExactSearchById class implements the SearchStrategy interface to enable
 * searching for a specific Spot by its unique ID. It traverses an AVL tree
 * structure in the SpotRepository to locate the spot that matches the given ID.
 */
public class ExactSearchById implements SearchStrategy {

    /**
     * Search based on id
     * @param repository spotRepository singleton instance
     * @param query keyword string
     * @return one matched spot
     */
    @Override
    public List<Spot> search(SpotRepository repository, String query) {
        Spot spot = searchByIdHelper(repository.getAvlTree().getRoot(), Integer.parseInt(query));
        List<Spot> list = new ArrayList<>();
        list.add(spot);
        return list;
    }


    /**
     * Helper method to perform the spotId search and return the result
     * @param node spot avl tree root node
     * @param id target spot id
     * @return one matched spot
     */
    private Spot searchByIdHelper(AVLTree<Spot>.AVLNode node, int id) {
        if (node == null) {
            return null;
        }

        Spot leftSpot = searchByIdHelper(node.left, id);
        if (leftSpot != null) {
            return leftSpot;
        }

        if (node.value.getId() == id) {
            return node.value;
        }

        return searchByIdHelper(node.right, id);
    }
}
