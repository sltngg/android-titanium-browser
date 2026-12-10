package org.chromium.chrome.browser.download;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.TypedValue;
import android.view.View;
import android.webkit.URLUtil;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.chromium.base.ApplicationStatus;
import org.chromium.base.ContextUtils;

/**
 * Titanium: shows the direct link of an intercepted download instead of downloading the file.
 * Actions: copy, share to another app, send "/mirror <link>" to the Telegram bot.
 */
final class DirectLinkHandler {
    private static final String TELEGRAM_BOT = "@angelpollBoT";

    private DirectLinkHandler() {}

    static void show(String url, String fileName, String mimeType, String referrer) {
        Activity activity = ApplicationStatus.getLastTrackedFocusedActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            Context app = ContextUtils.getApplicationContext();
            copy(app, "Direct link", url);
            Toast.makeText(app, "Direct link disalin", Toast.LENGTH_LONG).show();
            return;
        }

        String name = fileName;
        if (name == null || name.isEmpty()) name = URLUtil.guessFileName(url, null, mimeType);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 20);
        root.setPadding(pad, dp(activity, 8), pad, 0);

        TextView nameView = new TextView(activity);
        nameView.setText(name);
        nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        nameView.setTypeface(nameView.getTypeface(), android.graphics.Typeface.BOLD);
        root.addView(nameView);

        TextView urlView = new TextView(activity);
        urlView.setText(url);
        urlView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        urlView.setMaxLines(6);
        urlView.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        urlView.setTextIsSelectable(true);
        urlView.setPadding(0, dp(activity, 8), 0, dp(activity, 12));
        root.addView(urlView);

        final AlertDialog dialog =
                new AlertDialog.Builder(activity)
                        .setTitle("Direct link")
                        .setView(root)
                        .setNegativeButton("Tutup", null)
                        .create();

        addButton(activity, root, "Salin link", v -> {
            copy(activity, "Direct link", url);
            Toast.makeText(activity, "Link disalin", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
        addButton(activity, root, "Bagikan ke app lain", v -> {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, url);
            startSafely(activity, Intent.createChooser(send, "Bagikan link"));
            dialog.dismiss();
        });
        addButton(activity, root, "Kirim ke " + TELEGRAM_BOT + " (/mirror)", v -> {
            sendToBot(activity, url);
            dialog.dismiss();
        });

        dialog.show();
    }

    private static void sendToBot(Activity activity, String url) {
        String command = "/mirror " + url;
        // Also keep it on the clipboard in case the chat picker does not prefill the text.
        copy(activity, "Telegram command", command);
        Intent tg = new Intent(Intent.ACTION_VIEW, Uri.parse("tg://msg?text=" + Uri.encode(command)));
        try {
            activity.startActivity(tg);
        } catch (ActivityNotFoundException e) {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, command);
            startSafely(activity, Intent.createChooser(send, "Kirim ke " + TELEGRAM_BOT));
        }
        Toast.makeText(activity, "Pilih chat " + TELEGRAM_BOT + " lalu kirim", Toast.LENGTH_LONG)
                .show();
    }

    private static void startSafely(Activity activity, Intent intent) {
        try {
            activity.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(activity, "Tidak ada app yang bisa menangani", Toast.LENGTH_SHORT)
                    .show();
        }
    }

    private static void copy(Context context, String label, String text) {
        ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText(label, text));
    }

    private static void addButton(
            Context context, LinearLayout parent, String text, View.OnClickListener listener) {
        Button b = new Button(context);
        b.setText(text);
        b.setAllCaps(false);
        b.setOnClickListener(listener);
        parent.addView(b);
    }

    private static int dp(Context context, int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics());
    }
}
