package control;

/**
 * Interface for managing chat box operations.
 * This interface is intended for use by the user interface (UI) to interact
 * with the chat system. It provides methods for sending messages and retrieving
 * messages from the chat box. Implementations of this interface should handle
 * the underlying logic for these operations.
 */
public interface MessageSystem {
    /**
     * Registers callback methods to handle the results of sending messages.
     *
     * @param success the callback to be invoked when a message is sent successfully
     * @param fail    the callback to be invoked when sending a message fails
     */
    void registerSendMessageCallBack(CallBack success, CallBack fail);

    /**
     * Registers callback methods to handle the results of retrieving messages.
     *
     * @param success the callback to be invoked when messages are retrieved successfully
     * @param fail    the callback to be invoked when retrieving messages fails
     */
    void registerGetMessagesCallBack(CallBack success, CallBack fail);

    /**
     * Registers callback methods to handle the results of deleting messages.
     *
     * @param success the callback to be invoked when messages are deleted successfully
     * @param fail    the callback to be invoked when deleting messages fails
     */
    void registerDeleteMessagesCallBack(CallBack success, CallBack fail);

    /**
     * Assumed that the CallBack sendMessageSuccess and sendMessageFail is initialised.
     * @param senderId senderId
     * @param receiverId receiverId
     * @param content content
     */
    void sendMessage(int senderId, int receiverId, String content);

    /**
     * Retrieves messages for a relative user.
     *
     * @param userId the ID of the user for whom to retrieve messages
     */
    void getMessages(int userId);

    /**
     * delete messages for a relative user.
     *
     * @param usesId the ID of the user for whom to delete messages
     */
    void deleteMessages(int usesId);
}
