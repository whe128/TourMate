package repository.SpotSearchStrategy;

import java.util.List;
import model.Spot;
import repository.SpotRepository;

/**
 * Apply the strategy pattern to implement various queries about spot
 */
public interface SearchStrategy {


    /**
     * Query related spots
     *
     * @param repository spotRepository singleton instance
     * @param query keyword string
     * @return a list of related spot
     */
    List<Spot> search(SpotRepository repository, String query);
}
