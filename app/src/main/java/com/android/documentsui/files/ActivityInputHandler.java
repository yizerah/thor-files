// Modified from the AOSP original for Thor Files.
/*
 * Copyright (C) 2016 The Android Open Source Project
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

package com.android.documentsui.files;

import android.view.KeyEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Used by {@link FilesActivity} to manage global keyboard shortcuts tied to file actions
 */
final class ActivityInputHandler {

    private final Runnable mDeleteHandler;

    private final Runnable mSplitToggle;
    private final Consumer<Boolean> mSideFocuser;
    private final Set<Integer> mHeldShoulders = new HashSet<>();
    private boolean mBothHeld;

    ActivityInputHandler(Runnable deleteHandler, Runnable splitToggle,
            Consumer<Boolean> sideFocuser) {
        mDeleteHandler = deleteHandler;
        mSplitToggle = splitToggle;
        mSideFocuser = sideFocuser;
    }

    boolean onKeyDown(int keyCode, KeyEvent event) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_BUTTON_L1:
            case KeyEvent.KEYCODE_BUTTON_R1:
                if (event.getRepeatCount() == 0) {
                    mHeldShoulders.add(keyCode);
                    if (mHeldShoulders.size() == 2) {
                        mBothHeld = true;
                        mSplitToggle.run();
                    }
                }
                return true;
            case KeyEvent.KEYCODE_BUTTON_X:
                if (event.getRepeatCount() == 0) {
                    mDeleteHandler.run();
                }
                return true;
            case KeyEvent.KEYCODE_FORWARD_DEL:
                mDeleteHandler.run();
                return true;
            case KeyEvent.KEYCODE_DEL:
                if (event.isAltPressed()) {
                    mDeleteHandler.run();
                    return true;
                }
                return false;
            default:
                return false;
        }
    }

    /** L1 or R1 alone picks a half of a split window; both pressed together split or close it. */
    boolean onKeyUp(int keyCode, KeyEvent event) {
        if (!mHeldShoulders.remove(keyCode)) {
            return false;
        }
        if (!mBothHeld && !event.isCanceled()) {
            mSideFocuser.accept(keyCode == KeyEvent.KEYCODE_BUTTON_R1);
        }
        if (mHeldShoulders.isEmpty()) {
            mBothHeld = false;
        }
        return true;
    }
}
