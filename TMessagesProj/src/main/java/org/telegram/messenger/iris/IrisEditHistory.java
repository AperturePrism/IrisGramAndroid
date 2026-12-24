package org.telegram.messenger.iris;

import android.content.SharedPreferences;
import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.ApplicationLoader;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class IrisEditHistory {
    private static final String PREFS = "iris_edit_history";
    private static final int MAX_ENTRIES = 30;

    private IrisEditHistory() {
    }

    private static volatile SharedPreferences cachedPrefs;

    private static SharedPreferences prefs() {
        SharedPreferences p = cachedPrefs;
        if (p == null) {
            p = ApplicationLoader.applicationContext.getSharedPreferences(PREFS, 0);
            cachedPrefs = p;
        }
        return p;
    }

    private static String key(long dialogId, int messageId) {
        return dialogId + "_" + messageId;
    }

    public static void capture(long dialogId, int messageId, String oldText, int editDate) {
        if (TextUtils.isEmpty(oldText)) {
            return;
        }
        final SharedPreferences p = prefs();
        final String k = key(dialogId, messageId);
        JSONArray arr;
        try {
            final String raw = p.getString(k, null);
            arr = raw != null ? new JSONArray(raw) : new JSONArray();
        } catch (Exception e) {
            arr = new JSONArray();
        }
        try {
            JSONObject obj = new JSONObject();
            obj.put("d", editDate);
            obj.put("t", oldText);
            arr.put(obj);
            while (arr.length() > MAX_ENTRIES) {
                arr.remove(0);
            }
        } catch (Exception e) {
            return;
        }
        p.edit().putString(k, arr.toString()).apply();
    }

    public static boolean hasHistory(long dialogId, int messageId) {
        return prefs().contains(key(dialogId, messageId));
    }

    public static String getFormatted(long dialogId, int messageId) {
        final String raw = prefs().getString(key(dialogId, messageId), null);
        if (raw == null) {
            return null;
        }
        final StringBuilder sb = new StringBuilder();
        final SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        try {
            final JSONArray arr = new JSONArray(raw);
            for (int i = arr.length() - 1; i >= 0; i--) {
                final JSONObject obj = arr.optJSONObject(i);
                if (obj == null) {
                    continue;
                }
                if (sb.length() > 0) {
                    sb.append("\n\n");
                }
                final int d = obj.optInt("d", 0);
                if (d != 0) {
                    sb.append(fmt.format(new Date(d * 1000L))).append("\n");
                }
                sb.append(obj.optString("t", ""));
            }
        } catch (Exception e) {
            return null;
        }
        return sb.length() > 0 ? sb.toString() : null;
    }
}
