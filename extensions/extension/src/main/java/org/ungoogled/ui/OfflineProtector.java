package org.ungoogled.ui;

import android.content.Context;
import android.content.SharedPreferences;
import java.io.File;

/**
 * Protects downloaded offline map files from being deleted by Google Maps
 * when offline or when microG account verification fails.
 */
public final class OfflineProtector {

    private static final String PREFS = "offline_protector_prefs";
    private static final String KEY_LAST_DB = "last_offline_db";
    private static volatile boolean allowWrite = false;

    private OfflineProtector() {
    }

    public static String resolveOfflineDb(String path) {
        Context c = Shapes.appContext();
        if (c == null) return path;
        SharedPreferences prefs = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (path != null && !path.isEmpty()) {
            prefs.edit().putString(KEY_LAST_DB, path).apply();
            return path;
        }
        return prefs.getString(KEY_LAST_DB, null);
    }

    public static void setAllowWrite(boolean allow) {
        allowWrite = allow;
    }

    public static boolean isAllowWrite() {
        return allowWrite;
    }

    /**
     * Temporarily unlocks write access for downloading/updating offline maps,
     * then automatically re-locks to read-only after 5 minutes.
     */
    public static void temporarilyUnlockForUpdate(final Context context) {
        if (context == null) return;
        allowWrite = true;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    applyProtection(context, false);
                    Thread.sleep(5 * 60 * 1000L);
                } catch (InterruptedException ignored) {
                } finally {
                    allowWrite = false;
                    try {
                        applyProtection(context, true);
                    } catch (Throwable ignored) {
                    }
                }
            }
        }, "offline-map-temp-unlock").start();
    }

    /**
     * Scans standard Google Maps offline directories and sets existing map files
     * to read-only (unless allowWrite is enabled for downloading/updating).
     */
    public static void protectOnStart(final Context context) {
        if (context == null) return;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    applyProtection(context, !allowWrite);
                } catch (Throwable ignored) {
                }
            }
        }, "offline-map-protector").start();
    }

    public static void applyProtection(Context context, boolean readOnly) {
        if (context == null) return;
        File[] roots = new File[] {
            context.getFilesDir(),
            context.getExternalFilesDir(null),
            context.getDir("offline_hashes", Context.MODE_PRIVATE)
        };
        for (File root : roots) {
            if (root == null || !root.exists()) continue;
            File[] children = root.listFiles();
            if (children == null) continue;
            for (File child : children) {
                String name = child.getName().toLowerCase();
                if (name.contains("offline") || name.contains("gmm_offline") || name.contains("tile")) {
                    setTreeReadOnly(child, readOnly);
                }
            }
        }
    }

    private static void setTreeReadOnly(File file, boolean readOnly) {
        if (file == null || !file.exists()) return;
        if (file.isDirectory()) {
            // Keep directories writable so SQLite/Maps can open and list offline maps normally.
            file.setWritable(true, false);
            File[] files = file.listFiles();
            if (files != null) {
                for (File f : files) {
                    setTreeReadOnly(f, readOnly);
                }
            }
        } else {
            String name = file.getName().toLowerCase();
            if (name.endsWith(".db") || name.endsWith(".sqlite") || name.contains("journal") || name.endsWith("-wal") || name.endsWith("-shm") || name.endsWith(".lock")) {
                file.setWritable(true, false);
                return;
            }
            if (readOnly) {
                file.setReadOnly();
            } else {
                file.setWritable(true, false);
            }
        }
    }
}
