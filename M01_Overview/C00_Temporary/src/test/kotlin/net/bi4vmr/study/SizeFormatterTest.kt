package net.bi4vmr.study

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class SizeFormatterTest {

    @Test
    fun formatSize_bytes() {
        assertEquals("0 B", formatSize(0))
        assertEquals("1023 B", formatSize(1023))
        assertEquals("999 B", formatSize(999, SizeBase.DECIMAL, UnitStandard.SI))
    }

    @Test
    fun formatSize_binary() {
        assertEquals("1.0 KiB", formatSize(1024))
        assertEquals("1.5 MiB", formatSize(1024L * 1024 * 3 / 2))
        assertEquals("1.0 GiB", formatSize(1L shl 30))
        assertEquals("1.0 GB", formatSize(1L shl 30, SizeBase.BINARY, UnitStandard.JEDEC))
    }

    @Test
    fun formatSize_decimal() {
        assertEquals("1.0 kB", formatSize(1000, SizeBase.DECIMAL, UnitStandard.SI))
        assertEquals("1.5 MB", formatSize(1_500_000, SizeBase.DECIMAL, UnitStandard.SI))
        assertEquals("1.0 KB", formatSize(1000, SizeBase.DECIMAL, UnitStandard.JEDEC))
    }

    @Test
    fun formatSize_roundingCarry() {
        assertEquals("1.0 MiB", formatSize(1024L * 1024 - 1))
        assertEquals("1.0 MB", formatSize(999_960, SizeBase.DECIMAL, UnitStandard.SI))
    }

    @Test
    fun formatSize_maxAndDecimals() {
        assertEquals("8.0 EiB", formatSize(Long.MAX_VALUE))
        assertEquals("1.50 KiB", formatSize(1536, decimals = 2))
        assertThrows<IllegalArgumentException> { formatSize(-1) }
    }

    @Test
    fun formatRate_bytes() {
        assertEquals("1.0 MB/s", formatRate(1_000_000.0))
        assertEquals("1.0 MB/s", formatRate(1024.0 * 1024, SizeBase.BINARY))
        assertEquals("500 B/s", formatRate(500.0))
    }

    @Test
    fun formatRate_bits() {
        assertEquals("8.0 Mbps", formatRate(1_000_000.0, unit = RateUnit.BITS))
        assertEquals("100.0 Mbps", formatRate(12_500_000.0, unit = RateUnit.BITS))
        assertEquals("8.0 Mbps", formatRate(1024.0 * 1024, SizeBase.BINARY, RateUnit.BITS))
    }

    @Test
    fun formatRate_byDuration() {
        assertEquals("2.0 MB/s", formatRate(1_000_000, 500))
        assertEquals("16.0 Mbps", formatRate(1_000_000, 500, unit = RateUnit.BITS))
        assertThrows<IllegalArgumentException> { formatRate(1, 0) }
        assertThrows<IllegalArgumentException> { formatRate(-1, 1000) }
    }
}
