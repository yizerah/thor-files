package com.android.documentsui.sidebar;

import android.content.Context;
import android.provider.DocumentsContract.Document;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.android.documentsui.ActionHandler;
import com.android.documentsui.IconUtils;
import com.android.documentsui.R;
import com.android.documentsui.base.DocumentStack;

/** A folder the user pinned to the side panel. */
class FavoriteItem extends Item {
    private final DocumentStack mStack;
    private final ActionHandler mActionHandler;
    private final Runnable mRemove;

    FavoriteItem(DocumentStack stack, ActionHandler actionHandler, Runnable remove) {
        super(R.layout.item_root, stack.peek().displayName,
                "FavoriteItem{" + stack.peek().derivedUri + "}", stack.peek().userId);
        mStack = stack;
        mActionHandler = actionHandler;
        mRemove = remove;
    }

    @Override
    void bindView(View convertView) {
        final Context context = convertView.getContext();
        ((ImageView) convertView.findViewById(android.R.id.icon))
                .setImageDrawable(IconUtils.loadMimeIcon(context, Document.MIME_TYPE_DIR));
        ((TextView) convertView.findViewById(android.R.id.title)).setText(title);

        final TextView summary = convertView.findViewById(android.R.id.summary);
        summary.setText(getParentPath());
        summary.setVisibility(View.VISIBLE);
    }

    private String getParentPath() {
        final StringBuilder path = new StringBuilder(mStack.getRoot().title);
        for (int i = 1; i < mStack.size() - 1; i++) {
            path.append('/').append(mStack.get(i).displayName);
        }
        return path.toString();
    }

    @Override
    boolean isRoot() {
        return false;
    }

    @Override
    void open() {
        mActionHandler.openFavorite(mStack);
    }

    @Override
    boolean longPress(Context context) {
        confirm(context, context.getString(R.string.confirm_remove_favorite, title),
                R.string.menu_remove_favorite, mRemove);
        return true;
    }
}
