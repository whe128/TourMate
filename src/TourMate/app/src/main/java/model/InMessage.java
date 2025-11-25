package model;

/**
 * Represents an incoming message in the messaging system.
 * This class extends the Message class and encapsulates the details
 * of a message received from another user。

 */
public class InMessage extends Message {

    int senderId;
    String inMessage;
    String timestamp;

    public InMessage(int senderId, String inMessage, String timestamp) {
        this.senderId = senderId;
        this.inMessage = inMessage;
        this.timestamp = timestamp;
    }

    @Override
    public int getOtherUserID() {
        return senderId;
    }

    public String getContent() {
        return inMessage;
    }

    @Override
    public String getTimestamp() {
        return timestamp;
    }
}
