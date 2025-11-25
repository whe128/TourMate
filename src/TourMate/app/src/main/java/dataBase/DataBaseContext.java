package dataBase;

/**
 * Singleton class representing the context for database operations.
 * This class manages the current state of the database system using the State design pattern.
 * It allows transitioning between different states (e.g., ready, querying) and delegates
 * operations to the current state.
 */

public class DataBaseContext {
    //instance
    private static DataBaseContext instance = null;
    //Current state of the database
    private DataBaseState currentState;

    /**
     * Private constructor to initialize the database context with an initial state.
     *
     * @param initialState the initial state of the database context
     */
    private DataBaseContext(DataBaseState initialState) {
        this.currentState = initialState;
    }

    /**
     * Returns the singleton instance of the DataBaseContext.
     *
     * @return the single instance of DataBaseContext
     */
    public static synchronized DataBaseContext getInstance() {
        if (instance == null) {
            instance = new DataBaseContext(new ReadyState());
        }
        return instance;
    }

    /**
     * Sets the current state of the database context.
     *
     * @param newState the new state to be set for the database context
     */
    public void setState(DataBaseState newState) {
        this.currentState = newState;
    }

    /**
     * Checks if the current state of the database context is ready.
     *
     * @return true if the current state is ready; false otherwise
     */
    public boolean isReady(){return currentState.isReady();}

    /**
     * Starts a query operation in the current state.
     *
     * @return true if the query operation started successfully; false otherwise
     */
    public boolean startQuery() {
       return currentState.startQuery(this);
    }

    /**
     * Checks if the current state is in a querying state.
     *
     * @return true if currently querying; false otherwise
     */
    public boolean isQuerying() {
        return currentState.isQuerying();
    }

    /**
     * Completes the current query operation in the current state.
     */
    public void completeQuery(){
        currentState.completeQuery(this);
    }

    /**
     * Retrieves the results of the current query operation.
     */
    public void getQueryResult() {
        currentState.getQueryResult(this);
    }

    /**
     * Returns the current state of the database context.
     *
     * @return the current state of the database context
     */
    public DataBaseState getCurrentState() {
        return currentState;
    }
}
