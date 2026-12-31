package com.local.reelslite

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.webkit.*

class MainActivity : Activity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.decorView.setBackgroundColor(Color.BLACK)

        webView = WebView(this)
        webView.setBackgroundColor(Color.BLACK)
        setContentView(webView)

        hideSystemUI()

        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = true

        settings.userAgentString = "Mozilla/5.0 (Linux; Android 9; SM-J260G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/90.0.4430.91 Mobile Safari/537.36"

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)

        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                super.onPageStarted(view, url, favicon)
                injectLowResSpoof(view)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                injectLowResSpoof(view)
                injectReelsOnlyCSS(view)
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url?.toString() ?: return false
                if (url.contains("instagram.com/reels") || 
                    url.contains("instagram.com/accounts") || 
                    url.contains("facebook.com")) {
                    return false
                }
                view?.loadUrl("https://www.instagram.com/reels/")
                return true
            }
        }

        webView.loadUrl("https://www.instagram.com/reels/")
    }

    private fun injectLowResSpoof(view: WebView?) {
        val js = """
            (function() {
                try {
                    Object.defineProperty(window, 'devicePixelRatio', { get: function() { return 0.5; } });
                    Object.defineProperty(window.screen, 'width', { get: function() { return 240; } });
                    Object.defineProperty(window.screen, 'height', { get: function() { return 480; } });
                    if (navigator.connection) {
                        Object.defineProperty(navigator.connection, 'saveData', { get: function() { return true; } });
                        Object.defineProperty(navigator.connection, 'effectiveType', { get: function() { return '2g'; } });
                        Object.defineProperty(navigator.connection, 'downlink', { get: function() { return 0.25; } });
                    }
                } catch(e) {}
            })();
        """.trimIndent()
        view?.evaluateJavascript(js, null)
    }

    private fun injectReelsOnlyCSS(view: WebView?) {
        val js = """
            (function() {
                var css = `
                    nav, header, [role="tablist"], [aria-label="Home"], 
                    [aria-label="Search"], [aria-label="New post"], 
                    [aria-label="Messages"], [aria-label="Profile"] { 
                        display: none !important; 
                        visibility: hidden !important;
                        height: 0 !important;
                    }
                    body { 
                        background-color: #000000 !important; 
                    }
                `;
                var style = document.getElementById('reels-only-style');
                if (!style) {
                    style = document.createElement('style');
                    style.id = 'reels-only-style';
                    style.type = 'text/css';
                    style.appendChild(document.createTextNode(css));
                    document.head.appendChild(style);
                }
            })();
        """.trimIndent()
        view?.evaluateJavascript(js, null)
    }

    private fun hideSystemUI() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            window.insetsController?.let {
                it.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            )
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
