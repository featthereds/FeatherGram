package org.telegram.feather;

import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.DialogsActivity;
import org.telegram.ui.GroupCreateFinalActivity;
import org.telegram.ui.LaunchActivity;
import org.telegram.ui.MainTabsActivity;
import org.telegram.ui.SettingsActivity;

/** FeatherGram: выдвижная боковая панель поверх главного экрана. */
public class FeatherDrawer extends FrameLayout {

    private final LaunchActivity launchActivity;
    private final View scrim;
    private final LinearLayout panel;
    private final LinearLayout content;
    private final int panelWidth;
    private final int touchSlop;
    private boolean modeEnabled;
    private boolean open;
    private boolean edgeTracking;
    private float downX;
    private float downY;

    public FeatherDrawer(LaunchActivity activity) {
        super(activity);
        launchActivity = activity;
        touchSlop = ViewConfiguration.get(activity).getScaledTouchSlop();
        panelWidth = AndroidUtilities.dp(300);
        setVisibility(GONE);

        scrim = new View(activity);
        scrim.setBackgroundColor(0x66000000);
        scrim.setVisibility(GONE);
        scrim.setOnClickListener(v -> close(true));
        addView(scrim, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        panel.setElevation(AndroidUtilities.dp(8));
        final ScrollView scrollView = new ScrollView(activity);
        scrollView.setFillViewport(true);
        content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, AndroidUtilities.statusBarHeight + AndroidUtilities.dp(12), 0, AndroidUtilities.dp(16));
        scrollView.addView(content, new ScrollView.LayoutParams(ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));
        panel.addView(scrollView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        panel.setTranslationX(-panelWidth);
        addView(panel, LayoutHelper.createFrame(300, LayoutHelper.MATCH_PARENT, Gravity.LEFT));
    }

    public void setModeEnabled(boolean enabled) {
        modeEnabled = enabled;
        if (!enabled) {
            close(false);
            setVisibility(GONE);
        } else {
            setVisibility(VISIBLE);
        }
    }

    public boolean isOpen() {
        return open;
    }

    public void open() {
        if (!modeEnabled || open) {
            return;
        }
        panel.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        buildContent();
        setVisibility(VISIBLE);
        open = true;
        scrim.setVisibility(VISIBLE);
        scrim.setAlpha(0f);
        panel.setTranslationX(-panelWidth);
        final long duration = (long) (220 * Math.max(0.2f, FeatherConfig.animationSpeed()));
        scrim.animate().alpha(1f).setDuration(duration).setInterpolator(new DecelerateInterpolator()).start();
        panel.animate().translationX(0f).setDuration(duration).setInterpolator(new DecelerateInterpolator()).start();
    }

    public void close(boolean animated) {
        if (!open) {
            return;
        }
        open = false;
        edgeTracking = false;
        final long duration = (long) (180 * Math.max(0.2f, FeatherConfig.animationSpeed()));
        if (animated) {
            scrim.animate().alpha(0f).setDuration(duration).withEndAction(() -> scrim.setVisibility(GONE)).start();
            panel.animate().translationX(-panelWidth).setDuration(duration).start();
        } else {
            scrim.animate().cancel();
            panel.animate().cancel();
            scrim.setVisibility(GONE);
            scrim.setAlpha(0f);
            panel.setTranslationX(-panelWidth);
        }
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (!modeEnabled) {
            return false;
        }
        if (!open && ev.getActionMasked() == MotionEvent.ACTION_DOWN && ev.getX() <= AndroidUtilities.dp(24)) {
            edgeTracking = true;
            downX = ev.getX();
            downY = ev.getY();
            return true;
        }
        return false;
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        if (!modeEnabled) {
            return false;
        }
        if (edgeTracking) {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_MOVE:
                    if (ev.getX() - downX > touchSlop && Math.abs(ev.getX() - downX) > Math.abs(ev.getY() - downY)) {
                        edgeTracking = false;
                        open();
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    edgeTracking = false;
                    return true;
            }
        }
        return open;
    }

    private void buildContent() {
        content.removeAllViews();
        final int account = UserConfig.selectedAccount;
        final TLRPC.User user = UserConfig.getInstance(account).getCurrentUser();

        final LinearLayout header = new LinearLayout(getContext());
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(8), AndroidUtilities.dp(12), AndroidUtilities.dp(12));

        final BackupImageView avatarView = new BackupImageView(getContext());
        avatarView.setRoundRadius(AndroidUtilities.dp(28));
        final AvatarDrawable avatarDrawable = new AvatarDrawable(user);
        if (user != null) {
            avatarView.setForUserOrChat(user, avatarDrawable);
        }
        header.addView(avatarView, LayoutHelper.createLinear(56, 56));

        final LinearLayout titles = new LinearLayout(getContext());
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(AndroidUtilities.dp(14), 0, AndroidUtilities.dp(8), 0);
        final TextView nameView = new TextView(getContext());
        nameView.setText(user != null ? UserObject.getUserName(user) : "FeatherGram");
        nameView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        nameView.setTypeface(Typeface.DEFAULT_BOLD);
        nameView.setSingleLine(true);
        titles.addView(nameView);
        final TextView userView = new TextView(getContext());
        if (user != null && user.username != null && !user.username.isEmpty()) {
            userView.setText("@" + user.username);
        } else if (user != null && user.phone != null) {
            userView.setText(user.phone);
        } else {
            userView.setText("");
        }
        userView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        userView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        userView.setSingleLine(true);
        titles.addView(userView);
        header.addView(titles, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

        final ImageView themeButton = new ImageView(getContext());
        themeButton.setImageResource(R.drawable.msg_theme);
        themeButton.setColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        themeButton.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(8), AndroidUtilities.dp(8), AndroidUtilities.dp(8));
        themeButton.setOnClickListener(v -> toggleTheme());
        header.addView(themeButton, LayoutHelper.createLinear(40, 40));
        content.addView(header);

        boolean firstAccount = true;
        for (int i = 0; i < 4; i++) {
            final UserConfig cfg = UserConfig.getInstance(i);
            if (cfg == null || !cfg.isClientActivated()) {
                continue;
            }
            if (firstAccount) {
                content.addView(divider());
                content.addView(sectionTitle("Аккаунты"));
                firstAccount = false;
            }
            final TLRPC.User accountUser = cfg.getCurrentUser();
            final String label = accountUser != null ? UserObject.getUserName(accountUser) : ("Аккаунт " + (i + 1));
            final int accountIndex = i;
            final LinearLayout row = createRow(R.drawable.msg_contacts, label, null, v -> {
                close(false);
                launchActivity.switchToAccount(accountIndex, true);
            });
            content.addView(row);
        }

        content.addView(divider());
        content.addView(createRow(R.drawable.msg_archive, "Архив чатов", null, v -> {
            close(false);
            openArchive();
        }));
        content.addView(createRow(R.drawable.msg_groups, "Создать группу", null, v -> {
            close(false);
            launchActivity.presentFragment(new GroupCreateFinalActivity(new Bundle()));
        }));
        content.addView(createRow(R.drawable.msg_saved, "Избранное", null, v -> {
            close(false);
            final Bundle args = new Bundle();
            args.putLong("dialog_id", UserConfig.getInstance(UserConfig.selectedAccount).getClientUserId());
            launchActivity.presentFragment(new ChatActivity(args));
        }));
        content.addView(createRow(R.drawable.msg_settings, "Настройки", null, v -> {
            close(false);
            launchActivity.presentFragment(new SettingsActivity());
        }));
    }

    private void openArchive() {
        try {
            final BaseFragment last = launchActivity.getActionBarLayout().getLastFragment();
            DialogsActivity dialogs = null;
            if (last instanceof DialogsActivity) {
                dialogs = (DialogsActivity) last;
            } else if (last instanceof MainTabsActivity) {
                dialogs = ((MainTabsActivity) last).getDialogsActivity();
            }
            if (dialogs != null) {
                dialogs.scrollToFolder(1);
            }
        } catch (Throwable ignored) {
        }
    }

    private void toggleTheme() {
        try {
            final boolean night = Theme.isCurrentThemeNight();
            final Theme.ThemeInfo target = night ? Theme.getCurrentTheme() : Theme.getCurrentNightTheme();
            if (target != null) {
                Theme.applyTheme(target, !night);
            }
        } catch (Throwable ignored) {
        }
        close(true);
    }

    private TextView sectionTitle(String text) {
        final TextView tv = new TextView(getContext());
        tv.setText(text);
        tv.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(AndroidUtilities.dp(18), AndroidUtilities.dp(8), AndroidUtilities.dp(18), AndroidUtilities.dp(4));
        return tv;
    }

    private View divider() {
        final View v = new View(getContext());
        v.setBackgroundColor(Theme.getColor(Theme.key_divider));
        final LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(1));
        lp.topMargin = AndroidUtilities.dp(6);
        lp.bottomMargin = AndroidUtilities.dp(6);
        v.setLayoutParams(lp);
        return v;
    }

    private LinearLayout createRow(int iconResId, String text, String value, View.OnClickListener listener) {
        final LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(AndroidUtilities.dp(52));
        row.setPadding(AndroidUtilities.dp(18), 0, AndroidUtilities.dp(18), 0);
        final TypedValue tv = new TypedValue();
        if (getContext().getTheme().resolveAttribute(android.R.attr.selectableItemBackground, tv, true)) {
            row.setBackgroundResource(tv.resourceId);
        }
        final ImageView icon = new ImageView(getContext());
        icon.setImageResource(iconResId);
        icon.setColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        row.addView(icon, LayoutHelper.createLinear(24, 24));
        final TextView title = new TextView(getContext());
        title.setText(text);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        title.setSingleLine(true);
        row.addView(title, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL, 18, 0, 8, 0));
        if (value != null && !value.isEmpty()) {
            final TextView val = new TextView(getContext());
            val.setText(value);
            val.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            val.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
            val.setSingleLine(true);
            row.addView(val, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL));
        }
        row.setOnClickListener(listener);
        return row;
    }
}
