package repository;

/**
 * An interface for iterators over AVL trees.
 *
 * @param <T> the type of elements returned by this iterator
 */
public interface Iterator<T> {
    /**
     * Checks if there are more elements to iterate over.
     *
     * @return true if there are more elements, false otherwise
     */
    boolean hasNext();

    /**
     * Returns the next element in the iteration.
     *
     * @return the next element
     */
    T next();

}
