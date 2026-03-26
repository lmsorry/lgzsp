package run.lgz.lgzsp

import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam

class XposedInitSimple : IXposedHookLoadPackage {
    companion object {
        private const val TAG = "LSP-WiFi-IP"
    }

    override fun handleLoadPackage(lpparam: LoadPackageParam) {
        if (lpparam.packageName != "com.android.systemui") {
            return
        }
        XposedBridge.log("$TAG: ========== 模块已加载，当前为空操作(调试用) ==========")
    }
}
