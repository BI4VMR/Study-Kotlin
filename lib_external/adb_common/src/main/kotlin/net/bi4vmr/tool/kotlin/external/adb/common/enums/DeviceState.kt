package net.bi4vmr.tool.kotlin.external.adb.common.enums

/**
 * ADB 设备状态。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
enum class DeviceState {

    /**
     * 就绪。
     */
    ONLINE,

    /**
     * 未认证。
     */
    UNAUTHORIZED,

    /**
     * 正在认证。
     */
    AUTHORIZING,

    /**
     * Bootloader。
     *
     * 早期遗留的设备状态，当前版本 ADB 不再检测 Fastboot 设备，若要进行检测需使用 `fastboot` 命令。
     */
    BOOTLOADER,

    /**
     * Fastbootd。
     */
    FASTBOOTD,

    /**
     * Recovery。
     *
     * 大部分 Recovery 实现不包含 ADB 模块，因此即使处于该模式也不会被检测到。
     */
    RECOVERY,

    /**
     * Recovery Sideload。
     *
     * 流式写入刷机包，无需将刷机包完整复制到设备上。
     */
    SIDELOAD,

    /**
     * USB 已连接但未开启 ADB。
     */
    OFFLINE,

    /**
     * USB 连接已断开。
     *
     * 设备已移除但 DDMLib 仍持有引用，通常为瞬时状态，稍后设备记录将从列表中被移除。
     */
    DISCONNECTED;
}
