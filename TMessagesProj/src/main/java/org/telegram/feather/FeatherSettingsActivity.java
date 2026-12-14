package org.telegram.feather;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BuildConfig;
import org.telegram.messenger.R;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalRecyclerView;

import java.util.ArrayList;

/**
 * FeatherGram: собственный экран настроек.
 * Баннер с логотипом, две вкладки (Приватность / Дополнительно) и блок «О проекте» внизу.
 */
public class FeatherSettingsActivity extends BaseFragment {

    private static final int ID_GHOST_READ = 1;
    private static final int ID_GHOST_TYPING = 2;
    private static final int ID_GHOST_ONLINE = 3;
    private static final int ID_ANTI_DELETE = 5;
    private static final int ID_EXACT_NUMBERS = 6;
    private static final int ID_SHOW_SECONDS = 7;
    private static final int ID_CHANNEL = 8;
    private static final int ID_SOURCE = 9;

    private UniversalRecyclerView listView;
    private View bannerView;
    private View tabsView;
    private TextView tabPrivacyTitle;
    private TextView tabExtraTitle;
    private View tabPrivacyLine;
    private View tabExtraLine;
    private int selectedTab = 0;

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });
        actionBar.setTitle("Настройки FeatherGram");

        bannerView = createBanner(context);
        tabsView = createTabs(context);
        updateTabs();

        final FrameLayout contentView = new FrameLayout(context);
        listView = new UniversalRecyclerView(this, this::fillItems, this::onItemClick, null);
        listView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray, resourceProvider));
        contentView.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.FILL));
        return fragmentView = contentView;
    }

    private View createBanner(Context context) {
        final FrameLayout container = new FrameLayout(context);
        container.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(14), AndroidUtilities.dp(16), AndroidUtilities.dp(6));

        final LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(AndroidUtilities.dp(18), AndroidUtilities.dp(18), AndroidUtilities.dp(18), AndroidUtilities.dp(18));
        final GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF2F80ED);
        bg.setCornerRadius(AndroidUtilities.dp(14));
        card.setBackground(bg);

        final ImageView logo = new ImageView(context);
        logo.setImageResource(R.drawable.ic_feather_settings);
        logo.setColorFilter(0xFFFFFFFF);
        card.addView(logo, LayoutHelper.createLinear(46, 46, Gravity.CENTER_VERTICAL));

        final LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(AndroidUtilities.dp(14), 0, 0, 0);

        final TextView title = new TextView(context);
        title.setText("FeatherGram");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(title);

        final TextView version = new TextView(context);
        version.setText("v" + BuildConfig.VERSION_NAME);
        version.setTextColor(0xCCFFFFFF);
        version.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        version.setPadding(0, AndroidUtilities.dp(2), 0, 0);
        texts.addView(version);

        card.addView(texts, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL));
        container.addView(card, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.FILL_HORIZONTAL));
        return container;
    }

    private View createTabs(Context context) {
        final LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(8), AndroidUtilities.dp(8), 0);

        final LinearLayout tabPrivacy = createTab(context, 0, "Приватность");
        final LinearLayout tabExtra = createTab(context, 1, "Дополнительно");
        root.addView(tabPrivacy, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(tabExtra, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        return root;
    }

    private LinearLayout createTab(Context context, final int index, String text) {
        final LinearLayout tab = new LinearLayout(context);
        tab.setOrientation(LinearLayout.VERTICAL);
        tab.setClickable(true);

        final TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setPadding(0, AndroidUtilities.dp(10), 0, AndroidUtilities.dp(8));
        tab.addView(tv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        final View line = new View(context);
        line.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText, resourceProvider));
        tab.addView(line, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(2)));

        tab.setOnClickListener(v -> selectTab(index));
        if (index == 0) {
            tabPrivacyTitle = tv;
            tabPrivacyLine = line;
        } else {
            tabExtraTitle = tv;
            tabExtraLine = line;
        }
        return tab;
    }

    private void selectTab(int index) {
        if (selectedTab == index) {
            return;
        }
        selectedTab = index;
        updateTabs();
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }

    private void updateTabs() {
        if (tabPrivacyTitle == null || tabExtraTitle == null) {
            return;
        }
        final int accent = Theme.getColor(Theme.key_windowBackgroundWhiteBlueText, resourceProvider);
        final int gray = Theme.getColor(Theme.key_windowBackgroundWhiteGrayText, resourceProvider);
        final boolean privacy = selectedTab == 0;
        tabPrivacyTitle.setTextColor(privacy ? accent : gray);
        tabPrivacyTitle.setTypeface(null, privacy ? Typeface.BOLD : Typeface.NORMAL);
        tabExtraTitle.setTextColor(privacy ? gray : accent);
        tabExtraTitle.setTypeface(null, privacy ? Typeface.NORMAL : Typeface.BOLD);
        tabPrivacyLine.setVisibility(privacy ? View.VISIBLE : View.INVISIBLE);
        tabExtraLine.setVisibility(privacy ? View.INVISIBLE : View.VISIBLE);
    }

    private void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asCustom(0, bannerView));
        items.add(UItem.asCustom(0, tabsView));

        if (selectedTab == 0) {
            items.add(UItem.asSwitch(ID_GHOST_READ, "Режим призрака: не читать сообщения").setChecked(FeatherConfig.ghostRead()));
            items.add(UItem.asSwitch(ID_GHOST_TYPING, "Не отправлять «печатает...»").setChecked(FeatherConfig.ghostTyping()));
            items.add(UItem.asSwitch(ID_GHOST_ONLINE, "Не выходить в онлайн").setChecked(FeatherConfig.ghostOnline()));
            items.add(UItem.asSwitch(ID_ANTI_DELETE, "Anti-Delete: сохранять удалённые").setChecked(FeatherConfig.antiDelete()));
            items.add(UItem.asShadow("Удалённые собеседником сообщения сохраняются локально и помечаются как «удалено»."));
        } else {
            items.add(UItem.asSwitch(ID_EXACT_NUMBERS, "Не округлять числа").setChecked(FeatherConfig.exactNumbers()));
            items.add(UItem.asSwitch(ID_SHOW_SECONDS, "Показывать секунды").setChecked(FeatherConfig.showSeconds()));
            items.add(UItem.asShadow("Точные счётчики: 18 901 вместо 18.9K. Секунды — в метках времени сообщений."));
        }

        items.add(UItem.asHeader("О проекте"));
        items.add(UItem.asButton(ID_CHANNEL, R.drawable.msg_channel, "Официальный Telegram-канал", "@FeatherGram"));
        items.add(UItem.asButton(ID_SOURCE, R.drawable.msg_link, "Исходный код", "GitHub"));
        items.add(UItem.asShadow("FeatherGram " + FeatherConfig.VERSION
                + (FeatherConfig.isCurrentUserAdmin() ? " · администратор" : "")));
    }

    private void onItemClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_GHOST_READ:
                FeatherConfig.setBoolean(FeatherConfig.KEY_GHOST_READ, !item.checked);
                break;
            case ID_GHOST_TYPING:
                FeatherConfig.setBoolean(FeatherConfig.KEY_GHOST_TYPING, !item.checked);
                break;
            case ID_GHOST_ONLINE:
                FeatherConfig.setBoolean(FeatherConfig.KEY_GHOST_ONLINE, !item.checked);
                break;
            case ID_ANTI_DELETE:
                FeatherConfig.setBoolean(FeatherConfig.KEY_ANTI_DELETE, !item.checked);
                break;
            case ID_EXACT_NUMBERS:
                FeatherConfig.setBoolean(FeatherConfig.KEY_EXACT_NUMBERS, !item.checked);
                break;
            case ID_SHOW_SECONDS:
                FeatherConfig.setBoolean(FeatherConfig.KEY_SHOW_SECONDS, !item.checked);
                break;
            case ID_CHANNEL:
                if (getParentActivity() != null) {
                    Browser.openUrl(getParentActivity(), FeatherConfig.CHANNEL_URL);
                }
                return;
            case ID_SOURCE:
                if (getParentActivity() != null) {
                    Browser.openUrl(getParentActivity(), FeatherConfig.SOURCE_URL);
                }
                return;
            default:
                return;
        }
        if (listView != null) {
            listView.adapter.update(true);
        }
    }
}
