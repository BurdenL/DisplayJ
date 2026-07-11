package com.jerryteam.displayj.label

import android.content.Context
import com.google.android.gms.ads.identifier.AdvertisingIdClient

import com.google.android.gms.common.GooglePlayServicesNotAvailableException
import com.google.android.gms.common.GooglePlayServicesRepairableException

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Reads the device's Google Advertising ID (GAID) through Play Services.
 * [AdvertisingIdClient.getAdvertisingIdInfo] blocks and must not run on the
 * main thread, so this wraps it on [Dispatchers.IO].
 */
object GaidProvider {

    sealed class Result {
        data class Success(val gaid: String) : Result()
        data class Failure(val message: String) : Result()
    }

    suspend fun fetch(context: Context): Result = withContext(Dispatchers.IO) {
        try {
            val info = AdvertisingIdClient.getAdvertisingIdInfo(context)
            val id = info.id
            if (id.isNullOrBlank()) {
                Result.Failure("获取到的GAID为空")
            } else {
                Result.Success(id)
            }
        } catch (e: GooglePlayServicesNotAvailableException) {
            Result.Failure("设备未安装Google Play服务")
        } catch (e: GooglePlayServicesRepairableException) {
            Result.Failure("Google Play服务不可用，需要更新")
        } catch (e: IOException) {
            Result.Failure("获取GAID失败：${e.message}")
        } catch (e: IllegalStateException) {
            Result.Failure("获取GAID失败：${e.message}")
        }
    }
}
