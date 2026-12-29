package com.example.pixit

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

val Pink = Color(0xFFFF3B7F)
val DarkBg = Color(0xFF000000)

val Mono = FontFamily.Monospace

@Composable
fun T(
    text: String,
    fontSize: Int = 13,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight = FontWeight.SemiBold,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        fontSize = fontSize.sp,
        fontWeight = fontWeight,
        color = color,
        modifier = modifier
    )
}

@Composable
fun PBtn(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(containerColor = Pink),
        shape = RectangleShape
    ) {
        T(text = text, fontSize = 13, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun PixitTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) {
            darkColorScheme(
                background = DarkBg,
                surface = DarkBg,
                onBackground = Color.White,
                onSurface = Color.White
            )
        } else {
            lightColorScheme(
                background = Color.White,
                surface = Color.White,
                onBackground = Color.Black,
                onSurface = Color.Black
            )
        },
        content = content
    )
}

class WebAppInterface(private val onLogoutAction: () -> Unit) {
    @JavascriptInterface
    fun logout() {
        onLogoutAction()
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun App(onLogout: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    setBackgroundColor(AndroidColor.BLACK)
                    webViewClient = WebViewClient()
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        allowFileAccess = true
                        allowContentAccess = true
                        useWideViewPort = true
                        loadWithOverviewMode = true
                        mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    }
                    addJavascriptInterface(WebAppInterface(onLogout), "AndroidHost")
                    loadUrl("file:///android_asset/www/pixit.html")
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}
