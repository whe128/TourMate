package repository.SpotSearchStrategy.impl;


import java.util.ArrayList;
import java.util.List;
import model.Spot;
import repository.AVLTree;
import repository.SpotRepository;
import repository.SpotSearchStrategy.SearchStrategy;
/**
 * The ExactSearchByLocation class implements the SearchStrategy interface to
 * enable searching for spots based on their location. It traverses an AVL tree
 * structure in the SpotRepository to find spots that match a specified location.
 */
public class ExactSearchByLocation implements SearchStrategy {


    /**
     * Search based on location
     *
     * @param repository spotRepository singleton instance
     * @param query keyword string
     * @return the search result of list
     */
    @Override
    public List<Spot> search(SpotRepository repository, String query) {
        List<Spot> matchingSpots = new ArrayList<>();
        searchByLocationHelper(repository.getAvlTree().getRoot(), query, matchingSpots);
        return matchingSpots;
    }


    /**
     * Recursive search based on location
     *
     * @param node spot avl tree root node
     * @param location keywords
     * @param matchingSpots list to hold results
     */
    private void searchByLocationHelper(AVLTree<Spot>.AVLNode node, String location, List<Spot> matchingSpots) {
        if (node == null) {
            return;
        }

        searchByLocationHelper(node.left, location, matchingSpots);

        if (location.equals(node.value.getLocation())) {
            matchingSpots.add(node.value);
        }

        searchByLocationHelper(node.right, location, matchingSpots);
    }
}
