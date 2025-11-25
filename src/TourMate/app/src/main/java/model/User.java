package model;

import androidx.annotation.NonNull;

import java.io.Serializable;

/**
 * The User class represents a user entity within the application.
 * It contains information such as user ID (UID), name, password, and avatar URL.
 * This class provides getter and setter methods to access and modify user details.
 *
 * The class implements Serializable, allowing User objects to be serialized
 * and transferred between different parts of the application.
 *
 * Example usage:
 * <pre>
 *     User user = new User(1, "Alice", "password123", "https://example.com/avatar.jpg");
 *     System.out.println(user.toString()); // Output: 1[Alice password123]
 * </pre>
 */
public class User implements Serializable {
    int uid;
    String name;
    String password;
    String avatarUrl;

    public User(){}

    public User(int uid, String name, String password, String avatarUrl){
        this.uid = uid;
        this.name = name;
        this.password = password;
        this.avatarUrl = avatarUrl;
    }

    public int getUid(){
        return uid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassword(){
        return password;
    }

    public String getAvatarUrl(){
        return avatarUrl;
    }

    @NonNull
    @Override
    public String toString() {
        return uid +"["  +  name + " " + password + "]";
    }
}
