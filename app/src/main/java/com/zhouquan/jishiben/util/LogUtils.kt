package com.zhouquan.jishiben.util

import android.util.Log

/**
 * 统一日志工具 — 生产环境建议替换为 Timber。
 *
 * 使用方式：
 *   LogUtils.d("NoteList", "fetching notes…")
 *   LogUtils.e("NoteRepo", "insert failed", exception)
 */
object LogUtils {

    private const val TAG_PREFIX = "Jishiben"

    /** 设为 false 可关闭所有 debug 日志 */
    var isLogEnabled = true

    fun d(tag: String, message: String) {
        if (isLogEnabled) {
            try { Log.d("$TAG_PREFIX/$tag", message) } catch (_: RuntimeException) {}
        }
    }

    fun i(tag: String, message: String) {
        if (isLogEnabled) {
            try { Log.i("$TAG_PREFIX/$tag", message) } catch (_: RuntimeException) {}
        }
    }

    fun w(tag: String, message: String, throwable: Throwable? = null) {
        if (isLogEnabled) {
            try { Log.w("$TAG_PREFIX/$tag", message, throwable) } catch (_: RuntimeException) {}
        }
    }

    fun e(tag: String, message: String, throwable: Throwable? = null) {
        // error 日志始终输出
        try { Log.e("$TAG_PREFIX/$tag", message, throwable) } catch (_: RuntimeException) {}
    }
}
