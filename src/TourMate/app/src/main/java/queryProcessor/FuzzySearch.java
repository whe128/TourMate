package queryProcessor;
import model.Spot;
import org.apache.commons.text.similarity.FuzzyScore;
import repository.Iterator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.BiPredicate;

/**
 * The FuzzySearch class provides functionality for performing fuzzy searches on a collection of Spot objects.
 * It uses a fuzzy score threshold to determine whether a Spot's attributes, such as name or category, match
 * a given search expression. The class supports complex search conditions by using filtering and matching criteria
 * based on logical expressions.
 * Fuzzy matching is performed with Apache's FuzzyScore, and matching results are returned as a list of Spots that
 * satisfy the search criteria.
 */

public  class FuzzySearch {

    private final static int FUZZY_SEARCH_THRESHOLD = 9;

    /**
     * Performs a fuzzy search on the provided Spot iterator based on the given search expression.
     * It applies filtering and selection criteria defined within the SearchExp parameter.
     *
     * @param searchExp the search expression containing selection and filtering criteria
     * @param spotIterator an iterator over Spot objects to be searched
     * @return a list of Spot objects that match the search criteria, or an empty list if none match
     */
    // Method to perform fuzzy search on an AVL tree
    public static List<Spot> search(SearchExp searchExp, Iterator<Spot> spotIterator) {
        if (spotIterator == null || searchExp == null) {
            return Collections.emptyList();
        }

        SelectEXP selectEXP = searchExp.getSelectExp();
        FilterExp filterExp = searchExp.getFilterExp();

        //match the single attribute
        BiPredicate<Spot, String> matchAttribute = (spot, attribute) -> {
            attribute = attribute.toLowerCase(Locale.ENGLISH).trim();
            String name = spot.getName().toLowerCase(Locale.ENGLISH).trim();
            String category = spot.getCategory().toLowerCase(Locale.ENGLISH).trim();
            String location = spot.getLocation().toLowerCase(Locale.ENGLISH).trim();


            //first do the direct match, use contain
            if(name.contains(attribute) || category.contains(attribute) || location.contains(attribute)) {
                return true;
            } else {
                FuzzyScore fuzzyScore = new FuzzyScore(Locale.ENGLISH);

                // calculate the fuzzy number
                int scoreName = fuzzyScore.fuzzyScore(name, attribute);
                int scoreCategory = fuzzyScore.fuzzyScore(category, attribute);
                int scoreLocation = fuzzyScore.fuzzyScore(location, attribute);
                System.out.println(spot + " " + attribute + " " +scoreName + " " + scoreCategory + " " + scoreLocation );

                //if exceed the threshold, means it matched
                return scoreName >= FUZZY_SEARCH_THRESHOLD || scoreCategory >= FUZZY_SEARCH_THRESHOLD || scoreLocation >= FUZZY_SEARCH_THRESHOLD;
            }
        };


        //match filter exp, if match one, means match filter
        BiPredicate<Spot, List<String>> matchFilterExp = (spot, filterStringList) ->{
            for (String filter : filterStringList){
                //one not match, this and exp fail
                if(matchAttribute.test(spot, filter)){
                    return true;
                }
            }
            return false;
        };

        //match and exp, should match all attribute in andList
        BiPredicate<Spot, List<String>> matchAndExp = (spot, andStringList) ->{
            for (String select : andStringList){
                //one not match, this and exp fail
                if(!matchAttribute.test(spot, select)){
                    return false;
                }
            }
            return true;
        };

        //match select exp, just need match one of the andExp like(andExp or andExp or andExp)
        BiPredicate<Spot, List<AndExp>> matchSelectExp = (spot, andExpList)->{
            for (AndExp andExp : andExpList){
                if(matchAndExp.test(spot, andExp.getAndStringList())){
                    //match one of the andExp, return true
                    return true;
                }
            }
            //all not match
            return false;
        };

        List<Spot> matcheList = new ArrayList<>();
        //traverse all spot
        while(spotIterator.hasNext()){
            Spot spot = spotIterator.next();
            //first check the filter, quick--match the filter, not add into the list
            if(matchFilterExp.test(spot,filterExp.getFilterList())){
                continue;
            }

            //no select, means we choose all, just ignore the filter
            if(selectEXP.getAndExpList().isEmpty()){
                matcheList.add(spot);
                continue;
            }
            //if the selectExp is not empty, need to match.
            //match and exp
            //for each and exp, just match one,and the spot belongs to match
            //each and exp, their relation is or
            if(matchSelectExp.test(spot, selectEXP.getAndExpList())){
                matcheList.add(spot);
            }
        }

        return matcheList;
    }
}
