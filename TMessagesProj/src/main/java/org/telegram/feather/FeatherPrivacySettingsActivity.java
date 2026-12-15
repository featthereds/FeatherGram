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

public class FeatherPrivacySettingsActivity extends BaseFragment {

    private static final int ID_GHOST_READ = 1;
    private static final int ID_GHOST_TYPING = 2;
    private static final int ID_GHOST_ONLINE = 3;
    private static final int ID_ANTI_DELETE = 4;

    private UniversalRecyclerView listView;

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle("Приватность");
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
        items.add(UItem.asSwitch(ID_GHOST_READ, "Режим призрака: не читать сообщения").setChecked(FeatherConfig.ghostRead()));
        items.add(UItem.asSwitch(ID_GHOST_TYPING, "Не отправлять «печатает...»").setChecked(FeatherConfig.ghostTyping()));
        items.add(UItem.asSwitch(ID_GHOST_ONLINE, "Не выходить в онлайн").setChecked(FeatherConfig.ghostOnline()));
        items.add(UItem.asSwitch(ID_ANTI_DELETE, "Anti-Delete: сохранять удалённые").setChecked(FeatherConfig.antiDelete()));
        items.add(UItem.asShadow("Удалённые собеседником сообщения сохраняются локально и помечаются как «удалено»."));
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
            default:
                return;
        }
        if (listView != null) {
            listView.adapter.update(true);
        }
    }
}
