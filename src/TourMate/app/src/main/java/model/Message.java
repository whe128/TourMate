package model;

import java.io.Serializable;

/**
 * Represents an abstract message in the messaging system.
 * This class is server for messages exchanged between different
 * type of message.
 * It defines the basic structure and contract for message types.
 * This class implements the Serializable interface to
 * support serialization.
 */
public abstract class Message implements Serializable {

    public abstract int getOtherUserID();

    public abstract String getContent();

    public abstract String getTimestamp();
}
