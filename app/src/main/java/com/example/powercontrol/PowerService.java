package com.example.powercontrol;

import android.accessibilityservice.AccessibilityService;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import java.util.Arrays;
import java.util.List;

public class PowerService extends AccessibilityService {

    public static final int ACTION_NONE = 0;
    public static final int ACTION_POWER_OFF = 1;
    public static final int ACTION_RESTART = 2;

    private static final List<String> POWER_OFF_LABELS = Arrays.asList(
            "power off", "shut down", "matikan", "daya mati");
    private static final List<String> RESTART_LABELS = Arrays.asList(
            "restart", "reboot", "mulai ulang", "nyalakan ulang");

    private static final long TIMEOUT_MS = 8000;

    static PowerService instance;
    private static int pending = ACTION_NONE;
    private static long deadline = 0;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private long lastClick = 0;

    /** Dipanggil dari MainActivity. Return false jika service belum aktif. */
    static boolean request(int action) {
        if (instance == null) return false;
        pending = action;
        deadline = System.currentTimeMillis() + TIMEOUT_MS;
        instance.lastClick = 0;
        return instance.performGlobalAction(GLOBAL_ACTION_POWER_DIALOG);
    }

    @Override
    protected void onServiceConnected() {
        instance = this;
    }

    @Override
    public boolean onUnbind(android.content.Intent intent) {
        instance = null;
        return super.onUnbind(intent);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (pending == ACTION_NONE) return;
        if (System.currentTimeMillis() > deadline) {
            pending = ACTION_NONE;
            return;
        }
        // Hindari klik beruntun terlalu cepat
        if (System.currentTimeMillis() - lastClick < 700) return;

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;
        List<String> labels = pending == ACTION_POWER_OFF ? POWER_OFF_LABELS : RESTART_LABELS;
        AccessibilityNodeInfo target = find(root, labels);
        if (target != null) {
            AccessibilityNodeInfo node = target;
            while (node != null && !node.isClickable()) node = node.getParent();
            if (node != null && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                lastClick = System.currentTimeMillis();
            }
        }
    }

    private AccessibilityNodeInfo find(AccessibilityNodeInfo node, List<String> labels) {
        if (node == null) return null;
        CharSequence text = node.getText();
        CharSequence desc = node.getContentDescription();
        if (matches(text, labels) || matches(desc, labels)) return node;
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo r = find(node.getChild(i), labels);
            if (r != null) return r;
        }
        return null;
    }

    private boolean matches(CharSequence cs, List<String> labels) {
        if (cs == null) return false;
        String s = cs.toString().trim().toLowerCase();
        for (String l : labels) {
            if (s.equals(l)) return true;
        }
        return false;
    }

    @Override
    public void onInterrupt() { }
}
