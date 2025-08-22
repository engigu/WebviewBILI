package com.webviewbili.tvapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {
    
    private EditText defaultUrlEditText;
    private Button clearCacheButton;
    private Button resetSettingsButton;
    private SharedPreferences preferences;
    
    private static final String PREF_URL = "default_url";
    private static final String DEFAULT_URL = "https://www.bilibili.com";
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        
        preferences = getSharedPreferences("WebViewBILI", Context.MODE_PRIVATE);
        
        initViews();
        loadSettings();
    }
    
    private void initViews() {
        defaultUrlEditText = findViewById(R.id.default_url_edit_text);
        clearCacheButton = findViewById(R.id.clear_cache_button);
        resetSettingsButton = findViewById(R.id.reset_settings_button);
        
        // 设置按钮点击事件
        clearCacheButton.setOnClickListener(v -> showClearCacheDialog());
        resetSettingsButton.setOnClickListener(v -> showResetSettingsDialog());
        
        // 设置URL输入框的键盘监听
        defaultUrlEditText.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
                saveSettings();
                return true;
            }
            return false;
        });
    }
    
    private void loadSettings() {
        String savedUrl = preferences.getString(PREF_URL, DEFAULT_URL);
        defaultUrlEditText.setText(savedUrl);
    }
    
    private void saveSettings() {
        String url = defaultUrlEditText.getText().toString().trim();
        if (!url.isEmpty()) {
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "https://" + url;
            }
            preferences.edit().putString(PREF_URL, url).apply();
            Toast.makeText(this, "设置已保存", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "请输入有效的网址", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void showClearCacheDialog() {
        new AlertDialog.Builder(this)
                .setTitle("清除缓存")
                .setMessage("确定要清除所有缓存数据吗？\n\n这将清除浏览历史、Cookie等数据。")
                .setPositiveButton("清除", (dialog, which) -> {
                    clearCache();
                    Toast.makeText(this, "缓存已清除", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }
    
    private void showResetSettingsDialog() {
        new AlertDialog.Builder(this)
                .setTitle("重置设置")
                .setMessage("确定要重置所有设置吗？\n\n这将恢复默认设置。")
                .setPositiveButton("重置", (dialog, which) -> {
                    resetSettings();
                    Toast.makeText(this, "设置已重置", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }
    
    private void clearCache() {
        // 清除WebView缓存
        android.webkit.CookieManager.getInstance().removeAllCookies(null);
        android.webkit.CookieManager.getInstance().flush();
        
        // 清除应用缓存
        try {
//            deleteCacheDir();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void resetSettings() {
        preferences.edit().clear().apply();
        defaultUrlEditText.setText(DEFAULT_URL);
    }
    
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_BACK:
                saveSettings();
                finish();
                return true;
                
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
                if (defaultUrlEditText.hasFocus()) {
                    saveSettings();
                    return true;
                }
                break;
        }
        
        return super.onKeyDown(keyCode, event);
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        saveSettings();
    }
}
