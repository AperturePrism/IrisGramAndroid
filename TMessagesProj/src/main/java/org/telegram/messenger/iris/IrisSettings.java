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
    private static final String DISABLE_OPEN_LINK_WARNING = "disableOpenLinkWarning";
    private static final String SHOW_MESSAGE_SECONDS = "showMessageSeconds";
    private static final String SEND_WITHOUT_SOUND = "sendWithoutSound";
    private static final String SAVE_DELETED_MESSAGES = "saveDeletedMessages";
    private static final String MARK_READ_AFTER_ACTION = "markReadAfterAction";
    private static final String USE_SCHEDULED_MESSAGES = "useScheduledMessages";
    private static final String SUGGEST_GHOST_MODE_BEFORE_VIEWING_STORY = "suggestGhostModeBeforeViewingStory";
    private static final String SAVE_FOR_BOTS = "saveForBots";
    private static final String DISABLE_ADS = "disableAds";
    private static final String LOCAL_PREMIUM = "localPremium";
    private static final String DISABLE_CUSTOM_BACKGROUNDS = "disableCustomBackgrounds";
    private static final String HIDE_PREMIUM_STATUSES = "hidePremiumStatuses";
    private static final String SHOW_PEER_ID = "showPeerId";
    private static final String SAVE_MESSAGES_HISTORY = "saveMessagesHistory";
    private static final String STREAMER_MODE = "streamerMode";
    private static final String DISABLE_STORIES = "disableStories";
    private static final String FILTERS_ENABLED = "filtersEnabled";
    private static final String FILTERS_ENABLED_IN_CHATS = "filtersEnabledInChats";
    private static final String HIDE_FROM_BLOCKED = "hideFromBlocked";
    private static final String FILTER_PATTERNS = "filterPatterns";
    private static final String SHADOW_BAN_IDS = "shadowBanIds";
    private static final String SHOW_MESSAGE_SHOT = "showMessageShot";

    private IrisSettings() {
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

    public static boolean disableOpenLinkWarning() {
        return prefs().getBoolean(DISABLE_OPEN_LINK_WARNING, false);
    }

    public static void setDisableOpenLinkWarning(boolean value) {
        prefs().edit().putBoolean(DISABLE_OPEN_LINK_WARNING, value).apply();
    }

    public static boolean showMessageSeconds() {
        return prefs().getBoolean(SHOW_MESSAGE_SECONDS, false);
    }

    public static void setShowMessageSeconds(boolean value) {
        prefs().edit().putBoolean(SHOW_MESSAGE_SECONDS, value).apply();
    }

    public static boolean saveDeletedMessages() {
        return prefs().getBoolean(SAVE_DELETED_MESSAGES, false);
    }

    public static void setSaveDeletedMessages(boolean value) {
        prefs().edit().putBoolean(SAVE_DELETED_MESSAGES, value).apply();
    }

    public static boolean markReadAfterAction() {
        return prefs().getBoolean(MARK_READ_AFTER_ACTION, true);
    }

    public static void setMarkReadAfterAction(boolean value) {
        prefs().edit().putBoolean(MARK_READ_AFTER_ACTION, value).apply();
    }

    public static boolean useScheduledMessages() {
        return prefs().getBoolean(USE_SCHEDULED_MESSAGES, false);
    }

    public static void setUseScheduledMessages(boolean value) {
        prefs().edit().putBoolean(USE_SCHEDULED_MESSAGES, value).apply();
    }

    public static boolean isUseScheduledMessages() {
        return isGhostModeActive() && useScheduledMessages();
    }

    public static boolean suggestGhostModeBeforeViewingStory() {
        return prefs().getBoolean(SUGGEST_GHOST_MODE_BEFORE_VIEWING_STORY, true);
    }

    public static void setSuggestGhostModeBeforeViewingStory(boolean value) {
        prefs().edit().putBoolean(SUGGEST_GHOST_MODE_BEFORE_VIEWING_STORY, value).apply();
    }

    public static boolean saveForBots() {
        return prefs().getBoolean(SAVE_FOR_BOTS, false);
    }

    public static void setSaveForBots(boolean value) {
        prefs().edit().putBoolean(SAVE_FOR_BOTS, value).apply();
    }

    public static boolean disableAds() {
        return prefs().getBoolean(DISABLE_ADS, true);
    }

    public static void setDisableAds(boolean value) {
        prefs().edit().putBoolean(DISABLE_ADS, value).apply();
    }

    public static boolean localPremium() {
        return prefs().getBoolean(LOCAL_PREMIUM, false);
    }

    public static void setLocalPremium(boolean value) {
        prefs().edit().putBoolean(LOCAL_PREMIUM, value).apply();
    }

    public static boolean disableCustomBackgrounds() {
        return prefs().getBoolean(DISABLE_CUSTOM_BACKGROUNDS, false);
    }

    public static void setDisableCustomBackgrounds(boolean value) {
        prefs().edit().putBoolean(DISABLE_CUSTOM_BACKGROUNDS, value).apply();
    }

    public static boolean hidePremiumStatuses() {
        return prefs().getBoolean(HIDE_PREMIUM_STATUSES, false);
    }

    public static void setHidePremiumStatuses(boolean value) {
        prefs().edit().putBoolean(HIDE_PREMIUM_STATUSES, value).apply();
    }

    public static int showPeerId() {
        return prefs().getInt(SHOW_PEER_ID, 2);
    }

    public static void setShowPeerId(int value) {
        prefs().edit().putInt(SHOW_PEER_ID, value).apply();
    }

    public static boolean saveMessagesHistory() {
        return prefs().getBoolean(SAVE_MESSAGES_HISTORY, true);
    }

    public static void setSaveMessagesHistory(boolean value) {
        prefs().edit().putBoolean(SAVE_MESSAGES_HISTORY, value).apply();
    }

    public static boolean streamerMode() {
        return prefs().getBoolean(STREAMER_MODE, false);
    }

    public static void setStreamerMode(boolean value) {
        prefs().edit().putBoolean(STREAMER_MODE, value).apply();
    }

    public static boolean disableStories() {
        return prefs().getBoolean(DISABLE_STORIES, false);
    }

    public static void setDisableStories(boolean value) {
        prefs().edit().putBoolean(DISABLE_STORIES, value).apply();
    }

    public static int sendWithoutSound() {
        return prefs().getInt(SEND_WITHOUT_SOUND, 0);
    }

    public static void setSendWithoutSound(int value) {
        prefs().edit().putInt(SEND_WITHOUT_SOUND, value).apply();
    }

    public static boolean shouldSendWithoutSound() {
        final int value = sendWithoutSound();
        if (value == 2) {
            return true;
        }
        return value == 1 && isGhostModeActive();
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

    private static boolean storyGhostModeTemporary;

    public static void enableGhostModeForStory() {
        setGhostModeEnabled(true);
        storyGhostModeTemporary = true;
    }

    public static void disableGhostModeAfterStory() {
        if (storyGhostModeTemporary) {
            storyGhostModeTemporary = false;
            setGhostModeEnabled(false);
        }
    }

    public static boolean filtersEnabled() {
        return prefs().getBoolean(FILTERS_ENABLED, false);
    }

    public static void setFiltersEnabled(boolean value) {
        prefs().edit().putBoolean(FILTERS_ENABLED, value).apply();
    }

    public static boolean filtersEnabledInChats() {
        return prefs().getBoolean(FILTERS_ENABLED_IN_CHATS, false);
    }

    public static void setFiltersEnabledInChats(boolean value) {
        prefs().edit().putBoolean(FILTERS_ENABLED_IN_CHATS, value).apply();
    }

    public static boolean hideFromBlocked() {
        return prefs().getBoolean(HIDE_FROM_BLOCKED, false);
    }

    public static void setHideFromBlocked(boolean value) {
        prefs().edit().putBoolean(HIDE_FROM_BLOCKED, value).apply();
    }

    public static String filterPatterns() {
        return prefs().getString(FILTER_PATTERNS, "");
    }

    public static void setFilterPatterns(String value) {
        prefs().edit().putString(FILTER_PATTERNS, value != null ? value : "").apply();
    }

    public static String shadowBanIds() {
        return prefs().getString(SHADOW_BAN_IDS, "");
    }

    public static void setShadowBanIds(String value) {
        prefs().edit().putString(SHADOW_BAN_IDS, value != null ? value : "").apply();
    }

    public static boolean showMessageShot() {
        return prefs().getBoolean(SHOW_MESSAGE_SHOT, true);
    }

    public static void setShowMessageShot(boolean value) {
        prefs().edit().putBoolean(SHOW_MESSAGE_SHOT, value).apply();
    }
}
