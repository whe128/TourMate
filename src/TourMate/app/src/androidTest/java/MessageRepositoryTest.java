import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import model.MessageDb;
import org.junit.Test;
import repository.MessageRepository;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

/**
 * Unit test class for testing the MessageRepository implementation.
 * It verifies the functionality of the MessageRepository related methods
 * such as singleton pattern, sending messages, and retrieving messages.
 *
 * This class includes test cases that ensure proper message handling in the
 * repository, including sending, fetching, and deleting messages for a
 * specific user.
 *
 * The tests validate that the message operations are correctly executed and
 * ensure the integrity of the messages stored in the repository.
 */
public class MessageRepositoryTest {
    /**
     * Tests the singleton instance of MessageRepository.
     * Ensures that multiple calls to getInstance() return the same instance.
     */
    @Test
    public void testSingletonInstance() {
        MessageRepository instance1 = MessageRepository.getInstance();
        MessageRepository instance2 = MessageRepository.getInstance();
        assertSame(instance1, instance2);
    }

    /**
     * Tests the functionality of sending a message and verifies if it can be
     * successfully retrieved afterward.
     *
     * After send, then get message immediately. And after get the message, it verifies
     * the message content, timestamp, and ensures that after sending, the message
     * is retrievable and deletable from the repository.
     */
    @Test
    public void testSendMessage() throws InterruptedException {
        String content = "testContent";
        int senderId = 1001;
        int receiverId = 1002;

        MessageRepository instance = MessageRepository.getInstance();
        Task<Void> sendMessagetask = instance.sendMessage(senderId, receiverId, content);
        Timestamp timestamp = Timestamp.now();
        CountDownLatch latch = new CountDownLatch(1);

        sendMessagetask.addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                //get message
                Task<List<MessageDb>> getMessagetask = instance.getRelativeMessages(senderId);

                getMessagetask.addOnCompleteListener(getMessageTask -> {
                    if (getMessageTask.isSuccessful()) {
                        //success
                        List<MessageDb> messageDbs = getMessageTask.getResult();
                        //only one message
                        assertEquals(1, messageDbs.size());
                        MessageDb messageDb = messageDbs.get(0);
                        assertEquals(content, messageDb.getContent());
                        //same second
                        assertTrue(messageDb.getTimestamp().getSeconds()-timestamp.getSeconds() < 5);

                        //clear the message after successful
                        Task<Void> deleteTask = instance.deleteRelativeMessages(senderId);
                        deleteTask.addOnCompleteListener(task2 -> {
                            //clear the countDown
                            latch.countDown();
                        });
                    } else {
                        //do nothing
                    }
                });
            } else {
                //do nothing
            }
        });

        //at most 5 second
        boolean completed = latch.await(5, TimeUnit.SECONDS);
        assertTrue(completed);
    }
}
