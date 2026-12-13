package org.telegram.feather;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;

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
 * Карточки — как в стандартных настройках Telegram, но с отдельным блоком сверху.
 */
public class FeatherSettingsActivity extends BaseFragment {

    private static final int ID_GHOST_READ = 1;
    private static final int ID_GHOST_TYPING = 2;
    private static final int ID_GHOST_ONLINE = 3;
    private static final int ID_GHOST_STORIES = 4;
    private static final int ID_ANTI_DELETE = 5;
    private static final int ID_EXACT_NUMBERS = 6;
    private static final int ID_SHOW_SECONDS = 7;
    private static final int ID_CHANNEL = 8;
    private static final int ID_SOURCE = 9;

    private UniversalRecyclerView listView;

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

        final FrameLayout contentView = new FrameLayout(context);
        listView = new UniversalRecyclerView(this, this::fillItems, this::onItemClick, null);
        listView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray, resourceProvider));
        contentView.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.FILL));
        return fragmentView = contentView;
    }

    private void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("Приватность и сообщения"));

        items.add(UItem.asSwitch(ID_GHOST_READ, "Режим призрака: не читать сообщения").setChecked(FeatherConfig.ghostRead()));
        items.add(UItem.asSwitch(ID_GHOST_TYPING, "Не отправлять «печатает…»").setChecked(FeatherConfig.ghostTyping()));
        items.add(UItem.asSwitch(ID_GHOST_ONLINE, "Не выходить в онлайн").setChecked(FeatherConfig.ghostOnline()));
        items.add(UItem.asSwitch(ID_GHOST_STORIES, "Не читать истории").setChecked(FeatherConfig.ghostStories()));
        items.add(UItem.asSwitch(ID_ANTI_DELETE, "Anti-Delete: сохранять удалённые").setChecked(FeatherConfig.antiDelete()));
        items.add(UItem.asShadow("Удалённые собеседником сообщения сохраняются локально и помечаются как «удалено»."));

        items.add(UItem.asHeader("Дополнительно"));
        items.add(UItem.asSwitch(ID_EXACT_NUMBERS, "Не округлять числа").setChecked(FeatherConfig.exactNumbers()));
        items.add(UItem.asSwitch(ID_SHOW_SECONDS, "Показывать секунды").setChecked(FeatherConfig.showSeconds()));
        items.add(UItem.asShadow("Точные счётчики: 18 901 вместо 18.9K. Секунды — в метках времени сообщений."));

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
            case ID_GHOST_STORIES:
                FeatherConfig.setBoolean(FeatherConfig.KEY_GHOST_STORIES, !item.checked);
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
