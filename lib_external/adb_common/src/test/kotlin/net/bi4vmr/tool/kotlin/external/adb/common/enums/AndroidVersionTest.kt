package net.bi4vmr.tool.kotlin.external.adb.common.enums

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * [AndroidVersion] 功能测试。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
class AndroidVersionTest {

    @Test
    fun test_FromAPILevel() {
        // 普通版本号
        assertEquals(AndroidVersion.V_10, AndroidVersion.fromAPILevel("29"))
        assertEquals(AndroidVersion.V_16, AndroidVersion.fromAPILevel("36"))

        // 带子版本号或补丁号的 API Level
        assertEquals(AndroidVersion.V_16_1, AndroidVersion.fromAPILevel("36.1"))
        assertEquals(AndroidVersion.V_17, AndroidVersion.fromAPILevel("37"))

        // 非法内容
        assertEquals(AndroidVersion.UNKNOWN, AndroidVersion.fromAPILevel(""))
        assertEquals(AndroidVersion.UNKNOWN, AndroidVersion.fromAPILevel("Unknown"))
    }

    @Test
    fun test_APILevelProperties() {
        // 主要 API Level 仅包含整数部分
        assertEquals("36", AndroidVersion.V_16_1.apiLevel)
        assertEquals("37", AndroidVersion.V_17.apiLevel)

        // 完整 API Level 包含小数部分
        assertEquals("36.1", AndroidVersion.V_16_1.apiLevelFull)
        assertEquals("37", AndroidVersion.V_17.apiLevelFull)
        assertEquals("36", AndroidVersion.V_16.apiLevelFull)
    }

    @Test
    fun test_FromVersion() {        // 精确匹配
        assertEquals(AndroidVersion.V_13, AndroidVersion.fromVersion("13"))
        assertEquals(AndroidVersion.V_2_0_1, AndroidVersion.fromVersion("2.0.1"))

        // 补丁号归一化
        assertEquals(AndroidVersion.V_8_0, AndroidVersion.fromVersion("8.0.0"))
        assertEquals(AndroidVersion.V_8_1, AndroidVersion.fromVersion("8.1"))
        assertEquals(AndroidVersion.V_8_1, AndroidVersion.fromVersion("8.1.0"))
        assertEquals(AndroidVersion.V_8_1, AndroidVersion.fromVersion("8.1.0.0"))

        // 非数字点分格式保持原样
        assertEquals(AndroidVersion.V_12L, AndroidVersion.fromVersion("12L"))
        assertEquals(AndroidVersion.V_4_4W, AndroidVersion.fromVersion("4.4W"))

        // 非法内容
        assertEquals(AndroidVersion.UNKNOWN, AndroidVersion.fromVersion(""))
    }
}
