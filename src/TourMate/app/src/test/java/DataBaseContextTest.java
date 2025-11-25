import dataBase.DataBaseContext;
import dataBase.FinishState;
import dataBase.InReadingState;
import dataBase.ReadyState;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for the dataBase.DataBaseContext class to verify its behavior
 * when interacting with different states.
 * <p>
 * The tests cover singleton instance verification and state transitions based on
 * querying operations.
 * <p>
 */
public class DataBaseContextTest {

    //database context
    private DataBaseContext context;

    /**
     * Resetting the singleton instance before each test
     */
    @Before
    public void before() {
        context = DataBaseContext.getInstance();
    }


    /**
     * Singleton test, to ensure the two instance must be the same
     */
    @Test
    public void testSingletonInstance() {
        DataBaseContext context2 = DataBaseContext.getInstance();
        assertSame("both instance should be the same.", context, context2);
    }


    /**
     * Verifies the behavior of DataBaseContext when the state is ReadyState.
     * Ensures that the state transitions correctly when a query is started, but remains in the same state
     * when trying to complete or get results without starting a query.
     */
    @Test
    public void testReadyState() {
        context.setState(new ReadyState());
        assertTrue("ReadyState state should be Ready.", context.isReady());
        assertFalse("ReadyState state should not be in  querying.", context.isQuerying());
        assertTrue("the state class should be ReadyState.",context.getCurrentState() instanceof ReadyState);

        context.completeQuery();
        assertTrue("in the ReadyState, complete query will not work, will not change the state.",context.getCurrentState() instanceof ReadyState);
        context.getQueryResult();
        assertTrue("in the ReadyState, get query result will not work, will not change the state.",context.getCurrentState() instanceof ReadyState);
        assertTrue("in the ReadyState, can start query.",context.startQuery());
        assertTrue("in the ReadyState, start query should work.",context.getCurrentState() instanceof InReadingState);
    }


    /**
     * Verifies the behavior of DataBaseContext when the state is InReadingState.
     * Ensures that queries cannot be started again while in this state, and that completing a query
     * transitions the state to FinishState.
     */
    @Test
    public void testInReadingState() {
        context.setState(new InReadingState());
        assertFalse("In Reading State should not be Ready.", context.isReady());
        assertTrue("In Reading State should be in querying.", context.isQuerying());
        assertTrue("the state should be ReadyState.",context.getCurrentState() instanceof InReadingState);


        context.getQueryResult();
        assertTrue("In Reading State, get query result will not work, will not change the state.",context.getCurrentState() instanceof InReadingState);
        assertFalse("in the Reading State, can start query.",context.startQuery());
        assertTrue("In Reading State, start query will not work, will not change the state.",context.getCurrentState() instanceof InReadingState);
        context.completeQuery();
        assertTrue("In Reading State, complete query should work.",context.getCurrentState() instanceof FinishState);
    }


    /**
     * Verifies the behavior of DataBaseContext when the state is FinishState.
     * Ensures that starting a query in this state is not allowed, but retrieving query results transitions
     * the state back to dataBase.ReadyState.
     */
    @Test
    public void testFinishState() {
        context.setState(new FinishState());
        assertFalse("In Finish State should not be Ready.", context.isReady());
        assertFalse("In Finish State should be in querying.", context.isQuerying());
        assertTrue("the state should be FinishState.",context.getCurrentState() instanceof FinishState);


        assertFalse("in the Finish State, can start query.",context.startQuery());

        assertTrue("In Finish State, start query will not work, will not change the state.",context.getCurrentState() instanceof FinishState);
        context.completeQuery();
        assertTrue("In Finish State, complete query will not work, will not change the state",context.getCurrentState() instanceof FinishState);
        context.getQueryResult();
        assertTrue("In Finish State, get query result should work.",context.getCurrentState() instanceof ReadyState);
    }
}
