package adaptors;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourmate.R;

import java.util.List;
import control.CallBack;

/**
 * Adapter class for displaying a list of categories in a RecyclerView.
 * Each category is displayed as a button, allowing users to interact with the category options.
 * This class binds data from a list of category names to the corresponding buttons in the RecyclerView.
 * It is used in HomeFragment
 */
public class CategoryAdaptor extends RecyclerView.Adapter<CategoryAdaptor.CategoryAdaptorHolder> {
    // List to store the category names
    List<String> categoryList;
    CallBack categoryCallback;

    /**
     * Constructor for the CategoryAdaptor.
     *
     * @param list List of category names to be displayed.
     */
    public CategoryAdaptor (List<String> list){
        this.categoryList = list;
    }

    @NonNull
    @Override
    public CategoryAdaptor.CategoryAdaptorHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new CategoryAdaptorHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category,parent,false));
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void onBindViewHolder(@NonNull CategoryAdaptor.CategoryAdaptorHolder holder, int position) {
        // Set the text of the button to the category name at the given position
        holder.category.setText(categoryList.get(position));

        // Set up an OnClickListener for the category button
        holder.category.setOnClickListener(v->{
            String category = categoryList.get(position);
            //call back for the category click
            if(categoryCallback != null){
                categoryCallback.onComplete(category);
            }
        });
    }

    @Override
    public int getItemCount() {
        return categoryList.size();
    }

    /**
     * ViewHolder class for the CategoryAdaptor.
     */
    public static class CategoryAdaptorHolder extends RecyclerView.ViewHolder{
        Button category;

        /**
         * Constructor for CategoryAdaptorHolder.
         * Finds and stores references to the views for each item.
         *
         * @param itemView The view that holds each category item.
         */
        public CategoryAdaptorHolder(@NonNull View itemView) {
            super(itemView);
            this.category = itemView.findViewById(R.id.item_category_btn);
        }
    }

    /**
     * register the call back for different category click
     *
     * @param categoryCallback call back interface, need implementation before
     */
    public void registerCategoryCallBack(CallBack categoryCallback){
        this.categoryCallback = categoryCallback;
    }

}
