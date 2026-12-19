package com.android.documentsui;

public final class DocumentsStatsLog {
    public static final int DOCS_UI_DRAG_AND_DROP_REPORTED = 1;
    public static final int DOCS_UI_FILE_OP_CANCELED = 2;
    public static final int DOCS_UI_FILE_OP_COPY_MOVE_MODE_REPORTED = 3;
    public static final int DOCS_UI_FILE_OP_FAILURE = 4;
    public static final int DOCS_UI_INVALID_SCOPED_ACCESS_REQUEST = 5;
    public static final int DOCS_UI_LAUNCH_REPORTED = 6;
    public static final int DOCS_UI_PICKER_LAUNCHED_FROM_REPORTED = 7;
    public static final int DOCS_UI_PICK_RESULT_REPORTED = 8;
    public static final int DOCS_UI_PROVIDER_FILE_OP = 9;
    public static final int DOCS_UI_ROOT_VISITED = 10;
    public static final int DOCS_UI_SEARCH_MODE_REPORTED = 11;
    public static final int DOCS_UI_SEARCH_TYPE_REPORTED = 12;
    public static final int DOCS_UI_STARTUP_MS = 13;
    public static final int DOCS_UI_USER_ACTION_REPORTED = 14;

    public static void write(int atom, Object... values) {}
}
