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
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.model.Product;
import com.example.myapplication.ui.adapters.ProductAdapter;
import com.example.myapplication.ui.shop.ProductDetailsActivity;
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

    private boolean showingArchived = false;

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
        TextView tvEmpty = view.findViewById(R.id.tvEmptyProducts);
        ChipGroup chipGroupStatus = view.findViewById(R.id.chipGroupProductStatus);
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
        SessionManager session = new SessionManager(requireContext());
        int currentUserId = db.getUserId(session.getUserEmail());
        boolean isOwnProfile = (finalArtisanId == currentUserId);

        if (isOwnProfile && chipGroupStatus != null) {
            chipGroupStatus.setVisibility(View.VISIBLE);
            chipGroupStatus.setOnCheckedChangeListener((group, checkedId) -> {
                showingArchived = (checkedId == R.id.chipArchivedProducts);
                loadProducts(db, finalArtisanId, isOwnProfile, recyclerView, tvEmpty);
            });
        } else if (chipGroupStatus != null) {
            chipGroupStatus.setVisibility(View.GONE);
        }

        loadProducts(db, finalArtisanId, isOwnProfile, recyclerView, tvEmpty);

        return view;
    }

    private void loadProducts(DatabaseHelper db, int artisanId, boolean isOwnProfile, RecyclerView recyclerView, TextView tvEmpty) {
        List<Product> products = db.getProductsByArtisanId(artisanId, showingArchived);

        if (products.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            if (tvEmpty != null) {
                tvEmpty.setVisibility(View.VISIBLE);
                tvEmpty.setText(showingArchived ? "No archived products." : "No active products.");
            }
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            if (tvEmpty != null) tvEmpty.setVisibility(View.GONE);

            ProductAdapter adapter;
            if (isOwnProfile) {
                adapter = new ProductAdapter(products, product -> {
                    if (showingArchived) {
                        showArchivedProductDialog(product, artisanId, recyclerView, tvEmpty, db, isOwnProfile);
                    } else {
                        showActiveProductDialog(product, artisanId, recyclerView, tvEmpty, db, isOwnProfile);
                    }
                });
            } else {
                adapter = new ProductAdapter(products, product -> {
                    Intent intent = new Intent(getContext(), ProductDetailsActivity.class);
                    intent.putExtra(ProductDetailsActivity.EXTRA_PRODUCT, product);
                    startActivity(intent);
                });
            }
            recyclerView.setAdapter(adapter);
        }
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
        TextView tvEmpty = getView() != null ? getView().findViewById(R.id.tvEmptyProducts) : null;
        if (recyclerView != null) {
            showAddProductDialog(artisanId, recyclerView, tvEmpty, db);
        }
    }

    private void showActiveProductDialog(Product product, int artisanId, RecyclerView recyclerView, TextView tvEmpty, DatabaseHelper db, boolean isOwnProfile) {
        if (getContext() == null) return;

        // Freshness check against DB
        if (db.isProductDeleted(product.getId())) {
            Toast.makeText(getContext(), R.string.product_already_deleted, Toast.LENGTH_SHORT).show();
            loadProducts(db, artisanId, isOwnProfile, recyclerView, tvEmpty);
            return;
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(product.getName())
                .setItems(new CharSequence[]{getString(R.string.edit_product), getString(R.string.delete_product)}, (dialog, which) -> {
                    if (which == 0) {
                        if (db.isProductDeleted(product.getId())) {
                            Toast.makeText(getContext(), R.string.cannot_edit_archived_product, Toast.LENGTH_SHORT).show();
                            loadProducts(db, artisanId, isOwnProfile, recyclerView, tvEmpty);
                            return;
                        }
                        showEditProductDialog(product, artisanId, recyclerView, tvEmpty, db, isOwnProfile);
                    } else if (which == 1) {
                        if (db.isProductDeleted(product.getId())) {
                            Toast.makeText(getContext(), R.string.product_already_deleted, Toast.LENGTH_SHORT).show();
                            loadProducts(db, artisanId, isOwnProfile, recyclerView, tvEmpty);
                            return;
                        }
                        new AlertDialog.Builder(requireContext())
                                .setTitle(R.string.delete_product_confirm_title)
                                .setMessage(R.string.delete_product_confirm_message)
                                .setPositiveButton(R.string.delete_product, (d, w) -> {
                                    boolean success = db.softDeleteProduct(product.getId(), artisanId);
                                    if (success) {
                                        Toast.makeText(getContext(), R.string.product_deleted_successfully, Toast.LENGTH_SHORT).show();
                                        loadProducts(db, artisanId, isOwnProfile, recyclerView, tvEmpty);
                                    } else {
                                        Toast.makeText(getContext(), R.string.product_already_deleted, Toast.LENGTH_SHORT).show();
                                        loadProducts(db, artisanId, isOwnProfile, recyclerView, tvEmpty);
                                    }
                                })
                                .setNegativeButton(R.string.cancel, null)
                                .show();
                    }
                })
                .show();
    }

    private void showArchivedProductDialog(Product product, int artisanId, RecyclerView recyclerView, TextView tvEmpty, DatabaseHelper db, boolean isOwnProfile) {
        if (getContext() == null) return;

        new AlertDialog.Builder(requireContext())
                .setTitle(product.getName() + " (" + getString(R.string.archived_products) + ")")
                .setItems(new CharSequence[]{getString(R.string.restore_product)}, (dialog, which) -> {
                    if (which == 0) {
                        new AlertDialog.Builder(requireContext())
                                .setTitle(R.string.restore_product_confirm_title)
                                .setMessage(R.string.restore_product_confirm_message)
                                .setPositiveButton(R.string.restore_product, (d, w) -> {
                                    boolean success = db.restoreProduct(product.getId(), artisanId);
                                    if (success) {
                                        Toast.makeText(getContext(), R.string.product_restored_successfully, Toast.LENGTH_SHORT).show();
                                        loadProducts(db, artisanId, isOwnProfile, recyclerView, tvEmpty);
                                    } else {
                                        Toast.makeText(getContext(), R.string.could_not_restore_product, Toast.LENGTH_SHORT).show();
                                        loadProducts(db, artisanId, isOwnProfile, recyclerView, tvEmpty);
                                    }
                                })
                                .setNegativeButton(R.string.cancel, null)
                                .show();
                    }
                })
                .show();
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

    private void showAddProductDialog(int artisanId, RecyclerView recyclerView, TextView tvEmpty, DatabaseHelper db) {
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
                    etName, ValidationUtils.isValidText(name), getString(R.string.brand_name_required));
            boolean isPriceValid = ValidationUtils.checkField(
                    etPrice, ValidationUtils.isValidText(rawPrice), getString(R.string.price_dt));

            if (!isNameValid || !isPriceValid) return;

            if (selectedImageUris.isEmpty()) {
                Toast.makeText(getContext(), R.string.at_least_one_image_required,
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

            boolean success = db.insertProduct(artisanId, name, description,
                    category, price, "New", uriString.toString());

            if (success) {
                Toast.makeText(getContext(), R.string.product_added_success, Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                SessionManager session = new SessionManager(requireContext());
                boolean isOwn = (artisanId == db.getUserId(session.getUserEmail()));
                loadProducts(db, artisanId, isOwn, recyclerView, tvEmpty);
            } else {
                Toast.makeText(getContext(), R.string.error_adding_product, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showEditProductDialog(Product product, int artisanId, RecyclerView recyclerView, TextView tvEmpty, DatabaseHelper db, boolean isOwnProfile) {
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

        etName.setText(product.getName());
        etDescription.setText(product.getDescription());
        if (product.getPrice() != null) {
            String p = product.getPrice().replace("DT+", "").replace("DT", "").trim();
            etPrice.setText(p);
        }
        btnSave.setText(R.string.save_changes);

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
                    etName, ValidationUtils.isValidText(name), getString(R.string.brand_name_required));
            boolean isPriceValid = ValidationUtils.checkField(
                    etPrice, ValidationUtils.isValidText(rawPrice), getString(R.string.price_dt));

            if (!isNameValid || !isPriceValid) return;

            String price;
            try {
                float floatPrice = Float.parseFloat(rawPrice);
                price = String.format(Locale.getDefault(), "%.2f DT+", floatPrice);
            } catch (NumberFormatException e) {
                price = rawPrice + " DT+";
            }

            String category = product.getCategory() != null ? product.getCategory() : "Baking";
            int checkedChipId = chipGroupCategory.getCheckedChipId();
            if (checkedChipId != View.NO_ID) {
                Chip chip = chipGroupCategory.findViewById(checkedChipId);
                if (chip != null) category = chip.getText().toString();
            }

            String imageUri = product.getImageUri();
            if (!selectedImageUris.isEmpty()) {
                StringBuilder uriString = new StringBuilder();
                for (Uri uri : selectedImageUris) {
                    if (uriString.length() > 0) uriString.append(",");
                    uriString.append(uri.toString());
                }
                imageUri = uriString.toString();
            }

            boolean success = db.updateProduct(product.getId(), artisanId, name, description,
                    category, price, product.getRating(), imageUri);

            if (success) {
                Toast.makeText(getContext(), R.string.product_updated_success, Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                loadProducts(db, artisanId, isOwnProfile, recyclerView, tvEmpty);
            } else {
                Toast.makeText(getContext(), R.string.error_updating_product, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
