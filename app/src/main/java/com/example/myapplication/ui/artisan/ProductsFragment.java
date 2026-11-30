package com.example.myapplication.ui.artisan;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.model.Product;
import com.example.myapplication.ui.adapters.ProductAdapter;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class ProductsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_products, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.rvProducts);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));

        int artisanId = 0;
        if (getActivity() != null && getActivity().getIntent() != null) {
            artisanId = getActivity().getIntent().getIntExtra("ARTISAN_ID", 0);
        }

        DatabaseHelper db = DatabaseHelper.getInstance(requireContext());
        if (artisanId == 0) {
            SessionManager session = new SessionManager(requireContext());
            artisanId = db.getUserId(session.getUserEmail());
        }

        final int finalArtisanId = artisanId;

        List<Product> products = db.getProductsByArtisanId(finalArtisanId);
        ProductAdapter adapter = new ProductAdapter(products);
        recyclerView.setAdapter(adapter);

        View btnAddProduct = view.findViewById(R.id.btnAddProduct);
        if (btnAddProduct != null) {
            btnAddProduct.setOnClickListener(v -> showAddProductDialog(finalArtisanId, recyclerView));
        }

        return view;
    }

    private void showAddProductDialog(int artisanId, RecyclerView recyclerView) {
        if (getContext() == null) return;
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_add_product, null);
        dialog.setContentView(view);
        dialog.show();

        EditText etName = view.findViewById(R.id.etProductName);
        EditText etPrice = view.findViewById(R.id.etProductPrice);
        EditText etImage = view.findViewById(R.id.etProductImageUri);
        MaterialButton btnSave = view.findViewById(R.id.btnSaveProduct);

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String price = etPrice.getText().toString().trim();
            String imageUri = etImage.getText().toString().trim();

            if (name.isEmpty() || price.isEmpty()) {
                Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            DatabaseHelper db = DatabaseHelper.getInstance(requireContext());

            boolean success = db.insertProduct(artisanId, name, price + " DT+", "New", imageUri);

            if (success) {
                Toast.makeText(getContext(), "Product Added!", Toast.LENGTH_SHORT).show();
                dialog.dismiss();

                List<Product> updatedProducts = db.getProductsByArtisanId(artisanId);
                recyclerView.setAdapter(new ProductAdapter(updatedProducts));
            } else {
                Toast.makeText(getContext(), "Error adding product", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
