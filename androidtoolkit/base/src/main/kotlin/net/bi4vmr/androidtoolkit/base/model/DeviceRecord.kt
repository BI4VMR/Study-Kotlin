@file:OptIn(ExperimentalUuidApi::class)

package net.bi4vmr.androidtoolkit.base.model

import java.time.ZonedDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * 实体类：远程设备。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
data class DeviceRecord(

    /**
     * ID。
     */
    val id: String = Uuid.generateV7().toString(),

    /**
     * 目标地址。
     */
    val host: String,

    /**
     * 目标端口。
     */
    val port: Int,

    /**
     * 创建时间。
     */
    val createTime: ZonedDateTime = ZonedDateTime.now(),

    /**
     * 更新时间。
     */
    val updateTime: ZonedDateTime = createTime
)
