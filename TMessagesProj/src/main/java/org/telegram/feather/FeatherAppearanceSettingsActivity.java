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

public class FeatherAppearanceSettingsActivity extends BaseFragment {

    private static final int ID_PALETTE_BASE = 100;
    private static final int ID_ANIM_BASE = 200;
    private static final int ID_DRAWER = 300;

    private static final String[] ANIM_NAMES = {
            "0.5x (Быстро)",
            "1.0x (Стандарт)",
            "1.5x (Плавно)",
            "2.0x (Медленно)",
            "Выкл"
    };

    private UniversalRecyclerView listView;

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle("Внешний вид");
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
        final int palette = FeatherConfig.accentPalette();
        items.add(UItem.asHeader("Палитра приложения"));
        for (int i = 0; i < FeatherTheme.PALETTE_NAMES.length; i++) {
            items.add(UItem.asRadio(ID_PALETTE_BASE + i, FeatherTheme.PALETTE_NAMES[i]).setChecked(i == palette));
        }
        items.add(UItem.asShadow("Акцент применяется ко всему интерфейсу. System Monet доступен на Android 12+, иначе используется Feather Blue."));

        final int speed = FeatherConfig.animationSpeedCode();
        items.add(UItem.asHeader("Скорость анимаций"));
        for (int i = 0; i < ANIM_NAMES.length; i++) {
            items.add(UItem.asRadio(ID_ANIM_BASE + i, ANIM_NAMES[i]).setChecked(i == speed));
        }
        items.add(UItem.asShadow("Множитель длительности переходов, диалогов и анимаций интерфейса."));
        items.add(UItem.asHeader("Интерфейс"));
        items.add(UItem.asSwitch(ID_DRAWER, "Боковое меню").setChecked(FeatherConfig.drawerMode()));
        items.add(UItem.asShadow("Классическая выдвижная боковая панель и кнопка меню ☰ в шапке."));
    }

    private void onItemClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_DRAWER) {
            FeatherConfig.setDrawerMode(!item.checked);
            org.telegram.messenger.NotificationCenter.getGlobalInstance().postNotificationName(org.telegram.messenger.NotificationCenter.featherDrawerChanged);
            if (getParentActivity() instanceof org.telegram.ui.LaunchActivity) {
                ((org.telegram.ui.LaunchActivity) getParentActivity()).updateFeatherDrawerMode();
            }
            if (listView != null) {
                listView.adapter.update(true);
            }
            return;
        }
        if (item.id >= ID_PALETTE_BASE && item.id < ID_PALETTE_BASE + FeatherTheme.PALETTE_NAMES.length) {
            FeatherConfig.setAccentPalette(item.id - ID_PALETTE_BASE);
            FeatherTheme.reapply();
        } else if (item.id >= ID_ANIM_BASE && item.id < ID_ANIM_BASE + ANIM_NAMES.length) {
            FeatherConfig.setAnimationSpeedCode(item.id - ID_ANIM_BASE);
            FeatherAnim.apply();
        } else {
            return;
        }
        if (listView != null) {
            listView.adapter.update(true);
        }
    }
}
