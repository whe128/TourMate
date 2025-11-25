package dataBase;

/**
 * Represents the finish state of the database context in the State design pattern.
 * In this state, the database context has completed its query process and is not ready
 * for new queries.
 */

public class FinishState implements DataBaseState{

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
        return false;
    }

    @Override
    public void completeQuery(DataBaseContext dataBaseContext) {
        //do nothing
    }
    @Override
    public void getQueryResult(DataBaseContext dataBaseContext) {
        dataBaseContext.setState(new ReadyState());
    }
}
