import com.google.firebase.Timestamp;
import control.impl.MessageFactory;
import model.*;
import org.junit.Test;
import static org.junit.Assert.*;


/**
 * Unit tests for the MessageFactory class.
 * This class verifies the functionality of creating messages
 * based on the properties of MessageDb and the logged user.
 */
public class MessageFactoryTest {

    /**
     * Tests the creation of an inbound message.
     * This test verifies that when the logged user is the receiver,
     * the MessageFactor method returns an instance of InMessage.
     * It also validates the properties of the created message.
     */
    @Test
    public void testCreateInMessage() {
        int senderId = 1;
        int receiverId = 2;
        String messageContent = "in: send out hello!";
        Timestamp timestamp = Timestamp.now();
        //the user is receiver
        User loggedUser = new User(2,"Abby","1","1");

        MessageDb messageDb = new MessageDb();
        messageDb.setContent(messageContent);
        messageDb.setTimestamp(timestamp);
        messageDb.setSenderId(senderId);
        messageDb.setReceiverId(receiverId);

        // Create message
        Message inMessage = MessageFactory.createSpecifMessage(messageDb, loggedUser);
        assertTrue(inMessage instanceof InMessage);
        // Validate the result
        assertNotNull(inMessage);
        assertEquals(senderId, inMessage.getOtherUserID());
        assertEquals(messageContent, inMessage.getContent());
    }

    /**
     * Tests the creation of an out message.
     * This test verifies that when the logged user is the receiver,
     * the MessageFactor method returns an instance of OutMessage.
     * It also validates the properties of the created message.
     */
    @Test
    public void testCreateOutMessage() {
        int senderId = 1;
        int receiverId = 2;
        String messageContent = "in: send out hello!";
        Timestamp timestamp = Timestamp.now();
        User loggedUser = new User(1,"Abby","1","1");

        MessageDb messageDb = new MessageDb();
        messageDb.setContent(messageContent);
        messageDb.setTimestamp(timestamp);
        messageDb.setSenderId(senderId);
        messageDb.setReceiverId(receiverId);

        // Create message
        Message Message = MessageFactory.createSpecifMessage(messageDb, loggedUser);
        assertTrue(Message instanceof OutMessage);
        // Validate the result
        assertNotNull(Message);
        assertEquals(receiverId, Message.getOtherUserID());
        assertEquals(messageContent, Message.getContent());
    }

    /**
     * Tests the scenario where the input message database is null.
     * This test verifies that the MessageFactory#createSpecifMessage method
     * returns null when the MessageDb is null.
     */
    @Test
    public void testCreateNullMessage() {

        MessageDb messageDb = null;
        User loggedUser = new User(3,"Abby","1","1");

        assertNull(MessageFactory.createSpecifMessage(messageDb,loggedUser));
    }

    /**
     * Tests the scenario where the message does not belong to the logged user.
     * This test verifies that the MessageFactory method returns null when the
     * message sender and receiver do not match the logged user's ID.
     */
    @Test
    public void testCreateMessageNotBelongingToUser() {
        int senderId = 3;
        int receiverId = 4;
        String messageContent = "in: send out hello!";
        Timestamp timestamp = Timestamp.now();
        User loggedUser = new User(1,"Abby","1","1");

        MessageDb messageDb = new MessageDb();
        messageDb.setContent(messageContent);
        messageDb.setTimestamp(timestamp);
        messageDb.setSenderId(senderId);
        messageDb.setReceiverId(receiverId);

        // Create message
        Message Message = MessageFactory.createSpecifMessage(messageDb, loggedUser);

        // null result of message
        assertNull(Message);
    }
}
