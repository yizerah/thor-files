package com.android.documentsui;

import android.app.Activity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inspector.WindowInspector;
import android.widget.ListView;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.ActionMenuView;
import androidx.recyclerview.selection.SelectionTracker;
import androidx.recyclerview.widget.RecyclerView;

import com.android.documentsui.base.Events;
import com.android.documentsui.dirlist.DocumentHolder;
import com.android.documentsui.dirlist.FocusHandler;

import java.util.List;

/**
 * Controller buttons of the file and picker windows, and the focus of their side panel and
 * toolbar icons.
 */
public class GamepadHandler {

    private final Activity mActivity;
    private final FocusHandler mFocusManager;
    private final SelectionTracker<String> mSelectionMgr;
    private final DrawerController mDrawer;
    private View mListFocus;

    public GamepadHandler(Activity activity, FocusHandler focusManager,
            SelectionTracker<String> selectionMgr, DrawerController drawer) {
        mActivity = activity;
        mFocusManager = focusManager;
        mSelectionMgr = selectionMgr;
        mDrawer = drawer;
        activity.getWindow().getDecorView().getViewTreeObserver()
                .addOnWindowFocusChangeListener(focused -> {
                    if (!focused) {
                        closeOverflowWithStart();
                    }
                });
    }

    boolean onKeyDown(int keyCode, KeyEvent event) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_BUTTON_B:
                return onBack();
            case KeyEvent.KEYCODE_BUTTON_X:
            case KeyEvent.KEYCODE_BUTTON_Y:
            case KeyEvent.KEYCODE_BUTTON_SELECT:
            case KeyEvent.KEYCODE_BUTTON_START:
            case KeyEvent.KEYCODE_BUTTON_THUMBL:
            case KeyEvent.KEYCODE_BUTTON_THUMBR:
                if (event.getRepeatCount() == 0) {
                    onButton(keyCode);
                }
                return true;
            default:
                final ActionMenuView menu = findMenu(mActivity.getWindow().getDecorView());
                if (menu != null && menu.hasFocus() && Events.isNavigationKeyCode(keyCode)) {
                    moveInMenu(menu, keyCode);
                    return true;
                }
                return false;
        }
    }

    /** Closes the side panel or leaves the toolbar icons, whichever has the focus. */
    boolean onBack() {
        if (mDrawer.isPresent() && mDrawer.isOpen()) {
            mDrawer.setOpen(false);
            focusList();
            return true;
        }
        final ActionMenuView menu = findMenu(mActivity.getWindow().getDecorView());
        if (menu != null && menu.hasFocus()) {
            focusList();
            return true;
        }
        return false;
    }

    private void onButton(int keyCode) {
        final boolean drawerOpen = mDrawer.isPresent() && mDrawer.isOpen();
        final ActionMenuView menu = findMenu(mActivity.getWindow().getDecorView());
        switch (keyCode) {
            case KeyEvent.KEYCODE_BUTTON_Y:
                longPress();
                break;
            case KeyEvent.KEYCODE_BUTTON_SELECT:
                if (drawerOpen) {
                    onBack();
                } else if (mDrawer.isPresent()) {
                    mListFocus = mActivity.getCurrentFocus();
                    mDrawer.setOpen(true);
                }
                break;
            case KeyEvent.KEYCODE_BUTTON_START:
                if (!drawerOpen && menu != null) {
                    menu.showOverflowMenu();
                }
                break;
            case KeyEvent.KEYCODE_BUTTON_THUMBL:
            case KeyEvent.KEYCODE_BUTTON_THUMBR:
                if (drawerOpen || menu == null) {
                    break;
                }
                if (menu.hasFocus()) {
                    focusList();
                } else {
                    mListFocus = mActivity.getCurrentFocus();
                    menu.getChildAt(0).requestFocusFromTouch();
                }
        }
    }

    private void focusList() {
        if (mListFocus == null || !mListFocus.isShown() || !mListFocus.requestFocus()) {
            mFocusManager.focusDirectoryList();
        }
        mListFocus = null;
    }

    private void longPress() {
        final View focused = mActivity.getCurrentFocus();
        final String id = getFocusedDocument(mActivity);
        if (id != null) {
            mSelectionMgr.select(id);
        } else if (focused instanceof ListView) {
            final ListView list = (ListView) focused;
            final int position = list.getSelectedItemPosition();
            if (position != ListView.INVALID_POSITION && list.getOnItemLongClickListener() != null) {
                list.getOnItemLongClickListener().onItemLongClick(
                        list, list.getSelectedView(), position, list.getSelectedItemId());
            }
        } else if (focused != null) {
            focused.performLongClick();
        }
    }

    /** The model id of the file or folder that has the focus, if one does. */
    public static @Nullable String getFocusedDocument(Activity activity) {
        final View focused = activity.getCurrentFocus();
        if (focused == null || !(focused.getParent() instanceof RecyclerView)
                || ((View) focused.getParent()).getId() != R.id.dir_list) {
            return null;
        }
        final RecyclerView.ViewHolder holder =
                ((RecyclerView) focused.getParent()).getChildViewHolder(focused);
        return holder instanceof DocumentHolder ? ((DocumentHolder) holder).getModelId() : null;
    }

    private void closeOverflowWithStart() {
        final ActionMenuView menu = findMenu(mActivity.getWindow().getDecorView());
        if (menu == null || !menu.isOverflowMenuShowing()) {
            return;
        }
        final List<View> windows = WindowInspector.getGlobalWindowViews();
        windows.get(windows.size() - 1).addOnUnhandledKeyEventListener((view, event) -> {
            if (event.getKeyCode() != KeyEvent.KEYCODE_BUTTON_START) {
                return false;
            }
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                menu.hideOverflowMenu();
            }
            return true;
        });
    }

    private static void moveInMenu(ActionMenuView menu, int keyCode) {
        final int step = keyCode == KeyEvent.KEYCODE_DPAD_LEFT ? -1
                : keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : 0;
        final View next = menu.getChildAt(menu.indexOfChild(menu.getFocusedChild()) + step);
        if (next != null) {
            next.requestFocus();
        }
    }

    /** The toolbar icons in front: those of the selection bar while it is up. */
    private static @Nullable ActionMenuView findMenu(View view) {
        if (view instanceof ActionMenuView) {
            final ActionMenuView menu = (ActionMenuView) view;
            return menu.isShown() && menu.getChildCount() > 0 ? menu : null;
        }
        if (view instanceof ViewGroup) {
            final ViewGroup group = (ViewGroup) view;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                final ActionMenuView menu = findMenu(group.getChildAt(i));
                if (menu != null) {
                    return menu;
                }
            }
        }
        return null;
    }
}
