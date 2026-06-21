package com.zhouquan.jishiben.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

class DateUtilsTest {

    @Test
    fun `formatRelativeTime returns 刚刚 for timestamps less than 1 minute ago`() {
        val now = System.currentTimeMillis()
        val timestamp = now - TimeUnit.SECONDS.toMillis(30)

        val result = DateUtils.formatRelativeTime(timestamp)

        assertEquals("刚刚", result)
    }

    @Test
    fun `formatRelativeTime returns N分钟前 for timestamps less than 1 hour ago`() {
        val now = System.currentTimeMillis()
        val timestamp = now - TimeUnit.MINUTES.toMillis(15)

        val result = DateUtils.formatRelativeTime(timestamp)

        assertTrue(result.endsWith("分钟前"))
        assertTrue(result.startsWith("15"))
    }

    @Test
    fun `formatRelativeTime returns N小时前 for timestamps less than 1 day ago`() {
        val now = System.currentTimeMillis()
        val timestamp = now - TimeUnit.HOURS.toMillis(5)

        val result = DateUtils.formatRelativeTime(timestamp)

        assertTrue(result.endsWith("小时前"))
    }

    @Test
    fun `formatRelativeTime returns N天前 for timestamps less than 7 days ago`() {
        val now = System.currentTimeMillis()
        val timestamp = now - TimeUnit.DAYS.toMillis(3)

        val result = DateUtils.formatRelativeTime(timestamp)

        assertTrue(result.endsWith("天前"))
    }

    @Test
    fun `formatRelativeTime uses full date format for timestamps older than 7 days`() {
        val now = System.currentTimeMillis()
        val timestamp = now - TimeUnit.DAYS.toMillis(10)

        val result = DateUtils.formatRelativeTime(timestamp)

        // Should contain year marker, meaning full date format was used
        assertTrue(result.contains("年"))
    }

    @Test
    fun `formatTimestamp returns full date format with year, month, day`() {
        val timestamp = 1700000000000L // some fixed timestamp

        val result = DateUtils.formatTimestamp(timestamp)

        assertTrue(result.contains("年"))
        assertTrue(result.contains("月"))
        assertTrue(result.contains("日"))
    }
}
