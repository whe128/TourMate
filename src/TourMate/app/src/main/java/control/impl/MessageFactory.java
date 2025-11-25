package control.impl;

import com.google.firebase.Timestamp;
import model.*;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * use the MessageFactory method to transfer the MessageDb class to the specific message class
 * easily to use and recognize the property of the message.
 */
public class MessageFactory {

    /**
     * change the messageDb to the inner message
     * @param messageDb instance that get from firebase
     * @return inner message instance
     */
    public static Message createSpecifMessage(MessageDb messageDb, User loggedUser){
        if(messageDb == null){
            return null;
        }

        int senderId = messageDb.getSenderId();
        int receiverId = messageDb.getReceiverId();
        String message = messageDb.getContent();

        //format the date time
        //use default time zone
        Timestamp timestamp =  messageDb.getTimestamp();
        Instant instant = Instant.ofEpochSecond(timestamp.getSeconds(), timestamp.getNanoseconds());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());
        String timestampFormat = formatter.format(instant);


        //in message
        if(receiverId == loggedUser.getUid()){
            return new InMessage(senderId, message, timestampFormat);
        } else if (senderId == loggedUser.getUid()) {
            //out message
            return new OutMessage(receiverId, message, timestampFormat);
        } else {
            //not belong to the two types of situation, will not
            //get the message instance
            return null;
        }
    }
}
