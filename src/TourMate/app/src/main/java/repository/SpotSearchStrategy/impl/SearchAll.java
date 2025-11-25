package repository.SpotSearchStrategy.impl;

import java.util.ArrayList;
import java.util.List;
import model.Spot;
import repository.Iterator;
import repository.SpotRepository;
import repository.SpotSearchStrategy.SearchStrategy;

/**
 * The SearchAll class implements the SearchStrategy interface to retrieve all spots
 * in the SpotRepository. It iterates over the AVL tree structure and returns a list
 * of all Spot objects.
 */
public class SearchAll implements SearchStrategy {


    /**
     * Search all spots
     *
     * @param repository spotRepository singleton instance
     * @param query keyword string
     * @return a list contains all 100 spots data
     */
    @Override
    public List<Spot> search(SpotRepository repository, String query) {
        List<Spot> spotList = new ArrayList<>();
        Iterator<Spot> iterator = repository.getAvlTree().getIterator();

        while (iterator.hasNext()) {
            spotList.add(iterator.next());
        }
        return spotList;
    }
}
