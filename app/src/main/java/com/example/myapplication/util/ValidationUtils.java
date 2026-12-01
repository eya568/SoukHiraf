package com.example.myapplication.util;

import android.text.TextUtils;
import android.util.Patterns;
import android.widget.EditText;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
public class ValidationUtils {

    public static boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static boolean isValidPassword(String password) {
        //return password != null && password.length() >= 8;
        return true;
    }

    public static boolean doPasswordsMatch(String password, String confirmPassword) {
        return password != null && password.equals(confirmPassword);
    }

    public static boolean isValidPhoneNumber(String phoneNumber) {
        return phoneNumber != null && phoneNumber.matches("\\d{8}");
    }

    public static boolean isValidName(String name) {
        return name != null && name.trim().matches("^[a-zA-Z\\s'-]{2,}$");
    }

    public static boolean isValidText(String text) {
        return text != null && !text.trim().isEmpty();
    }

    public static boolean checkField(EditText editText, boolean isValid, String errorMsg) {
        if (!isValid) {
            editText.setError(errorMsg);
            editText.requestFocus();
            return false;
        } else {
            editText.setError(null);
            return true;
        }
    }

    public static String getSelectedChips(ChipGroup chipGroup) {
        StringBuilder selectedItems = new StringBuilder();
        for (int id : chipGroup.getCheckedChipIds()) {
            Chip chip = chipGroup.findViewById(id);
            if (chip != null) {
                if (selectedItems.length() > 0) {
                    selectedItems.append(", ");
                }
                selectedItems.append(chip.getText());
            }
        }
        return selectedItems.toString();
    }
    public class ReviewDialogHelper {

        public static void show(Context context, int orderId, int artisanId,
                                String shopOwnerName, Runnable onSuccess) {

            BottomSheetDialog dialog = new BottomSheetDialog(context);
            View view = LayoutInflater.from(context)
                    .inflate(R.layout.dialog_leave_review, null);
            dialog.setContentView(view);
            dialog.show();

            ImageView[] stars = new ImageView[]{
                    view.findViewById(R.id.star1),
                    view.findViewById(R.id.star2),
                    view.findViewById(R.id.star3),
                    view.findViewById(R.id.star4),
                    view.findViewById(R.id.star5)
            };
            EditText etComment = view.findViewById(R.id.etReviewComment);
            MaterialButton btnSave = view.findViewById(R.id.btnSaveReview);

            final int[] selectedRating = {0};

            for (int i = 0; i < stars.length; i++) {
                final int idx = i;
                stars[i].setOnClickListener(v -> {
                    selectedRating[0] = idx + 1;
                    for (int j = 0; j < stars.length; j++) {
                        stars[j].setAlpha(j <= idx ? 1f : 0.3f);
                    }
                });
            }
            // Default state: all stars visible but none selected
            for (ImageView s : stars) s.setAlpha(0.3f);

            btnSave.setOnClickListener(v -> {
                if (selectedRating[0] == 0) {
                    Toast.makeText(context, "Please choose a rating", Toast.LENGTH_SHORT).show();
                    return;
                }
                String comment = etComment.getText().toString().trim();
                String date = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

                DatabaseHelper db = DatabaseHelper.getInstance(context);
                boolean ok = db.insertReview(orderId, artisanId, shopOwnerName,
                        selectedRating[0], comment, date);

                if (ok) {
                    Toast.makeText(context, "Review saved", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    if (onSuccess != null) onSuccess.run();
                } else {
                    Toast.makeText(context, "Cannot save review", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
