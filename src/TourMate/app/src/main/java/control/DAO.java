package control;
import android.content.Context;
import java.util.List;

/**
 * implementation by Database
 * use the DAO design pattern to get the  data from the data Base
 * the logic level just need to use this method to get the desirable information
 * not need to care about how to implement the search
 */
public interface DAO <T> {

  /**
   * Loads items from the data source.
   *
   * @param context the context in which the operation is performed,
   *                providing necessary information such as access
   *                to application resources.
   */
  void loadItem(Context context);

  /**
   * Saves an item to the data source.
   *
   * @param context the context in which the operation is performed,
   *                providing necessary information such as access
   *                to application resources.
   */
  void saveItem(Context context);

  /**
   * Retrieves all items from the data source.
   * This method should return a list of all items available in the
   * data source.
   *
   * @return a list of all items of type T.
   */
  List<T> getAllItem();
}
