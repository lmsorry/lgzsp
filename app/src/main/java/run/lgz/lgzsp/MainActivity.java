package run.lgz.lgzsp;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class MainActivity extends Activity {

    private Button btnInstructions;
    private Button btnLogs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView tvTitle = findViewById(R.id.tv_title);
        TextView tvStatus = findViewById(R.id.tv_status);
        btnInstructions = findViewById(R.id.btn_check);
        btnLogs = findViewById(R.id.btn_logs);

        // 显示模块信息
        tvStatus.setText("📶 WiFi IP 显示模块\n\n" +
            "当前功能：\n" +
            "• 在状态栏WiFi图标后面显示IP地址最后一段\n" +
            "• 实时监听WiFi IP变化\n" +
            "• 支持多种SystemUI版本\n\n" +
            "效果示例：\n" +
            "WiFi图标显示: 📶 .188\n" +
            "其中188是WiFi IP的最后一段");

        btnInstructions.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showInstructions();
            }
        });

        btnLogs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLogInfo();
            }
        });
    }

    private void showInstructions() {
        String instructions = "=== 使用说明 ===\n\n" +
            "功能：\n" +
            "在状态栏WiFi信号图标后面显示当前WiFi IP地址的最后一段\n\n" +
            "使用步骤：\n" +
            "1. 确保手机已连接WiFi\n" +
            "2. 打开LSPosed应用\n" +
            "3. 找到\"WiFi IP显示\"模块\n" +
            "4. 勾选\"系统界面\" (System UI)\n" +
            "5. 重启手机或重启SystemUI\n\n" +
            "重启SystemUI方法：\n" +
            "• 方法1: 重启手机\n" +
            "• 方法2: adb shell pkill -f com.android.systemui\n\n" +
            "预期效果：\n" +
            "查看状态栏，在WiFi信号图标后面应该能看到IP最后一段\n" +
            "例如: 📶 .188\n\n" +
            "注意：\n" +
            "• 需要Root权限\n" +
            "• 需要LSPosed框架\n" +
            "• 只显示WiFi连接时的IP";

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("使用说明");
        builder.setMessage(instructions);
        builder.setPositiveButton("我知道了", null);
        builder.show();
    }

    private void showLogInfo() {
        String logInfo = "=== 查看调试日志 ===\n\n" +
            "设备连接检查：\n" +
            "1. 执行命令：\n" +
            "   adb devices\n\n" +
            "2. 确保状态显示为 'device' 而非 'offline'\n\n" +
            "3. 如果是offline：\n" +
            "   adb kill-server\n" +
            "   adb start-server\n" +
            "   adb connect <device_ip>:5555\n\n" +
            "查看日志：\n" +
            "1. 清空日志：\n" +
            "   adb logcat -c\n\n" +
            "2. 查看日志：\n" +
            "   adb logcat | grep 'WiFi-IP'\n\n" +
            "关键日志标记：\n" +
            "========================================\n" +
            "[addIP] 发现WiFi View\n" +
            "[getIP] 完整IP: 192.168.1.188\n" +
            "[addIP] WiFi IP最后一段: 188\n" +
            "[addIP] ✓ IP TextView已添加\n" +
            "========================================\n\n" +
            "如果没有任何日志：\n" +
            "→ 模块未加载，检查LSPosed勾选状态\n\n" +
            "如果只有Hook日志没有WiFi日志：\n" +
            "→ WiFi未连接或View未找到\n\n" +
            "完整调试指南请查看项目目录下的\n" +
            "TROUBLESHOOTING.md文件";

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("查看日志");
        builder.setMessage(logInfo);
        builder.setPositiveButton("确定", null);
        builder.show();
    }
}
