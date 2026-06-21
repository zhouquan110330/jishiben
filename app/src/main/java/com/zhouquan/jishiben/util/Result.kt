package com.zhouquan.jishiben.util

/**
 * 通用操作结果封装 — Repository 层使用，ViewModel 层映射为 [UiState]。
 *
 * 用法：
 *   val result = repository.insertNote(note)
 *   when (result) {
 *       is Result.Success -> LogUtils.d("Repo", "inserted id=${result.data}")
 *       is Result.Error   -> LogUtils.e("Repo", result.message, result.exception)
 *   }
 */
sealed class Result<out T> {

    /** 检查是否成功 */
    val isSuccess get() = this is Success

    /** 检查是否失败 */
    val isError get() = this is Error

    /** 获取数据（成功时），否则返回 null */
    fun getOrNull(): T? = when (this) {
        is Success -> data
        is Error -> null
    }

    /** 获取错误信息（失败时），否则返回 null */
    fun errorOrNull(): String? = when (this) {
        is Success -> null
        is Error -> message
    }

    data class Success<T>(val data: T) : Result<T>()

    data class Error(
        val exception: Throwable? = null,
        val message: String = exception?.message ?: "Unknown error"
    ) : Result<Nothing>()
}
