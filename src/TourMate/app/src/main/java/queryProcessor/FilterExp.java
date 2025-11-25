package queryProcessor;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a filter expression that stores words combined with NOT logic.
 * This class is designed to store a list of words that should be excluded
 * from a search operation. It allows the addition of words that should be
 * filtered out, enabling more refined search results.
 */
public class FilterExp {
    // List to hold words that are excluded from the search
    private final List<String> filterList = new ArrayList<>();

    public List<String> getFilterList() {
        return filterList;
    }

    @Override
    @NotNull
    public String toString() {
        return filterList.toString();
    }
}
