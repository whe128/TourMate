package control;

/**
 * A callback interface to handle asynchronous operations.
 * <p>
 * This interface is designed to be implemented by classes that wish to perform
 * specific actions after the asynchronous task, such as sending or
 * retrieving messages. The onComplete(Object) method will be invoked
 * once the operation is complete, providing the result or outcome of that
 * operation as an argument.
 */
public interface CallBack {

    /**
     * Called when an operation is completed.
     *
     * @param object the result of the operation, which can be of any type.
     *               The specific type should be determined based on the context
     *               in which the callback is used.
     */
    void onComplete(Object object);
}
