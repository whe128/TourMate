package repository;

import android.content.Context;
import android.util.Log;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.lang.reflect.Type;
import java.util.List;

/**
 * Tool class for processing JSON data, providing methods to load, parse,
 * and write JSON files within the application.
 */
public class JSONUtils {

    /**
     * Loads a JSON string from a file. First, it attempts to load from internal storage,
     * and if the file is not found, it loads from the assets folder.
     *
     * @param context the application context
     * @param filename the name of the JSON file
     * @return the JSON content as a string
     */
    public static String loadJSONFromAsset(Context context, String filename) {
        StringBuilder jsonString = new StringBuilder();

        // First try to load from internal storage
        try (FileInputStream fis = context.openFileInput(filename);
             BufferedReader reader = new BufferedReader(new InputStreamReader(fis))) {
            String line;
            while ((line = reader.readLine()) != null) {
                jsonString.append(line);
            }
            return jsonString.toString(); // Return JSON string if found
        } catch (Exception e) {
            // File not found in internal storage, try to load from assets
            e.printStackTrace();
        }

        // If not found, get from the assets
        try {
            InputStream is = context.getAssets().open(filename);
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            String line;
            while ((line = reader.readLine()) != null) {
                jsonString.append(line);
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return jsonString.toString();
    }

    /**
     * Parses a JSON string into a list of specified type.
     *
     * @param jsonString the JSON string to parse
     * @param clazz the class type of the objects in the list
     * @return a list of objects parsed from the JSON string
     */
    public static <T> List<T> parseJSON(String jsonString, Class<T> clazz) {
        Gson gson = new Gson();
        Type type = TypeToken.getParameterized(List.class, clazz).getType();
        return gson.fromJson(jsonString, type);
    }

    /**
     * Ensures specific JSON files exist in internal storage by copying them from assets
     * if they do not already exist.
     *
     * @param context the application context
     */
    public static void ensureJsonFilesExist(Context context) {
        String[] fileNames = {"block.json", "follow.json"};

        for (String fileName : fileNames) {
            if (!context.getFileStreamPath(fileName).exists()) { // Check if file exists
                // Copy file from assets to internal storage
                try (InputStream is = context.getAssets().open(fileName);
                     FileOutputStream fos = context.openFileOutput(fileName, Context.MODE_PRIVATE)) {
                    byte[] buffer = new byte[1024];
                    int read;
                    while ((read = is.read(buffer)) != -1) {
                        fos.write(buffer, 0, read);
                    }
                } catch (IOException e) {
                    Log.e("FileUtils", "Error copying file from assets: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Writes a JSON string to internal storage.
     *
     * @param context the application context
     * @param filename the name of the JSON file to write
     * @param json the JSON content to write
     */
    public static void writeJSONToInner(Context context, String filename, String json) {
        File file = new File(context.getFilesDir(), filename);
        try (FileOutputStream fos = new FileOutputStream(file);
             OutputStreamWriter writer = new OutputStreamWriter(fos)) {
            writer.write(json);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Loads a JSON file from the src/test/resources folder, useful for unit testing.
     *
     * @param filename the name of the JSON file in the test resources folder
     * @return the JSON content as a string
     */
    public static String loadJSONFromTestResources(String filename) {
        StringBuilder jsonString = new StringBuilder();

        try (InputStream is = JSONUtils.class.getClassLoader().getResourceAsStream(filename);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            String line;
            while ((line = reader.readLine()) != null) {
                jsonString.append(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return jsonString.toString();
    }
}
