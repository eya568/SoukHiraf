package com.example.myapplication.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class TimeUtils {

    public static String getFormattedTimeAgo(String timeAgoStr) {
        if (timeAgoStr == null || timeAgoStr.trim().isEmpty()) {
            return "Just now";
        }

        // Try parsing as epoch millis timestamp
        try {
            long millis = Long.parseLong(timeAgoStr.trim());
            long now = System.currentTimeMillis();
            long diffMillis = now - millis;

            if (diffMillis < 0) {
                return "Just now";
            }

            long seconds = TimeUnit.MILLISECONDS.toSeconds(diffMillis);
            long minutes = TimeUnit.MILLISECONDS.toMinutes(diffMillis);
            long hours = TimeUnit.MILLISECONDS.toHours(diffMillis);
            long days = TimeUnit.MILLISECONDS.toDays(diffMillis);

            if (seconds < 60) {
                return "Just now";
            } else if (minutes < 60) {
                return minutes == 1 ? "1 min ago" : minutes + " mins ago";
            } else if (hours < 24) {
                return hours == 1 ? "1 hour ago" : hours + " hours ago";
            } else if (days == 1) {
                return "1 day ago";
            } else if (days < 7) {
                return days + " days ago";
            } else if (days < 14) {
                return "1 week ago";
            } else if (days < 30) {
                return days + " days ago";
            } else {
                // After 30 days (1 month), show actual date
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                return sdf.format(new Date(millis));
            }
        } catch (NumberFormatException e) {
            // If it's already a formatted string (e.g. "2h ago", "Just now"), return it
            return timeAgoStr;
        }
    }
}
