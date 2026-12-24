package org.telegram.messenger.iris;

import android.text.TextUtils;

import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.tgnet.TLRPC;

import java.util.ArrayList;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public final class IrisFilters {
    private static final class Rule {
        final Pattern pattern;
        final boolean reversed;

        Rule(Pattern pattern, boolean reversed) {
            this.pattern = pattern;
            this.reversed = reversed;
        }
    }

    private static volatile String cachedRaw;
    private static volatile Rule[] cachedRules = new Rule[0];

    private IrisFilters() {
    }

    public static boolean isEnabledFor(boolean isBroadcast) {
        return IrisSettings.filtersEnabled() && (IrisSettings.filtersEnabledInChats() || isBroadcast);
    }

    public static boolean isShadowBanned(long peerId) {
        if (peerId == 0) {
            return false;
        }
        final String raw = IrisSettings.shadowBanIds();
        if (TextUtils.isEmpty(raw)) {
            return false;
        }
        final String target = Long.toString(peerId);
        final String[] parts = raw.split("[,\\s]+");
        for (String part : parts) {
            if (target.equals(part)) {
                return true;
            }
        }
        return false;
    }

    public static int getPatternCount() {
        final String raw = IrisSettings.filterPatterns();
        if (TextUtils.isEmpty(raw)) {
            return 0;
        }
        int count = 0;
        final String[] lines = raw.split("\\n");
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                count++;
            }
        }
        return count;
    }

    public static int getShadowBanCount() {
        final String raw = IrisSettings.shadowBanIds();
        if (TextUtils.isEmpty(raw)) {
            return 0;
        }
        int count = 0;
        final String[] parts = raw.split("[,\\s]+");
        for (String part : parts) {
            if (!part.isEmpty()) {
                count++;
            }
        }
        return count;
    }

    private static boolean isUserBlocked(long userId, int account) {
        if (userId <= 0) {
            return false;
        }
        return MessagesController.getInstance(account).blockePeers.indexOfKey(userId) >= 0;
    }

    private static boolean isBlockedPeer(long peerId, int account) {
        if (peerId == 0 || !IrisSettings.filtersEnabled()) {
            return false;
        }
        if (isShadowBanned(peerId)) {
            return true;
        }
        return peerId > 0 && IrisSettings.hideFromBlocked() && isUserBlocked(peerId, account);
    }

    private static boolean isBlockedSender(MessageObject item, long fromId, long dialogId, int account) {
        boolean shadowBanMatched = false;
        boolean blocked = false;
        if (fromId != 0 && fromId != dialogId && isShadowBanned(fromId)) {
            shadowBanMatched = true;
            blocked = true;
        }
        if (fromId != 0 && fromId != dialogId && fromId > 0 && isUserBlocked(fromId, account)) {
            blocked = true;
        }
        final TLRPC.Message owner = item.messageOwner;
        if (owner != null && owner.fwd_from != null && owner.fwd_from.from_id != null) {
            final long originalId = MessageObject.getPeerId(owner.fwd_from.from_id);
            if (originalId != 0 && originalId != dialogId) {
                final boolean originalShadow = isShadowBanned(originalId);
                final boolean originalBlocked = originalId > 0 && isUserBlocked(originalId, account);
                if (originalShadow || originalBlocked) {
                    shadowBanMatched = originalShadow;
                    blocked = true;
                }
            }
        }
        return IrisSettings.filtersEnabled() && (shadowBanMatched || IrisSettings.hideFromBlocked()) && blocked;
    }

    private static boolean filterBlocked(MessageObject item, long dialogId, int account) {
        final long fromId = item.getFromChatId();
        if (fromId != dialogId && isBlockedSender(item, fromId, dialogId, account)) {
            return true;
        }
        if (item.messageOwner != null && item.messageOwner.via_bot_id != 0 && isBlockedPeer(item.messageOwner.via_bot_id, account)) {
            return true;
        }
        return false;
    }

    private static String extractText(MessageObject item) {
        final StringBuilder sb = new StringBuilder();
        final CharSequence text = item.messageText;
        if (!TextUtils.isEmpty(text)) {
            sb.append(text);
        }
        final CharSequence caption = item.caption;
        if (!TextUtils.isEmpty(caption) && !TextUtils.equals(caption, text)) {
            if (sb.length() > 0) {
                sb.append('\n');
            }
            sb.append(caption);
        }
        return sb.toString();
    }

    private static Rule[] rules() {
        final String raw = IrisSettings.filterPatterns();
        final String safeRaw = raw != null ? raw : "";
        if (safeRaw.equals(cachedRaw)) {
            return cachedRules;
        }
        final ArrayList<Rule> list = new ArrayList<>();
        final String[] lines = safeRaw.split("\\n");
        for (String line : lines) {
            String p = line.trim();
            if (p.isEmpty()) {
                continue;
            }
            boolean reversed = false;
            if (p.startsWith("-")) {
                reversed = true;
                p = p.substring(1).trim();
            }
            if (p.isEmpty()) {
                continue;
            }
            int flags = Pattern.MULTILINE;
            if (p.startsWith("(?i)")) {
                flags |= Pattern.CASE_INSENSITIVE;
                p = p.substring(4);
            }
            try {
                list.add(new Rule(Pattern.compile(p, flags), reversed));
            } catch (PatternSyntaxException ignore) {
            }
        }
        final Rule[] compiled = list.toArray(new Rule[0]);
        cachedRules = compiled;
        cachedRaw = safeRaw;
        return compiled;
    }

    private static boolean matchesPatterns(String text) {
        final Rule[] rules = rules();
        for (Rule rule : rules) {
            final boolean found = rule.pattern.matcher(text).find();
            if ((!rule.reversed && found) || (rule.reversed && !found)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isFiltered(MessageObject item, long dialogId, boolean isBroadcast, int account) {
        if (item == null || item.messageOwner == null) {
            return false;
        }
        if (!IrisSettings.filtersEnabled()) {
            return false;
        }
        if (item.isOut()) {
            return false;
        }
        if (item.isDateObject || item.type < 0 || item.getId() <= 0 || item.messageOwner.action != null || item.isSponsored()) {
            return false;
        }
        if (filterBlocked(item, dialogId, account)) {
            return true;
        }
        if (!isEnabledFor(isBroadcast)) {
            return false;
        }
        final String text = extractText(item);
        if (TextUtils.isEmpty(text)) {
            return false;
        }
        return matchesPatterns(text);
    }

    public static ArrayList<MessageObject> filterMessages(ArrayList<MessageObject> list, long dialogId, boolean isBroadcast, int account) {
        if (list == null || list.isEmpty() || !IrisSettings.filtersEnabled()) {
            return list;
        }
        ArrayList<MessageObject> result = null;
        for (int i = 0; i < list.size(); i++) {
            final MessageObject item = list.get(i);
            final boolean drop = item != null && isFiltered(item, dialogId, isBroadcast, account);
            if (drop && result == null) {
                result = new ArrayList<>(list.size());
                for (int j = 0; j < i; j++) {
                    result.add(list.get(j));
                }
            } else if (!drop && result != null) {
                result.add(item);
            }
        }
        return result != null ? result : list;
    }
}
