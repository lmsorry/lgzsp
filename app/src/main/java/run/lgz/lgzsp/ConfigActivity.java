package run.lgz.lgzsp;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class ConfigActivity extends Activity {

    private static final String PREFS_NAME = "xposed_prefs";
    private static final String KEY_SELECTED_VIEWS = "selected_views";

    private EditText etKeywords;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_config);

        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        etKeywords = findViewById(R.id.et_keywords);
        
        Button btnSave = findViewById(R.id.btn_save);
        Button btnReset = findViewById(R.id.btn_reset);
        TextView tvHelp = findViewById(R.id.tv_help);
        
        // 加载已保存的关键词
        loadKeywords();
        
        btnSave.setOnClickListener(v -> saveKeywords());
        
        btnReset.setOnClickListener(v -> resetKeywords());
        
        tvHelp.setText("说明：\n\n" +
                "1. 输入要匹配的View类名关键词，用逗号分隔\n" +
                "   例如：StatusBar, Wifi, Wlan, Signal\n\n" +
                "2. 模块会在类名包含这些关键词的View上绘制\"123\"\n\n" +
                "3. 查看所有View类名的方法：\n" +
                "   adb logcat | grep 'LSP-WiFi-IP: View class'\n\n" +
                "4. 从日志中找到WLAN图标对应的类名\n" +
                "   然后将该类名的关键部分填入上方文本框\n\n" +
                "5. 保存后下拉状态栏查看效果");
    }

    private void loadKeywords() {
        String keywordsJson = prefs.getString(KEY_SELECTED_VIEWS, "");
        if (keywordsJson != null && !keywordsJson.isEmpty()) {
            etKeywords.setText(keywordsJson);
        }
    }

    private void saveKeywords() {
        String keywords = etKeywords.getText().toString().trim();
        
        if (keywords.isEmpty()) {
            Toast.makeText(this, "请输入关键词", Toast.LENGTH_SHORT).show();
            return;
        }
        
        prefs.edit().putString(KEY_SELECTED_VIEWS, keywords).apply();
        Toast.makeText(this, "保存成功！请下拉状态栏查看效果", Toast.LENGTH_SHORT).show();
    }

    private void resetKeywords() {
        prefs.edit().remove(KEY_SELECTED_VIEWS).apply();
        etKeywords.setText("");
        Toast.makeText(this, "已重置为默认关键词", Toast.LENGTH_SHORT).show();
    }
}
