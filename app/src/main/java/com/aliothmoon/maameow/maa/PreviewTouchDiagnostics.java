package com.aliothmoon.maameow.maa;

import android.os.SystemClock;
import android.util.Log;

import com.aliothmoon.maameow.BuildConfig;
import com.aliothmoon.maameow.remote.PreviewTouchLogEntry;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/** Debug-only tracing for manual touches in the virtual display preview. */
public final class PreviewTouchDiagnostics {

    private static final String TAG = "MeowTouch";
    private static final int MAX_ENTRIES = 160;
    private static final ArrayDeque<PreviewTouchLogEntry> recentLogs = new ArrayDeque<>();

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
        synchronized (recentLogs) {
            long order = SystemClock.elapsedRealtimeNanos();
            PreviewTouchLogEntry last = recentLogs.peekLast();
            if (last != null) {
                order = Math.max(order, last.getOrderNanos() + 1);
            }
            if (recentLogs.size() == MAX_ENTRIES) {
                recentLogs.removeFirst();
            }
            recentLogs.addLast(new PreviewTouchLogEntry(order, System.currentTimeMillis(), message));
        }
        Log.i(TAG, message);
    }

    public static List<PreviewTouchLogEntry> snapshot() {
        synchronized (recentLogs) {
            return new ArrayList<>(recentLogs);
        }
    }
}
