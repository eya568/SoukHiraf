package com.example.myapplication.util;

import android.text.TextUtils;
import android.util.Patterns;
import android.widget.EditText;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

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
}
