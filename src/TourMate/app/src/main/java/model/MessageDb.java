package model;

import com.google.firebase.Timestamp;

/**
 * The MessageDb class represents a private message sent between two users.
 * Each MessageDb object includes the sender's and receiver's IDs, the content
 * of the message, and a timestamp indicating when the message was sent.
 * <p>
 * This class provides methods to get and set the message's details, and
 * includes a method to format the timestamp into a readable date and time format.
 * <p>
 * Example usage:
 * <pre>
 *     MessageDb message = new MessageDb(senderId, receiverId, "Hello!", new Timestamp(...));
 *     String formattedTime = message.getTimestampFormat(); // e.g., "2024-10-14 12:30"
 * </pre>
 */

public class MessageDb {
    private int senderId;
    private int receiverId;
    private String content;
    private Timestamp timestamp;

    public MessageDb(){}

    public int getSenderId() {
        return senderId;
    }

    public void setSenderId(int senderId) {
        this.senderId = senderId;
    }

    public int getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(int receiverId) {
        this.receiverId = receiverId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Timestamp getTimestamp() { return timestamp; }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }

}
