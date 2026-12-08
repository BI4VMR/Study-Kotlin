package net.bi4vmr.androidtoolkit.data.sql

import app.cash.sqldelight.TransactionWithReturn
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import net.bi4vmr.androidtoolkit.data.file.FileManager
import net.bi4vmr.androidtoolkit.data.sql.dao.DeviceRecordDAO
import net.bi4vmr.androidtoolkit.data.sql.dao.ExecutorRecordDAO
import net.bi4vmr.androidtoolkit.data.sql.dao.PairedPeerDAO

/**
 * 主要数据库。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
object MainDB {

    @Volatile
    private var instance: MainDatabase


    val deviceRecordDAO: DeviceRecordDAO by lazy {
        DeviceRecordDAO(instance)
    }

    val executorRecordDAO: ExecutorRecordDAO by lazy {
        ExecutorRecordDAO(instance)
    }

    val pairedPeerDAO: PairedPeerDAO by lazy {
        PairedPeerDAO(instance)
    }


    init {
        val dbFile = FileManager.getMainDBFile()
        dbFile.parentFile?.mkdirs()
        val url = "jdbc:sqlite:${dbFile.absolutePath}"
        val driver = JdbcSqliteDriver(url = url, schema = MainDatabase.Schema)
        instance = MainDatabase.Companion(driver)
    }


    fun <R> withTransaction(block: TransactionWithReturn<R>.() -> R) = instance.transactionWithResult { block() }
}
