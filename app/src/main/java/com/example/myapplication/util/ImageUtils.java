package com.example.myapplication.util;

import android.content.Context;
import android.net.Uri;

public class ImageUtils {

    public static Object resolveImageLoadTarget(Context context, String uriStr) {
        if (uriStr == null || uriStr.trim().isEmpty()) {
            return null;
        }
        uriStr = uriStr.trim();
        if (uriStr.contains(",")) {
            uriStr = uriStr.split(",")[0].trim();
        }

        // 1. If it's a content URI, file URI, or web URL, return Uri directly
        if (uriStr.startsWith("content://") || uriStr.startsWith("file://") || uriStr.startsWith("http://") || uriStr.startsWith("https://")) {
            try {
                return Uri.parse(uriStr);
            } catch (Exception ignored) {
                return uriStr;
            }
        }

        // 2. Check if it's a drawable resource name like "ic_cookie" or "cooking_artisan"
        String resName = uriStr;
        if (resName.contains("/")) {
            resName = resName.substring(resName.lastIndexOf('/') + 1);
        }

        if (context != null && !resName.isEmpty()) {
            int resId = context.getResources().getIdentifier(resName, "drawable", context.getPackageName());
            if (resId != 0) {
                return resId;
            }
        }

        try {
            return Uri.parse(uriStr);
        } catch (Exception ignored) {
            return uriStr;
        }
    }
}
