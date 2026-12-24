package org.telegram.messenger.iris;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.ContactsController;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.Theme;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class IrisMessageShot {
    private IrisMessageShot() {
    }

    public static void share(Activity activity, int account, MessageObject message) {
        if (activity == null || message == null || message.messageOwner == null) {
            return;
        }
        try {
            final long dialogId = message.getDialogId();
            long fromId = message.getFromChatId();
            if (fromId == 0) {
                fromId = dialogId;
            }
            final MessagesController controller = MessagesController.getInstance(account);
            String sender = null;
            if (fromId > 0) {
                final TLRPC.User user = controller.getUser(fromId);
                if (user != null) {
                    sender = ContactsController.formatName(user.first_name, user.last_name);
                }
            } else if (fromId < 0) {
                final TLRPC.Chat chat = controller.getChat(-fromId);
                if (chat != null) {
                    sender = chat.title;
                }
            }

            final String date = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date(message.messageOwner.date * 1000L));

            final CharSequence bodyCs = !TextUtils.isEmpty(message.caption) ? message.caption : message.messageText;
            final String body = bodyCs != null ? bodyCs.toString() : "";

            String reactionsText = null;
            if (message.messageOwner.reactions != null && message.messageOwner.reactions.results != null && !message.messageOwner.reactions.results.isEmpty()) {
                final StringBuilder sb = new StringBuilder();
                for (int i = 0; i < message.messageOwner.reactions.results.size(); i++) {
                    final TLRPC.ReactionCount rc = message.messageOwner.reactions.results.get(i);
                    if (rc.reaction instanceof TLRPC.TL_reactionEmoji) {
                        if (sb.length() > 0) {
                            sb.append("   ");
                        }
                        sb.append(((TLRPC.TL_reactionEmoji) rc.reaction).emoticon).append(" ").append(rc.count);
                    }
                }
                if (sb.length() > 0) {
                    reactionsText = sb.toString();
                }
            }

            final int width = 720;
            final int pad = 40;
            final int contentWidth = width - pad * 2;
            final boolean dark = Theme.isCurrentThemeDark();
            final int background = dark ? 0xFF1F2124 : 0xFFFFFFFF;
            final int primary = dark ? 0xFFFFFFFF : 0xFF000000;
            final int secondary = dark ? 0xFFAAAAAA : 0xFF707579;

            final TextPaint titlePaint = new TextPaint(TextPaint.ANTI_ALIAS_FLAG);
            titlePaint.setColor(primary);
            titlePaint.setTextSize(30);
            titlePaint.setTypeface(Typeface.DEFAULT_BOLD);

            final TextPaint datePaint = new TextPaint(TextPaint.ANTI_ALIAS_FLAG);
            datePaint.setColor(secondary);
            datePaint.setTextSize(22);

            final TextPaint bodyPaint = new TextPaint(TextPaint.ANTI_ALIAS_FLAG);
            bodyPaint.setColor(primary);
            bodyPaint.setTextSize(28);

            final TextPaint reactionsPaint = new TextPaint(TextPaint.ANTI_ALIAS_FLAG);
            reactionsPaint.setColor(secondary);
            reactionsPaint.setTextSize(24);

            final StaticLayout titleLayout = TextUtils.isEmpty(sender) ? null : new StaticLayout(sender, titlePaint, contentWidth, Layout.Alignment.ALIGN_NORMAL, 1.0f, 0.0f, false);
            final StaticLayout dateLayout = new StaticLayout(date, datePaint, contentWidth, Layout.Alignment.ALIGN_NORMAL, 1.0f, 0.0f, false);
            final StaticLayout bodyLayout = TextUtils.isEmpty(body) ? null : new StaticLayout(body, bodyPaint, contentWidth, Layout.Alignment.ALIGN_NORMAL, 1.15f, 0.0f, false);
            final StaticLayout reactionsLayout = reactionsText == null ? null : new StaticLayout(reactionsText, reactionsPaint, contentWidth, Layout.Alignment.ALIGN_NORMAL, 1.0f, 0.0f, false);

            int height = pad + pad;
            if (titleLayout != null) {
                height += titleLayout.getHeight() + 8;
            }
            height += dateLayout.getHeight();
            if (bodyLayout != null) {
                height += bodyLayout.getHeight() + 16;
            }
            if (reactionsLayout != null) {
                height += reactionsLayout.getHeight() + 16;
            }

            final Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            final Canvas canvas = new Canvas(bitmap);
            canvas.drawColor(background);
            int y = pad;
            if (titleLayout != null) {
                canvas.save();
                canvas.translate(pad, y);
                titleLayout.draw(canvas);
                canvas.restore();
                y += titleLayout.getHeight() + 8;
            }
            canvas.save();
            canvas.translate(pad, y);
            dateLayout.draw(canvas);
            canvas.restore();
            y += dateLayout.getHeight();
            if (bodyLayout != null) {
                y += 16;
                canvas.save();
                canvas.translate(pad, y);
                bodyLayout.draw(canvas);
                canvas.restore();
                y += bodyLayout.getHeight();
            }
            if (reactionsLayout != null) {
                y += 16;
                canvas.save();
                canvas.translate(pad, y);
                reactionsLayout.draw(canvas);
                canvas.restore();
                y += reactionsLayout.getHeight();
            }

            File dir = ApplicationLoader.getFilesDirFixed("cache/shots");
            if (dir == null) {
                dir = new File(activity.getCacheDir(), "shots");
            }
            if (!dir.exists()) {
                dir.mkdirs();
            }
            final File file = new File(dir, "shot_" + System.currentTimeMillis() + ".png");
            final FileOutputStream out = new FileOutputStream(file);
            try {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            } finally {
                out.close();
            }
            bitmap.recycle();

            final Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("image/png");
            if (Build.VERSION.SDK_INT >= 24) {
                try {
                    intent.putExtra(Intent.EXTRA_STREAM, FileProvider.getUriForFile(activity, ApplicationLoader.getApplicationId() + ".provider", file));
                    intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (Exception e) {
                    intent.putExtra(Intent.EXTRA_STREAM, Uri.fromFile(file));
                }
            } else {
                intent.putExtra(Intent.EXTRA_STREAM, Uri.fromFile(file));
            }
            activity.startActivityForResult(Intent.createChooser(intent, LocaleController.getString(R.string.ShareFile)), 500);
        } catch (Throwable t) {
            FileLog.e(t);
            try {
                Toast.makeText(activity, LocaleController.getString(R.string.ErrorOccurred), Toast.LENGTH_SHORT).show();
            } catch (Throwable ignore) {
            }
        }
    }
}
