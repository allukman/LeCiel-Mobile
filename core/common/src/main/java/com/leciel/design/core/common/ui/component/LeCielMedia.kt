package com.leciel.design.core.common.ui.component

/** Resolves a media asset key to a single central URI in :core:common assets/media/. */
fun leCielAssetUri(key: String?): String? {
    val clean = key?.trim()?.takeIf(String::isNotEmpty) ?: return null
    return if (clean.startsWith("http://") || clean.startsWith("https://") || clean.startsWith("file://")) {
        clean
    } else {
        "file:///android_asset/media/$clean"
    }
}
