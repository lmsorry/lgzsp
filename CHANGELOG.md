# WiFi IP 显示模块 - 更新日志

## v2.0 - 增强兼容性和调试功能

### 改进内容

#### 1. 增强的Hook策略
- ✅ Hook多种可能的WiFi View类（支持不同ROM）
- ✅ Hook `ViewGroup.addView` 捕获所有WiFi相关View
- ✅ Hook `View.onDraw` 作为备选方案
- ✅ 不区分大小写匹配WiFi相关类名

#### 2. 详细的调试日志
- ✅ 每个关键步骤都有详细日志输出
- ✅ 使用 `[tag]` 前缀便于过滤和查看
- ✅ 记录异常类型和详细信息
- ✅ 记录View类名和布局类型

#### 3. 改进的错误处理
- ✅ 更好的异常捕获和日志记录
- ✅ 防止重复添加TextView
- ✅ 处理各种布局类型（LinearLayout、FrameLayout等）

#### 4. 调试工具
- ✅ 新增 `TROUBLESHOOTING.md` 完整调试指南
- ✅ 新增 `rebuild.sh` 快速编译部署脚本
- ✅ 更新MainActivity提供更好的使用说明

### 日志标记说明

所有日志都使用以下前缀便于追踪：
- `[addIP]` - 添加IP TextView相关
- `[getIP]` - 获取WiFi IP相关
- `[update]` - IP更新循环相关
- `[addView]` - ViewGroup.addView拦截相关
- `[onDraw]` - View.onDraw拦截相关

### 使用方法

#### 方法1：使用脚本（推荐）
```bash
cd /home/lgz/AndroidStudioProjects/lgzsp
./rebuild.sh
```

#### 方法2：手动编译
```bash
cd /home/lgz/AndroidStudioProjects/lgzsp
./gradlew clean
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell pkill -f com.android.systemui
```

### 查看日志

```bash
# 清空日志
adb logcat -c

# 查看模块日志
adb logcat | grep 'WiFi-IP'

# 如果需要更详细的日志
adb logcat | grep -E '(WiFi-IP|SystemUI)'
```

### 预期效果

如果一切正常，状态栏WiFi图标后面会显示IP最后一段：

```
📶 .188
```

其中 `.188` 表示WiFi IP的最后一段（例如 192.168.1.188）

### 故障排查

如果模块没有生效，请按照以下步骤排查：

1. **检查设备连接**
   ```bash
   adb devices
   # 确保状态是 "device" 而不是 "offline"
   ```

2. **检查模块激活**
   - 打开LSPosed应用
   - 确认已勾选"系统界面"模块

3. **查看完整日志**
   ```bash
   adb logcat | grep 'WiFi-IP'
   ```
   - 如果没有任何日志：模块未加载
   - 如果只有Hook日志：WiFi未连接
   - 如果有 `[addIP]` 日志：查看具体错误信息

4. **详细调试**
   - 查看 `TROUBLESHOOTING.md` 文件
   - 按照步骤逐一排查

### 兼容性

已测试和尝试支持：
- ✅ AOSP SystemUI
- ✅ OnePlus/Oppo (OplusSystemUI)
- ✅ 其他基于Android的定制ROM

如果您的ROM仍然不支持，请提供：
1. 手机型号和Android版本
2. ROM名称和版本
3. 完整的 `adb logcat | grep 'WiFi-IP'` 输出

### 注意事项

1. 需要Root权限
2. 需要LSPosed框架
3. 需要勾选"系统界面"模块
4. 需要连接WiFi才会显示IP
5. 可能需要重启手机或SystemUI

### 下一步计划

- [ ] 支持更多SystemUI版本
- [ ] 自定义IP显示格式
- [ ] 支持在其他位置显示（如下拉通知栏）
- [ ] 颜色和字体大小设置
