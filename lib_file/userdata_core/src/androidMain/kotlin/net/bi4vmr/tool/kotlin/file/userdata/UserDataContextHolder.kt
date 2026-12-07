package net.bi4vmr.tool.kotlin.file.userdata

import android.annotation.SuppressLint
import android.content.Context

/**
 * Context 持有者。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
@SuppressLint("StaticFieldLeak")
object UserDataContextHolder {

    @Volatile
    private var mContext: Context? = null


    fun get(): Context? = mContext

    fun set(context: Context) {
        mContext = context.applicationContext
    }
}
