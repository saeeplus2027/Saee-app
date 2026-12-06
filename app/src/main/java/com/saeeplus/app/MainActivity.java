package com.saeeplus.app;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.os.Handler;
import android.os.Looper;

public class MainActivity extends Activity {
    private static final String HOME_URL = "https://saeeplus2027.github.io/Saee-plus2027/#home";
    private static final String MAPS_PACKAGE = "com.google.android.apps.maps";
    private static final int FILE_CHOOSER_REQUEST = 4102;
    private WebView webView;
    private FrameLayout root;
    private View splashView;
    private ProgressBar pageProgress;
    private ValueCallback<Uri[]> filePathCallback;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean pageLoaded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(7, 48, 41));
        getWindow().setNavigationBarColor(Color.rgb(7, 48, 41));
        getWindow().getDecorView().setSystemUiVisibility(0);

        root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(7, 48, 41));
        webView = new WebView(this);
        webView.setBackgroundColor(Color.WHITE);
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        webView.setVerticalScrollBarEnabled(false);
        webView.setHorizontalScrollBarEnabled(false);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);
        settings.setMediaPlaybackRequiresUserGesture(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        webView.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView view, int progress) {
                if (pageProgress != null) {
                    pageProgress.setProgress(progress);
                    pageProgress.setVisibility(progress >= 100 ? View.GONE : View.VISIBLE);
                }
            }

            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                             FileChooserParams params) {
                if (filePathCallback != null) filePathCallback.onReceiveValue(null);
                filePathCallback = callback;
                Intent intent = params.createIntent();
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                try {
                    startActivityForResult(intent, FILE_CHOOSER_REQUEST);
                } catch (ActivityNotFoundException e) {
                    filePathCallback = null;
                    showMessage("لا يوجد تطبيق لاختيار الملفات على هذا الجهاز.");
                    return false;
                }
                return true;
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleNavigation(request.getUrl().toString());
            }
            @SuppressWarnings("deprecation")
            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleNavigation(url);
            }
            @Override public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (!pageLoaded) {
                    pageLoaded = true;
                    handler.postDelayed(() -> hideSplash(), 350);
                }
            }
            @Override public void onReceivedError(WebView view, WebResourceRequest request,
                                                   android.webkit.WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (request.isForMainFrame()) showMessage("تعذّر تحميل سعي بلس. تحقق من اتصال الإنترنت وحاول مجددًا.");
            }
        });

        root.addView(webView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        pageProgress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pageProgress.setMax(100);
        pageProgress.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.rgb(22, 139, 103)));
        pageProgress.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.TRANSPARENT));
        FrameLayout.LayoutParams progressParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(3), Gravity.TOP);
        root.addView(pageProgress, progressParams);
        splashView = createSplash();
        root.addView(splashView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);

        if (savedInstanceState != null) {
            if (webView.restoreState(savedInstanceState) == null) webView.loadUrl(HOME_URL);
            else handler.postDelayed(() -> hideSplash(), 700);
        } else webView.loadUrl(HOME_URL);
    }

    private View createSplash() {
        FrameLayout splash = new FrameLayout(this);
        GradientDrawable background = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(5, 63, 53), Color.rgb(7, 35, 32), Color.rgb(4, 25, 24)});
        splash.setBackground(background);
        android.widget.LinearLayout content = new android.widget.LinearLayout(this);
        content.setOrientation(android.widget.LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams contentParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        content.setPadding(dp(28), dp(24), dp(28), dp(24));
        splash.addView(content, contentParams);

        ImageView logo = new ImageView(this);
        logo.setImageResource(com.saeeplus.app.R.mipmap.ic_launcher_round);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        android.widget.LinearLayout.LayoutParams logoParams = new android.widget.LinearLayout.LayoutParams(dp(112), dp(112));
        logoParams.bottomMargin = dp(22);
        content.addView(logo, logoParams);

        TextView title = new TextView(this);
        title.setText("سعي بلس");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        content.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("مساحتك الجامعية في مكان واحد");
        subtitle.setTextColor(Color.rgb(191, 224, 213));
        subtitle.setTextSize(14);
        subtitle.setGravity(Gravity.CENTER);
        android.widget.LinearLayout.LayoutParams subtitleParams = new android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = dp(9);
        subtitleParams.bottomMargin = dp(34);
        content.addView(subtitle, subtitleParams);

        ProgressBar spinner = new ProgressBar(this);
        spinner.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(Color.rgb(83, 211, 158)));
        android.widget.LinearLayout.LayoutParams spinnerParams = new android.widget.LinearLayout.LayoutParams(dp(34), dp(34));
        content.addView(spinner, spinnerParams);

        TextView footer = new TextView(this);
        footer.setText("SAEE PLUS");
        footer.setTextColor(Color.rgb(112, 166, 150));
        footer.setTextSize(11);
        footer.setLetterSpacing(0.18f);
        footer.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams footerParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(44), Gravity.BOTTOM);
        splash.addView(footer, footerParams);
        return splash;
    }

    private void hideSplash() {
        if (splashView == null || splashView.getParent() == null) return;
        splashView.animate().alpha(0f).setDuration(260).withEndAction(() -> {
            if (splashView != null && splashView.getParent() == root) root.removeView(splashView);
            splashView = null;
        }).start();
    }

    private int dp(int value) { return (int) (value * getResources().getDisplayMetrics().density + 0.5f); }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == FILE_CHOOSER_REQUEST && filePathCallback != null) {
            Uri[] results = WebChromeClient.FileChooserParams.parseResult(resultCode, data);
            filePathCallback.onReceiveValue(results);
            filePathCallback = null;
        }
    }

    private boolean handleNavigation(String url) {
        if (url == null) return false;
        Uri uri = Uri.parse(url);
        String scheme = uri.getScheme();
        if (scheme == null) return false;
        if ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) {
            String host = uri.getHost();
            if (host != null && (host.equalsIgnoreCase("saeeplus2027.github.io")
                    || host.toLowerCase(java.util.Locale.ROOT).endsWith(".github.io"))) return false;
            if (isGoogleMapsUrl(uri)) { openMaps(uri); return true; }
            return false;
        }
        if ("intent".equalsIgnoreCase(scheme)) { handleIntentUrl(url); return true; }
        if ("geo".equalsIgnoreCase(scheme) || "google.navigation".equalsIgnoreCase(scheme)) {
            openExternal(uri); return true;
        }
        if (!"about".equalsIgnoreCase(scheme) && !"javascript".equalsIgnoreCase(scheme)) {
            openExternal(uri); return true;
        }
        return false;
    }

    private boolean isGoogleMapsUrl(Uri uri) {
        String host = uri.getHost(), path = uri.getPath();
        if (host == null) return false;
        String h = host.toLowerCase(java.util.Locale.ROOT);
        if (h.equals("maps.app.goo.gl") || h.equals("goo.gl")) return true;
        return path != null && (h.equals("google.com") || h.equals("www.google.com")
                || h.equals("maps.google.com") || h.equals("maps.google.co.uk") || h.startsWith("maps.google."))
                && (path.startsWith("/maps") || path.startsWith("/dir"));
    }
    private void openMaps(Uri uri) {
        Intent intent = new Intent(Intent.ACTION_VIEW, uri); intent.setPackage(MAPS_PACKAGE);
        try { startActivity(intent); } catch (ActivityNotFoundException e) { openExternal(uri); }
    }
    private void handleIntentUrl(String url) {
        try {
            Intent intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
            try { startActivity(intent); return; } catch (ActivityNotFoundException ignored) { }
            String fallback = intent.getStringExtra("browser_fallback_url");
            if (fallback != null && !fallback.isEmpty()) { openExternal(Uri.parse(fallback)); return; }
            Uri data = intent.getData();
            if (data != null && ("https".equalsIgnoreCase(data.getScheme()) || "http".equalsIgnoreCase(data.getScheme()))) {
                if (isGoogleMapsUrl(data)) openMaps(data); else openExternal(data); return;
            }
            showMessage("تعذّر فتح الخرائط. تأكد من تثبيت Google Maps.");
        } catch (Exception e) { showMessage("تعذّر فتح رابط الخريطة."); }
    }
    private void openExternal(Uri uri) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, uri)); }
        catch (ActivityNotFoundException e) { showMessage("لا يوجد تطبيق مناسب لفتح هذا الرابط."); }
    }
    private void showMessage(String message) { Toast.makeText(this, message, Toast.LENGTH_LONG).show(); }

    @Override protected void onPause() { if (webView != null) webView.onPause(); CookieManager.getInstance().flush(); super.onPause(); }
    @Override protected void onResume() { super.onResume(); if (webView != null) webView.onResume(); }
    @Override public void onBackPressed() { if (webView != null && webView.canGoBack()) webView.goBack(); else super.onBackPressed(); }
    @Override protected void onSaveInstanceState(Bundle outState) { if (webView != null) webView.saveState(outState); super.onSaveInstanceState(outState); }
    @Override protected void onDestroy() {
        if (filePathCallback != null) { filePathCallback.onReceiveValue(null); filePathCallback = null; }
        if (webView != null) { webView.stopLoading(); webView.destroy(); }
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
