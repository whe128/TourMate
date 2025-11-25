package dataBase;

/**
 * this uses the State design pattern to maintain the process of search the information in the database
 * so we can directly use step, and do not care about whether it is connect or not
 */
public interface DataBaseState {
    /**
     * Checks if the database context is in a ready state.
     *
     * @return true if the database is ready for queries; false otherwise
     */
    boolean isReady();

    /**
     * Starts a query operation within the specified database context.
     *
     * @param dataBaseContext the context in which the query is initiated
     * @return true if the query operation started successfully; false otherwise
     */
    boolean startQuery(DataBaseContext dataBaseContext);

    /**
     * Checks if the database is currently querying.
     *
     * @return true if the database is in a querying state; false otherwise
     */
    boolean isQuerying();

    /**
     * Completes the current query operation in the specified database context.
     *
     * @param dataBaseContext the context in which the query is completed

     */
    void completeQuery(DataBaseContext dataBaseContext);

    /**
     * Retrieves the results of the current query operation.
     *
     * @param dataBaseContext the context in which to retrieve the query results

     */
    void getQueryResult(DataBaseContext dataBaseContext);

}
