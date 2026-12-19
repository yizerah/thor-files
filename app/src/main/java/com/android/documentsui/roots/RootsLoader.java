// Modified from the AOSP original for Thor Files.
/*
 * Copyright (C) 2013 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.documentsui.roots;

import static com.android.documentsui.base.DocumentInfo.getCursorString;

import android.content.BroadcastReceiver;
import android.content.ContentProviderClient;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.net.Uri;
import android.os.RemoteException;
import android.provider.DocumentsContract;
import android.provider.DocumentsContract.Document;
import android.util.Log;

import androidx.loader.content.AsyncTaskLoader;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.android.documentsui.DocumentsApplication;
import com.android.documentsui.base.Providers;
import com.android.documentsui.base.RootInfo;
import com.android.documentsui.base.State;
import com.android.documentsui.base.UserId;
import com.android.documentsui.prefs.LocalPreferences;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class RootsLoader extends AsyncTaskLoader<Collection<RootInfo>> {
    private static final String TAG = "RootsLoader";

    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            onContentChanged();
        }
    };

    private final ProvidersCache mProviders;
    private final State mState;

    private Collection<RootInfo> mResult;
    private volatile Collection<RootInfo> mAllRoots;

    public RootsLoader(Context context, ProvidersCache providers, State state) {
        super(context);
        mProviders = providers;
        mState = state;

        LocalBroadcastManager.getInstance(context).registerReceiver(
                mReceiver, new IntentFilter(ProvidersAccess.BROADCAST_ACTION));
    }

    @Override
    public final Collection<RootInfo> loadInBackground() {
        final Collection<RootInfo> roots = mProviders.getMatchingRootsBlocking(mState);
        mAllRoots = new ArrayList<>(roots);
        if (mState.action == State.ACTION_BROWSE) {
            roots.removeIf(this::isHiddenAppStorage);
        }
        return roots;
    }

    /** The loaded roots, including the app storages left out of the result. */
    public Collection<RootInfo> getAllRoots() {
        return mAllRoots;
    }

    private boolean isHiddenAppStorage(RootInfo root) {
        if (!root.isAppStorage()) {
            return false;
        }
        switch (LocalPreferences.getAppStorageMode(getContext(), root)) {
            case LocalPreferences.APP_STORAGE_SHOW:
                return false;
            case LocalPreferences.APP_STORAGE_HIDE:
                return true;
            default:
                return mirrorsAndroidData(root);
        }
    }

    /** Whether the root lists the same files as the app's folder under Android/data. */
    private boolean mirrorsAndroidData(RootInfo root) {
        final String dataDocumentId = Providers.ROOT_ID_DEVICE + ":Android/data/"
                + mProviders.getPackageName(root.userId, root.authority) + "/files";
        final Uri dataUri = DocumentsContract.setManageMode(
                DocumentsContract.buildChildDocumentsUri(
                        Providers.AUTHORITY_STORAGE, dataDocumentId));
        try {
            final Set<String> dataNames = getChildNames(root.userId, dataUri);
            return dataNames != null && dataNames.equals(getChildNames(root.userId,
                    DocumentsContract.buildChildDocumentsUri(root.authority, root.documentId)));
        } catch (Exception e) {
            Log.w(TAG, "Failed to compare " + root.authority + " with Android/data", e);
            return false;
        }
    }

    private Set<String> getChildNames(UserId userId, Uri uri) throws RemoteException {
        try (ContentProviderClient client = DocumentsApplication.acquireUnstableProviderOrThrow(
                        userId.getContentResolver(getContext()), uri.getAuthority());
                Cursor cursor = client.query(uri, null, null, null, null)) {
            if (cursor == null) {
                return null;
            }
            final Set<String> names = new HashSet<>();
            while (cursor.moveToNext()) {
                names.add(getCursorString(cursor, Document.COLUMN_DISPLAY_NAME));
            }
            return names;
        }
    }

    @Override
    public void deliverResult(Collection<RootInfo> result) {
        if (isReset()) {
            return;
        }

        mResult = result;

        if (isStarted()) {
            super.deliverResult(result);
        }
    }

    @Override
    protected void onStartLoading() {
        if (mResult != null) {
            deliverResult(mResult);
        }
        if (takeContentChanged() || mResult == null) {
            forceLoad();
        }
    }

    @Override
    protected void onStopLoading() {
        cancelLoad();
    }

    @Override
    protected void onReset() {
        super.onReset();

        // Ensure the loader is stopped
        onStopLoading();

        mResult = null;

        LocalBroadcastManager.getInstance(getContext()).unregisterReceiver(mReceiver);
    }
}
