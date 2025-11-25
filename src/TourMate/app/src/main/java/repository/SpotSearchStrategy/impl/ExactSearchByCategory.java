package repository.SpotSearchStrategy.impl;

import java.util.ArrayList;
import java.util.List;
import model.Spot;
import repository.AVLTree;
import repository.SpotRepository;
import repository.SpotSearchStrategy.SearchStrategy;

/**
 * The ExactSearchByCategory class implements the SearchStrategy interface
 * to provide functionality for searching spots based on their category.
 * It traverses an AVL tree structure within the SpotRepository to find
 * spots that match a specified category.
 */
public class ExactSearchByCategory implements SearchStrategy {


    /**
     * Search based on category
     * @param repository spotRepository singleton instance
     * @param query keyword string
     * @return a list of spots under target category
     */
    @Override
    public List<Spot> search(SpotRepository repository, String query) {

        List<Spot> matchingSpots = new ArrayList<>();
        searchByCategoryHelper(repository.getAvlTree().getRoot(), query, matchingSpots);
        return matchingSpots;
    }


    /**
     * Helper method to perform the category search and return the result
     * @param node one matched spot
     * @param category target category
     * @param matchingSpots result list
     */
    private void searchByCategoryHelper(AVLTree<Spot>.AVLNode node, String category, List<Spot> matchingSpots) {
        if (node == null) {
            return;
        }

        searchByCategoryHelper(node.left, category, matchingSpots);

        if (category.equals(node.value.getCategory())) {
            matchingSpots.add(node.value);
        }

        searchByCategoryHelper(node.right, category, matchingSpots);
    }
}
