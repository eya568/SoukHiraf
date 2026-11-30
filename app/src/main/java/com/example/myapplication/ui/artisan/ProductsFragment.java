package com.example.myapplication.ui.artisan;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
import com.example.myapplication.util.ValidationUtils;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductsFragment extends Fragment {

    private ActivityResultLauncher<PickVisualMediaRequest> pickMultipleImagesLauncher;
    private final List<Uri> selectedImageUris = new ArrayList<>();
    private LinearLayout llImagePreviewsRef;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        pickMultipleImagesLauncher = registerForActivityResult(new ActivityResultContracts.PickMultipleVisualMedia(), uris -> {
            if (uris != null && !uris.isEmpty()) {
                for (Uri uri : uris) {
                    try {
                        requireContext().getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                        );
                    } catch (Exception ignored) {}
                }
                selectedImageUris.clear();
                selectedImageUris.addAll(uris);
                renderImagePreviews();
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

        return view;
    }

    public void openAddProductDialog() {
        int artisanId = 0;
        if (getActivity() != null && getActivity().getIntent() != null) {
            artisanId = getActivity().getIntent().getIntExtra("ARTISAN_ID", 0);
        }
        DatabaseHelper db = DatabaseHelper.getInstance(requireContext());
        if (artisanId == 0) {
            SessionManager session = new SessionManager(requireContext());
            artisanId = db.getUserId(session.getUserEmail());
        }
        RecyclerView recyclerView = getView() != null ? getView().findViewById(R.id.rvProducts) : null;
        if (recyclerView != null) {
            showAddProductDialog(artisanId, recyclerView);
        }
    }

    private void renderImagePreviews() {
        if (llImagePreviewsRef == null) return;

        llImagePreviewsRef.removeAllViews();

        for (int i = 0; i < selectedImageUris.size(); i++) {
            final int index = i;
            View thumbView = getLayoutInflater().inflate(
                    R.layout.item_product_image_preview, llImagePreviewsRef, false);

            ImageView ivThumb = thumbView.findViewById(R.id.ivThumb);
            ImageView btnRemove = thumbView.findViewById(R.id.btnRemoveThumb);

            ivThumb.setImageURI(selectedImageUris.get(index));

            btnRemove.setOnClickListener(v -> {
                selectedImageUris.remove(index);
                renderImagePreviews();
            });

            llImagePreviewsRef.addView(thumbView);
        }
    }

    private void showAddProductDialog(int artisanId, RecyclerView recyclerView) {
        if (getContext() == null) return;
        selectedImageUris.clear();

        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_add_product, null);
        dialog.setContentView(view);
        dialog.show();

        EditText etName = view.findViewById(R.id.etProductName);
        EditText etDescription = view.findViewById(R.id.etProductDescription);
        EditText etPrice = view.findViewById(R.id.etProductPrice);
        LinearLayout llPreviews = view.findViewById(R.id.llImagePreviews);
        MaterialButton btnSelectImage = view.findViewById(R.id.btnSelectImage);
        ChipGroup chipGroupCategory = view.findViewById(R.id.chipGroupCategory);
        MaterialButton btnSave = view.findViewById(R.id.btnSaveProduct);

        llImagePreviewsRef = llPreviews;

        btnSelectImage.setOnClickListener(v -> pickMultipleImagesLauncher.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()
        ));

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String rawPrice = etPrice.getText().toString().trim();

            boolean isNameValid = ValidationUtils.checkField(
                    etName, ValidationUtils.isValidText(name), "Product name is required");
            boolean isPriceValid = ValidationUtils.checkField(
                    etPrice, ValidationUtils.isValidText(rawPrice), "Price is required");

            if (!isNameValid || !isPriceValid) return;

            if (selectedImageUris.isEmpty()) {
                Toast.makeText(getContext(), "At least one product image is required",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            String price;
            try {
                float floatPrice = Float.parseFloat(rawPrice);
                price = String.format(Locale.getDefault(), "%.2f DT+", floatPrice);
            } catch (NumberFormatException e) {
                price = rawPrice + " DT+";
            }

            String category = "Baking";
            int checkedChipId = chipGroupCategory.getCheckedChipId();
            if (checkedChipId != View.NO_ID) {
                Chip chip = chipGroupCategory.findViewById(checkedChipId);
                if (chip != null) category = chip.getText().toString();
            }

            StringBuilder uriString = new StringBuilder();
            for (Uri uri : selectedImageUris) {
                if (uriString.length() > 0) uriString.append(",");
                uriString.append(uri.toString());
            }

            DatabaseHelper db = DatabaseHelper.getInstance(requireContext());
            boolean success = db.insertProduct(artisanId, name, description,
                    category, price, "New", uriString.toString());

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
