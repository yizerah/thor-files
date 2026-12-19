package com.android.documentsui.files;

import android.content.ClipboardManager;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.selection.SelectionTracker.SelectionObserver;

import com.android.documentsui.Injector;
import com.android.documentsui.R;
import com.android.documentsui.base.DocumentInfo;
import com.android.documentsui.base.DocumentStack;
import com.android.documentsui.clipping.DocumentClipper;
import com.android.documentsui.dirlist.DirectoryFragment;
import com.android.documentsui.services.FileOperationService;
import com.android.documentsui.services.FileOperationService.OpType;
import com.android.documentsui.sidebar.Item;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

/**
 * The floating button of a Files window: sends the selection to the other half of a split window,
 * or pastes what was copied or cut.
 */
final class TransferButton extends SelectionObserver<String> {

    private final FilesActivity mActivity;
    private final Injector<?> mInjector;
    private final DocumentClipper mClipper;
    private final FloatingActionButton mButton;
    private final ClipboardManager.OnPrimaryClipChangedListener mClipListener = this::update;

    TransferButton(FilesActivity activity, Injector<?> injector, DocumentClipper clipper) {
        mActivity = activity;
        mInjector = injector;
        mClipper = clipper;
        mButton = activity.findViewById(R.id.transfer_button);
        mButton.setOnClickListener(v -> onClick());
        mButton.setOnLongClickListener(v -> onLongClick());
    }

    void start() {
        mActivity.getSystemService(ClipboardManager.class)
                .addPrimaryClipChangedListener(mClipListener);
    }

    void stop() {
        mActivity.getSystemService(ClipboardManager.class)
                .removePrimaryClipChangedListener(mClipListener);
    }

    @Override
    public void onSelectionChanged() {
        update();
    }

    @Override
    public void onSelectionRestored() {
        update();
    }

    void update() {
        if (mInjector.selectionMgr.hasSelection()) {
            if (SplitWindow.opposite(mActivity) == null) {
                mButton.hide();
            } else {
                show(SplitWindow.isRight(mActivity)
                        ? R.drawable.ic_arrow_back : R.drawable.ic_arrow_forward,
                        R.string.transfer_title);
            }
        } else if (!mInjector.searchManager.isSearching() && mClipper.hasItemsToPaste()
                && canReceive(mActivity.getCurrentDirectory())) {
            show(R.drawable.ic_menu_paste, R.string.menu_paste_from_clipboard);
        } else {
            mButton.hide();
        }
    }

    private void show(int icon, int description) {
        mButton.setImageResource(icon);
        mButton.setContentDescription(mActivity.getString(description));
        mButton.show();
    }

    private static boolean canReceive(DocumentInfo directory) {
        return directory != null && directory.isCreateSupported();
    }

    private void onClick() {
        if (mInjector.selectionMgr.hasSelection()) {
            final FilesActivity opposite = SplitWindow.opposite(mActivity);
            if (opposite != null) {
                showTransferDialog(opposite.getDisplayState().stack);
                return;
            }
        } else {
            final DirectoryFragment directory = mActivity.directory();
            if (directory != null) {
                directory.pasteFromClipboard();
                return;
            }
        }
        update();
    }

    private boolean onLongClick() {
        if (mInjector.selectionMgr.hasSelection()) {
            return false;
        }
        Item.confirm(mActivity, mActivity.getString(R.string.confirm_clear_paste),
                android.R.string.ok, mClipper::clear);
        return true;
    }

    private void showTransferDialog(DocumentStack opposite) {
        final DocumentStack destination = new DocumentStack(opposite);
        final DocumentInfo target = destination.peek();
        if (!canReceive(target)) {
            mInjector.dialogs.showOperationUnsupported();
            return;
        }

        final MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(mActivity)
                .setTitle(R.string.transfer_title)
                .setNegativeButton(android.R.string.cancel, null);
        final Context context = builder.getContext();
        final View view = LayoutInflater.from(context).inflate(R.layout.dialog_transfer, null);
        final AlertDialog dialog = builder.setView(view).create();

        final StringBuilder path = new StringBuilder(destination.getRoot().title).append(" : /");
        for (int i = 1; i < destination.size(); i++) {
            path.append(i > 1 ? "/" : "").append(destination.get(i).displayName);
        }
        ((TextView) view.findViewById(R.id.transfer_destination)).setText(path);

        view.findViewById(R.id.transfer_copy).setOnClickListener(v -> {
            dialog.dismiss();
            transfer(destination, FileOperationService.OPERATION_COPY);
        });
        final View move = view.findViewById(R.id.transfer_move);
        final DocumentInfo source = mActivity.getCurrentDirectory();
        move.setEnabled(source == null || !source.derivedUri.equals(target.derivedUri));
        move.setOnClickListener(v -> {
            dialog.dismiss();
            transfer(destination, FileOperationService.OPERATION_MOVE);
        });
        dialog.show();
    }

    private void transfer(DocumentStack destination, @OpType int mode) {
        final DirectoryFragment directory = mActivity.directory();
        if (directory != null) {
            directory.transferSelection(destination, mode);
        }
    }
}
