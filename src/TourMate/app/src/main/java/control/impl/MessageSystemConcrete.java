package control.impl;

import com.google.android.gms.tasks.Task;
import java.util.ArrayList;
import java.util.List;
import control.CallBack;
import control.MessageSystem;
import model.Message;
import model.MessageDb;
import repository.MessageRepository;

/**
 * Concrete implementation of the MessageSystem interface.
 * This class manages message sending and retrieval processes and provides callback mechanisms
 * for handling success and failure events.
 * It provides methods for sending messages and retrieving messages for a specific user.
 * It follows the Singleton pattern to ensure that only one instance of the system exists.
 * Usage: Register success and failure callbacks for sending and retrieving messages,
 * then call the appropriate method to send or fetch messages.
 */
public class MessageSystemConcrete implements MessageSystem {
    //message repo
    MessageRepository messageRepository = MessageRepository.getInstance();

    // Callbacks for message sending operations
    CallBack sendMessageSuccess;
    CallBack sendMessageFail;
    // Callbacks for message getting operations
    CallBack getMessageSuccess;
    CallBack getMessageFail;
    // Callbacks for message delete operations
    CallBack deleteMessageSuccess;
    CallBack deleteMessageFail;

    //singleton
    private static MessageSystem messageSystem;
    public static MessageSystem getInstance() {
        if (messageSystem == null) {
            messageSystem = new MessageSystemConcrete();
        }
        return messageSystem;
    }
    //avoid external instantiation
    private MessageSystemConcrete() {}

    /**
     * Registers the success and failure callbacks for sending messages.
     *
     * @param success the callback to invoke when message sending is successful
     * @param fail    the callback to invoke when message sending fails
     */
    public void registerSendMessageCallBack(CallBack success, CallBack fail){
        this.sendMessageSuccess = success;
        this.sendMessageFail = fail;
    }

    /**
     * Sends a message from the sender to the receiver with the given content.
     * And triggers the appropriate callback depending on whether the operation was successful.
     *
     * @param senderId   the ID of the sender
     * @param receiverId the ID of the receiver
     * @param content    the content of the message
     */
    public void sendMessage(int senderId, int receiverId, String content){
        Task<Void> sendMessagetask = messageRepository.sendMessage(senderId, receiverId, content);

        sendMessagetask.addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                if(sendMessageSuccess != null){
                    sendMessageSuccess.onComplete(null);
                }
            } else {
                if(sendMessageFail != null){
                    sendMessageFail.onComplete(null);
                }
            }
        });

    }

    /**
     * Registers the success and failure callbacks for retrieving messages.
     *
     * @param success the callback to invoke when message retrieval is successful
     * @param fail    the callback to invoke when message retrieval fails
     */
    public void registerGetMessagesCallBack(CallBack success, CallBack fail){
        this.getMessageSuccess = success;
        this.getMessageFail = fail;
    }

    /**
     * Retrieves all messages related to the specified user.
     * then converts them from MessageDb objects to  Message objects using a message factory.
     * It triggers the appropriate callback depending on whether the operation was successful.
     *
     * @param userId the ID of the user whose messages are to be retrieved
     */
    public void getMessages(int userId){

        Task<List<MessageDb>> getMessagetask = messageRepository.getRelativeMessages(userId);

        getMessagetask.addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                //success
                List<MessageDb> messageDbs = task.getResult();

                List<Message> messages = new ArrayList<>();
                for (MessageDb messageDb : messageDbs) {
                    //use the message factory to transfer the messageDb to the specific message
                    Message message = MessageFactory.createSpecifMessage(messageDb, UserSystemConcrete.getInstance().getLoggedUser());
                    if(message!=null){
                        messages.add(message);
                    }
                }
                //put the message on the message box(UI)
                if(getMessageSuccess != null){
                    getMessageSuccess.onComplete(messages);
                }
            } else {
                //fail
                if(getMessageFail != null){
                    getMessageFail.onComplete(null);
                }
            }
        });
    }


    /**
     * Registers the success and failure callbacks for delete messages.
     *
     * @param success the callback to invoke when message retrieval is successful
     * @param fail    the callback to invoke when message retrieval fails
     */
    public void registerDeleteMessagesCallBack(CallBack success, CallBack fail){
        this.deleteMessageSuccess = success;
        this.deleteMessageFail = fail;
    }

    /**
     * delete all messages related to the specified user.
     * then converts them from MessageDb objects to  Message objects using a message factory.
     * It triggers the appropriate callback depending on whether the operation was successful.
     *
     * @param userId the ID of the user whose messages are to be deleted
     */
    public void deleteMessages(int userId){
        Task<Void> deleteRelativeMessages = messageRepository.deleteRelativeMessages(userId);

        deleteRelativeMessages.addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                //success
                if(deleteMessageSuccess != null){
                    deleteMessageSuccess.onComplete(null);
                }
            } else {
                //fail
                if(deleteMessageFail != null){
                    deleteMessageFail.onComplete(null);
                }
            }
        });
    }
}
