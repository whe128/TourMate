import androidx.test.platform.app.InstrumentationRegistry;
import com.google.firebase.Timestamp;
import control.CallBack;
import control.MessageSystem;
import control.UserSystem;
import control.impl.MessageSystemConcrete;
import control.impl.UserSystemConcrete;
import model.Message;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

/**
 * Unit test class for testing the MessageSystemConcrete implementation.
 * It tests the functionality of the MessageSystem related methods such as
 * singleton pattern, sending messages, and retrieving messages.
 *
 * This class includes test cases that ensure proper message handling in the system,
 * including sending, fetching, and deleting messages for a specific user.
 *
 * The tests verify that the message operations are correctly executed, callbacks are
 * properly handled, and the message contents are accurate.
 */
public class MessageSystemTest {
    /**
     * Tests the singleton instance of MessageSystem.
     * Ensures that multiple calls to getInstance() return the same instance.
     */
    @Test
    public void testSingletonInstance() {
        MessageSystem instance1 = MessageSystemConcrete.getInstance();
        MessageSystem instance2 = MessageSystemConcrete.getInstance();
        assertSame(instance1, instance2);
    }


    /**
     * Tests the functionality of sending a message and verifies if it can be
     * successfully retrieved afterward.
     *
     * After the message send successfully, then the test immediately query the relative
     * message. Finally, after get the relative message, assert the message content, timestamp
     * and the number of message.
     * In the end, delete the message from firebase to void effect the normal use.
     */
    @Test
    public void testSendMessage() throws InterruptedException {
        MessageSystem instance = MessageSystemConcrete.getInstance();
        String content = "testContent";
        int senderId = 104;
        int receiverId = 105;

        UserSystem userSystem = UserSystemConcrete.getInstance();
        userSystem.loadUsers(InstrumentationRegistry.getInstrumentation().getTargetContext());
        userSystem.authentication("test104", "test1234");

        Timestamp timestamp = Timestamp.now();

        //deal with asynchronous test
        CountDownLatch latch = new CountDownLatch(1);

        //after successfully send, we run get to confirm the message
        CallBack sendSuccessful = object -> instance.getMessages(senderId);
        CallBack sendFail = object -> {};

        CallBack getSuccessful = object -> {
            if(object instanceof List) {
                List<Message> messages = (List<Message>)object;
                Message message = messages.get(0);
                //after get the message, we assert
                assertEquals(1,messages.size());
                assertEquals(content,message.getContent());

                if(timestamp !=null){
                    Instant instant = Instant.ofEpochSecond(timestamp.getSeconds(), timestamp.getNanoseconds());
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());
                    String timestampFormat = formatter.format(instant);

                    assertEquals(message.getTimestamp().substring(0,message.getTimestamp().length()-1), timestampFormat.substring(0,timestampFormat.length()-1));
                }
            }

            instance.deleteMessages(senderId);
        };
        CallBack getFail = object -> instance.deleteMessages(senderId);;

        CallBack deleteSuccessful = object -> {
            //clear the countDown
            latch.countDown();
        };
        CallBack deleteFail = object -> {
            //clear the countDown
            latch.countDown();
        };

        instance.registerSendMessageCallBack(sendSuccessful,sendFail);
        instance.registerGetMessagesCallBack(getSuccessful,getFail);
        instance.registerDeleteMessagesCallBack(deleteSuccessful,deleteFail);

        instance.sendMessage(senderId,receiverId,content);

        //at most 5 second
        boolean completed = latch.await(5, TimeUnit.SECONDS);
        assertTrue(completed);
    }
}
