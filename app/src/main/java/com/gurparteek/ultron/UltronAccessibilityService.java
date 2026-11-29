package com.gurparteek.ultron;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

/**
 * This service is deliberately narrow: it offers global navigation only after
 * the user has enabled it in Android Settings and confirmed a request in Ultron.
 */
public class UltronAccessibilityService extends AccessibilityService {
    private static UltronAccessibilityService instance;

    @Override public void onServiceConnected() { instance = this; }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) { /* No content is collected. */ }
    @Override public void onInterrupt() { }
    @Override public void onDestroy() { instance = null; super.onDestroy(); }

    public static boolean performConfirmed(String action) {
        if (instance == null) return false;
        int globalAction;
        switch (action) {
            case "home": globalAction = GLOBAL_ACTION_HOME; break;
            case "back": globalAction = GLOBAL_ACTION_BACK; break;
            case "recents": globalAction = GLOBAL_ACTION_RECENTS; break;
            case "notifications": globalAction = GLOBAL_ACTION_NOTIFICATIONS; break;
            default: return false;
        }
        return instance.performGlobalAction(globalAction);
    }
}
