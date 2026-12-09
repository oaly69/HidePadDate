package com.custom.hidedate;

import android.view.View;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {

    private static final String TARGET_PACKAGE = "com.android.systemui";
    private static final int TARGET_VIEW_ID = 0x7f0b05d3;
    private static final String LOG_PREFIX = "[HidePadDate] ";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!TARGET_PACKAGE.equals(lpparam.packageName)) {
            return;
        }

        XposedBridge.log(LOG_PREFIX + "Loaded in " + lpparam.packageName);

        try {
            XposedHelpers.findAndHookMethod(
                    View.class,
                    "onAttachedToWindow",
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            View v = (View) param.thisObject;
                            if (v.getId() == TARGET_VIEW_ID && v.getVisibility() != View.GONE) {
                                v.setVisibility(View.GONE);
                                XposedBridge.log(LOG_PREFIX + "Hid target view in onAttachedToWindow (id=0x"
                                        + Integer.toHexString(TARGET_VIEW_ID) + ")");
                            }
                        }
                    }
            );

            XposedHelpers.findAndHookMethod(
                    View.class,
                    "setVisibility",
                    int.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            View v = (View) param.thisObject;
                            if (v.getId() == TARGET_VIEW_ID) {
                                int requestedVisibility = (int) param.args[0];
                                if (requestedVisibility != View.GONE) {
                                    param.args[0] = View.GONE;
                                    XposedBridge.log(LOG_PREFIX + "Forced View.GONE in setVisibility (was="
                                            + requestedVisibility + ", id=0x"
                                            + Integer.toHexString(TARGET_VIEW_ID) + ")");
                                }
                            }
                        }
                    }
            );
        } catch (Throwable t) {
            XposedBridge.log(LOG_PREFIX + "Failed to hook View methods: " + t);
        }
    }
}
