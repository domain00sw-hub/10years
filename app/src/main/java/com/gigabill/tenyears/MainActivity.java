package com.gigabill.tenyears;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private WebView web;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        boolean night = isNightNow();
        setBars(night ? "#2a1a22" : "#fff5f8", night ? "#1f1820" : "#ffffff", night);
        web = new WebView(this);
        web.setBackgroundColor(night ? Color.parseColor("#16111a") : Color.WHITE);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setTextZoom(100);
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new Bridge(), "Android");
        setContentView(web);
        web.loadUrl("file:///android_asset/app.html");
    }

    private boolean isNightNow() {
        return (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    /** 위 상태 표시줄·아래 버튼줄 색 (다크모드면 아이콘을 밝게) */
    private void setBars(String top, String nav, boolean dark) {
        try {
            Window w = getWindow();
            w.setStatusBarColor(Color.parseColor(top));
            w.setNavigationBarColor(Color.parseColor(nav));
            w.getDecorView().setSystemUiVisibility(dark ? 0 : (View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR));
            if (web != null) web.setBackgroundColor(Color.parseColor(dark ? "#16111a" : "#ffffff"));
        } catch (Exception ignored) {}
    }

    class Bridge {
        @JavascriptInterface
        public void setBar(final String hex) { runOnUiThread(() -> MainActivity.this.setBars(hex, "#ffffff", false)); }
        @JavascriptInterface
        public void setBars(final String top, final String nav, final boolean dark) { runOnUiThread(() -> MainActivity.this.setBars(top, nav, dark)); }
        @JavascriptInterface
        public boolean isNight() { return isNightNow(); }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) web.evaluateJavascript("window.onResume && window.onResume()", null);
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("window.onBack ? window.onBack() : false", v -> {
            if (!"true".equals(v)) MainActivity.super.onBackPressed();
        });
    }
}
