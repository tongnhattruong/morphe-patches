package com.waze.gw;

import android.content.Context;
import java.io.File;

/**
 * Protects Waze map/route cache files from being deleted when offline.
 */
public final class WazeCacheProtector {

    private WazeCacheProtector() {
    }

    public static void protectOnStart(final Context context) {
        if (context == null) return;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    applyProtection(context);
                } catch (Throwable ignored) {
                }
            }
        }, "waze-cache-protector").start();
    }

    private static void applyProtection(Context context) {
        File[] roots = new File[] {
            context.getFilesDir(),
            context.getCacheDir(),
            context.getExternalFilesDir(null),
            context.getExternalCacheDir()
        };
        for (File root : roots) {
            if (root == null || !root.exists()) continue;
            File[] children = root.listFiles();
            if (children == null) continue;
            for (File child : children) {
                String name = child.getName().toLowerCase();
                if (name.contains("map") || name.contains("tile") || name.contains("cache") || name.contains("route")) {
                    setTreeReadOnly(child);
                }
            }
        }
    }

    private static void setTreeReadOnly(File file) {
        if (file == null || !file.exists()) return;
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File f : files) {
                    setTreeReadOnly(f);
                }
            }
        } else {
            file.setReadOnly();
        }
    }
}
