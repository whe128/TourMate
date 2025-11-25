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
import model.Block;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * realize the function of blocking specific users including their private messages
 * and comments
 */
public class BlockRepository {
    static final String BLOCK_JSON_FILE = "block.json";
    private static BlockRepository instance;
    private Map<Integer, Block> blockDataMap;
    private Context context;

    /**
     * Private constructor to ensure singleton pattern.
     *
     * @param context the application context
     */
    private BlockRepository(Context context) {
        this.context = context;
    }

    /**
     * Retrieves the singleton instance of the BlockRepository.
     *
     * @param context the application context
     * @return the single instance of BlockRepository
     */
    public static BlockRepository getInstance(Context context) {
        if (instance == null) {
            instance = new BlockRepository(context);
        }
        return instance;
    }

    /**
     * Loads block data from internal storage and converts it into a map for easy access.
     * The data is read from a JSON file specified by BLOCK_JSON_FILE.
     *
     * @param context the application context
     */
    public void loadData(Context context) {
        blockDataMap = new HashMap<>();

        String json = loadJSONFromAsset(context,BLOCK_JSON_FILE);
        JsonElement jsonElement = JsonParser.parseString(json);
        JsonArray jsonArray = jsonElement.getAsJsonArray();

        for (JsonElement element : jsonArray) {
            int userId = element.getAsJsonObject().get("userId").getAsInt();
            int spotId = element.getAsJsonObject().get("blockUserId").getAsInt();

            Block block = blockDataMap.get(userId);
            if(block == null){
                block = new Block(userId);
                blockDataMap.put(userId,block);
            }
            List<Integer> blockUserList = block.getBlockUserIds();
            blockUserList.add(spotId);
        }
    }

    /**
     * Saves the current block data to internal storage in JSON format.
     * The data is written to a file specified by BLOCK_JSON_FILE.
     */
    // Save the current Block data to internal storage
    public void saveBlockData() {
        JsonArray jsonArray = new JsonArray();

        for(Block block : blockDataMap.values()){
            int userId = block.getUserId();
            for(int spotId : block.getBlockUserIds()){
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("userId", userId);
                jsonObject.addProperty("blockUserId", spotId);
                jsonArray.add(jsonObject);
            }
        }
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String json = gson.toJson(jsonArray);
        writeJSONToInner(context,BLOCK_JSON_FILE,json);
    }


    /**
     * Retrieves block data for a specific user. If the user does not exist in the blockDataMap,
     * a new Block is created for that user.
     *
     * @param userId the ID of the user for whom to retrieve block data
     * @return the Block object containing the blocked user IDs3
     */
    private Block getBlockData(int userId) {
        if(!blockDataMap.containsKey(userId)){
            blockDataMap.put(userId, new Block(userId));
        }

        return blockDataMap.get(userId);
    }

    /**
     * Blocks a specific user.
     *
     * @param userId the ID of the user blocking the target user
     * @param targetId the ID of the user to be blocked
     * @return whether block user successfully
     */
    public boolean blockUser(int userId, int targetId){
        Block block = getBlockData(userId);
        //if in the list, just return do nothing
        //avoid duplicate
        if(block.getBlockUserIds().contains(targetId)){
            return false;
        }
        block.getBlockUserIds().add(targetId);
        return true;
    }

    /**
     * Unblocks a previously blocked user.
     *
     * @param userId the ID of the user unblocking the target user
     * @param targetId the ID of the user to be unblocked
     * @return whether unBlock user successfully
     */
    public boolean unBlockUser(int userId, int targetId){
        Block block = getBlockData(userId);
        //if not in the list, just return do nothing
        if(!block.getBlockUserIds().contains(targetId)){
            return false;
        }
        block.getBlockUserIds().remove(Integer.valueOf(targetId));
        return true;
    }

    /**
     * Retrieves a list of blocked users for a specific user.
     *
     * @param userId the ID of the user for whom to retrieve the blocked user list
     * @return a list of IDs of blocked users
     */
    public List<Integer> blockUserList(int userId){
        return getBlockData(userId).getBlockUserIds();
    }

    /**
     * Retrieves a list of all blocks.
     *
     * @return a list of Block objects representing all blocks in the repository
     */
    public List<Block> getAllBlock(){
        return new ArrayList<>(blockDataMap.values());
    }

    public BlockRepository(){
        blockDataMap = new HashMap<>();
    }

    /**
     * Singleton instance getter for unit test
     *
     * @return a list of all follows
     */
    public static BlockRepository getTestInstance() {
        if (instance == null) {
            instance = new BlockRepository();
        }
        return instance;
    }

    public Map<Integer, Block> getBlockMap() {
        return blockDataMap;
    }
}
