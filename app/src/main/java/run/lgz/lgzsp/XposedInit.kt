package run.lgz.lgzsp

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.net.wifi.WifiManager
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam

class XposedInit : IXposedHookLoadPackage {
    companion object {
        private const val TAG = "WiFi-IP"
        private const val TAG_KEY = 0x7f0a0002
        @Volatile
        private var wifiViewFound = false
    }

    override fun handleLoadPackage(lpparam: LoadPackageParam) {
        if (lpparam.packageName != "com.android.systemui") {
            return
        }

        XposedBridge.log("$TAG: ========== 模块加载 ==========")
        XposedBridge.log("$TAG: ClassLoader: ${lpparam.classLoader}")

        hookWifiViewConstructors(lpparam.classLoader)
        scheduleViewTreeScan()

        XposedBridge.log("$TAG: ========== Hook设置完成 ==========")
    }

    private fun hookWifiViewConstructors(classLoader: ClassLoader) {
        val wifiViewClasses = listOf(
            "com.oplus.systemui.statusbar.phone.signal.widget.OplusModernStatusBarWifiView",
            "com.oplus.systemui.statusbar.StatusBarWifiView",
            "com.android.systemui.statusbar.phone.StatusBarWifiView",
            "com.android.systemui.statusbar.StatusBarWifiView"
        )

        for (className in wifiViewClasses) {
            try {
                XposedHelpers.findAndHookConstructor(
                    className,
                    classLoader,
                    Context::class.java,
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            val view = param.thisObject as View
                            XposedBridge.log("$TAG: ✓ 构造函数命中(Context): $className")
                            view.post {
                                tryAddIPToView(view)
                            }
                        }
                    }
                )
                XposedBridge.log("$TAG: ✓ 注册构造函数hook(Context): $className")
            } catch (e: Throwable) {
                XposedBridge.log("$TAG: - 类不存在(构造函数-Ctx): $className")
            }

            try {
                XposedHelpers.findAndHookConstructor(
                    className,
                    classLoader,
                    Context::class.java,
                    android.util.AttributeSet::class.java,
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            val view = param.thisObject as View
                            XposedBridge.log("$TAG: ✓ 构造函数命中(Ctx,Attr): $className")
                            view.post {
                                tryAddIPToView(view)
                            }
                        }
                    }
                )
                XposedBridge.log("$TAG: ✓ 注册构造函数hook(Ctx,Attr): $className")
            } catch (_: Throwable) {}
        }
    }

    /**
     * 找到一个安全的插入位置。
     * StatusIconContainer 要求所有子 View 都实现 StatusIconDisplayable 接口，
     * 普通 TextView 插入其中会导致 ClassCastException 崩溃。
     * 所以要往上找到 StatusIconContainer 之外的容器再插入。
     */
    private fun findSafeParent(targetView: View): Pair<ViewGroup, Int>? {
        var view: View = targetView

        while (true) {
            val parent = view.parent as? ViewGroup ?: return null

            // 如果父容器是 StatusIconContainer，继续往上找
            val parentClassName = parent.javaClass.name
            if (parentClassName.contains("StatusIconContainer")) {
                XposedBridge.log("$TAG: [addIP] 父View是StatusIconContainer，继续往上查找安全位置")
                view = parent
                continue
            }

            // 找到了安全的容器，返回 (容器, 该容器中WiFi相关子View的index)
            val index = parent.indexOfChild(view)
            return Pair(parent, index)
        }
    }

    private fun tryAddIPToView(targetView: View) {
        if (targetView.getTag(TAG_KEY) != null) return

        val context = targetView.context
        val ipText = getWifiIPLastSegment(context)
        XposedBridge.log("$TAG: [addIP] 目标View: ${targetView.javaClass.name}, IP: $ipText")

        val ipTextView = TextView(context).apply {
            text = if (ipText.isNotEmpty()) ".$ipText" else ""
            textSize = 10f
            setTextColor(Color.WHITE)
            setPadding(2, 0, 0, 0)
            gravity = Gravity.CENTER_VERTICAL
            includeFontPadding = false
            setTypeface(Typeface.DEFAULT, Typeface.BOLD)
        }

        // 找到安全的父容器（绕开 StatusIconContainer）
        val (parent, index) = findSafeParent(targetView) ?: run {
            XposedBridge.log("$TAG: [addIP] 无法找到安全的父容器")
            targetView.postDelayed({ tryAddIPToView(targetView) }, 1000)
            return
        }

        XposedBridge.log("$TAG: [addIP] 安全父容器: ${parent.javaClass.name}, 插入位置: ${index + 1}")

        when (parent) {
            is LinearLayout -> {
                ipTextView.layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = Gravity.CENTER_VERTICAL
                }
            }
            else -> {
                ipTextView.layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
        }

        parent.addView(ipTextView, index + 1)
        targetView.setTag(TAG_KEY, true)
        wifiViewFound = true

        XposedBridge.log("$TAG: ✓ IP TextView已添加! parent=${parent.javaClass.simpleName}, index=${index + 1}")

        startIPUpdateLoop(context, ipTextView)
    }

    private fun scheduleViewTreeScan() {
        val handler = Handler(Looper.getMainLooper())

        handler.postDelayed({
            try {
                XposedBridge.log("$TAG: [扫描] 第一次扫描视图树...")
                scanWindowManagerViews()
            } catch (e: Throwable) {
                XposedBridge.log("$TAG: [扫描] 异常: ${e.message}")
            }
        }, 3000)

        handler.postDelayed({
            try {
                if (!wifiViewFound) {
                    XposedBridge.log("$TAG: [扫描] 第二次扫描视图树...")
                    scanWindowManagerViews()
                }
            } catch (_: Throwable) {}
        }, 8000)

        handler.postDelayed({
            try {
                if (!wifiViewFound) {
                    XposedBridge.log("$TAG: [扫描] 第三次扫描(下拉状态栏后)")
                    scanWindowManagerViews()
                }
            } catch (_: Throwable) {}
        }, 20000)
    }

    @Suppress("UNCHECKED_CAST")
    private fun scanWindowManagerViews() {
        try {
            val wmClass = Class.forName("android.view.WindowManagerGlobal")
            val instance = wmClass.getDeclaredMethod("getInstance").invoke(null)
            val views = wmClass.getDeclaredMethod("getViews").invoke(instance) as? List<View>

            if (views != null) {
                XposedBridge.log("$TAG: [扫描] WindowManager有${views.size}个View")
                for (view in views) {
                    if (view is ViewGroup) {
                        findWifiViewInTree(view)
                    }
                    if (wifiViewFound) break
                }
            }
        } catch (e: Throwable) {
            XposedBridge.log("$TAG: [扫描] WindowManager扫描失败: ${e.message}")
        }
    }

    private fun findWifiViewInTree(parent: ViewGroup) {
        for (i in 0 until parent.childCount) {
            if (wifiViewFound) return
            val child = parent.getChildAt(i)
            val className = child.javaClass.name.lowercase()

            if (className.contains("wifi") &&
                !className.contains("picker") &&
                !className.contains("dialog") &&
                !className.contains("config") &&
                !className.contains("scan") &&
                !className.contains("setup")
            ) {
                XposedBridge.log("$TAG: [扫描] 找到WiFi View: ${child.javaClass.name}")
                tryAddIPToView(child)
            }

            if (child is ViewGroup) {
                findWifiViewInTree(child)
            }
        }
    }

    private fun getWifiIPLastSegment(context: Context): String {
        return try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            val wifiInfo = wifiManager.connectionInfo
            if (wifiInfo != null) {
                val ipAddress = wifiInfo.ipAddress
                if (ipAddress != 0) {
                    val ip = String.format(
                        "%d.%d.%d.%d",
                        ipAddress and 0xFF,
                        ipAddress shr 8 and 0xFF,
                        ipAddress shr 16 and 0xFF,
                        ipAddress shr 24 and 0xFF
                    )
                    return ip.split(".").lastOrNull() ?: ""
                }
            }
            ""
        } catch (e: Throwable) {
            XposedBridge.log("$TAG: 获取WiFi IP失败: ${e.message}")
            ""
        }
    }

    private fun startIPUpdateLoop(context: Context, ipTextView: TextView) {
        val handler = Handler(Looper.getMainLooper())
        val updateTask = object : Runnable {
            override fun run() {
                try {
                    val ipText = getWifiIPLastSegment(context)
                    val newText = if (ipText.isNotEmpty()) ".$ipText" else ""
                    if (newText != ipTextView.text.toString()) {
                        ipTextView.text = newText
                    }
                } catch (_: Throwable) {}
                handler.postDelayed(this, 5000)
            }
        }
        handler.postDelayed(updateTask, 1000)
    }
}
