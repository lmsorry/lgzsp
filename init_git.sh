#!/bin/bash
cd /home/lgz/AndroidStudioProjects/lgzsp

# 初始化 Git 仓库
git init

# 添加所有文件
git add -A

# 提交
git commit -m "feat: WiFi IP显示模块 - 状态栏WiFi图标旁显示IP最后一段

- Hook OplusModernStatusBarWifiView 等WiFi View构造函数
- 通过 WindowManagerGlobal 扫描视图树作为fallback
- findSafeParent() 绕开 StatusIconContainer 避免 ClassCastException
- 每5秒自动更新IP地址"
