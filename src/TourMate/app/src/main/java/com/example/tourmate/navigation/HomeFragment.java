package com.example.tourmate.navigation;

import android.annotation.SuppressLint;
import android.os.Bundle;

import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;

import com.example.tourmate.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import adaptors.CategoryAdaptor;
import adaptors.SpotAdaptor;
import control.SpotSystem;
import control.impl.SpotSystemConcrete;
import model.Spot;

/**
 * HomeFragment is responsible for displaying the home screen of the TourMate application.
 * This fragment includes:
 * - A RecyclerView displaying a list of tourist spots in a staggered grid layout.
 * - A horizontal RecyclerView displaying different categories of spots.
 * - A SearchView to allow users to filter the list of spots based on their query.
 * The fragment uses data provided by a SpotSystem to populate the list of spots and
 * allows users to search and filter the spots interactively.
 */
public class HomeFragment extends Fragment {
    // Number of columns for the staggered grid layout
    private static final int SPAN_COUNT = 2;

    // UI components
    private View view;
    private RecyclerView spotRecyclerView;
    private SearchView searchView;
    private RecyclerView categoryRecyclerView;

    // List to store all available spots, for SpotAdaptor
    private List<Spot> spots;

    //system
    SpotSystem spotSystem;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_home, container, false);

        spotSystem = SpotSystemConcrete.getInstance();
        // Find the RecyclerView in the layout and set its layout manager
        initUIComponents();
        initSpotRecycler();
        initCategoryRecycler();
        loadAllSpots();
        searchConfigure();
        return view;
    }

    /**
     * Initialises the key UI components from the layout.
     */
    private void initUIComponents() {
        // Find the RecyclerView in the layout and set its layout manager
        spotRecyclerView = view.findViewById(R.id.frag_home_spot_recycler_view);
        searchView = view.findViewById(R.id.frag_home_search_view);
        categoryRecyclerView = view.findViewById(R.id.frag_home_category_recycler_view);
    }

    /**
     * Sets up the RecyclerView for displaying spots with a staggered grid layout.
     */
    private void initSpotRecycler(){
        spots = new ArrayList<>();
        // Set a staggered grid layout manager with 2 columns
        spotRecyclerView.setLayoutManager(new StaggeredGridLayoutManager(SPAN_COUNT, StaggeredGridLayoutManager.VERTICAL));
        // Set the adapter for the RecyclerView with the list of ViewPoints
        spotRecyclerView.setAdapter(new SpotAdaptor(spots));
    }


    /**
     * Loads all available spots into the RecyclerView and refreshes the adapter.
     */
    @SuppressLint("NotifyDataSetChanged")
    private void loadAllSpots() {
        if(spotSystem==null){
            return;
        }
        spots.clear();
        spots.addAll(spotSystem.getAllSpots());
        Objects.requireNonNull(spotRecyclerView.getAdapter()).notifyDataSetChanged();
    }

    /**
     * Sets up the RecyclerView for displaying categories in a horizontal layout.
     * Registers a callback for category selection.

     */
    @SuppressLint("NotifyDataSetChanged")
    private void initCategoryRecycler(){

        // Set a staggered grid layout manager with 2 columns
        categoryRecyclerView.setLayoutManager(new LinearLayoutManager(view.getContext(), RecyclerView.HORIZONTAL,false));

        List<String> list = getCategories();
        CategoryAdaptor categoryAdaptor = new CategoryAdaptor(list);

        //register the call back
        categoryAdaptor.registerCategoryCallBack(object -> {
            clearSearchView();
            updateSpotsByCategory((String) object);
        });

        // Set the adapter for the RecyclerView with the list of ViewPoints
        categoryRecyclerView.setAdapter(categoryAdaptor);
    }

    /**
     * Clears the search view input and removes focus.
     */
    private void clearSearchView() {
        searchView.setQuery("", false);
        searchView.clearFocus();
    }

    /**
     * Updates the displayed spots based on the selected category.
     *
     * @param categoryName The name of the selected category.
     */
    @SuppressLint("NotifyDataSetChanged")
    private void updateSpotsByCategory(String categoryName) {
        spots.clear();

        if (categoryName.equals(getString(R.string.All))) {
            spots.addAll(spotSystem.getAllSpots());
        } else {
            spots.addAll(spotSystem.getSpotsByCategory(categoryName));
        }

        //show the number of result
        showToast(categoryName, spots.size());
        //notice to update
        spotRecyclerView.getAdapter().notifyDataSetChanged();
    }

    /**
     * Shows a toast with the number of spots found for the selected category.
     *
     * @param categoryName The name of the category.
     * @param resultCount  The number of results found.
     */
    private void showToast(String categoryName, int resultCount) {
        String resultMessage;
        if (categoryName.isEmpty()){
            resultMessage = resultCount + " " +
                    (resultCount <= 1 ? getString(R.string.result) : getString(R.string.results));
        }else{
            resultMessage = categoryName + " " + resultCount + " " +
                    (resultCount <= 1 ? getString(R.string.result) : getString(R.string.results));
        }
        Toast.makeText(getContext(), resultMessage, Toast.LENGTH_SHORT).show();
    }

    /**
     * Provides a list of predefined spot categories.
     *
     * @return A list of category names.
     */
    private List<String> getCategories(){
        List<String> categories = new ArrayList<>();
        categories.add(getString(R.string.All));
        categories.add(getString(R.string.Landmarks));
        categories.add(getString(R.string.Natural_Wonders));
        categories.add(getString(R.string.Wildlife));
        categories.add(getString(R.string.Beaches));
        categories.add(getString(R.string.Cultural_Sites));
        return categories;
    }

    /**
     * Configures the SearchView to filter spots based on user input.
     */
    private void searchConfigure() {
        // Listener for search query submission
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public boolean onQueryTextSubmit(String query) {
                if(query.isEmpty()){
                    return true;
                }
                //use try catch to capture the exception, to show the grammar error
                try{
                    // Clear and update the list based on the query
                    spots.clear();
                    spots.addAll(spotSystem.getSearchSpots(query));
                    //show the number of result
                    showToast("", spots.size());
                    spotRecyclerView.getAdapter().notifyDataSetChanged();
                } catch (Exception e) {
                    Toast.makeText(getContext(), R.string.search_invalid, Toast.LENGTH_SHORT).show();
                }

                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Handle changes in the search query if needed (optional)
                return false;
            }
        });
    }
}
