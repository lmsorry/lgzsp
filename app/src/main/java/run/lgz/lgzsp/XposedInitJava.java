package run.lgz.lgzsp;

import android.content.Context;
import android.util.Log;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

public class XposedInitJava implements IXposedHookLoadPackage {
    private static final String TAG = "LSP-WiFi-IP";

    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) throws Throwable {
        XposedBridge.log(TAG + ": [Java] handleLoadPackage开始: " + lpparam.packageName);
        Log.d(TAG, "[Java] handleLoadPackage开始: " + lpparam.packageName);

        if (!"com.android.systemui".equals(lpparam.packageName)) {
            XposedBridge.log(TAG + ": [Java] 跳过非SystemUI包: " + lpparam.packageName);
            return;
        }

        XposedBridge.log(TAG + ": [Java] 开始Hook SystemUI");
        XposedBridge.log(TAG + ": [Java] ClassLoader: " + lpparam.classLoader);

        // 测试：Hook View构造函数
        try {
            XposedBridge.log(TAG + ": [Java] 尝试Hook View构造函数...");
            XposedHelpers.findAndHookConstructor(
                "android.view.View",
                lpparam.classLoader,
                Context.class,
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        XposedBridge.log(TAG + ": [Java] View构造函数被调用");
                    }
                }
            );
            XposedBridge.log(TAG + ": [Java] ✓ Hook View构造函数成功");
        } catch (Throwable e) {
            XposedBridge.log(TAG + ": [Java] ✗ Hook View构造函数失败: " + e.getMessage());
        }
    }
}
