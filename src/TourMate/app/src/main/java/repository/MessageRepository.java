package repository;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;
import com.google.firebase.firestore.WriteBatch;
import model.MessageDb;

/**
 * The MessageRepository class manages operations related to messaging in Firestore.
 * It allows sending messages, querying messages by sender or receiver,
 * and ensures messages are stored with a timestamp.
 * This class interacts with Firebase Firestore to perform CRUD operations on
 * messages, including saving messages, and retrieving them based on sender
 * or receiver ID, ordered by the timestamp.
 * Example Usage:
 * <pre>
 *     MessageRepository messageRepo = new MessageRepository();
 *     messageRepo.sendMessage(1, 2, "Hello!");
 *     messageRepo.getMessagesBySender(1);
 * </pre>
 */
public class MessageRepository {
    //instance for singleton
    private static MessageRepository instance;

    // Firestore database instance
    private final FirebaseFirestore db;


    /**
     * Private constructor, initialize Firestore
     */
    private MessageRepository() {
        db = FirebaseFirestore.getInstance();
    }


    /**
     * Get a singleton instance
     * @return a singleton instance
     */
    public static MessageRepository getInstance() {
        if (instance == null) {
                instance = new MessageRepository();
        }
        return instance;
    }


    /**
     * send a message to Firestore
     * @param senderId senderId
     * @param receiverId receiverId
     * @param content message content
     * @return an empty task
     */
    public Task<Void> sendMessage(int senderId, int receiverId, String content) {

        MessageDb message = new MessageDb();
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent(content);
        message.setTimestamp(Timestamp.now());

        return db.collection("message")
                .document()
                .set(message);
    }


    /**
     * query all messages sent by a user, ordered by timestamp in descending order
     * @param userId current user ID
     * @return all messages sent by current user, ordered by timestamp in descending order
     */
    public Task<List<MessageDb>> getMessagesBySender(int userId) {
        return db.collection("message")
                .whereEqualTo("senderId", userId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .continueWith(task -> {
                    List<MessageDb> messages = new ArrayList<>();
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            MessageDb message = document.toObject(MessageDb.class);
                            messages.add(message);
                        }
                    } else {
                        throw task.getException();
                    }
                    return messages;
                });
    }

    /**
     * query all messages where the receiver is the user, ordered by timestamp in descending order
     * @param userId current user ID
     * @return all messages where the receiver is the current user, ordered by timestamp in descending order
     */
    public Task<List<MessageDb>> getMessagesByReceiver(int userId) {

        return db.collection("message")
                .whereEqualTo("receiverId", userId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .continueWith(task -> {
                    List<MessageDb> messages = new ArrayList<>();

                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            MessageDb message = document.toObject(MessageDb.class);
                            messages.add(message);
                        }
                    } else {
                        throw task.getException();
                    }
                    return messages;
                });
    }


    /**
     * query all messages where the receiver or the sender is the user, ordered by timestamp in descending order
     *
     * @param userId current user ID
     * @return all messages where the receiver or the sender is the current user, ordered by timestamp in descending order
     */
    public Task<List<MessageDb>> getRelativeMessages(int userId) {
        //sub Task
        Task<List<MessageDb>> senderMessagesTask = getMessagesBySender(userId);

        //sub Task
        Task<List<MessageDb>> receiverMessagesTask = getMessagesByReceiver(userId);

        //combine two task
        return Tasks.whenAllSuccess(senderMessagesTask, receiverMessagesTask).continueWith(task -> {
            List<MessageDb> combinedMessages = new ArrayList<>();

            //senderMessage
            List<MessageDb> senderMessages = senderMessagesTask.getResult();
            if (senderMessages != null) {
                combinedMessages.addAll(senderMessages);
            }

            //receiverMessage
            List<MessageDb> receiverMessages = receiverMessagesTask.getResult();
            if (receiverMessages != null) {
                combinedMessages.addAll(receiverMessages);
            }

            return combinedMessages;
        });
    }


    private Task<Void> deleteMessageBySender(int senderId) {
        return db.collection("message")
                .whereEqualTo("senderId", senderId)
                .get()
                .continueWithTask(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        WriteBatch batch = db.batch();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            batch.delete(document.getReference());
                        }
                        return batch.commit();
                    } else {
                        throw task.getException();
                    }
                });
    }

    private Task<Void> deleteMessageByReceiver(int receiverId) {
        return db.collection("message")
                .whereEqualTo("senderId", receiverId)
                .get()
                .continueWithTask(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        WriteBatch batch = db.batch();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            batch.delete(document.getReference());
                        }
                        return batch.commit();
                    } else {
                        throw task.getException();
                    }
                });
    }


    public Task<Void> deleteRelativeMessages(int userId) {
        //sub Task
        Task<Void> senderMessagesTask = deleteMessageBySender(userId);

        //sub Task
        Task<Void> receiverMessagesTask = deleteMessageByReceiver(userId);

        //combine two task
        return Tasks.whenAll(senderMessagesTask, receiverMessagesTask).continueWith(task -> {
            if (task.isSuccessful()) {
                //all successful
                return null;
            } else {
                //error
                throw task.getException();
            }
        });
    }

}
