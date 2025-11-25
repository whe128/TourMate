package queryProcessor;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a logical AND expression that stores a list of words.
 * This class provides functionality to store multiple words that
 * are logically combined using the AND operation. It allows the
 * addition of words and provides a way to retrieve the stored words
 * as a list.
 */
public class AndExp {
    // List to hold words combined with AND logic
    private final List<String> andStringList = new ArrayList<>();

    public List<String> getAndStringList() {
        return andStringList;
    }

    @Override
    @NotNull
    public String toString() {
        return andStringList.toString();
    }
}
