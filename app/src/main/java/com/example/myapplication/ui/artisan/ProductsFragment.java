package com.example.myapplication.ui.artisan;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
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
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

public class ProductsFragment extends Fragment {

    private ActivityResultLauncher<PickVisualMediaRequest> pickImgLauncher;
    private Uri selectedImageUri;
    private ImageView ivProductPreviewRef;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        pickImgLauncher = registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
            if (uri != null) {
                try {
                    requireContext().getContentResolver().takePersistableUriPermission(
                            uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                    );
                } catch (Exception ignored) {}
                selectedImageUri = uri;
                if (ivProductPreviewRef != null) {
                    ivProductPreviewRef.setImageURI(uri);
                }
            }
        });
    }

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
        selectedImageUri = null;

        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_add_product, null);
        dialog.setContentView(view);
        dialog.show();

        EditText etName = view.findViewById(R.id.etProductName);
        EditText etDescription = view.findViewById(R.id.etProductDescription);
        EditText etPrice = view.findViewById(R.id.etProductPrice);
        ImageView ivPreview = view.findViewById(R.id.ivProductPreview);
        MaterialButton btnSelectImage = view.findViewById(R.id.btnSelectImage);
        ChipGroup chipGroupCategory = view.findViewById(R.id.chipGroupCategory);
        MaterialButton btnSave = view.findViewById(R.id.btnSaveProduct);

        ivProductPreviewRef = ivPreview;

        btnSelectImage.setOnClickListener(v -> {
            pickImgLauncher.launch(new PickVisualMediaRequest.Builder()
                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                    .build());
        });

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String price = etPrice.getText().toString().trim();

            if (name.isEmpty() || price.isEmpty()) {
                Toast.makeText(getContext(), "Please fill name and price", Toast.LENGTH_SHORT).show();
                return;
            }

            String category = "Baking";
            int checkedChipId = chipGroupCategory.getCheckedChipId();
            if (checkedChipId != View.NO_ID) {
                Chip chip = chipGroupCategory.findViewById(checkedChipId);
                if (chip != null) {
                    category = chip.getText().toString();
                }
            }

            String imageUriString = selectedImageUri != null ? selectedImageUri.toString() : "";

            DatabaseHelper db = DatabaseHelper.getInstance(requireContext());
            boolean success = db.insertProduct(artisanId, name, description, category, price, "New", imageUriString);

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
