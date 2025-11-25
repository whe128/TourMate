import org.junit.Before;
import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import model.Spot;
import repository.JSONUtils;
import repository.SpotRepository;
import repository.SpotSearchStrategy.impl.ExactSearchByCategory;
import repository.SpotSearchStrategy.impl.ExactSearchById;
import repository.SpotSearchStrategy.impl.ExactSearchByLocation;
import repository.SpotSearchStrategy.impl.ExactSearchByName;
import repository.SpotSearchStrategy.impl.SearchAll;

/**
 * This class contains unit tests for the SpotRepository class,
 * testing the various search strategies for spots,
 * as well as retrieving all spots.
 * <p>
 * The class uses JUnit to perform tests and verifies correct functionality of the repository methods
 * based on predefined spot data loaded from a JSON file in the test resources.
 */
public class SpotRepositoryTest {

    private SpotRepository spotRepository;

    /**
     * Sets up the test environment by initializing the SpotRepository instance
     * and populating it with spot data loaded from a JSON file.
     */
    @Before
    public void before() {
        spotRepository = SpotRepository.getInstance();

        String json = JSONUtils.loadJSONFromTestResources("spotTest.json");
        List<Spot> spotList = JSONUtils.parseJSON(json, Spot.class);

        for(Spot spot: spotList){
            spotRepository.addSpot(spot);
        }
    }


    /**
     * Tests the ExactSearchByName strategy to verify that searching by exact spot name
     * returns the expected location for various known spots.
     */
    @Test
    public void testExactSearchByName(){
        assertEquals("Bennelong Point, Sydney, NSW 2000, Australia", spotRepository.search(new ExactSearchByName(), "Sydney Opera House").get(0).getLocation());
        assertEquals("Sydney Harbour, Sydney, NSW, Australia", spotRepository.search(new ExactSearchByName(), "Sydney Harbour Bridge").get(0).getLocation());
        assertEquals("Queensland, Australia", spotRepository.search(new ExactSearchByName(), "Great Barrier Reef").get(0).getLocation());
        assertEquals("Uluru-Kata Tjuta National Park, NT, Australia", spotRepository.search(new ExactSearchByName(), "Uluru").get(0).getLocation());
        assertEquals("Blue Mountains, NSW, Australia", spotRepository.search(new ExactSearchByName(), "Blue Mountains National Park").get(0).getLocation());
    }

    /**
     * Tests the ExactSearchByCategory strategy to verify that searching by category
     * correctly retrieves spots associated with the specified category.
     */
    @Test
    public void testExactSearchByCategory(){
        assertEquals("Darling Harbour", spotRepository.search(new ExactSearchByCategory(), "Landmarks").get(0).getName());
        assertEquals("Sydney Harbour Bridge", spotRepository.search(new ExactSearchByCategory(), "Landmarks").get(1).getName());
        assertEquals("Blue Mountains National Park", spotRepository.search(new ExactSearchByCategory(), "Natural Wonders").get(0).getName());
        assertEquals("Great Barrier Reef", spotRepository.search(new ExactSearchByCategory(), "Natural Wonders").get(1).getName());
        assertEquals("The Twelve Apostles", spotRepository.search(new ExactSearchByCategory(), "Natural Wonders").get(2).getName());
    }

    /**
     * Tests the ExactSearchByLocation strategy to verify that searching by exact location
     * returns the expected spot names for various locations.
     */
    @Test
    public void testExactSearchByLocation(){
        assertEquals("Fraser Island", spotRepository.search(new ExactSearchByLocation(), "Queensland, Australia").get(0).getName());
        assertEquals("The Twelve Apostles", spotRepository.search(new ExactSearchByLocation(), "Great Ocean Road, Port Campbell, VIC, Australia").get(0).getName());
        assertEquals("Blue Mountains National Park", spotRepository.search(new ExactSearchByLocation(), "Blue Mountains, NSW, Australia").get(0).getName());
        assertEquals("Fraser Island", spotRepository.search(new ExactSearchByLocation(), "Queensland, Australia").get(0).getName());
        assertEquals("Sydney Harbour Bridge", spotRepository.search(new ExactSearchByLocation(), "Sydney Harbour, Sydney, NSW, Australia").get(0).getName());
    }

    /**
     * Tests the ExactSearchById strategy to verify that searching by spot ID
     * retrieves the expected spot names based on their unique identifiers.
     */
    @Test
    public void testExactSearchById(){
        assertEquals("Sydney Opera House", spotRepository.search(new ExactSearchById(), "1").get(0).getName());
        assertEquals("Sydney Harbour Bridge", spotRepository.search(new ExactSearchById(), "2").get(0).getName());
        assertEquals("Great Barrier Reef", spotRepository.search(new ExactSearchById(), "3").get(0).getName());
        assertEquals("Uluru", spotRepository.search(new ExactSearchById(), "4").get(0).getName());
        assertEquals("Blue Mountains National Park", spotRepository.search(new ExactSearchById(), "5").get(0).getName());
    }

    /**
     * Tests the SearchAll strategy to verify that all spots in the repository
     * are retrieved and ensures that the number of unique spots matches the expected count.
     */
    @Test
    public void testGetAllSpot(){
        List<Spot> list = spotRepository.search(new SearchAll(), null);
        Set<String> set = new HashSet<>();
        for(Spot spot: list){
            set.add(spot.getName());
        }

        assertEquals(10, set.size());

        assertTrue(set.contains("Sydney Opera House"));
        assertTrue(set.contains("Sydney Harbour Bridge"));
        assertTrue(set.contains("Great Barrier Reef"));
        assertTrue(set.contains("Uluru"));
        assertTrue(set.contains("Blue Mountains National Park"));
        assertTrue(set.contains("The Twelve Apostles"));
        assertTrue(set.contains("Darling Harbour"));
        assertTrue(set.contains("Sydney Tower Eye"));
        assertTrue(set.contains("Gold Coast"));
        assertTrue(set.contains("Fraser Island"));
    }
}
