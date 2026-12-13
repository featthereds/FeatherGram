package org.telegram.feather;

import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLRPC;

/**
 * FeatherGram: настройки клиента и проверка админ-доступа.
 * Всё хранится в отдельном SharedPreferences — ничего не уходит на сервер.
 */
public final class FeatherConfig {

    public static final String VERSION = "0.1.0";

    public static final String CHANNEL_URL = "https://t.me/FeatherGram";
    public static final String SOURCE_URL = "https://github.com/featthereds/FeatherGram";
    public static final String ADMIN_USERNAME = "feath3red";

    public static final String KEY_GHOST_READ = "ghost_read";
    public static final String KEY_GHOST_TYPING = "ghost_typing";
    public static final String KEY_GHOST_ONLINE = "ghost_online";
    public static final String KEY_GHOST_STORIES = "ghost_stories";
    public static final String KEY_ANTI_DELETE = "anti_delete";
    public static final String KEY_EXACT_NUMBERS = "exact_numbers";
    public static final String KEY_SHOW_SECONDS = "show_seconds";

    private static final String PREFS_NAME = "feathergram";

    private FeatherConfig() {
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS_NAME, 0);
    }

    public static boolean getBoolean(String key, boolean def) {
        try {
            return prefs().getBoolean(key, def);
        } catch (Throwable t) {
            return def;
        }
    }

    public static void setBoolean(String key, boolean value) {
        prefs().edit().putBoolean(key, value).apply();
    }

    public static boolean ghostRead() {
        return getBoolean(KEY_GHOST_READ, false);
    }

    public static boolean ghostTyping() {
        return getBoolean(KEY_GHOST_TYPING, false);
    }

    public static boolean ghostOnline() {
        return getBoolean(KEY_GHOST_ONLINE, false);
    }

    public static boolean ghostStories() {
        return getBoolean(KEY_GHOST_STORIES, false);
    }

    public static boolean antiDelete() {
        return getBoolean(KEY_ANTI_DELETE, false);
    }

    public static boolean exactNumbers() {
        return getBoolean(KEY_EXACT_NUMBERS, true);
    }

    public static boolean showSeconds() {
        return getBoolean(KEY_SHOW_SECONDS, false);
    }

    /** Админ/разработчик FeatherGram: @feath3red. Проверяем username текущего аккаунта. */
    public static boolean isCurrentUserAdmin() {
        try {
            final TLRPC.User user = UserConfig.getInstance(UserConfig.selectedAccount).getCurrentUser();
            return user != null && ADMIN_USERNAME.equalsIgnoreCase(user.username);
        } catch (Throwable t) {
            return false;
        }
    }
}
