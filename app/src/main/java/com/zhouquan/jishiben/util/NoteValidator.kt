package com.zhouquan.jishiben.util

/**
 * 笔记输入验证 — 从 Fragment 中提取到独立类，便于单元测试和复用。
 */
object NoteValidator {

    const val TITLE_MAX_LENGTH = 100
    const val CONTENT_MAX_LENGTH = 10_000

    data class ValidationResult(
        val isValid: Boolean,
        val titleError: String? = null,
        val contentError: String? = null
    )

    fun validate(title: String, content: String): ValidationResult {
        val trimmedTitle = title.trim()
        val trimmedContent = content.trim()

        val titleError = when {
            trimmedTitle.isEmpty() -> "标题不能为空"
            trimmedTitle.length > TITLE_MAX_LENGTH -> "标题最多${TITLE_MAX_LENGTH}个字符"
            else -> null
        }

        val contentError = when {
            trimmedContent.length > CONTENT_MAX_LENGTH -> "内容最多${CONTENT_MAX_LENGTH}个字符"
            else -> null
        }

        return ValidationResult(
            isValid = titleError == null && contentError == null,
            titleError = titleError,
            contentError = contentError
        )
    }
}
