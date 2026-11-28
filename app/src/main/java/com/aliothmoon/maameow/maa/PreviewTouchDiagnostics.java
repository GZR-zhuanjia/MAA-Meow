package com.aliothmoon.maameow.maa;

import android.util.Log;

import com.aliothmoon.maameow.BuildConfig;

/** Debug-only tracing for manual touches in the virtual display preview. */
public final class PreviewTouchDiagnostics {

    private static final String TAG = "MeowTouch";

    private PreviewTouchDiagnostics() {
    }

    public static boolean isEnabled(boolean debugMode) {
        return BuildConfig.DEBUG && (debugMode || Log.isLoggable(TAG, Log.DEBUG));
    }

    /** VERBOSE also waits for the Android injection result on manual UP events. */
    public static boolean waitForUpResult() {
        return BuildConfig.DEBUG && Log.isLoggable(TAG, Log.VERBOSE);
    }

    public static void log(String message) {
        Log.i(TAG, message);
    }
}
