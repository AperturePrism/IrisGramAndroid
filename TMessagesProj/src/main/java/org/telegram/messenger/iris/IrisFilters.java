package org.telegram.messenger.iris;

import android.text.TextUtils;

import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.tgnet.TLRPC;

import java.util.ArrayList;
import java.util.HashSet;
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

    private static final class ShadowIds {
        final String raw;
        final HashSet<Long> ids;
        final int count;

        ShadowIds(String raw, HashSet<Long> ids, int count) {
            this.raw = raw;
            this.ids = ids;
            this.count = count;
        }
    }

    private static final class RuleCache {
        final String raw;
        final Rule[] rules;

        RuleCache(String raw, Rule[] rules) {
            this.raw = raw;
            this.rules = rules;
        }
    }

    private static volatile ShadowIds shadowCache;
    private static volatile RuleCache ruleCache = new RuleCache("", new Rule[0]);

    private IrisFilters() {
    }

    public static boolean isEnabledFor(boolean isBroadcast) {
        return IrisSettings.filtersEnabled() && (IrisSettings.filtersEnabledInChats() || isBroadcast);
    }

    private static ShadowIds shadowIds() {
        final String raw = IrisSettings.shadowBanIds();
        final String safeRaw = raw != null ? raw : "";
        final ShadowIds cached = shadowCache;
        if (cached != null && safeRaw.equals(cached.raw)) {
            return cached;
        }
        final HashSet<Long> ids = new HashSet<>();
        int count = 0;
        for (String part : safeRaw.split("[,\\s]+")) {
            if (part.isEmpty()) {
                continue;
            }
            count++;
            try {
                ids.add(Long.parseLong(part));
            } catch (NumberFormatException ignore) {
            }
        }
        final ShadowIds fresh = new ShadowIds(safeRaw, ids, count);
        shadowCache = fresh;
        return fresh;
    }

    public static boolean isShadowBanned(long peerId) {
        if (peerId == 0) {
            return false;
        }
        return shadowIds().ids.contains(peerId);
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
        return shadowIds().count;
    }

    private static boolean isUserBlocked(long userId, int account) {
        if (userId <= 0) {
            return false;
        }
        return MessagesController.getInstance(account).blockePeers.indexOfKey(userId) >= 0;
    }

    private static boolean isBlockedPeer(long peerId, boolean hideFromBlocked, int account, ShadowIds shadow) {
        if (peerId == 0) {
            return false;
        }
        if (shadow.ids.contains(peerId)) {
            return true;
        }
        return peerId > 0 && hideFromBlocked && isUserBlocked(peerId, account);
    }

    private static boolean isBlockedSender(MessageObject item, long fromId, long dialogId, int account, boolean hideFromBlocked, ShadowIds shadow) {
        boolean shadowBanMatched = false;
        boolean blocked = false;
        if (fromId != 0 && fromId != dialogId) {
            if (shadow.ids.contains(fromId)) {
                shadowBanMatched = true;
                blocked = true;
            }
            if (fromId > 0 && isUserBlocked(fromId, account)) {
                blocked = true;
            }
        }
        final TLRPC.Message owner = item.messageOwner;
        if (owner != null && owner.fwd_from != null && owner.fwd_from.from_id != null) {
            final long originalId = MessageObject.getPeerId(owner.fwd_from.from_id);
            if (originalId != 0 && originalId != dialogId) {
                final boolean originalShadow = shadow.ids.contains(originalId);
                final boolean originalBlocked = originalId > 0 && isUserBlocked(originalId, account);
                if (originalShadow || originalBlocked) {
                    shadowBanMatched = originalShadow;
                    blocked = true;
                }
            }
        }
        return (shadowBanMatched || hideFromBlocked) && blocked;
    }

    private static boolean filterBlocked(MessageObject item, long dialogId, int account, boolean hideFromBlocked, ShadowIds shadow) {
        final long fromId = item.getFromChatId();
        if (fromId != dialogId && isBlockedSender(item, fromId, dialogId, account, hideFromBlocked, shadow)) {
            return true;
        }
        if (item.messageOwner != null && item.messageOwner.via_bot_id != 0 && isBlockedPeer(item.messageOwner.via_bot_id, hideFromBlocked, account, shadow)) {
            return true;
        }
        return false;
    }

    private static CharSequence extractText(MessageObject item) {
        final CharSequence text = item.messageText;
        final CharSequence caption = item.caption;
        final boolean hasText = !TextUtils.isEmpty(text);
        final boolean hasCaption = !TextUtils.isEmpty(caption) && !TextUtils.equals(caption, text);
        if (hasText && hasCaption) {
            return new StringBuilder(text).append('\n').append(caption);
        }
        if (hasText) {
            return text;
        }
        if (hasCaption) {
            return caption;
        }
        return null;
    }

    private static Rule[] rules() {
        final String raw = IrisSettings.filterPatterns();
        final String safeRaw = raw != null ? raw : "";
        final RuleCache cached = ruleCache;
        if (safeRaw.equals(cached.raw)) {
            return cached.rules;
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
        ruleCache = new RuleCache(safeRaw, compiled);
        return compiled;
    }

    private static boolean matchesPatterns(CharSequence text, Rule[] rules) {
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
        final ShadowIds shadow = shadowIds();
        final boolean hideFromBlocked = IrisSettings.hideFromBlocked();
        final boolean patternsEnabled = IrisSettings.filtersEnabledInChats() || isBroadcast;
        final Rule[] rules = patternsEnabled ? rules() : null;
        return isFiltered(item, dialogId, account, shadow, hideFromBlocked, patternsEnabled, rules);
    }

    private static boolean isFiltered(MessageObject item, long dialogId, int account, ShadowIds shadow, boolean hideFromBlocked, boolean patternsEnabled, Rule[] rules) {
        if (item.isOut()) {
            return false;
        }
        if (item.isDateObject || item.type < 0 || item.getId() <= 0 || item.messageOwner.action != null || item.isSponsored()) {
            return false;
        }
        if (filterBlocked(item, dialogId, account, hideFromBlocked, shadow)) {
            return true;
        }
        if (!patternsEnabled || rules == null || rules.length == 0) {
            return false;
        }
        final CharSequence text = extractText(item);
        if (TextUtils.isEmpty(text)) {
            return false;
        }
        return matchesPatterns(text, rules);
    }

    public static ArrayList<MessageObject> filterMessages(ArrayList<MessageObject> list, long dialogId, boolean isBroadcast, int account) {
        if (list == null || list.isEmpty() || !IrisSettings.filtersEnabled()) {
            return list;
        }
        final ShadowIds shadow = shadowIds();
        final boolean hideFromBlocked = IrisSettings.hideFromBlocked();
        final boolean patternsEnabled = IrisSettings.filtersEnabledInChats() || isBroadcast;
        final Rule[] rules = patternsEnabled ? rules() : null;
        ArrayList<MessageObject> result = null;
        for (int i = 0; i < list.size(); i++) {
            final MessageObject item = list.get(i);
            final boolean drop = item != null && item.messageOwner != null
                    && isFiltered(item, dialogId, account, shadow, hideFromBlocked, patternsEnabled, rules);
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
