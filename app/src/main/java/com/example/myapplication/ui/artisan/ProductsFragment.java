package com.example.myapplication.ui.artisan;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.model.Product;
import com.example.myapplication.ui.adapters.ProductAdapter;
import com.example.myapplication.ui.shop.ProductDetailsActivity;
import com.example.myapplication.util.ValidationUtils;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductsFragment extends Fragment {

    private final List<Uri> selectedImageUris = new ArrayList<>();
    private ActivityResultLauncher<PickVisualMediaRequest> pickMultipleImagesLauncher;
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
        View llProfileTabBar = view.findViewById(R.id.llProfileTabBar);
        View tabDivider = view.findViewById(R.id.tabDivider);
        View tabActive = view.findViewById(R.id.tabActiveProducts);
        View tabArchived = view.findViewById(R.id.tabArchivedProducts);
        ImageView ivActiveIcon = view.findViewById(R.id.ivActiveTabIcon);
        TextView tvActiveText = view.findViewById(R.id.tvActiveTabText);
        View indicatorActive = view.findViewById(R.id.indicatorActive);
        ImageView ivArchivedIcon = view.findViewById(R.id.ivArchivedTabIcon);
        TextView tvArchivedText = view.findViewById(R.id.tvArchivedTabText);
        View indicatorArchived = view.findViewById(R.id.indicatorArchived);

        recyclerView.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));

        DatabaseHelper db = DatabaseHelper.getInstance(requireContext());

        int artisanId = resolveArtisanId(db);
        boolean isOwnProfile = isOwnProfile(db, artisanId);

        if (isOwnProfile && llProfileTabBar != null) {
            llProfileTabBar.setVisibility(View.VISIBLE);
            if (tabDivider != null) tabDivider.setVisibility(View.VISIBLE);

            if (tabActive != null) {
                tabActive.setOnClickListener(v -> {
                    showingArchived = false;
                    if (ivActiveIcon != null) {
                        ivActiveIcon.setAlpha(1.0f);
                        ivActiveIcon.setColorFilter(ContextCompat.getColor(requireContext(), R.color.secondary));
                    }
                    if (tvActiveText != null) {
                        tvActiveText.setAlpha(1.0f);
                        tvActiveText.setTextColor(ContextCompat.getColor(requireContext(), R.color.secondary));
                    }
                    if (indicatorActive != null) indicatorActive.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.secondary));

                    if (ivArchivedIcon != null) {
                        ivArchivedIcon.setAlpha(0.4f);
                        ivArchivedIcon.setColorFilter(ContextCompat.getColor(requireContext(), R.color.sub_text));
                    }
                    if (tvArchivedText != null) {
                        tvArchivedText.setAlpha(0.4f);
                        tvArchivedText.setTextColor(ContextCompat.getColor(requireContext(), R.color.sub_text));
                    }
                    if (indicatorArchived != null) indicatorArchived.setBackgroundColor(Color.TRANSPARENT);

                    loadProducts(db, artisanId, isOwnProfile, recyclerView, tvEmpty);
                });
            }

            if (tabArchived != null) {
                tabArchived.setOnClickListener(v -> {
                    showingArchived = true;
                    if (ivArchivedIcon != null) {
                        ivArchivedIcon.setAlpha(1.0f);
                        ivArchivedIcon.setColorFilter(ContextCompat.getColor(requireContext(), R.color.secondary));
                    }
                    if (tvArchivedText != null) {
                        tvArchivedText.setAlpha(1.0f);
                        tvArchivedText.setTextColor(ContextCompat.getColor(requireContext(), R.color.secondary));
                    }
                    if (indicatorArchived != null) indicatorArchived.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.secondary));

                    if (ivActiveIcon != null) {
                        ivActiveIcon.setAlpha(0.4f);
                        ivActiveIcon.setColorFilter(ContextCompat.getColor(requireContext(), R.color.sub_text));
                    }
                    if (tvActiveText != null) {
                        tvActiveText.setAlpha(0.4f);
                        tvActiveText.setTextColor(ContextCompat.getColor(requireContext(), R.color.sub_text));
                    }
                    if (indicatorActive != null) indicatorActive.setBackgroundColor(Color.TRANSPARENT);

                    loadProducts(db, artisanId, isOwnProfile, recyclerView, tvEmpty);
                });
            }
        } else if (llProfileTabBar != null) {
            llProfileTabBar.setVisibility(View.GONE);
            if (tabDivider != null) tabDivider.setVisibility(View.GONE);
        }

        loadProducts(db, artisanId, isOwnProfile, recyclerView, tvEmpty);

        return view;
    }

    private int resolveArtisanId(DatabaseHelper db) {
        int artisanId = 0;
        if (getActivity() != null && getActivity().getIntent() != null) {
            artisanId = getActivity().getIntent().getIntExtra("ARTISAN_ID", 0);
        }
        if (artisanId == 0) {
            SessionManager session = new SessionManager(requireContext());
            artisanId = db.getUserId(session.getUserEmail());
        }
        return artisanId;
    }

    private boolean isOwnProfile(DatabaseHelper db, int artisanId) {
        SessionManager session = new SessionManager(requireContext());
        int currentUserId = db.getUserId(session.getUserEmail());
        return (artisanId == currentUserId);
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
        DatabaseHelper db = DatabaseHelper.getInstance(requireContext());
        int artisanId = resolveArtisanId(db);
        boolean isOwnProfile = isOwnProfile(db, artisanId);

        if (getView() != null) {
            RecyclerView recyclerView = getView().findViewById(R.id.rvProducts);
            TextView tvEmpty = getView().findViewById(R.id.tvEmptyProducts);
            showAddProductDialog(artisanId, recyclerView, tvEmpty, db);
        }
    }

    private void showActiveProductDialog(Product product, int artisanId, RecyclerView recyclerView, TextView tvEmpty, DatabaseHelper db, boolean isOwnProfile) {
        if (getContext() == null) return;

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
                .setTitle(product.getName() + " (" + getString(R.string.archived) + ")")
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

            Glide.with(this)
                    .load(selectedImageUris.get(index))
                    .placeholder(R.drawable.placeholder_image)
                    .error(R.drawable.placeholder_image)
                    .into(ivThumb);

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

        dialog.setOnShowListener(dialogInterface -> {
            BottomSheetDialog bsd = (BottomSheetDialog) dialogInterface;
            View bottomSheetInternal = bsd.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheetInternal != null) {
                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheetInternal);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                behavior.setSkipCollapsed(true);
                behavior.setDraggable(false);
                ViewGroup.LayoutParams lp = bottomSheetInternal.getLayoutParams();
                lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
                bottomSheetInternal.setLayoutParams(lp);
            }
        });
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }

        dialog.show();

        NestedScrollView nestedScrollView = view.findViewById(R.id.nestedScrollView);
        EditText etName = view.findViewById(R.id.etProductName);
        EditText etDescription = view.findViewById(R.id.etProductDescription);
        EditText etPrice = view.findViewById(R.id.etProductPrice);
        LinearLayout llPreviews = view.findViewById(R.id.llImagePreviews);
        View llImageSection = view.findViewById(R.id.llImageSection);
        MaterialButton btnSelectImage = view.findViewById(R.id.btnSelectImage);
        ChipGroup chipGroupCategory = view.findViewById(R.id.chipGroupCategory);

        EditText etMinOrderQty = view.findViewById(R.id.etMinOrderQty);
        Spinner spinnerUnit = view.findViewById(R.id.spinnerUnit);
        EditText etLeadTime = view.findViewById(R.id.etLeadTime);
        Spinner spinnerAvailability = view.findViewById(R.id.spinnerAvailability);
        EditText etWeeklyCapacity = view.findViewById(R.id.etWeeklyCapacity);
        Spinner spinnerDeliveryOptions = view.findViewById(R.id.spinnerDeliveryOptions);
        EditText etDeliveryZones = view.findViewById(R.id.etDeliveryZones);
        EditText etDeliveryFee = view.findViewById(R.id.etDeliveryFee);
        EditText etMaterials = view.findViewById(R.id.etMaterials);

        MaterialButton btnSave = view.findViewById(R.id.btnSaveProduct);

        String[] units = {"piece", "dozen", "kg", "box"};
        ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(requireContext(), R.layout.item_spinner, units);
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        if (spinnerUnit != null) spinnerUnit.setAdapter(unitAdapter);

        String[] availabilities = {"IN_STOCK", "MADE_TO_ORDER", "LIMITED"};
        ArrayAdapter<String> availAdapter = new ArrayAdapter<>(requireContext(), R.layout.item_spinner, availabilities);
        availAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        if (spinnerAvailability != null) {
            spinnerAvailability.setAdapter(availAdapter);
            spinnerAvailability.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view1, int position, long id) {
                    if ("LIMITED".equalsIgnoreCase(availabilities[position]) && etWeeklyCapacity != null) {
                        etWeeklyCapacity.setVisibility(View.VISIBLE);
                    } else if (etWeeklyCapacity != null) {
                        etWeeklyCapacity.setVisibility(View.GONE);
                    }
                }
                @Override public void onNothingSelected(AdapterView<?> parent) {}
            });
        }

        String[] deliveryOpts = {"BOTH", "PICKUP", "DELIVERY"};
        ArrayAdapter<String> delAdapter = new ArrayAdapter<>(requireContext(), R.layout.item_spinner, deliveryOpts);
        delAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        if (spinnerDeliveryOptions != null) {
            spinnerDeliveryOptions.setAdapter(delAdapter);
            spinnerDeliveryOptions.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view1, int position, long id) {
                    String selectedOpt = deliveryOpts[position];
                    if ("PICKUP".equalsIgnoreCase(selectedOpt)) {
                        if (etDeliveryZones != null) etDeliveryZones.setVisibility(View.GONE);
                        if (etDeliveryFee != null) etDeliveryFee.setVisibility(View.GONE);
                    } else {
                        if (etDeliveryZones != null) etDeliveryZones.setVisibility(View.VISIBLE);
                        if (etDeliveryFee != null) etDeliveryFee.setVisibility(View.VISIBLE);
                    }
                }
                @Override public void onNothingSelected(AdapterView<?> parent) {}
            });
        }

        llImagePreviewsRef = llPreviews;
        if (llImageSection != null) llImageSection.setVisibility(View.VISIBLE);

        btnSelectImage.setOnClickListener(v -> pickMultipleImagesLauncher.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()
        ));

        btnSave.setOnClickListener(v -> {
            if (llImageSection != null) llImageSection.setVisibility(View.VISIBLE);
            renderImagePreviews();

            String name = etName.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String rawPrice = etPrice.getText().toString().trim();

            boolean isNameValid = ValidationUtils.checkField(
                    etName, ValidationUtils.isValidText(name), getString(R.string.brand_name_required));
            boolean isPriceValid = ValidationUtils.checkField(
                    etPrice, ValidationUtils.isValidText(rawPrice), getString(R.string.price_dt));

            String minOrderQtyStr = etMinOrderQty != null ? etMinOrderQty.getText().toString().trim() : "";
            boolean isMinOrderValid = ValidationUtils.checkField(
                    etMinOrderQty, ValidationUtils.isValidText(minOrderQtyStr), getString(R.string.error_invalid_number));

            String leadTimeStr = etLeadTime != null ? etLeadTime.getText().toString().trim() : "";
            boolean isLeadTimeValid = ValidationUtils.checkField(
                    etLeadTime, ValidationUtils.isValidText(leadTimeStr), getString(R.string.error_invalid_number));

            if (!isNameValid || !isPriceValid || !isMinOrderValid || !isLeadTimeValid) {
                renderImagePreviews();
                if (nestedScrollView != null) nestedScrollView.smoothScrollTo(0, 0);
                return;
            }

            if (selectedImageUris.isEmpty()) {
                Toast.makeText(getContext(), R.string.at_least_one_image_required,
                        Toast.LENGTH_SHORT).show();
                renderImagePreviews();
                if (nestedScrollView != null) nestedScrollView.smoothScrollTo(0, 0);
                return;
            }

            double minOrderQty = 1.0;
            try {
                minOrderQty = Double.parseDouble(minOrderQtyStr);
            } catch (Exception ignored) {}
            if (minOrderQty < 0.1) {
                if (etMinOrderQty != null) etMinOrderQty.setError(getString(R.string.error_invalid_number));
                renderImagePreviews();
                if (nestedScrollView != null) nestedScrollView.smoothScrollTo(0, 0);
                return;
            }

            int leadTime = 0;
            try {
                leadTime = Integer.parseInt(leadTimeStr);
            } catch (Exception ignored) {}
            if (leadTime < 0) {
                if (etLeadTime != null) etLeadTime.setError(getString(R.string.error_invalid_number));
                renderImagePreviews();
                if (nestedScrollView != null) nestedScrollView.smoothScrollTo(0, 0);
                return;
            }

            String unit = spinnerUnit != null ? units[spinnerUnit.getSelectedItemPosition()] : "piece";
            String availability = spinnerAvailability != null ? availabilities[spinnerAvailability.getSelectedItemPosition()] : "IN_STOCK";
            String deliveryOption = spinnerDeliveryOptions != null ? deliveryOpts[spinnerDeliveryOptions.getSelectedItemPosition()] : "BOTH";

            int weeklyCap = 0;
            if ("LIMITED".equalsIgnoreCase(availability)) {
                try {
                    if (etWeeklyCapacity != null && !etWeeklyCapacity.getText().toString().trim().isEmpty()) {
                        weeklyCap = Integer.parseInt(etWeeklyCapacity.getText().toString().trim());
                    }
                } catch (Exception ignored) {}
                if (weeklyCap <= 0) {
                    if (etWeeklyCapacity != null) etWeeklyCapacity.setError(getString(R.string.error_invalid_number));
                    renderImagePreviews();
                    if (nestedScrollView != null) nestedScrollView.smoothScrollTo(0, 0);
                    return;
                }
            }

            double deliveryFee = 0.0;
            try {
                if (etDeliveryFee != null && !etDeliveryFee.getText().toString().trim().isEmpty()) {
                    deliveryFee = Double.parseDouble(etDeliveryFee.getText().toString().trim());
                }
            } catch (Exception ignored) {}
            if (deliveryFee < 0.0) {
                if (etDeliveryFee != null) etDeliveryFee.setError(getString(R.string.error_invalid_number));
                renderImagePreviews();
                if (nestedScrollView != null) nestedScrollView.smoothScrollTo(0, 0);
                return;
            }

            String deliveryZones = etDeliveryZones != null ? etDeliveryZones.getText().toString().trim() : "";
            String materials = etMaterials != null ? etMaterials.getText().toString().trim() : "";

            if ("PICKUP".equalsIgnoreCase(deliveryOption)) {
                deliveryZones = "";
                deliveryFee = 0.0;
            }

            String price;
            try {
                float floatPrice = Float.parseFloat(rawPrice);
                price = String.format(Locale.getDefault(), "%.2f DT", floatPrice);
            } catch (NumberFormatException e) {
                price = rawPrice.endsWith("DT") ? rawPrice : rawPrice + " DT";
            }

            String category = "Baking";
            int checkedChipId = chipGroupCategory.getCheckedChipId();
            if (checkedChipId != View.NO_ID) {
                Chip chip = chipGroupCategory.findViewById(checkedChipId);
                if (chip != null) category = chip.getText().toString();
            }

            String uriString = TextUtils.join(",", selectedImageUris);

            boolean success = db.insertProduct(artisanId, name, description,
                    category, price, "New", uriString,
                    minOrderQty, unit, leadTime, availability,
                    weeklyCap, deliveryOption, deliveryZones, deliveryFee, materials);

            if (success) {
                Toast.makeText(getContext(), R.string.product_added_success, Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                boolean isOwn = isOwnProfile(db, artisanId);
                loadProducts(db, artisanId, isOwn, recyclerView, tvEmpty);
            } else {
                Toast.makeText(getContext(), R.string.error_adding_product, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showEditProductDialog(Product product, int artisanId, RecyclerView recyclerView, TextView tvEmpty, DatabaseHelper db, boolean isOwnProfile) {
        if (getContext() == null) return;

        Product dbProd = db.getProductById(product.getId());
        final Product targetProduct = (dbProd != null) ? dbProd : product;

        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_add_product, null);
        dialog.setContentView(view);

        dialog.setOnShowListener(dialogInterface -> {
            BottomSheetDialog bsd = (BottomSheetDialog) dialogInterface;
            View bottomSheetInternal = bsd.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheetInternal != null) {
                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheetInternal);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                behavior.setSkipCollapsed(true);
                behavior.setDraggable(false);
                ViewGroup.LayoutParams lp = bottomSheetInternal.getLayoutParams();
                lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
                bottomSheetInternal.setLayoutParams(lp);
            }
        });
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }

        dialog.show();

        NestedScrollView nestedScrollView = view.findViewById(R.id.nestedScrollView);
        TextView tvTitle = view.findViewById(R.id.tvDialogTitle);
        if (tvTitle != null) tvTitle.setText(R.string.edit_product);

        EditText etName = view.findViewById(R.id.etProductName);
        EditText etDescription = view.findViewById(R.id.etProductDescription);
        EditText etPrice = view.findViewById(R.id.etProductPrice);
        LinearLayout llPreviews = view.findViewById(R.id.llImagePreviews);
        View llImageSection = view.findViewById(R.id.llImageSection);
        MaterialButton btnSelectImage = view.findViewById(R.id.btnSelectImage);
        ChipGroup chipGroupCategory = view.findViewById(R.id.chipGroupCategory);

        EditText etMinOrderQty = view.findViewById(R.id.etMinOrderQty);
        Spinner spinnerUnit = view.findViewById(R.id.spinnerUnit);
        EditText etLeadTime = view.findViewById(R.id.etLeadTime);
        Spinner spinnerAvailability = view.findViewById(R.id.spinnerAvailability);
        EditText etWeeklyCapacity = view.findViewById(R.id.etWeeklyCapacity);
        Spinner spinnerDeliveryOptions = view.findViewById(R.id.spinnerDeliveryOptions);
        EditText etDeliveryZones = view.findViewById(R.id.etDeliveryZones);
        EditText etDeliveryFee = view.findViewById(R.id.etDeliveryFee);
        EditText etMaterials = view.findViewById(R.id.etMaterials);

        MaterialButton btnSave = view.findViewById(R.id.btnSaveProduct);

        String[] units = {"piece", "dozen", "kg", "box"};
        ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(requireContext(), R.layout.item_spinner, units);
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        if (spinnerUnit != null) spinnerUnit.setAdapter(unitAdapter);

        String[] availabilities = {"IN_STOCK", "MADE_TO_ORDER", "LIMITED"};
        ArrayAdapter<String> availAdapter = new ArrayAdapter<>(requireContext(), R.layout.item_spinner, availabilities);
        availAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        if (spinnerAvailability != null) {
            spinnerAvailability.setAdapter(availAdapter);
            spinnerAvailability.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view1, int position, long id) {
                    if ("LIMITED".equalsIgnoreCase(availabilities[position]) && etWeeklyCapacity != null) {
                        etWeeklyCapacity.setVisibility(View.VISIBLE);
                    } else if (etWeeklyCapacity != null) {
                        etWeeklyCapacity.setVisibility(View.GONE);
                    }
                }
                @Override public void onNothingSelected(AdapterView<?> parent) {}
            });
        }

        String[] deliveryOpts = {"BOTH", "PICKUP", "DELIVERY"};
        ArrayAdapter<String> delAdapter = new ArrayAdapter<>(requireContext(), R.layout.item_spinner, deliveryOpts);
        delAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        if (spinnerDeliveryOptions != null) {
            spinnerDeliveryOptions.setAdapter(delAdapter);
            spinnerDeliveryOptions.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view1, int position, long id) {
                    String selectedOpt = deliveryOpts[position];
                    if ("PICKUP".equalsIgnoreCase(selectedOpt)) {
                        if (etDeliveryZones != null) etDeliveryZones.setVisibility(View.GONE);
                        if (etDeliveryFee != null) etDeliveryFee.setVisibility(View.GONE);
                    } else {
                        if (etDeliveryZones != null) etDeliveryZones.setVisibility(View.VISIBLE);
                        if (etDeliveryFee != null) etDeliveryFee.setVisibility(View.VISIBLE);
                    }
                }
                @Override public void onNothingSelected(AdapterView<?> parent) {}
            });
        }

        // Pre-populate fields
        etName.setText(targetProduct.getName());
        etDescription.setText(targetProduct.getDescription());
        if (targetProduct.getPrice() != null) {
            String p = targetProduct.getPrice().replace("DT+", "").replace("DT", "").trim();
            etPrice.setText(p);
        }
        if (etMinOrderQty != null) etMinOrderQty.setText(targetProduct.getFormattedMinOrderQuantity());
        if (etLeadTime != null) etLeadTime.setText(String.valueOf(targetProduct.getLeadTimeDays()));
        if (etWeeklyCapacity != null) etWeeklyCapacity.setText(String.valueOf(targetProduct.getWeeklyCapacity()));
        if (etDeliveryZones != null) etDeliveryZones.setText(targetProduct.getDeliveryZones());
        if (etDeliveryFee != null) etDeliveryFee.setText(String.valueOf(targetProduct.getDeliveryFee()));
        if (etMaterials != null) etMaterials.setText(targetProduct.getMaterialsOrIngredients());

        // Pre-select Category Chip
        if (chipGroupCategory != null && targetProduct.getCategory() != null) {
            for (int i = 0; i < chipGroupCategory.getChildCount(); i++) {
                View child = chipGroupCategory.getChildAt(i);
                if (child instanceof Chip) {
                    Chip chip = (Chip) child;
                    if (chip.getText().toString().equalsIgnoreCase(targetProduct.getCategory())) {
                        chip.setChecked(true);
                        break;
                    }
                }
            }
        }

        // Pre-select Spinners
        if (spinnerUnit != null) {
            for (int i = 0; i < units.length; i++) {
                if (units[i].equalsIgnoreCase(targetProduct.getUnit())) {
                    spinnerUnit.setSelection(i);
                    break;
                }
            }
        }
        if (spinnerAvailability != null) {
            for (int i = 0; i < availabilities.length; i++) {
                if (availabilities[i].equalsIgnoreCase(targetProduct.getAvailability())) {
                    spinnerAvailability.setSelection(i);
                    if ("LIMITED".equalsIgnoreCase(targetProduct.getAvailability()) && etWeeklyCapacity != null) {
                        etWeeklyCapacity.setVisibility(View.VISIBLE);
                    }
                    break;
                }
            }
        }
        if (spinnerDeliveryOptions != null) {
            for (int i = 0; i < deliveryOpts.length; i++) {
                if (deliveryOpts[i].equalsIgnoreCase(targetProduct.getDeliveryOptions())) {
                    spinnerDeliveryOptions.setSelection(i);
                    if ("PICKUP".equalsIgnoreCase(deliveryOpts[i])) {
                        if (etDeliveryZones != null) etDeliveryZones.setVisibility(View.GONE);
                        if (etDeliveryFee != null) etDeliveryFee.setVisibility(View.GONE);
                    } else {
                        if (etDeliveryZones != null) etDeliveryZones.setVisibility(View.VISIBLE);
                        if (etDeliveryFee != null) etDeliveryFee.setVisibility(View.VISIBLE);
                    }
                    break;
                }
            }
        }

        // Pre-populate Image Previews
        llImagePreviewsRef = llPreviews;
        selectedImageUris.clear();
        if (targetProduct.getImageUri() != null && !targetProduct.getImageUri().trim().isEmpty()) {
            for (String u : targetProduct.getImageUri().split(",")) {
                if (!u.trim().isEmpty()) {
                    try {
                        selectedImageUris.add(Uri.parse(u.trim()));
                    } catch (Exception ignored) {}
                }
            }
        }
        renderImagePreviews();

        btnSave.setText(R.string.save_changes);

        llImagePreviewsRef = llPreviews;
        if (llImageSection != null) llImageSection.setVisibility(View.VISIBLE);

        btnSelectImage.setOnClickListener(v -> pickMultipleImagesLauncher.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()
        ));

        btnSave.setOnClickListener(v -> {
            if (llImageSection != null) llImageSection.setVisibility(View.VISIBLE);
            renderImagePreviews();

            String name = etName.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String rawPrice = etPrice.getText().toString().trim();

            boolean isNameValid = ValidationUtils.checkField(
                    etName, ValidationUtils.isValidText(name), getString(R.string.brand_name_required));
            boolean isPriceValid = ValidationUtils.checkField(
                    etPrice, ValidationUtils.isValidText(rawPrice), getString(R.string.price_dt));

            String minOrderQtyStr = etMinOrderQty != null ? etMinOrderQty.getText().toString().trim() : "";
            boolean isMinOrderValid = ValidationUtils.checkField(
                    etMinOrderQty, ValidationUtils.isValidText(minOrderQtyStr), getString(R.string.error_invalid_number));

            String leadTimeStr = etLeadTime != null ? etLeadTime.getText().toString().trim() : "";
            boolean isLeadTimeValid = ValidationUtils.checkField(
                    etLeadTime, ValidationUtils.isValidText(leadTimeStr), getString(R.string.error_invalid_number));

            if (!isNameValid || !isPriceValid || !isMinOrderValid || !isLeadTimeValid) {
                renderImagePreviews();
                if (nestedScrollView != null) nestedScrollView.smoothScrollTo(0, 0);
                return;
            }

            double minOrderQty = 1.0;
            try {
                minOrderQty = Double.parseDouble(minOrderQtyStr);
            } catch (Exception ignored) {}
            if (minOrderQty < 0.1) {
                if (etMinOrderQty != null) etMinOrderQty.setError(getString(R.string.error_invalid_number));
                renderImagePreviews();
                if (nestedScrollView != null) nestedScrollView.smoothScrollTo(0, 0);
                return;
            }

            int leadTime = 0;
            try {
                leadTime = Integer.parseInt(leadTimeStr);
            } catch (Exception ignored) {}
            if (leadTime < 0) {
                if (etLeadTime != null) etLeadTime.setError(getString(R.string.error_invalid_number));
                renderImagePreviews();
                if (nestedScrollView != null) nestedScrollView.smoothScrollTo(0, 0);
                return;
            }

            String unit = spinnerUnit != null ? units[spinnerUnit.getSelectedItemPosition()] : "piece";
            String availability = spinnerAvailability != null ? availabilities[spinnerAvailability.getSelectedItemPosition()] : "IN_STOCK";
            String deliveryOption = spinnerDeliveryOptions != null ? deliveryOpts[spinnerDeliveryOptions.getSelectedItemPosition()] : "BOTH";

            int weeklyCap = 0;
            if ("LIMITED".equalsIgnoreCase(availability)) {
                try {
                    if (etWeeklyCapacity != null && !etWeeklyCapacity.getText().toString().trim().isEmpty()) {
                        weeklyCap = Integer.parseInt(etWeeklyCapacity.getText().toString().trim());
                    }
                } catch (Exception ignored) {}
                if (weeklyCap <= 0) {
                    if (etWeeklyCapacity != null) etWeeklyCapacity.setError(getString(R.string.error_invalid_number));
                    renderImagePreviews();
                    if (nestedScrollView != null) nestedScrollView.smoothScrollTo(0, 0);
                    return;
                }
            }

            double deliveryFee = 0.0;
            try {
                if (etDeliveryFee != null && !etDeliveryFee.getText().toString().trim().isEmpty()) {
                    deliveryFee = Double.parseDouble(etDeliveryFee.getText().toString().trim());
                }
            } catch (Exception ignored) {}
            if (deliveryFee < 0.0) {
                if (etDeliveryFee != null) etDeliveryFee.setError(getString(R.string.error_invalid_number));
                renderImagePreviews();
                if (nestedScrollView != null) nestedScrollView.smoothScrollTo(0, 0);
                return;
            }

            String deliveryZones = etDeliveryZones != null ? etDeliveryZones.getText().toString().trim() : "";
            String materials = etMaterials != null ? etMaterials.getText().toString().trim() : "";

            if ("PICKUP".equalsIgnoreCase(deliveryOption)) {
                deliveryZones = "";
                deliveryFee = 0.0;
            }

            String price;
            try {
                float floatPrice = Float.parseFloat(rawPrice);
                price = String.format(Locale.getDefault(), "%.2f DT", floatPrice);
            } catch (NumberFormatException e) {
                price = rawPrice.endsWith("DT") ? rawPrice : rawPrice + " DT";
            }

            String category = "Baking";
            int checkedChipId = chipGroupCategory.getCheckedChipId();
            if (checkedChipId != View.NO_ID) {
                Chip chip = chipGroupCategory.findViewById(checkedChipId);
                if (chip != null) category = chip.getText().toString();
            }

            String uriString = TextUtils.join(",", selectedImageUris);

            boolean success = db.updateProduct(targetProduct.getId(), artisanId, name, description,
                    category, price, "New", uriString,
                    minOrderQty, unit, leadTime, availability,
                    weeklyCap, deliveryOption, deliveryZones, deliveryFee, materials);

            if (success) {
                Toast.makeText(getContext(), R.string.product_updated_success, Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                boolean isOwn = isOwnProfile(db, artisanId);
                loadProducts(db, artisanId, isOwn, recyclerView, tvEmpty);
            } else {
                Toast.makeText(getContext(), R.string.error_updating_product, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
