package run.lgz.lgzsp;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ViewSelectorActivity extends Activity {

    private static final String PREFS_NAME = "xposed_prefs";
    private static final String KEY_VIEW_CLASSES = "view_classes";
    private static final String KEY_SELECTED_VIEWS = "selected_views";

    private LinearLayout checkboxContainer;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_selector);

        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        checkboxContainer = findViewById(R.id.checkbox_container);
        
        Button btnRefresh = findViewById(R.id.btn_refresh);
        Button btnSave = findViewById(R.id.btn_save);
        TextView tvInfo = findViewById(R.id.tv_info);
        
        // 加载View类名列表
        loadViewClasses();
        
        btnRefresh.setOnClickListener(v -> loadViewClasses());
        
        btnSave.setOnClickListener(v -> saveSelection());
        
        tvInfo.setText("勾选要在其上绘制\"123\"的View类名\n\n提示：\n" +
                "• 这些View类名由Xposed模块在system进程中收集\n" +
                "• 收集的View类名保存在共享配置中\n" +
                "• 每次刷新状态栏后点击\"刷新\"按钮");
    }

    private void loadViewClasses() {
        checkboxContainer.removeAllViews();

        // 从SharedPreferences读取收集到的View类名
        Set<String> viewClasses = prefs.getStringSet(KEY_VIEW_CLASSES, new HashSet<>());
        
        // 获取用户已选择的类名
        Set<String> selectedViews = getSelectedViews();

        if (viewClasses.isEmpty()) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("暂无View类名数据\n\n请确保：\n1. 模块已在LSPosed中激活\n2. 勾选了system应用\n3. 已重启手机\n4. 下拉状态栏几次\n5. 点击\"刷新\"按钮");
            tvEmpty.setPadding(32, 32, 32, 32);
            checkboxContainer.addView(tvEmpty);
            return;
        }

        // 创建复选框
        List<String> sortedList = new ArrayList<>(viewClasses);
        java.util.Collections.sort(sortedList);

        for (String className : sortedList) {
            CheckBox checkBox = new CheckBox(this);
            checkBox.setText(className);
            checkBox.setTextSize(12);
            checkBox.setPadding(16, 8, 16, 8);
            
            // 检查是否已被选择
            boolean isSelected = selectedViews.stream().anyMatch(selected -> 
                    className.toLowerCase().contains(selected.toLowerCase()));
            checkBox.setChecked(isSelected);
            
            checkboxContainer.addView(checkBox);
        }

        Toast.makeText(this, "加载了 " + viewClasses.size() + " 个View类名", Toast.LENGTH_SHORT).show();
    }

    private void saveSelection() {
        Set<String> selectedViews = new HashSet<>();
        
        for (int i = 0; i < checkboxContainer.getChildCount(); i++) {
            View child = checkboxContainer.getChildAt(i);
            if (child instanceof CheckBox) {
                CheckBox checkBox = (CheckBox) child;
                if (checkBox.isChecked()) {
                    // 获取类名中包含的关键词
                    String className = checkBox.getText().toString();
                    // 提取关键词（通常类名包含Wifi或Signal等）
                    if (className.contains("Wifi")) {
                        selectedViews.add("Wifi");
                    } else if (className.contains("Wlan")) {
                        selectedViews.add("Wlan");
                    } else if (className.contains("Signal")) {
                        selectedViews.add("Signal");
                    } else {
                        // 其他情况，使用完整类名的一部分
                        String[] parts = className.split("\\.");
                        if (parts.length > 0) {
                            selectedViews.add(parts[parts.length - 1]);
                        }
                    }
                }
            }
        }

        // 保存选择
        prefs.edit().putString(KEY_SELECTED_VIEWS, String.join(",", selectedViews)).apply();
        
        Toast.makeText(this, "保存成功！已选择 " + selectedViews.size() + " 个关键词", Toast.LENGTH_SHORT).show();
    }

    private Set<String> getSelectedViews() {
        String selectedJson = prefs.getString(KEY_SELECTED_VIEWS, "");
        Set<String> selectedViews = new HashSet<>();
        if (selectedJson != null && !selectedJson.isEmpty()) {
            for (String item : selectedJson.split(",")) {
                selectedViews.add(item.trim());
            }
        }
        return selectedViews;
    }
}
