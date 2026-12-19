package com.android.documentsui.sidebar;

import android.app.Dialog;
import android.os.Bundle;

import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;

import com.android.documentsui.BaseActivity;
import com.android.documentsui.DocumentsApplication;
import com.android.documentsui.R;
import com.android.documentsui.base.RootInfo;
import com.android.documentsui.prefs.LocalPreferences;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/** Chooses for each app storage whether the side panel shows it. */
public class AppStorageDialog extends DialogFragment {
    private static final String TAG = "AppStorageDialog";

    public static void show(FragmentManager fm) {
        new AppStorageDialog().show(fm, TAG);
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        final BaseActivity activity = (BaseActivity) getActivity();
        final List<RootInfo> roots = new ArrayList<>(DocumentsApplication
                .getProvidersCache(activity)
                .getMatchingRootsBlocking(activity.getDisplayState()));
        roots.removeIf(root -> !root.isAppStorage());
        roots.sort(null);

        final String[] modes = activity.getResources().getStringArray(R.array.app_storage_modes);
        final CharSequence[] rows = new CharSequence[roots.size()];
        for (int i = 0; i < rows.length; i++) {
            final RootInfo root = roots.get(i);
            rows[i] = root.title + "\n"
                    + modes[LocalPreferences.getAppStorageMode(activity, root)];
        }

        return new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.menu_app_storages)
                .setItems(rows, (dialog, which) -> chooseMode(activity, roots.get(which)))
                .setNegativeButton(android.R.string.cancel, null)
                .create();
    }

    private static void chooseMode(BaseActivity activity, RootInfo root) {
        new MaterialAlertDialogBuilder(activity)
                .setTitle(root.title)
                .setSingleChoiceItems(R.array.app_storage_modes,
                        LocalPreferences.getAppStorageMode(activity, root),
                        (dialog, mode) -> {
                            LocalPreferences.setAppStorageMode(activity, root, mode);
                            RootsFragment.get(activity.getSupportFragmentManager())
                                    .onDisplayStateChanged();
                            dialog.dismiss();
                        })
                .show();
    }
}
