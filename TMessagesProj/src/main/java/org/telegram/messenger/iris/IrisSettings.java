package org.telegram.messenger.iris;

import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

public final class IrisSettings {
    private static final String PREFS = "iris_settings";

    private static final String GHOST_READ_MESSAGES = "ghost_sendReadMessages";
    private static final String GHOST_READ_STORIES = "ghost_sendReadStories";
    private static final String GHOST_ONLINE_PACKETS = "ghost_sendOnlinePackets";
    private static final String GHOST_UPLOAD_PROGRESS = "ghost_sendUploadProgress";
    private static final String GHOST_OFFLINE_AFTER_ONLINE = "ghost_sendOfflinePacketAfterOnline";

    private IrisSettings() {
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS, 0);
    }

    public static boolean sendReadMessages() {
        return prefs().getBoolean(GHOST_READ_MESSAGES, true);
    }

    public static void setSendReadMessages(boolean value) {
        prefs().edit().putBoolean(GHOST_READ_MESSAGES, value).apply();
    }

    public static boolean sendReadStories() {
        return prefs().getBoolean(GHOST_READ_STORIES, true);
    }

    public static void setSendReadStories(boolean value) {
        prefs().edit().putBoolean(GHOST_READ_STORIES, value).apply();
    }

    public static boolean sendOnlinePackets() {
        return prefs().getBoolean(GHOST_ONLINE_PACKETS, true);
    }

    public static void setSendOnlinePackets(boolean value) {
        prefs().edit().putBoolean(GHOST_ONLINE_PACKETS, value).apply();
    }

    public static boolean sendUploadProgress() {
        return prefs().getBoolean(GHOST_UPLOAD_PROGRESS, true);
    }

    public static void setSendUploadProgress(boolean value) {
        prefs().edit().putBoolean(GHOST_UPLOAD_PROGRESS, value).apply();
    }

    public static boolean sendOfflinePacketAfterOnline() {
        return prefs().getBoolean(GHOST_OFFLINE_AFTER_ONLINE, false);
    }

    public static void setSendOfflinePacketAfterOnline(boolean value) {
        prefs().edit().putBoolean(GHOST_OFFLINE_AFTER_ONLINE, value).apply();
    }

    public static boolean isGhostModeActive() {
        return !sendReadMessages() && !sendReadStories() && !sendOnlinePackets() && !sendUploadProgress() && sendOfflinePacketAfterOnline();
    }

    public static void setGhostModeEnabled(boolean enabled) {
        prefs().edit()
                .putBoolean(GHOST_READ_MESSAGES, !enabled)
                .putBoolean(GHOST_READ_STORIES, !enabled)
                .putBoolean(GHOST_ONLINE_PACKETS, !enabled)
                .putBoolean(GHOST_UPLOAD_PROGRESS, !enabled)
                .putBoolean(GHOST_OFFLINE_AFTER_ONLINE, enabled)
                .apply();
    }
}
