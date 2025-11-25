package dataBase;

/**
 * Represents the reading state of the database context in the State design pattern.
 * In this state, the database context is actively processing a query. The system
 * is engaged in retrieving data, and new queries cannot be initiated until the
 * current query is completed.
 */
public class InReadingState implements DataBaseState{

    @Override
    public boolean isReady() {
        return false;
    }

    @Override
    public boolean startQuery(DataBaseContext dataBaseContext) {
        return false;
    }

    @Override
    public boolean isQuerying() {
        return true;
    }

    @Override
    public void completeQuery(DataBaseContext dataBaseContext) {
        dataBaseContext.setState(new FinishState());
    }

    @Override
    public void getQueryResult(DataBaseContext dataBaseContext) {
        //do nothing
    }

}
