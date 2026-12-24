@file:OptIn(ExperimentalCoroutinesApi::class)

package net.bi4vmr.androidtoolkit.core

import io.ktor.network.tls.certificates.generateCertificate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.bi4vmr.androidtoolkit.base.enums.ADBExecFileMode
import net.bi4vmr.androidtoolkit.base.enums.DarkMode
import net.bi4vmr.androidtoolkit.base.model.DeviceRecord
import net.bi4vmr.androidtoolkit.base.model.ExecutorRecord
import net.bi4vmr.androidtoolkit.core.model.ADBExecutor
import net.bi4vmr.androidtoolkit.core.model.DummyDevice
import net.bi4vmr.androidtoolkit.core.model.LocalExecutor
import net.bi4vmr.androidtoolkit.core.model.RemoteExecutor
import net.bi4vmr.androidtoolkit.core.task.FileTransferTask
import net.bi4vmr.androidtoolkit.core.task.FolderTransferTask
import net.bi4vmr.androidtoolkit.core.task.ScreenRecordTask
import net.bi4vmr.androidtoolkit.core.task.TaskInfo
import net.bi4vmr.androidtoolkit.core.task.TaskState
import net.bi4vmr.androidtoolkit.core.task.TransferDirection
import net.bi4vmr.androidtoolkit.data.config.ConfigManager
import net.bi4vmr.androidtoolkit.data.file.FileManager
import net.bi4vmr.androidtoolkit.data.sql.MainDB
import net.bi4vmr.androidtoolkit.data.sql.dao.DeviceRecordDAO
import net.bi4vmr.androidtoolkit.data.sql.dao.ExecutorRecordDAO
import net.bi4vmr.androidtoolkit.data.sql.dao.PairedPeerDAO
import net.bi4vmr.tool.kotlin.external.adb.ADBController
import net.bi4vmr.tool.kotlin.external.adb.cast.util.ScrcpyServerHelper
import net.bi4vmr.tool.kotlin.external.adb.common.enums.FileNodeType
import net.bi4vmr.tool.kotlin.external.adb.common.model.ADBDevice
import net.bi4vmr.tool.kotlin.external.adb.common.model.FileNode
import net.bi4vmr.tool.kotlin.external.adb.common.util.ADBExecutableHelper
import net.bi4vmr.tool.kotlin.external.adb.proxy.client.ADBPairClient
import net.bi4vmr.tool.kotlin.external.adb.proxy.client.ADBProxyClient
import net.bi4vmr.tool.kotlin.external.adb.proxy.common.callbacks.PairRequestListener
import net.bi4vmr.tool.kotlin.external.adb.proxy.common.callbacks.PairedPeerStore
import net.bi4vmr.tool.kotlin.external.adb.proxy.common.constants.Constants
import net.bi4vmr.tool.kotlin.external.adb.proxy.common.enums.PairResult
import net.bi4vmr.tool.kotlin.external.adb.proxy.common.enums.PairState
import net.bi4vmr.tool.kotlin.external.adb.proxy.common.enums.PeerType
import net.bi4vmr.tool.kotlin.external.adb.proxy.common.model.PairRequest
import net.bi4vmr.tool.kotlin.external.adb.proxy.common.model.PairedPeer
import net.bi4vmr.tool.kotlin.external.adb.proxy.common.security.SSLConfig
import net.bi4vmr.tool.kotlin.external.adb.proxy.server.ADBProxyServer
import org.slf4j.LoggerFactory
import java.io.File
import java.net.ConnectException

/**
 * 业务逻辑访问点。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
object LogicManager {

    /**
     * 日志工具。
     */
    private val logger = LoggerFactory.getLogger(LogicManager::class.java)

    /**
     * 任务作用域。
     */
    private val taskScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    /**
     * 文件管理。
     */
    private val fileManager: FileManager = FileManager

    /**
     * 配置管理。
     */
    private val configManager: ConfigManager = ConfigManager(FileManager.getConfigFile(), taskScope)

    /**
     * ADB 转发器。
     */
    val adbProxyServer: ADBProxyServer by lazy { ADBProxyServer() }

    /**
     * SSL 配置。
     */
    val sslConfig: SSLConfig by lazy { getDefaultSSLConfig() }

    /**
     * 数据访问类：远程执行器。
     */
    private val executorRecordDAO: ExecutorRecordDAO by lazy { MainDB.executorRecordDAO }

    /**
     * 数据访问类：远程设备。
     */
    private val deviceRecordDAO: DeviceRecordDAO by lazy { MainDB.deviceRecordDAO }

    /**
     * 数据访问类：已认证执行器。
     */
    private val pairedPeerDAO: PairedPeerDAO by lazy { MainDB.pairedPeerDAO }


    private val _pendingPairingsFlow: MutableStateFlow<List<PairRequest>> = MutableStateFlow(emptyList())

    /**
     * Flow : 待处理的配对申请，界面应按顺序提示用户批准或拒绝。
     *
     * 多个客户端可以同时申请配对，界面一次展示一个，处理完毕后自动展示下一个。
     */
    val pendingPairingsFlow: StateFlow<List<PairRequest>> = _pendingPairingsFlow

    /**
     * 配对请求监听器。
     *
     * 客户端发起确认请求后加入待处理列表，配对结束（用户操作、客户端取消、会话超时或服务端终止）
     * 后自动移除，避免界面残留已经失效的申请。
     */
    private val pairRequestListener = object : PairRequestListener {

        override fun onRequest(request: PairRequest) {
            _pendingPairingsFlow.update { it + request }
        }

        override fun onResult(request: PairRequest, result: PairResult) {
            _pendingPairingsFlow.update { list -> list.filterNot { it === request } }
        }
    }

    /**
     * Flow : 服务端已批准的客户端，供设置页面展示。
     */
    val pairedClientsFlow: Flow<List<PairedPeer>> by lazy {
        pairedPeerDAO.observe(PeerType.CLIENT)
    }

    /**
     * 已配对客户端存储，由配对模块在批准后写入、在鉴权时读取。
     */
    private val pairedClientStore = object : PairedPeerStore {

        override fun onList(): List<PairedPeer> = pairedPeerDAO.list(PeerType.CLIENT)

        override fun onSave(peer: PairedPeer) = pairedPeerDAO.save(peer)

        override fun onDelete(fingerprint: String) = pairedPeerDAO.delete(fingerprint)
    }

    /**
     * 删除已配对的客户端，该客户端需要重新配对才能访问转发器。
     */
    fun revokePairedClient(fingerprint: String) {
        taskScope.launch {
            pairedClientStore.onDelete(fingerprint)
        }
    }

    /**
     * Flow : 执行器列表。
     *
     * 数据驱动，根据数据库记录生成执行器列表，并跟随数据库刷新。
     */
    val executorsFlow: StateFlow<List<ADBExecutor>> =
        executorRecordDAO.observeAll().flatMapLatest { records ->
            // 本地执行器总是可用的，将其固定放置在列表首位。
            val list: MutableList<ADBExecutor> = mutableListOf(LocalExecutor)
            // 根据存储的记录创建远程执行器
            records.forEach { record ->
                val executor = RemoteExecutor(record.id, record.host, record.port)
                executor.name = record.name
                executor.client.apply {
                    enableTLS = record.enableTLS
                    if (record.enableTLS) {
                        sslConfig = this@LogicManager.sslConfig
                    }
                }

                list.add(executor)
            }

            flowOf(list)
        }.stateIn(
            taskScope,
            SharingStarted.WhileSubscribed(5000),
            listOf(LocalExecutor)
        )

    /**
     * Flow : 当前选中的执行器（内部）。
     */
    private val _selectedExecutorFlow: MutableStateFlow<ADBExecutor> = MutableStateFlow(LocalExecutor)

    /**
     * Flow : 当前选中的执行器。
     *
     * 没有远程执行器时默认使用本地 ADB 进程。
     */
    val selectedExecutorFlow: StateFlow<ADBExecutor> = _selectedExecutorFlow

    /**
     * Flow : 伪设备正在连接状态。
     *
     * 正在连接的设备 ID 将加入列表，连接失败回到未连接状态应当从列表中删除。
     */
    private val _dummyDeviceStatesFlow: MutableStateFlow<List<String>> = MutableStateFlow(emptyList())

    /**
     * Flow : 伪设备列表。
     *
     * 已在数据库中记录但未连接的远程设备。
     */
    private val dummyDevicesFlow: Flow<List<DummyDevice>> =
        deviceRecordDAO.observeAll()
            .combine(_dummyDeviceStatesFlow) { records, states ->
                records.map { record ->
                    // 数据库记录与连接状态组合，生成 DummyDevice 实例。
                    val connecting = record.id in states
                    DummyDevice(record, connecting)
                }
            }

    /**
     * Flow : ADB 设备列表。
     *
     * 跟随当前选中的执行器，若无选中项则为空列表。
     */
    val devicesFlow: StateFlow<List<ADBDevice>> =
        selectedExecutorFlow
            .flatMapLatest { executor ->
                val devicesFlow = executor.getDevicesFlow()
                if (executor is LocalExecutor) {
                    /* 如果是本地执行器，需要加上用户记住的远程设备。 */
                    devicesFlow.combine(dummyDevicesFlow) { actualDevices, dummyDevices ->
                        val newList = mutableListOf<ADBDevice>()
                        newList.addAll(actualDevices)
                        // 针对每个伪设备遍历一次真实设备列表，如果当前伪设备未在真实设备列表中出现，则进行添加，否则忽略。
                        dummyDevices.forEach { device ->
                            val exist = actualDevices.any { it.getSN() == device.getSN() }
                            if (!exist) {
                                newList.add(device)
                            }
                        }

                        newList.sortedBy { it.getSN() }
                    }
                } else {
                    /* 远程执行器不支持记住远程设备，直接返回原列表即可。 */
                    devicesFlow
                }
            }
            .stateIn(
                scope = taskScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    /**
     * Flow : 当前选中的 ADB 设备（内部）。
     *
     * @see[selectedDeviceFlow]
     */
    private val _selectedDeviceFlow: MutableStateFlow<ADBDevice?> = MutableStateFlow(null)

    /**
     * Flow : 当前选中的 ADB 设备。
     */
    val selectedDeviceFlow: StateFlow<ADBDevice?> = _selectedDeviceFlow

    /**
     * Flow：前台任务（内部）。
     *
     * @see[foregroundTaskFlow]
     */
    private val _foregroundTaskFlow: MutableStateFlow<TaskInfo?> = MutableStateFlow(null)

    /**
     * Flow：前台任务。
     *
     * 新创建的任务需要弹窗显示，用户可以将任务转入后台，此时应将该字段置空，以便关闭弹窗。
     */
    val foregroundTaskFlow: StateFlow<TaskInfo?> = _foregroundTaskFlow

    /**
     * Flow：任务列表（内部）。
     *
     * @see[tasksFlow]
     */
    private val _tasksFlow: MutableStateFlow<List<TaskInfo>> = MutableStateFlow(emptyList())

    /**
     * Flow：任务列表。
     */
    val tasksFlow: StateFlow<List<TaskInfo>> = _tasksFlow


    /*
     * ----- 配置项 -----
     */

    val darkModeFlow: Flow<DarkMode> = configManager.darkModeFlow

    val nodeNameFlow: Flow<String> = configManager.nodeNameFlow

    val outputPathFlow: Flow<File> = configManager.outputPathFlow

    val adbExecFileModeFlow: Flow<ADBExecFileMode> = configManager.adbExecFileModeFlow

    val proxyStartOnInitFlow: Flow<Boolean> = configManager.proxyStartOnInitFlow

    val proxyInterfaceFlow: Flow<String> = configManager.proxyInterfaceFlow

    val proxyPortFlow: Flow<Int> = configManager.proxyPortFlow

    val proxyTLSFlow: Flow<Boolean> = configManager.proxyTLSFlow

    val preferredSNFlow: Flow<String?> = configManager.preferredSNFlow

    val pathLastUseReadFlow: Flow<File> = configManager.pathLastUseReadFlow

    val pathLastUseSaveFlow: Flow<File> = configManager.pathLastUseSaveFlow

    val pathPushLocalFlow: Flow<String> = configManager.pathPushLocalFlow

    val pathPushRemoteFlow: Flow<String> = configManager.pathPushRemoteFlow


    /*
     * ----- 生命周期 -----
     */

    init {
        taskScope.launch {
            /* 从配置文件恢复用户首选项 */
            // preferredSN = getSavedPreferredSN()

            /* 初始化本地 ADB 进程 */
            val adbExecMode = configManager.getADBExecFileMode()
            when (adbExecMode) {
                ADBExecFileMode.INTERNAL -> {
                    val adbFile = fileManager.getInternalADBExecFile()
                    if (adbFile.exists() && !adbFile.canExecute()) {
                        adbFile.setExecutable(true, false)
                    }
                    ADBExecutableHelper.setExecutableFile(adbFile)
                }

                ADBExecFileMode.AUTO -> {
                    println("LogicManager init: detected adb exec file = ${ADBExecutableHelper.detectExecutable()}")
                }

                ADBExecFileMode.USER -> {
                    val user = configManager.getADBExecFileOfUser()
                    println("LogicManager init: user adb exec file = $user")
                }
            }

            LocalExecutor.init()

            /* 设置 Scrcpy 服务端文件路径 */
            val serverFile = fileManager.getInternalScrcpyServerFile()
            ScrcpyServerHelper.setServerFile(serverFile)

            val proxyStartOnInit = configManager.proxyStartOnInitFlow.first()
            if (proxyStartOnInit) {
                startProxyServer()
            }

            /* 启动 MCP 服务，环境变量 ANDROIDTOOLKIT_MCP_PORT=0 可禁用 */
            // runCatching { McpService.start(McpService.PORT_DEFAULT) }
            //     .onFailure { println("LogicManager init: failed to start MCP service: $it") }
        }

        /* 设备列表变化时，优先恢复用户上次选择的设备，未找到则选中第一项。 */
        taskScope.launch {
            devicesFlow.collect { devices ->
                val preferredSN = getSavedPreferredSN()
                if (preferredSN == null) {
                    _selectedDeviceFlow.value = devices.firstOrNull()
                } else {
                    _selectedDeviceFlow.value =
                        devices.firstOrNull { it.getSN() == preferredSN } ?: devices.firstOrNull()
                }
            }
        }
    }

    /**
     * 释放资源。
     *
     * 本类不支持重复初始化，通常仅在进程被关闭前调用。
     */
    fun release() {
        taskScope.cancel()
        // 释放所有远程执行器
        executorsFlow.value.forEach { it.release() }
    }


    /*
     * ----- ADB 执行器管理 -----
     */

    fun getSelectedExecutor(): ADBExecutor = _selectedExecutorFlow.value

    fun selectExecutor(executor: ADBExecutor) {
        _selectedExecutorFlow.value = executor
    }

    /**
     * 添加远程执行器。
     *
     * @return `true` 表示添加成功， `false` 表示连接失败或已存在。
     * @throws[ConnectException] 服务端协议版本与客户端不匹配。
     * @throws[IllegalStateException] 服务端协议版本与客户端不匹配。
     */
    suspend fun addRemoteExecutor(
        host: String,
        port: Int = Constants.PORT_SERVER_DEFAULT,
        enableTLS: Boolean = true,
        onPairingCode: (String) -> Unit = {}
    ) {
        // 如果主机信息已存在，则不进行添加。
        val exist = executorRecordDAO.checkIfExist(host, port)
        if (exist) {
            throw IllegalStateException("Remote executor [$host:$port] already exist!")
        }

        if (enableTLS) {
            /* 检测配对状态 */
            val pairClient = ADBPairClient(host, port, sslConfig)
            try {
                val pairState = pairClient.fetchPairInfo()

                /* 未配对，先执行配对流程。 */
                if (pairState == PairState.NOT_PAIRED) {
                    pairClient.nodeName = configManager.getNodeName()
                    pairClient.pair(onPairingCode)
                }
            } finally {
                pairClient.release()
            }
        }

        val client = ADBProxyClient(host, port)
            .apply {
                this.enableTLS = enableTLS
                this.sslConfig = this@LogicManager.sslConfig
            }
        client.init()

        // 版本验证
        val serverInfo = client.getServerInfo()
        if (serverInfo.version != Constants.PROTOCOL_VERSION) {
            throw IllegalStateException("Server version is [${serverInfo.version}], mismatch with [${Constants.PROTOCOL_VERSION}]!")
        }

        // 连接成功则记录至数据库
        val record = ExecutorRecord(
            name = serverInfo.name,
            host = host,
            port = port,
            enableTLS = enableTLS
        )
        executorRecordDAO.save(record)
    }

    /**
     * 移除远程执行器，并删除数据库记录。
     */
    fun removeRemoteExecutor(executorID: String) {
        val executor = executorsFlow.value.find { it.getID() == executorID } ?: return

        // 如果被删除的项也是当前选中的项，则把选中状态切换至本地执行器。
        val selectedExecutorID = getSelectedExecutor().getID()
        if (selectedExecutorID == executorID) {
            selectExecutor(LocalExecutor)
        }

        executor.release()

        executorRecordDAO.delete(executor.getID())
    }


    /*
     * ----- ADB 设备管理 -----
     */

    /**
     * 选择 ADB 设备。
     *
     * 用户主动选择设备，自动选择首个设备等场景不应当调用本方法。
     *
     * @param[device] 目标设备。
     */
    fun selectDevice(device: ADBDevice) {
        _selectedDeviceFlow.value = device
        savePreferredSN(device.getSN())

        // 如果是伪设备，则尝试连接。
        if (device is DummyDevice) {
            connectRemoteDevice(device.host, device.port)
        }
    }

    fun getSelectedDevice(): ADBDevice? = _selectedDeviceFlow.value

    /**
     * 添加远程设备。
     *
     * @param[host] 设备地址。
     * @param[port] 设备端口。
     * @param[save] 是否记住设备。
     * @throws[IllegalArgumentException] 端口号超出范围。
     * @throws[IllegalStateException] 连接失败。错误信息可通过异常消息读取。
     */
    fun addRemoteDevice(host: String, port: Int, save: Boolean) {
        // 如果设备信息已存在，则不进行添加。
        val exist = deviceRecordDAO.checkIfExist(host, port)
        if (exist) {
            throw IllegalStateException("Remote device [$host:$port] already exist!")
        }

        ADBController.connectRemoteDevice(host, port)

        // 连接成功后，如果需要保存设备信息，写入数据库。
        if (save) {
            val record = DeviceRecord(
                host = host,
                port = port
            )
            deviceRecordDAO.replace(record)
        }
    }

    /**
     * 移除远程设备。
     *
     * 断开本地 ADB 进程连接的远程设备，如果有数据库记录也一并删除。
     *
     * @param[host] 设备地址。
     * @param[port] 设备端口。
     */
    fun removeRemoteDevice(host: String, port: Int) {
        taskScope.launch {
            ADBController.disconnectRemoteDevice(host, port)

            deviceRecordDAO.deleteByAddress(host, port)
        }
    }

    fun connectRemoteDevice(host: String, port: Int) = taskScope.launch {
        val record = deviceRecordDAO.queryByAddress(host, port)
        record?.let { _dummyDeviceStatesFlow.update { old -> old + it.id } }

        try {
            ADBController.connectRemoteDevice(host, port)
        } catch (e: Exception) {
            logger.error("Failed to connect remote device [$host:$port], Reason:[${e.message}]")
        } finally {
            record?.let {
                _dummyDeviceStatesFlow.update { old ->
                    old.filterNot { it == record.id }
                }
            }
        }
    }


    /*
     * ----- 文件系统 -----
     */

    /**
     * 新建文件上传任务（本地 -> 设备）。
     *
     * @return 任务实例。
     */
    fun pushFile(executor: ADBExecutor, sn: String, local: String, remote: String) {
        val localFile = File(local)
        if (localFile.isFile) {
            val task = FileTransferTask(
                direction = TransferDirection.PUSH,
                executorName = runBlocking { executor.getDisplayName() },
                sn = sn,
                remotePath = remote,
                localPath = local
            )
            setForegroundTask(task)
            runTask(task) {
                executor.pushFile(sn, local, remote, listener = task)
            }
        } else if (localFile.isDirectory) {
            val task = FolderTransferTask(
                direction = TransferDirection.PUSH,
                executorName = runBlocking { executor.getDisplayName() },
                sn = sn,
                remotePath = remote,
                localPath = local
            )
            setForegroundTask(task)
            runTask(task) {
                executor.pushFolder(sn, local, remote, listener = task)
            }
        } else {
            logger.warn("Unsupported local file! Path:[$local]")
        }
    }

    fun pullFileNode(executor: ADBExecutor, sn: String, remote: FileNode, local: String = "") {
        taskScope.launch {
            // 如果未指定本地路径，则使用默认输出路径。
            val localPath = local.ifBlank {
                "${getOutputPath()}/${remote.name}"
            }

            if (remote.getType() == FileNodeType.FILE) {
                val task = FileTransferTask(
                    direction = TransferDirection.PULL,
                    executorName = executor.getDisplayName(),
                    sn = sn,
                    remotePath = remote.path,
                    localPath = localPath
                )
                setForegroundTask(task)
                runTask(task) {
                    executor.pullFile(sn, remote.path, localPath, listener = task)
                }
            } else if (remote.getType() == FileNodeType.DIRECTORY) {
                val task = FolderTransferTask(
                    direction = TransferDirection.PULL,
                    executorName = executor.getDisplayName(),
                    sn = sn,
                    remotePath = remote.path,
                    localPath = localPath
                )
                setForegroundTask(task)
                runTask(task) {
                    executor.pullFolder(sn, remote.path, localPath, listener = task)
                }
            } else {
                logger.warn("Unsupported file node. Type:[${remote.getType()}]")
            }
        }
    }

    /**
     * 新建录屏任务。
     *
     * 每个屏幕同一时刻仅能存在一个未结束的录屏任务，若已存在则直接返回该任务。
     *
     * @return 任务实例。
     */
    @Synchronized
    fun startScreenRecord(
        executor: ADBExecutor,
        sn: String,
        displayID: String,
        local: File
    ) {
        taskScope.launch {
            val task = ScreenRecordTask(executor, sn, displayID)
            setForegroundTask(task)
            runTask(task) {
                executor.screenrecord(sn, local, displayID, task)
            }
        }
    }

    /**
     * 获取指定屏幕当前未结束的录屏任务。
     */
    fun getScreenRecordTask(sn: String, displayID: String): ScreenRecordTask? =
        _tasksFlow.value.filterIsInstance<ScreenRecordTask>()
            .lastOrNull { it.sn == sn && it.displayID == displayID && false }

    /**
     * Flow：指定屏幕最近一次创建的录屏任务（可能已结束），没有任务时为空值。
     *
     * 上层应监听任务状态判断是否正在录制。
     */
    fun screenRecordTaskFlow(sn: String, displayID: String): Flow<ScreenRecordTask?> =
        _tasksFlow
            .map { tasks ->
                tasks.filterIsInstance<ScreenRecordTask>().lastOrNull { it.sn == sn && it.displayID == displayID }
            }
            .distinctUntilChanged()


    /*
     * ----- ADB 转发器 -----
     */

    fun startProxyServer() {
        taskScope.launch {
            adbProxyServer.apply {
                name = configManager.getNodeName()
                address = configManager.getProxyInterface()
                port = configManager.getProxyPort()
                if (configManager.getProxyTLS()) {
                    sslConfig = this@LogicManager.sslConfig
                }
                pairRequestListener = this@LogicManager.pairRequestListener
                pairedPeerStore = this@LogicManager.pairedClientStore
            }

            adbProxyServer.start()
        }
    }

    fun stopProxyServer() = adbProxyServer.stop()


    /*
     * ----- 任务管理 -----
     */

    /**
     * 设置前台任务。
     *
     * @param[task] 任务。
     */
    fun setForegroundTask(task: TaskInfo) {
        _foregroundTaskFlow.value = task
    }

    /**
     * 清除前台任务。
     */
    fun clearForegroundTask() {
        _foregroundTaskFlow.value = null
    }

    private fun runTask(task: TaskInfo, block: suspend () -> Unit) {
        _tasksFlow.update { it + task }
        taskScope.launch {
            logger.debug("Task start. Title:[${task.title}]")
            task.updateState(TaskState.RUNNING)
            runCatching {
                block()
            }
                .onSuccess {
                    task.updateState(TaskState.SUCCESS)
                    logger.debug("Task end. Title:[${task.title}]")
                }
                .onFailure {
                    if (it is CancellationException) {
                        task.updateState(TaskState.CANCELED)
                        logger.warn("Task canceled. Title:[${task.title}]")
                        throw it
                    }

                    logger.warn("Task failed. Title:[${task.title}]", it)
                    task.updateState(TaskState.FAILED)
                    task.updateErrorHint(it.message ?: it.javaClass.simpleName)
                }
        }
    }


    /*
     * ----- 配置项 -----
     */

    fun saveDarkMode(mode: DarkMode) {
        taskScope.launch {
            configManager.setDarkMode(mode)
        }
    }

    fun saveNodeName(name: String) {
        taskScope.launch {
            configManager.setNodeName(name)
        }
    }

    suspend fun getOutputPath(): File = outputPathFlow.first()

    fun saveOutputPath(path: File) {
        taskScope.launch {
            configManager.setOutputPath(path)
        }
    }

    fun saveADBExecMode(mode: ADBExecFileMode) {
        taskScope.launch {
            configManager.setADBExecMode(mode)
        }
    }

    suspend fun getADBExecFileOfUser(): File? = configManager.adbExecFileOfUser.firstOrNull()

    fun saveADBExecFileOfUser(file: File) {
        taskScope.launch {
            configManager.setADBExecFileOfUser(file)
        }
    }

    fun saveProxyStartOnInit(enabled: Boolean) {
        taskScope.launch {
            configManager.setProxyStartOnInit(enabled)
        }
    }

    fun saveProxyInterface(address: String) {
        taskScope.launch {
            configManager.setProxyInterface(address)
        }
    }

    fun saveProxyPort(port: Int) {
        taskScope.launch {
            configManager.setProxyPort(port)
        }
    }

    fun saveProxyTLS(enable: Boolean) {
        taskScope.launch {
            configManager.setProxyTLS(enable)
        }
    }

    private suspend fun getSavedPreferredSN(): String? = configManager.getPreferredSN()

    /**
     * 记录用户选择的设备。
     *
     * 仅记录用户主动进行的选择操作，系统自动选中列表首项等情况不应当写入本字段。
     */
    private fun savePreferredSN(sn: String?) {
        taskScope.launch {
            configManager.setPreferredSN(sn)
        }
    }

    suspend fun getPathLastUseRead(): File = pathLastUseReadFlow.first()

    fun savePathLastUseRead(file: File) {
        taskScope.launch {
            configManager.setPathLastUseRead(file)
        }
    }

    suspend fun getPathPushLocal(): String = pathPushLocalFlow.first()

    fun savePathPushLocal(path: String) {
        taskScope.launch {
            configManager.setPathPushLocal(path)
        }
    }

    suspend fun getPathPushRemote(): String = pathPushRemoteFlow.first()

    fun savePathPushRemote(path: String) {
        taskScope.launch {
            configManager.setPathPushRemote(path)
        }
    }

    fun getSavedWindowSizeSync(): Pair<Int, Int> = runBlocking {
        val width = configManager.getWindowWidth()
        val height = configManager.getWindowHeight()
        width to height
    }

    /**
     * 保存窗口尺寸。
     *
     * 常态运行时用户改变窗口尺寸异步保存即可；程序关闭时应当使用同步保存确保最终尺寸被记录。
     *
     * @param[sync] 是否同步执行。默认为异步，不阻塞调用线程。
     */
    fun saveWindowSize(width: Int, height: Int, sync: Boolean = false) {
        val job = taskScope.launch {
            configManager.setWindowSize(width, height)
        }

        if (sync) {
            runBlocking { job.join() }
        }
    }

    fun getSavedWindowPositionSync(): Pair<Int, Int> = runBlocking {
        val positionX = configManager.getWindowPositionX()
        val positionY = configManager.getWindowPositionY()
        positionX to positionY
    }

    fun saveWindowPosition(x: Int, y: Int, sync: Boolean = false) {
        val job = taskScope.launch {
            configManager.setWindowPosition(x, y)
        }

        if (sync) {
            runBlocking { job.join() }
        }
    }

    fun getSavedWindowMaximizedSync(): Boolean = runBlocking {
        configManager.getWindowMaximized()
    }

    fun saveWindowMaximized(maximized: Boolean, sync: Boolean = false) {
        val job = taskScope.launch {
            configManager.setWindowMaximized(maximized)
        }

        if (sync) {
            runBlocking { job.join() }
        }
    }


    /* ----- 内部方法 ----- */

    /**
     * 获取默认 SSL 证书配置。
     *
     * 如果证书文件不存在，则使用默认配置重新生成。
     *
     * @return 配置。
     */
    private fun getDefaultSSLConfig(): SSLConfig {
        val keyName = "default"
        // 该证书仅使用公钥表明节点身份，不用于验证节点身份，无需密码保护。
        val pwd = ""

        val file = FileManager.getSSLCertFile()
        if (!file.exists()) {
            generateCertificate(
                file = file,
                algorithm = "SHA256withRSA",
                jksPassword = pwd,
                keyAlias = keyName,
                keyPassword = pwd,
                keySizeInBits = 2048
            )
        }

        return SSLConfig(
            keyStoreFile = file,
            keyStorePassword = pwd,
            keyAlias = keyName,
            keyPassword = pwd
        )
    }
}
