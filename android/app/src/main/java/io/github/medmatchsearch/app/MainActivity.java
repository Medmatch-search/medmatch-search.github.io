package io.github.medmatchsearch.app;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowInsets;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

/** MedMatch: shows the MedMatch website full screen, like an app. */
public class MainActivity extends Activity {
    static final String HOST = "medmatch-search.github.io";
    static final String HOME = "https://" + HOST + "/";
    static final int BRAND = Color.rgb(0x00, 0x46, 0x3c);

    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(BRAND);
        web = new WebView(this);
        root.addView(web, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);

        // Android 15+ draws apps behind the status and navigation bars: keep the page clear of them.
        if (Build.VERSION.SDK_INT >= 30) {
            root.setOnApplyWindowInsetsListener((v, insets) -> {
                android.graphics.Insets b = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                v.setPadding(b.left, b.top, b.right, b.bottom);
                return WindowInsets.CONSUMED;
            });
        }

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setUserAgentString(s.getUserAgentString() + " MedMatchApp/" + BuildConfigVersion.name(this));

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                Uri u = req.getUrl();
                if (HOST.equals(u.getHost())) return false; // stay in the app
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, u)); // other sites open in the browser
                } catch (ActivityNotFoundException ignored) { }
                return true;
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest req, WebResourceError err) {
                if (req.isForMainFrame()) showOffline();
            }
        });

        if (savedInstanceState != null) {
            web.restoreState(savedInstanceState);
        } else {
            open(getIntent());
        }
    }

    private void open(Intent intent) {
        Uri data = intent != null ? intent.getData() : null;
        if (data != null && HOST.equals(data.getHost())) web.loadUrl(data.toString());
        else web.loadUrl(HOME);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent.getData() != null) open(intent);
    }

    private void showOffline() {
        String html = "<!DOCTYPE html><meta name=viewport content='width=device-width,initial-scale=1'>"
                + "<body style='margin:0;font:16px/1.5 sans-serif;background:#00463c;color:#fff;"
                + "display:flex;align-items:center;justify-content:center;min-height:100vh;text-align:center'>"
                + "<div style='padding:24px;max-width:28em'><h2>" + TextUtils.htmlEncode(getString(R.string.offline_title))
                + "</h2><p>" + TextUtils.htmlEncode(getString(R.string.offline_text)) + "</p>"
                + "<a href='" + HOME + "' style='display:inline-block;margin-top:12px;padding:12px 24px;"
                + "background:#e6f5c8;color:#00332b;border-radius:10px;text-decoration:none;font-weight:600'>"
                + TextUtils.htmlEncode(getString(R.string.retry)) + "</a></div></body>";
        web.loadDataWithBaseURL(HOME + "offline", html, "text/html", "utf-8", null);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        web.saveState(outState);
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        if (web != null) web.destroy();
        super.onDestroy();
    }

    /** Reads the app version without needing the generated BuildConfig class. */
    static final class BuildConfigVersion {
        static String name(Activity a) {
            try {
                return a.getPackageManager().getPackageInfo(a.getPackageName(), 0).versionName;
            } catch (Exception e) {
                return "1";
            }
        }
    }
}
