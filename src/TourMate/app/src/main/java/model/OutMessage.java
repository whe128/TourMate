package model;

/**
 * Represents an outgoing message in the messaging system.

 * This class is a concrete implementation of the Message abstract class,
 * representing messages sent from one user to another.
 */
public class OutMessage extends Message {

    int receiverId;
    String outMessage;
    String timestamp;

    public OutMessage(int receiverId, String outMessage, String timestamp) {
        this.receiverId = receiverId;
        this.outMessage = outMessage;
        this.timestamp = timestamp;
    }

    @Override
    public int getOtherUserID() {
        return receiverId;
    }

    @Override
    public String getContent() {
        return outMessage;
    }

    @Override
    public String getTimestamp() {
        return timestamp;
    }
}
