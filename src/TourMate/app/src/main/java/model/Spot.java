package model;


import androidx.annotation.NonNull;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

/**
 * The Spot class represents a location or point of interest, containing details such as
 * name, category, business hours, description, contact information, location coordinates,
 * and images. This entity is used to store and manage information about a specific spot
 * within the application.
 * The class implements Comparable for sorting purposes based on the spot's name and
 * Serializable to allow Spot objects to be easily passed between components.
 * Example usage:
 * <pre>
 *     Spot spot = new Spot(id, imageUrl1, imageUrl2, "Central Park", "Park", "9 AM - 5 PM",
 *                          "A large public park in New York City.", "123-456-7890",
 *                          "New York, NY", 40.785091, -73.968285);
 *     System.out.println(spot.toString()); // Output: id: Central Park
 * </pre>
 */
public class Spot implements Comparable<Spot>, Serializable {
    @SerializedName("Id")
    int id;
    String imageUrl1;
    String imageUrl2;
    String name;
    String category;
    String businessHours;
    String description;
    String phoneNumber;
    @SerializedName("Address")
    String location;
    @SerializedName("Latitude")
    double latitude;
    @SerializedName("Longitude")
    double longitude;

    public Spot(){}

    public Spot(int id, String imageUrl1, String imageUrl2, String name, String category, String businessHours, String description,
                String phoneNumber, String location, double latitude, double longitude) {
        this.id = id;
        this.imageUrl1 = imageUrl1;
        this.imageUrl2 = imageUrl2;
        this.name = name;
        this.category = category;
        this.businessHours = businessHours;
        this.description = description;
        this.phoneNumber = phoneNumber;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Spot(String name, String category, String location) {
        this.name = name;
        this.category = category;
        this.location = location;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getImageUrl1() {
        return imageUrl1;
    }

    public String getImageUrl2() {
        return imageUrl2;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getBusinessHours() {
        return businessHours;
    }

    public String getDescription() {
        return description;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getLocation() {
        return location;
    }

    /**
     * use the name order to order the spot in a collection
     * @param otherSpot compared spot
     * @return the indicate for ordering
     */
    @Override
    public int compareTo(Spot otherSpot) {
        return this.name.compareTo(otherSpot.name);
    }

    @NonNull
    @Override
    public String toString() {
        return id + ":"+ name;
    }

}
