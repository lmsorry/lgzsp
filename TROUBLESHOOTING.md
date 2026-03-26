# WiFi IP 显示模块 - 调试指南

## 问题：没有显示IP地址

### 第一步：检查设备连接

```bash
adb devices
```

确保设备状态是 `device` 而不是 `offline` 或 `unauthorized`。

如果是 `offline`：
```bash
adb kill-server
adb start-server
adb connect <device_ip>:5555
```

如果是 `unauthorized`：
- 在手机上授权USB调试

### 第二步：重新编译和安装

```bash
cd /home/lgz/AndroidStudioProjects/lgzsp
./gradlew clean
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### 第三步：在LSPosed中激活模块

1. 打开LSPosed应用
2. 找到"WiFi IP显示"模块
3. 勾选"系统界面" (System UI)
4. 重启SystemUI：
   ```bash
   adb shell pkill -f com.android.systemui
   ```
   或者重启手机

### 第四步：查看日志

```bash
adb logcat -c  # 清空日志
adb logcat | grep 'WiFi-IP'
```

### 预期的日志输出

如果一切正常，你应该看到类似这样的日志：

```
WiFi-IP: ========== 开始Hook SystemUI ==========
WiFi-IP: ClassLoader: dalvik.system.PathClassLoader@...
WiFi-IP: ✓ Hook ViewGroup.addView 成功
WiFi-IP: ✓ Hook View.onDraw 成功
WiFi-IP: ========== Hook完成 ==========
WiFi-IP: [addView] 发现WiFi View: com.android.systemui.statusbar.StatusBarWifiView
WiFi-IP: [getIP] WiFiInfo: true
WiFi-IP: [getIP] IP地址(int): 16777343
WiFi-IP: [getIP] 完整IP: 192.168.1.1
WiFi-IP: [getIP] 最后一段: 1
WiFi-IP: [addIP] WiFi IP最后一段: 1
WiFi-IP: [addIP] 准备添加IP TextView到 StatusBarWifiView
WiFi-IP: [addIP] 父View: com.android.systemui.statusbar.phone.PhoneStatusBarView
WiFi-IP: [addIP] 父View类型: PhoneStatusBarView
WiFi-IP: [addIP] ✓ IP TextView已添加到PhoneStatusBarView
WiFi-IP: [addIP] ✓ 已标记为已添加
WiFi-IP: [update] 启动IP更新循环
WiFi-IP: [update] IP更新循环已启动
```

### 常见问题诊断

#### 问题1：日志只有 "开始Hook SystemUI" 和 "Hook完成"

**原因：** WiFi View类不存在或没有被加载

**解决：**
1. 确认WiFi已连接
2. 查看是否有WiFi相关的View被创建
3. 可能需要Hook其他类

#### 问题2：日志显示 "[getIP] WiFiInfo: null"

**原因：** WiFi未连接或获取失败

**解决：**
1. 确认手机已连接WiFi
2. 检查权限：是否在Manifest中声明了 `ACCESS_WIFI_STATE`
3. 重启WiFi连接

#### 问题3：日志显示 "[addIP] 父View不是ViewGroup，无法添加"

**原因：** WiFi View的父容器无法添加子View

**解决：**
1. 可能需要尝试在其他布局中添加
2. 可能需要修改添加策略

#### 问题4：日志显示 "[addIP] 已经添加过，跳过"

**原因：** TextView已经被添加过

**解决：**
1. 这是正常的，说明已经添加成功
2. 如果仍然没有显示，检查TextView是否被其他View遮挡
3. 检查TextView的位置和样式

#### 问题5：没有看到任何 "WiFi-IP" 日志

**原因：** 模块没有被加载

**解决：**
1. 检查LSPosed中是否勾选了模块
2. 重启手机
3. 检查模块是否正确安装

### 手动测试步骤

1. **检查WiFi连接状态**
   ```bash
   adb shell dumpsys wifi | grep "IP address"
   ```

2. **查看SystemUI进程状态**
   ```bash
   adb shell ps | grep systemui
   ```

3. **查看加载的类**
   ```bash
   adb shell dumpsys activity top | grep -i wifi
   ```

4. **强制重启SystemUI**
   ```bash
   adb shell pkill -f com.android.systemui
   # SystemUI会自动重启
   ```

### 高级调试

如果以上方法都无法解决，可以使用Xposed检查工具：

```bash
# 查看所有加载的包
adb shell pm list packages

# 查看SystemUI的详细信息
adb shell dumpsys package com.android.systemui | grep "requested permissions"

# 查看LSPosed日志
adb shell logcat -b main | grep -E "(LSPosed|Xposed)"
```

### 其他建议

1. **尝试不同的ROM**：某些定制ROM可能有不同的SystemUI实现
2. **检查Android版本**：不同Android版本的SystemUI可能有差异
3. **联系开发者**：如果问题仍然存在，请提供完整的日志给开发者

## 如果还是不行...

请提供以下信息：

1. 完整的 `adb logcat | grep 'WiFi-IP'` 输出
2. 手机型号和Android版本
3. ROM名称和版本
4. LSPosed版本
5. 模块版本号
