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
import org.telegram.messenger.BuildVars;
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
 * FeatherGram: главный экран настроек.
 * Шапка без плашки, две категории (Приватность / Дополнительно) и ссылки.
 */
public class FeatherSettingsActivity extends BaseFragment {

    private UniversalRecyclerView listView;
    private View headerView;
    private View categoriesCard;
    private View linksCard;
    private ImageView headerLogo;

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(""); // FeatherGram: без заголовка в тулбаре
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        headerView = createHeader(context);
        categoriesCard = wrapCard(context, createCategoriesCard(context));
        linksCard = wrapCard(context, createLinksCard(context));

        final FrameLayout contentView = new FrameLayout(context);
        listView = new UniversalRecyclerView(this, this::fillItems, this::onItemClick, null);
        listView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray, resourceProvider));
        contentView.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.FILL));
        return fragmentView = contentView;
    }

    private View createHeader(Context context) {
        final LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(0, AndroidUtilities.dp(24), 0, AndroidUtilities.dp(10));

        final ImageView logo = new ImageView(context);
        logo.setImageResource(R.drawable.ic_feather_settings);
        logo.setColorFilter(FeatherTheme.accentColor());
        root.addView(logo, LayoutHelper.createLinear(68, 68));
        headerLogo = logo;

        final TextView title = new TextView(context);
        title.setText("FeatherGram");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourceProvider));
        root.addView(title, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 0, 12, 0, 0));

        final TextView version = new TextView(context);
        version.setText(FeatherConfig.VERSION + " · " + (BuildVars.DEBUG_VERSION ? "debug" : "release"));
        version.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        version.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText, resourceProvider));
        root.addView(version, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 0, 2, 0, 0));
        return root;
    }

    private FrameLayout wrapCard(Context context, LinearLayout card) {
        final FrameLayout outer = new FrameLayout(context);
        outer.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(4), AndroidUtilities.dp(12), AndroidUtilities.dp(6));
        outer.addView(card, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        return outer;
    }

    private LinearLayout createCard(Context context) {
        final LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        final GradientDrawable bg = new GradientDrawable();
        bg.setColor(Theme.getColor(Theme.key_windowBackgroundWhite, resourceProvider));
        bg.setCornerRadius(AndroidUtilities.dp(14));
        card.setBackground(bg);
        card.setClipToOutline(true);
        return card;
    }

    private LinearLayout createCategoriesCard(Context context) {
        final LinearLayout card = createCard(context);
        card.addView(createRow(context, R.drawable.msg_secret, "Приватность", null, () -> presentFragment(new FeatherPrivacySettingsActivity())));
        card.addView(createDivider(context));
        card.addView(createRow(context, R.drawable.msg_palette, "Внешний вид", null, () -> presentFragment(new FeatherAppearanceSettingsActivity())));
        card.addView(createDivider(context));
        card.addView(createRow(context, R.drawable.msg_settings, "Дополнительно", null, () -> presentFragment(new FeatherAdvancedSettingsActivity())));
        return card;
    }

    private LinearLayout createLinksCard(Context context) {
        final LinearLayout card = createCard(context);
        card.addView(createRow(context, R.drawable.msg_channel, "Канал", "@FeatherGram", () -> {
            if (getParentActivity() != null) {
                Browser.openUrl(getParentActivity(), FeatherConfig.CHANNEL_URL);
            }
        }));
        card.addView(createDivider(context));
        card.addView(createRow(context, R.drawable.msg_link, "Исходный код", "GitHub", () -> {
            if (getParentActivity() != null) {
                Browser.openUrl(getParentActivity(), FeatherConfig.SOURCE_URL);
            }
        }));
        return card;
    }

    private View createRow(Context context, int iconResId, String titleText, String valueText, final Runnable action) {
        final LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(AndroidUtilities.dp(56));
        row.setPadding(AndroidUtilities.dp(16), 0, AndroidUtilities.dp(16), 0);
        final TypedValue tv = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, tv, true)) {
            row.setBackgroundResource(tv.resourceId);
        }

        final ImageView icon = new ImageView(context);
        icon.setImageResource(iconResId);
        icon.setColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText, resourceProvider));
        row.addView(icon, LayoutHelper.createLinear(24, 24, Gravity.CENTER_VERTICAL));

        final TextView title = new TextView(context);
        title.setText(titleText);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourceProvider));
        title.setSingleLine(true);
        row.addView(title, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL, 18, 0, 8, 0));

        if (valueText != null && !valueText.isEmpty()) {
            final TextView value = new TextView(context);
            value.setText(valueText);
            value.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            value.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText, resourceProvider));
            value.setSingleLine(true);
            row.addView(value, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL));
        }
        row.setOnClickListener(v -> action.run());
        return row;
    }

    private View createDivider(Context context) {
        final View divider = new View(context);
        divider.setBackgroundColor(Theme.getColor(Theme.key_divider, resourceProvider));
        final LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(1));
        lp.leftMargin = AndroidUtilities.dp(58);
        divider.setLayoutParams(lp);
        return divider;
    }

    private static void addCustom(ArrayList<UItem> items, View view) {
        final UItem item = UItem.asCustom(0, view);
        item.intValue = LayoutHelper.WRAP_CONTENT;
        items.add(item);
    }

    private void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        addCustom(items, headerView);
        items.add(UItem.asHeader("Категории"));
        addCustom(items, categoriesCard);
        items.add(UItem.asHeader("Ссылки"));
        addCustom(items, linksCard);
        items.add(UItem.asShadow(null));
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getContext() == null || listView == null) {
            return;
        }
        headerView = createHeader(getContext());
        categoriesCard = wrapCard(getContext(), createCategoriesCard(getContext()));
        linksCard = wrapCard(getContext(), createLinksCard(getContext()));
        if (listView.adapter != null) {
            listView.adapter.update(true);
        }
    }

    private void onItemClick(UItem item, View view, int position, float x, float y) {
    }
}
