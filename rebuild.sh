#!/bin/bash

# WiFi IP 显示模块 - 快速编译部署脚本

echo "========================================="
echo "WiFi IP 显示模块 - 快速编译部署"
echo "========================================="

# 检查设备连接
echo "[1/5] 检查设备连接..."
ADB_DEVICES=$(adb devices | grep -w "device")
if [ -z "$ADB_DEVICES" ]; then
    echo "❌ 未检测到设备或设备处于offline状态"
    echo "请运行：adb devices 检查连接状态"
    exit 1
fi
echo "✓ 设备已连接"

# 清理构建
echo "[2/5] 清理旧构建..."
./gradlew clean
if [ $? -ne 0 ]; then
    echo "❌ 清理失败"
    exit 1
fi
echo "✓ 清理完成"

# 编译项目
echo "[3/5] 编译项目..."
./gradlew assembleDebug
if [ $? -ne 0 ]; then
    echo "❌ 编译失败"
    exit 1
fi
echo "✓ 编译完成"

# 安装APK
echo "[4/5] 安装APK..."
adb install -r app/build/outputs/apk/debug/app-debug.apk
if [ $? -ne 0 ]; then
    echo "❌ 安装失败"
    exit 1
fi
echo "✓ 安装完成"

# 重启SystemUI
echo "[5/5] 重启SystemUI..."
adb shell pkill -f com.android.systemui
echo "✓ SystemUI已重启"

echo "========================================="
echo "✓ 部署完成！"
echo "========================================="
echo ""
echo "下一步操作："
echo "1. 在LSPosed中勾选'系统界面'模块"
echo "2. 查看日志："
echo "   adb logcat | grep 'WiFi-IP'"
echo ""
echo "如果遇到问题，请查看 TROUBLESHOOTING.md"
echo "========================================="
