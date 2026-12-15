package org.telegram.feather;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;

import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalRecyclerView;

import java.util.ArrayList;

public class FeatherAdvancedSettingsActivity extends BaseFragment {

    private static final int ID_EXACT_NUMBERS = 1;
    private static final int ID_SHOW_SECONDS = 2;

    private UniversalRecyclerView listView;

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle("Дополнительно");
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        final FrameLayout contentView = new FrameLayout(context);
        listView = new UniversalRecyclerView(this, this::fillItems, this::onItemClick, null);
        listView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray, resourceProvider));
        contentView.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.FILL));
        return fragmentView = contentView;
    }

    private void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asSwitch(ID_EXACT_NUMBERS, "Не округлять числа").setChecked(FeatherConfig.exactNumbers()));
        items.add(UItem.asSwitch(ID_SHOW_SECONDS, "Показывать секунды").setChecked(FeatherConfig.showSeconds()));
        items.add(UItem.asShadow("Точные счётчики: 18 901 вместо 18.9K. Секунды — в метках времени сообщений."));
    }

    private void onItemClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_EXACT_NUMBERS:
                FeatherConfig.setBoolean(FeatherConfig.KEY_EXACT_NUMBERS, !item.checked);
                break;
            case ID_SHOW_SECONDS:
                FeatherConfig.setBoolean(FeatherConfig.KEY_SHOW_SECONDS, !item.checked);
                break;
            default:
                return;
        }
        if (listView != null) {
            listView.adapter.update(true);
        }
    }
}
