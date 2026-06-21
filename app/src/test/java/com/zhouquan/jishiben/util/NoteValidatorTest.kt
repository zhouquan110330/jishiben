package com.zhouquan.jishiben.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteValidatorTest {

    @Test
    fun `validate passes for valid title and content`() {
        val result = NoteValidator.validate("My Note", "Some content")

        assertTrue(result.isValid)
        assertEquals(null, result.titleError)
        assertEquals(null, result.contentError)
    }

    @Test
    fun `validate fails when title is blank`() {
        val result = NoteValidator.validate("   ", "Some content")

        assertFalse(result.isValid)
        assertEquals("标题不能为空", result.titleError)
    }

    @Test
    fun `validate fails when title exceeds 100 characters`() {
        val longTitle = "a".repeat(101)
        val result = NoteValidator.validate(longTitle, "content")

        assertFalse(result.isValid)
        assertEquals("标题最多100个字符", result.titleError)
    }

    @Test
    fun `validate fails when content exceeds 10000 characters`() {
        val longContent = "b".repeat(10_001)
        val result = NoteValidator.validate("title", longContent)

        assertFalse(result.isValid)
        assertEquals("内容最多10000个字符", result.contentError)
    }

    @Test
    fun `validate trims whitespace before checking`() {
        val result = NoteValidator.validate("  你好  ", "  世界  ")

        assertTrue(result.isValid)
    }
}
