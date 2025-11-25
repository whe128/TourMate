package dataBase;

/**
 * Represents the ready state of the database context in the State design pattern.
 * In this state, the database context is prepared to accept new queries. The system
 * can transition to the reading state when a query is initiated.
 */
public class ReadyState implements DataBaseState{

    @Override
    public boolean isReady() {
        return true;
    }

    @Override
    public boolean startQuery(DataBaseContext dataBaseContext) {
        dataBaseContext.setState(new InReadingState());
        return true;
    }

    @Override
    public boolean isQuerying() {
        return false;
    }

    @Override
    public void completeQuery(DataBaseContext dataBaseContext) {
        //do nothing
    }

    @Override
    public void getQueryResult(DataBaseContext dataBaseContext) {
        //do nothing
    }
}
