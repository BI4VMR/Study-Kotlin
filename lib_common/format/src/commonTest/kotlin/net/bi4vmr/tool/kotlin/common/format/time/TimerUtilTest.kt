package net.bi4vmr.tool.kotlin.common.format.time

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/**
 * [TimerUtil] 功能测试。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
class TimerUtilTest {

    @Test
    fun test_Seconds() {
        assertEquals("00", TimerUtil.format(0, TimerFormat.SECONDS))
        assertEquals("05", TimerUtil.format(5, TimerFormat.SECONDS))
        assertEquals("59", TimerUtil.format(59, TimerFormat.SECONDS))
        assertEquals("61", TimerUtil.format(61, TimerFormat.SECONDS))
        assertEquals("3661", TimerUtil.format(3661, TimerFormat.SECONDS))
    }

    @Test
    fun test_Minutes() {
        assertEquals("00:00", TimerUtil.format(0, TimerFormat.MINUTES))
        assertEquals("00:05", TimerUtil.format(5, TimerFormat.MINUTES))
        assertEquals("01:01", TimerUtil.format(61, TimerFormat.MINUTES))
        assertEquals("61:01", TimerUtil.format(3661, TimerFormat.MINUTES))
        assertEquals("1441:00", TimerUtil.format(86460, TimerFormat.MINUTES))
    }

    @Test
    fun test_Hours() {
        assertEquals("00:00:00", TimerUtil.format(0, TimerFormat.HOURS))
        assertEquals("00:00:05", TimerUtil.format(5, TimerFormat.HOURS))
        assertEquals("01:01:01", TimerUtil.format(3661, TimerFormat.HOURS))
        assertEquals("24:00:01", TimerUtil.format(86401, TimerFormat.HOURS))
    }

    @Test
    fun test_Days() {
        // 天数为 0 时隐藏
        assertEquals("00:00:00", TimerUtil.format(0, TimerFormat.DAYS))
        assertEquals("01:01:01", TimerUtil.format(3661, TimerFormat.DAYS))

        // 天数不补 0，其余部分补 0
        assertEquals("1:00:00:00", TimerUtil.format(86400, TimerFormat.DAYS))
        assertEquals("1:00:01:01", TimerUtil.format(86461, TimerFormat.DAYS))
        assertEquals("10:02:03:04", TimerUtil.format(871384, TimerFormat.DAYS))
    }

    @Test
    fun test_DefaultFormat() {
        assertEquals("01:01:01", TimerUtil.format(3661))
    }

    @Test
    fun test_NegativeInput() {
        assertFailsWith<IllegalArgumentException> {
            TimerUtil.format(-1)
        }
    }
}
