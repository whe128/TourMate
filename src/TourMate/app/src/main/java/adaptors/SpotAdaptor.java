package adaptors;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourmate.R;
import com.example.tourmate.SpotPageActivity;
import com.squareup.picasso.Picasso;


import java.util.List;

import model.Spot;

/**
 * Adapter class to handle and display a list of Spot objects in a RecyclerView.
 * This class binds data from the Spot objects to the corresponding views in the RecyclerView.
 * It provides a way to display each spot's image and name, and allows users to interact
 * with each item to navigate to a detailed page.
 * It is used in HomeFragment, ProfileFragment, and ProfilePageActivity
 */
public class SpotAdaptor extends RecyclerView.Adapter<SpotAdaptor.SpotViewHolder> {
    // List to store the spots
    private final List<Spot> spotList;

    /**
     * Constructor for SpotAdaptor.
     *
     * @param spotList List of Spot objects to be displayed.
     */
    public SpotAdaptor(List<Spot> spotList) {
        this.spotList = spotList;
    }

    @NonNull
    @Override
    public SpotViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new SpotViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_spot_preview, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull SpotViewHolder holder, int position) {
        // Get the current Spot object
        Spot spot = spotList.get(position);

        // Load the image
        if (spot.getImageUrl1() != null) {
            Picasso.get().load(spot.getImageUrl1()).into(holder.imageView);
        }

        // Set the name of the spot in the TextView
        holder.spotName.setText(spotList.get(position).getName());

        // Set up an onClickListener to handle clicks on the item
        holder.item.setOnClickListener(v->openSpotPage(v.getContext(), spot));
    }

    @Override
    public int getItemCount() {
        return spotList.size();
    }

    /**
     * ViewHolder class for the SpotAdaptor.
     */
    public static class SpotViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView spotName;
        LinearLayout item;

        /**
         * Constructor for SpotViewHolder
         * Finds and stores references to the views for each item.
         *
         * @param itemView The view that holds each spot item.
         */
        public SpotViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.spot_preview_image);
            spotName = itemView.findViewById(R.id.spot_preview_name);
            item = itemView.findViewById(R.id.spot_preview_item);
        }
    }

    /**
     * Handles navigation to the SpotPageActivity with the selected Spot.
     *
     * @param context The context from which the activity is started.
     * @param spot    The Spot object to pass to the next activity.
     */
    private void openSpotPage(Context context, Spot spot) {
        Intent intent = new Intent(context, SpotPageActivity.class);
        intent.putExtra("spot", spot);  // Pass the Spot object to the activity
        context.startActivity(intent);
    }
}
