package control.impl;


import java.util.Collections;
import control.DAO;
import queryProcessor.FuzzySearch;
import queryProcessor.Parser;
import queryProcessor.Tokenizer;
import model.Spot;
import repository.SpotRepository;
import repository.SpotSearchStrategy.impl.ExactSearchByCategory;
import repository.SpotSearchStrategy.impl.ExactSearchById;
import repository.SpotSearchStrategy.impl.ExactSearchByName;
import repository.SpotSearchStrategy.impl.SearchAll;

import android.content.Context;
import java.util.List;
/**
 * SpotDAO is a Data Access Object (DAO) class that manages data operations related to a Spot.
 * It relies on the SpotRepository to load, retrieve, and query Spot information, allowing users
 * to find Spots based on a variety of conditions within an application.
 */
public class SpotDAO implements DAO<Spot> {
    SpotRepository spotRepository;
    Parser parser;

    /**
     * Loads spot data from the repository.
     * @param context the context required to initialize the repository.
     */
    @Override
    public void loadItem(Context context) {
        spotRepository = SpotRepository.getInstance();
        if (spotRepository != null) {
            spotRepository.loadData(context);
        }
    }

    /**
     * Empty implementation for saving spot data.
     * @param context the context required to save data.
     * Note: Method is currently not implemented.
     */
    @Override
    public void saveItem(Context context) { }

    /**
     * Retrieves all spot items using a general search.
     * @return a list of all spots, or an empty list if the repository is not initialized.
     */
    @Override
    public List<Spot> getAllItem() {
        if (spotRepository != null) {
            return spotRepository.search(new SearchAll(), null);
        }
        return Collections.emptyList();
    }

    /**
     * Retrieves a spot by its ID.
     * @param id the ID of the spot to retrieve.
     * @return the spot with the specified ID, or null if the repository is not initialized or the spot is not found.
     */
    Spot getSpotById(int id) {
        if (spotRepository != null) {
            return spotRepository.search(new ExactSearchById(), id + "").get(0);
        }
        return null;
    }

    /**
     * Retrieves a spot by its name.
     * @param name the name of the spot to retrieve.
     * @return the spot with the specified name, or null if the repository is not initialized or the spot is not found.
     */
    Spot getSpotByName(String name) {
        if (spotRepository != null) {
            return spotRepository.search(new ExactSearchByName(), name).get(0);
        }
        return null;
    }

    /**
     * Retrieves a list of spots by category.
     * @param category the category to search spots by.
     * @return a list of spots matching the specified category, or null if the repository is not initialized.
     */
    List<Spot> getSpotByCategory(String category) {
        if (spotRepository != null) {
            return spotRepository.search(new ExactSearchByCategory(), category);
        }
        return null;
    }

    /**
     * Retrieves a list of spots by a search query using a parser.
     * @param search the search query to parse and use for searching.
     * @return a list of spots matching the parsed search criteria.
     */
    List<Spot> getSpotBySearch(String search) {
        Tokenizer tokenizer = new Tokenizer(search);
        parser = new Parser(tokenizer);
        return FuzzySearch.search(parser.parserSearchExp(), spotRepository.getSpotIterator());
    }
}
