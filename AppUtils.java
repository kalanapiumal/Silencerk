package com.appsilencer.app.utils;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;

import com.appsilencer.app.model.AppInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class AppUtils {

    /**
     * Returns all installed user-facing apps (non-system apps + known communication apps).
     */
    public static List<AppInfo> getInstalledApps(Context context) {
        PackageManager pm = context.getPackageManager();
        List<ApplicationInfo> apps = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        PreferencesManager prefs = PreferencesManager.getInstance(context);
        Set<String> silenced = prefs.getSilencedPackages();

        List<AppInfo> result = new ArrayList<>();

        for (ApplicationInfo app : apps) {
            // Skip system apps that are not launchable
            if ((app.flags & ApplicationInfo.FLAG_SYSTEM) != 0) {
                // Include if it has a launcher (user installed or known messaging app)
                if (pm.getLaunchIntentForPackage(app.packageName) == null) {
                    continue;
                }
            }

            String appName = pm.getApplicationLabel(app).toString();
            boolean isSilenced = silenced.contains(app.packageName);
            result.add(new AppInfo(app.packageName, appName, isSilenced));
        }

        // Sort alphabetically
        Collections.sort(result, (a, b) -> a.getAppName().compareToIgnoreCase(b.getAppName()));
        return result;
    }

    public static Drawable getAppIcon(Context context, String packageName) {
        try {
            return context.getPackageManager().getApplicationIcon(packageName);
        } catch (PackageManager.NameNotFoundException e) {
            return context.getDrawable(android.R.drawable.sym_def_app_icon);
        }
    }

    public static String getAppName(Context context, String packageName) {
        try {
            PackageManager pm = context.getPackageManager();
            ApplicationInfo info = pm.getApplicationInfo(packageName, 0);
            return pm.getApplicationLabel(info).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return packageName;
        }
    }

    /**
     * Normalize phone number for comparison (remove spaces, dashes, country code heuristic)
     */
    public static String normalizeNumber(String number) {
        if (number == null) return "";
        String cleaned = number.replaceAll("[^0-9+]", "");
        // Strip leading +1 or 0 for local comparison
        if (cleaned.startsWith("+1") && cleaned.length() == 12) {
            cleaned = cleaned.substring(2);
        } else if (cleaned.startsWith("1") && cleaned.length() == 11) {
            cleaned = cleaned.substring(1);
        }
        return cleaned;
    }

    public static boolean numbersMatch(String a, String b) {
        return normalizeNumber(a).equals(normalizeNumber(b));
    }
}
