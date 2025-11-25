package repository;

import static repository.JSONUtils.loadJSONFromAsset;
import static repository.JSONUtils.writeJSONToInner;

import android.content.Context;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Follow;

/**
 * FollowRepository class is used to manage the user's follow data,
 * including loading and saving data, adding followers, and obtaining follow
 * lists.
 */

public class FollowRepository {
    private static final String FOLLOW_JSON_FILE = "follow.json";

    private static FollowRepository instance;
    private Map<Integer, Follow> followMap;
    private Context context;

    /**
     * Private constructor to ensure singleton pattern and to initialize
     * the context.
     *
     * @param context the application context
     */
    private FollowRepository(Context context) {
        this.context = context;
    }

    /**
     * Retrieves the singleton instance of FollowRepository.
     *
     * @param context the application context
     * @return the single instance of FollowRepository
     */
    public static FollowRepository getInstance(Context context) {
        if (instance == null) {
            instance = new FollowRepository(context);
        }
        return instance;
    }

    /**
     * Loads follow data from internal storage and populates the followMap.
     */
    public void loadData(Context context) {
        followMap = new HashMap<>();

        String json = loadJSONFromAsset(context, FOLLOW_JSON_FILE);
        JsonElement jsonElement = JsonParser.parseString(json);
        JsonArray jsonArray = jsonElement.getAsJsonArray();

        for (JsonElement element : jsonArray) {
            int userId = element.getAsJsonObject().get("userId").getAsInt();
            int spotId = element.getAsJsonObject().get("spotId").getAsInt();

            Follow follow = followMap.get(userId);
            if (follow == null) {
                follow = new Follow(userId);
                followMap.put(userId, follow);
            }
            List<Integer> followList = follow.getSpotIds();
            followList.add(spotId);
        }
    }

    /**
     * Saves the current follow data to internal storage in JSON format.
     */
    public void saveFollowData() {
        JsonArray jsonArray = new JsonArray();

        for (Follow follow : followMap.values()) {
            int userId = follow.getUserId();
            for (int spotId : follow.getSpotIds()) {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("userId", userId);
                jsonObject.addProperty("spotId", spotId);
                jsonArray.add(jsonObject);
            }
        }
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String json = gson.toJson(jsonArray);
        writeJSONToInner(context, FOLLOW_JSON_FILE, json);
    }

    /**
     * Retrieves the Follow data for a specific user, creating a new
     * Follow object if none exists.
     *
     * @param userId the ID of the user
     * @return the Follow object for the specified user
     */
    private Follow getFollowData(int userId) {
        if (!followMap.containsKey(userId)) {
            followMap.put(userId, new Follow(userId));
        }

        return followMap.get(userId);
    }

    /**
     * Adds a spot to the user's follow list.
     *
     * @param userId the ID of the user
     * @param spotId the ID of the spot to follow
     * @return whether follow successfully
     */
    public boolean follow(int userId, int spotId) {
        // already followed, do nothing
        if (getFollowData(userId).getSpotIds().contains(spotId)) {
            return false;
        }
        getFollowData(userId).getSpotIds().add(spotId);
        return true;
    }

    /**
     * Removes a spot from the user's follow list.
     *
     * @param userId the ID of the user
     * @param spotId the ID of the spot to unfollow
     * @return whether unfollow successfully
     */
    public boolean unfollow(int userId, int spotId) {
        // not followed, just not need unfollow, do nothing
        if (!getFollowData(userId).getSpotIds().contains(spotId)) {
            return false;
        }
        // use Integer
        getFollowData(userId).getSpotIds().remove(Integer.valueOf(spotId));
        return true;
    }

    /**
     * Retrieves the list of spots followed by a specific user.
     *
     * @param userId the ID of the user
     * @return a list of spot IDs that the user is following
     */
    public List<Integer> followList(int userId) {
        return getFollowData(userId).getSpotIds();
    }

    /**
     * Retrieves a list of all Follow objects in the repository.
     *
     * @return a list of all follows
     */
    public List<Follow> getAllFollow() {
        return new ArrayList<>(followMap.values());
    }

    public FollowRepository() {
        followMap = new HashMap<>();
    }

    /**
     * Singleton instance getter for unit test
     *
     * @return a list of all follows
     */
    public static FollowRepository getTestInstance() {
        if (instance == null) {
            instance = new FollowRepository();
        }
        return instance;
    }

    public Map<Integer, Follow> getFollowMap() {
        return followMap;
    }
}
