package com.ptrain.markdown.demo

import platform.Foundation.NSLog

internal actual object DemoLogger {
    actual fun log(message: String) {
        NSLog("ComposeMarkdownDemo: $message")
    }
}
