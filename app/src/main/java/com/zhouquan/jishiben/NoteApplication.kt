package com.zhouquan.jishiben

import android.app.Application
import com.zhouquan.jishiben.data.NoteDatabase
import com.zhouquan.jishiben.data.NoteRepository
import com.zhouquan.jishiben.data.SettingsRepository

/**
 * Application-scoped 手动依赖注入容器。
 *
 * 设计选择：不使用 Hilt/Koin，保持项目轻量。
 * 数据库、Repository 均为懒加载单例，由 [NoteApplication] 统一管理。
 */
class NoteApplication : Application() {

    /** Room 数据库单例 */
    val database by lazy { NoteDatabase.getInstance(this) }

    /** 笔记仓库 — 封装 Room DAO，添加日志和异常处理 */
    val repository by lazy { NoteRepository(database.noteDao()) }

    /** 设置仓库 — 基于 DataStore，用于排序/主题偏好 */
    val settingsRepository by lazy { SettingsRepository(this) }
}
