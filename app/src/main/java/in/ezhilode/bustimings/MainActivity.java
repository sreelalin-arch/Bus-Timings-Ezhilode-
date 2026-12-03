// Ezhilode Bus Timings | Designed & developed by Sreelal Sreedharan | (c) 2026 | github.com/sreelalin-arch/ezhilode-bus-timings
package in.ezhilode.bustimings;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import androidx.webkit.WebViewAssetLoader;

public class MainActivity extends Activity {
    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Serves the files in /www (bundled as app assets) over a secure https origin,
        // so fetch("data/buses.json") works offline.
        final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();

        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#0b0c0e"));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return loader.shouldInterceptRequest(request.getUrl());
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) showError("Load error: " + error.getDescription() + " (" + request.getUrl() + ")");
            }

            @Override
            public void onReceivedHttpError(WebView view, WebResourceRequest request, WebResourceResponse response) {
                if (request.isForMainFrame()) showError("HTTP " + response.getStatusCode() + " for " + request.getUrl());
            }
        });

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#0b0c0e"));
        root.addView(web, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);

        // keep content clear of the status bar / navigation bar
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });

        WebView.setWebContentsDebuggingEnabled(true);
        web.loadUrl("https://appassets.androidplatform.net/assets/index.html");
    }

    private void showError(String msg) {
        web.loadDataWithBaseURL(null,
                "<body style='background:#0b0c0e;color:#fff;font-family:sans-serif;padding:24px'>"
                        + "<h3>Could not open the app</h3><p>" + TextUtils.htmlEncode(msg) + "</p></body>",
                "text/html", "utf-8", null);
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else new AlertDialog.Builder(this)
                .setTitle("Close app?")
                .setMessage("Do you want to close Ezhilode Bus Timings?")
                .setNegativeButton("No", null)
                .setPositiveButton("Yes", (d, w) -> finish())
                .show();
    }
}
