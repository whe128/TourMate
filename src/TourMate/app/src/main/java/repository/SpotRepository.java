package repository;

import android.content.Context;
import java.util.*;
import model.Spot;
import repository.SpotSearchStrategy.SearchStrategy;

/**
 * The SpotRepository class serves as a data layer for managing Spot objects within an AVL tree structure.
 * It provides methods for loading Spot data, performing search operations with different strategies,
 * and retrieving Spot objects sorted by distance. This class follows the singleton pattern to ensure a
 * single instance throughout the application.
 */
public class SpotRepository {
    private static final String SPOT_JSON_FILE = "spot.json";

    private static SpotRepository instance;

    // AVL Tree to store Spot objects
    private final AVLTree<Spot> avlTree;

    // Private constructor for singleton pattern
    private SpotRepository() {
        avlTree = new AVLTree<>();
    }

    /**
     * Returns the singleton instance of SpotRepository.
     *
     * @return the single instance of SpotRepository
     */
    public static SpotRepository getInstance() {
        if (instance == null) {
            instance = new SpotRepository();
        }
        return instance;
    }

    /**
     * Loads Spot data from a JSON file when the application starts.
     *
     * @param context the application context
     */
    public void loadData(Context context) {
        if (avlTree.isEmpty()) {
            String jsonString = JSONUtils.loadJSONFromAsset(context, SPOT_JSON_FILE);
            List<Spot> spotList = JSONUtils.parseJSON(jsonString, Spot.class);

            for (Spot spot : spotList) {
                avlTree.insert(spot);
            }
        }
    }

    /**
     * Performs a search on the SpotRepository using a specified strategy and query string.
     *
     * @param strategy the search strategy to apply
     * @param query the search query
     * @return a list of matching Spot objects
     */
    public List<Spot> search(SearchStrategy strategy, String query) {
        return strategy.search(this, query);
    }

    /**
     * Returns an iterator for in-order traversal of the AVL tree.
     *
     * @return an Iterator over Spot objects
     */
    public Iterator<Spot> getSpotIterator() {
        return avlTree.getIterator();
    }

    /**
     * Adds a new Spot to the AVL tree.
     *
     * @param spot the Spot object to add
     */
    public void addSpot(Spot spot) {
        avlTree.insert(spot);
    }

    /**
     * Returns the AVL tree used to store Spot objects.
     *
     * @return the AVL tree containing Spot objects
     */
    public AVLTree<Spot> getAvlTree() {
        return avlTree;
    }
}
