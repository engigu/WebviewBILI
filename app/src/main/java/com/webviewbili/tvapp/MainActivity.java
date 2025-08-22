package com.webviewbili.tvapp;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    
    private WebView webView;
    private ProgressBar progressBar;
    private EditText urlEditText;
    private SharedPreferences preferences;
    private static final String PREF_URL = "default_url";
    private static final String DEFAULT_URL = "https://www.bilibili.com";
    
    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        preferences = getSharedPreferences("WebViewBILI", Context.MODE_PRIVATE);
        
        initViews();
        setupWebView();
        loadDefaultUrl();
    }
    
    private void initViews() {
        webView = findViewById(R.id.webview);
        progressBar = findViewById(R.id.progress_bar);
        urlEditText = findViewById(R.id.url_edit_text);
        
        // 设置URL输入框的焦点监听
        urlEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                urlEditText.selectAll();
            }
        });
        
        // 设置URL输入框的键盘监听
        urlEditText.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
                String url = urlEditText.getText().toString().trim();
                if (!url.isEmpty()) {
                    if (!url.startsWith("http://") && !url.startsWith("https://")) {
                        url = "https://" + url;
                    }
                    loadUrl(url);
                    hideKeyboard();
                }
                return true;
            }
            return false;
        });
    }
    
    @SuppressLint("SetJavaScriptEnabled")
    private void setupWebView() {
        WebSettings webSettings = webView.getSettings();
        
        // 启用JavaScript
        webSettings.setJavaScriptEnabled(true);
        
        // 启用DOM存储
        webSettings.setDomStorageEnabled(true);
        
        // 启用数据库存储
        webSettings.setDatabaseEnabled(true);
        
//        // 启用应用缓存
//        webSettings.setAppCacheEnabled(true);
//
        // 启用混合内容
        webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        
        // 启用硬件加速
        webSettings.setRenderPriority(WebSettings.RenderPriority.HIGH);
        
        // 启用插件
        webSettings.setPluginState(WebSettings.PluginState.ON);
        
        // 启用自动加载图片
        webSettings.setLoadsImagesAutomatically(true);
        
        // 启用缩放
        webSettings.setSupportZoom(true);
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);
        
        // 启用用户代理
        webSettings.setUserAgentString("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");
        
        // 设置缓存模式
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);
        
        // 启用Cookie
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);
        
        // 设置WebViewClient
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                
                // 处理外部链接
                if (url.startsWith("tel:") || url.startsWith("mailto:") || 
                    url.startsWith("sms:") || url.startsWith("geo:")) {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        startActivity(intent);
                        return true;
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, "无法打开此链接", Toast.LENGTH_SHORT).show();
                        return true;
                    }
                }
                
                // 处理文件下载
                if (url.endsWith(".apk") || url.endsWith(".zip") || url.endsWith(".pdf")) {
                    Toast.makeText(MainActivity.this, "不支持下载此类型文件", Toast.LENGTH_SHORT).show();
                    return true;
                }
                
                return false;
            }
            
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                progressBar.setVisibility(View.VISIBLE);
                urlEditText.setText(url);
            }
            
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                progressBar.setVisibility(View.GONE);
                urlEditText.setText(url);
                
                // 保存URL到偏好设置
                preferences.edit().putString(PREF_URL, url).apply();
            }
            
            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                progressBar.setVisibility(View.GONE);
                
                if (request.isForMainFrame()) {
                    Toast.makeText(MainActivity.this, "加载失败: " + error.getDescription(), Toast.LENGTH_SHORT).show();
                }
            }
        });
        
        // 设置WebChromeClient
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setProgress(newProgress);
            }
            
            @Override
            public void onReceivedTitle(WebView view, String title) {
                super.onReceivedTitle(view, title);
                if (title != null && !title.isEmpty()) {
                    setTitle(title);
                }
            }
        });
    }
    
    private void loadDefaultUrl() {
        String savedUrl = preferences.getString(PREF_URL, DEFAULT_URL);
        loadUrl(savedUrl);
    }
    
    private void loadUrl(String url) {
        webView.loadUrl(url);
    }
    
    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(urlEditText.getWindowToken(), 0);
        }
    }
    
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_BACK:
                if (webView.canGoBack()) {
                    webView.goBack();
                    return true;
                } else {
                    showExitDialog();
                    return true;
                }
                
            case KeyEvent.KEYCODE_MENU:
                showMenuDialog();
                return true;
                
            case KeyEvent.KEYCODE_HOME:
                // 返回主页
                return true;
                
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
                // 处理确认键
                if (urlEditText.hasFocus()) {
                    String url = urlEditText.getText().toString().trim();
                    if (!url.isEmpty()) {
                        if (!url.startsWith("http://") && !url.startsWith("https://")) {
                            url = "https://" + url;
                        }
                        loadUrl(url);
                        hideKeyboard();
                        webView.requestFocus();
                    }
                    return true;
                }
                break;
        }
        
        return super.onKeyDown(keyCode, event);
    }
    
    private void showExitDialog() {
        new AlertDialog.Builder(this)
                .setTitle("退出应用")
                .setMessage("确定要退出应用吗？")
                .setPositiveButton("退出", (dialog, which) -> finish())
                .setNegativeButton("取消", null)
                .show();
    }
    
    private void showMenuDialog() {
        String[] options = {"刷新", "前进", "设置", "关于"};
        
        new AlertDialog.Builder(this)
                .setTitle("菜单")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: // 刷新
                            webView.reload();
                            break;
                        case 1: // 前进
                            if (webView.canGoForward()) {
                                webView.goForward();
                            } else {
                                Toast.makeText(this, "无法前进", Toast.LENGTH_SHORT).show();
                            }
                            break;
                        case 2: // 设置
                            Intent intent = new Intent(this, SettingsActivity.class);
                            startActivity(intent);
                            break;
                        case 3: // 关于
                            showAboutDialog();
                            break;
                    }
                })
                .show();
    }
    
    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("关于")
                .setMessage("WebViewBILI TV版\n\n版本: 1.0\n\n专为电视优化的视频网站浏览器")
                .setPositiveButton("确定", null)
                .show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        webView.onResume();
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        webView.onPause();
    }
    
    @Override
    protected void onDestroy() {
        webView.destroy();
        super.onDestroy();
    }
}
