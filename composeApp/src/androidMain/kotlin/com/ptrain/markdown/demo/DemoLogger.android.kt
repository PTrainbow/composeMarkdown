package com.ptrain.markdown.demo

import android.util.Log

internal actual object DemoLogger {
    actual fun log(message: String) {
        Log.d("ComposeMarkdownDemo", message)
    }
}
