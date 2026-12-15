package org.telegram.feather;

import android.app.Activity;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/** FeatherGram: тихая проверка обновлений на GitHub при каждом холодном запуске. */
public final class FeatherUpdateChecker {

    private static final String API_URL =
            "https://api.github.com/repos/featthereds/FeatherGram/releases/latest";

    private static boolean checked;

    private FeatherUpdateChecker() {
    }

    public static void checkIfNeeded(final Activity activity, final Theme.ResourcesProvider provider) {
        if (activity == null || checked) {
            return;
        }
        checked = true;
        final Thread thread = new Thread(() -> {
            String tag = null;
            String body = null;
            String url = null;
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(API_URL).openConnection();
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                conn.setRequestProperty("User-Agent", "FeatherGram");
                if (conn.getResponseCode() == 200) {
                    final StringBuilder sb = new StringBuilder();
                    try (BufferedReader br = new BufferedReader(
                            new InputStreamReader(conn.getInputStream(), "UTF-8"))) {
                        String line;
                        while ((line = br.readLine()) != null) {
                            sb.append(line);
                        }
                    }
                    final JSONObject json = new JSONObject(sb.toString());
                    tag = json.optString("tag_name", "");
                    body = json.optString("body", "");
                    final JSONArray assets = json.optJSONArray("assets");
                    if (assets != null && assets.length() > 0) {
                        url = assets.getJSONObject(0).optString("browser_download_url", "");
                    }
                    if (url == null || url.isEmpty()) {
                        url = json.optString("html_url", "");
                    }
                }
            } catch (Throwable ignored) {
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
            final String fTag = tag;
            final String fBody = body;
            final String fUrl = url;
            if (fTag == null || fTag.isEmpty() || !isNewer(fTag, FeatherConfig.VERSION)) {
                return;
            }
            final String version = fTag.startsWith("v") || fTag.startsWith("V") ? fTag.substring(1) : fTag;
            AndroidUtilities.runOnUIThread(() -> {
                try {
                    showDialog(activity, provider, version, fBody, fUrl);
                } catch (Throwable ignored) {
                }
            });
        }, "FeatherUpdateCheck");
        thread.setDaemon(true);
        thread.start();
    }

    private static boolean isNewer(String remoteTag, String current) {
        try {
            String r = remoteTag.trim();
            if (r.startsWith("v") || r.startsWith("V")) {
                r = r.substring(1);
            }
            final String[] ra = r.split("\\.");
            final String[] ca = current.split("\\.");
            final int n = Math.max(ra.length, ca.length);
            for (int i = 0; i < n; i++) {
                final int rv = i < ra.length ? Integer.parseInt(ra[i].replaceAll("[^0-9].*$", "")) : 0;
                final int cv = i < ca.length ? Integer.parseInt(ca[i].replaceAll("[^0-9].*$", "")) : 0;
                if (rv != cv) {
                    return rv > cv;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static void showDialog(Activity activity, Theme.ResourcesProvider provider,
                                   String version, String body, String url) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        final AlertDialog.Builder builder = new AlertDialog.Builder(activity, provider);

        final LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(AndroidUtilities.dp(22), AndroidUtilities.dp(18), AndroidUtilities.dp(22), AndroidUtilities.dp(8));

        final ImageView icon = new ImageView(activity);
        icon.setImageResource(R.drawable.ic_feather_settings);
        icon.setColorFilter(FeatherTheme.accentColor());
        content.addView(icon, LayoutHelper.createLinear(52, 52, Gravity.CENTER_HORIZONTAL));

        final TextView title = new TextView(activity);
        title.setText("Доступно обновление FeatherGram");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, provider));
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        title.setPadding(0, AndroidUtilities.dp(12), 0, 0);
        content.addView(title);

        final TextView versionView = new TextView(activity);
        versionView.setText("Версия " + version);
        versionView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        versionView.setTextColor(FeatherTheme.accentColor());
        versionView.setGravity(Gravity.CENTER_HORIZONTAL);
        versionView.setPadding(0, AndroidUtilities.dp(4), 0, 0);
        content.addView(versionView);

        if (body != null && !body.trim().isEmpty()) {
            final TextView msg = new TextView(activity);
            String text = body.trim();
            if (text.length() > 700) {
                text = text.substring(0, 700) + "…";
            }
            msg.setText(text);
            msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            msg.setTextColor(Theme.getColor(Theme.key_dialogTextGray2, provider));
            msg.setPadding(0, AndroidUtilities.dp(12), 0, AndroidUtilities.dp(4));
            content.addView(msg);
        }

        builder.setView(content);
        builder.setPositiveButton("Скачать", (dialog, which) -> {
            if (url != null && !url.isEmpty()) {
                Browser.openUrl(activity, url);
            }
        });
        builder.setNegativeButton("Позже", null);
        builder.show();
    }
}
