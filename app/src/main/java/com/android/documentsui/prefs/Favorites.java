package com.android.documentsui.prefs;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.util.Base64;

import com.android.documentsui.base.DocumentStack;
import com.android.documentsui.base.DurableUtils;

import java.util.ArrayList;
import java.util.List;

/** Folders pinned to the side panel, each stored as the stack that leads to it. */
public class Favorites {
    private static final String KEY = "favorites";

    public static List<DocumentStack> get(Context context) {
        final List<DocumentStack> favorites = new ArrayList<>();
        for (String entry : getPrefs(context).getString(KEY, "").split("\n")) {
            if (entry.isEmpty()) {
                continue;
            }
            final DocumentStack stack = DurableUtils.readFromArrayOrNull(
                    Base64.decode(entry, Base64.NO_WRAP), new DocumentStack());
            if (stack != null) {
                favorites.add(stack);
            }
        }
        return favorites;
    }

    public static void add(Context context, DocumentStack stack) {
        final List<DocumentStack> favorites = get(context);
        favorites.removeIf(favorite -> isSameFolder(favorite, stack));
        favorites.add(stack);
        save(context, favorites);
    }

    public static void remove(Context context, DocumentStack stack) {
        final List<DocumentStack> favorites = get(context);
        favorites.removeIf(favorite -> isSameFolder(favorite, stack));
        save(context, favorites);
    }

    private static boolean isSameFolder(DocumentStack a, DocumentStack b) {
        return a.peek().derivedUri.equals(b.peek().derivedUri);
    }

    private static void save(Context context, List<DocumentStack> favorites) {
        final StringBuilder entries = new StringBuilder();
        for (DocumentStack stack : favorites) {
            final byte[] data = DurableUtils.writeToArrayOrNull(stack);
            if (data != null) {
                entries.append(Base64.encodeToString(data, Base64.NO_WRAP)).append('\n');
            }
        }
        getPrefs(context).edit().putString(KEY, entries.toString()).apply();
    }

    private static SharedPreferences getPrefs(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context);
    }
}
