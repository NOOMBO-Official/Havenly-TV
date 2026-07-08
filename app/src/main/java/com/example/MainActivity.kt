package com.example

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.KeyEvent
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.AndroidView

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HavenlyTvApp()
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun HavenlyTvApp() {
    var backEnabled by remember { mutableStateOf(false) }
    var webView: WebView? by remember { mutableStateOf(null) }

    BackHandler(enabled = backEnabled) {
        webView?.goBack()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        mediaPlaybackRequiresUserGesture = false
                        useWideViewPort = true
                        loadWithOverviewMode = true
                        setSupportZoom(false)
                    }

                    isFocusable = true
                    isFocusableInTouchMode = true
                    requestFocus()

                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            return false // Keeps navigation within the WebView
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            // Inject TV styling for focus
                            val js = """
                                (function() {
                                    if (window.havenlyTvInjected) return;
                                    window.havenlyTvInjected = true;
                                    
                                    var style = document.createElement('style');
                                    style.innerHTML = `
                                        :focus {
                                            outline: 4px solid #00BCD4 !important;
                                            outline-offset: -2px !important;
                                            box-shadow: 0 0 15px rgba(0, 188, 212, 0.8) !important;
                                            transition: all 0.2s ease-in-out;
                                            border-radius: 4px;
                                        }
                                        ::-webkit-scrollbar {
                                            display: none;
                                        }
                                    `;
                                    document.head.appendChild(style);

                                    // Auto-focus first element for D-pad navigation
                                    var focusables = document.querySelectorAll('a, button, input, textarea, select, [tabindex]:not([tabindex="-1"])');
                                    if (focusables.length > 0 && (!document.activeElement || document.activeElement === document.body)) {
                                        focusables[0].focus();
                                    }
                                })();
                            """.trimIndent()
                            view?.evaluateJavascript(js, null)
                        }

                        override fun doUpdateVisitedHistory(
                            view: WebView?,
                            url: String?,
                            isReload: Boolean
                        ) {
                            super.doUpdateVisitedHistory(view, url, isReload)
                            backEnabled = view?.canGoBack() == true
                        }
                    }
                    
                    webChromeClient = WebChromeClient()
                    
                    setOnKeyListener { _, keyCode, event ->
                        if (event.action == KeyEvent.ACTION_DOWN) {
                            when (keyCode) {
                                KeyEvent.KEYCODE_DPAD_UP,
                                KeyEvent.KEYCODE_DPAD_DOWN,
                                KeyEvent.KEYCODE_DPAD_LEFT,
                                KeyEvent.KEYCODE_DPAD_RIGHT,
                                KeyEvent.KEYCODE_DPAD_CENTER,
                                KeyEvent.KEYCODE_ENTER -> {
                                    false // Let WebView handle spatial navigation naturally
                                }
                                else -> false
                            }
                        } else {
                            false
                        }
                    }

                    loadUrl("https://havenly-tv.base44.app")
                }
            },
            update = { view ->
                webView = view
            }
        )
    }
}
