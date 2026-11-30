package com.example.myapplication.ui.artisan;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.Artisan;
import com.example.myapplication.model.Product;
import com.example.myapplication.ui.adapters.ArtisanAdapter;
import com.example.myapplication.ui.adapters.ProductAdapter;

import java.util.ArrayList;
import java.util.List;

public class ProductsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // 1. Inflate the layout (turn the XML into a View)
        View view = inflater.inflate(R.layout.fragment_products, container, false);

        // 2. Find the RecyclerView inside that layout
        RecyclerView recyclerView = view.findViewById(R.id.rvProducts);

        // 3. Set up the Grid (2 columns)
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));

        // 4. Create Dummy Data
        // Create Product Data
        List<Product> products = new ArrayList<>();
        products.add(new Product("Cookies Box", 1, "Amira's Kitchen", "⭐⭐⭐⭐", "35 DT+", R.drawable.place_holder_artisan));
        products.add(new Product("Scented Candles", 2, "Lumi Studio", "⭐⭐⭐", "18 DT+", R.drawable.place_holder_artisan));
        products.add(new Product("Art Print", 3, "Yasmine Art", "⭐⭐⭐⭐⭐", "50 DT+", R.drawable.place_holder_artisan));
        products.add(new Product("Potted Plant", 4, "Lemmon Cookies", "⭐⭐⭐", "25 DT+", R.drawable.place_holder_artisan));

// Set ProductAdapter
        ProductAdapter adapter = new ProductAdapter(products);
        recyclerView.setAdapter(adapter);

        // 6. Return the view to the Activity
        return view;
    }
}