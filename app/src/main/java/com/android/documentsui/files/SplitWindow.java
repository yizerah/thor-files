package com.android.documentsui.files;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Parcelable;

import androidx.window.embedding.ActivityEmbeddingController;
import androidx.window.embedding.ActivityFilter;
import androidx.window.embedding.ActivityRule;
import androidx.window.embedding.RuleController;
import androidx.window.embedding.SplitAttributes;
import androidx.window.embedding.SplitPairFilter;
import androidx.window.embedding.SplitPairRule;
import androidx.window.embedding.SplitRule;

import com.android.documentsui.base.DocumentStack;
import com.android.documentsui.base.Shared;
import com.android.documentsui.picker.PickActivity;

import java.util.HashSet;
import java.util.Set;

/** Two files screens side by side in one window, each browsing on its own. */
public final class SplitWindow {

    private static final Set<FilesActivity> sShown = new HashSet<>();

    static void onShown(FilesActivity activity) {
        sShown.add(activity);
    }

    static void onHidden(FilesActivity activity) {
        sShown.remove(activity);
    }

    /** The window in the other half, or null if this one is not split. */
    static FilesActivity opposite(FilesActivity activity) {
        if (isSplit(activity)) {
            for (FilesActivity other : sShown) {
                if (other != activity && other.getTaskId() == activity.getTaskId()) {
                    return other;
                }
            }
        }
        return null;
    }

    /** Moves the focus to the left or right half. */
    static void focus(FilesActivity activity, boolean right) {
        final FilesActivity other = opposite(activity);
        if (other != null && isRight(activity) != right) {
            other.takeFocus();
        }
    }

    static boolean isRight(Activity activity) {
        return activity.getWindowManager().getCurrentWindowMetrics().getBounds().left > 0;
    }
    public static void register(Context context) {
        final ComponentName first = new ComponentName(context, FilesActivity.class);
        final ComponentName second = new ComponentName(context, SplitFilesActivity.class);
        final SplitPairRule pair = new SplitPairRule.Builder(Set.of(
                new SplitPairFilter(first, second, null),
                new SplitPairFilter(second, second, null)))
                .setMinWidthDp(0)
                .setMinHeightDp(0)
                .setMinSmallestWidthDp(0)
                .setDefaultSplitAttributes(new SplitAttributes.Builder()
                        .setSplitType(SplitAttributes.SplitType.ratio(0.5f))
                        .build())
                .setFinishPrimaryWithSecondary(SplitRule.FinishBehavior.NEVER)
                .setFinishSecondaryWithPrimary(SplitRule.FinishBehavior.NEVER)
                .build();
        final ActivityRule picker = new ActivityRule.Builder(Set.of(
                new ActivityFilter(new ComponentName(context, PickActivity.class), null)))
                .setAlwaysExpand(true)
                .build();
        RuleController.getInstance(context).setRules(Set.of(pair, picker));
    }

    public static boolean isSplit(Activity activity) {
        return ActivityEmbeddingController.getInstance(activity).isActivityEmbedded(activity);
    }

    /** Splits the window, or closes this half if it is already split. */
    static void toggle(Activity activity, DocumentStack stack) {
        if (isSplit(activity)) {
            activity.finish();
        } else {
            activity.startActivity(new Intent(activity, SplitFilesActivity.class)
                    .putExtra(Shared.EXTRA_STACK, (Parcelable) stack));
        }
    }
}
