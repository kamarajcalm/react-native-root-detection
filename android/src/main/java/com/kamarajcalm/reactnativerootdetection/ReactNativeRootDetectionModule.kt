package com.kamarajcalm.reactnativerootdetection

import android.os.Build
import android.content.ContentResolver
import android.provider.Settings
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.module.annotations.ReactModule
import kotlinx.coroutines.*
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

@ReactModule(name = ReactNativeRootDetectionModule.NAME)
class ReactNativeRootDetectionModule(reactContext: ReactApplicationContext) :
  NativeReactNativeRootDetectionSpec(reactContext) {

  override fun getName(): String {
    return NAME
  }

  // Example method
  // See https://reactnative.dev/docs/native-modules-android
 @ReactMethod
    override fun isDeviceRooted(promise: Promise) {
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val isRooted = checkRootMethod1() ||
                        checkRootMethod2() ||
                        checkRootMethod3() ||
                        checkRootMethod4() ||
                        checkRootMethod5()

                withContext(Dispatchers.Main) {
                    promise.resolve(isRooted)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    promise.reject("ROOT_DETECTION_ERROR", "Failed to check root status", e)
                }
            }
        }
    }

    /**
     * Checks if developer options (ADB debugging) are enabled.
     */
    @ReactMethod
    override fun isDeveloperOptionsEnabled(promise: Promise) {
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val contentResolver: ContentResolver = reactApplicationContext.contentResolver
                val adbEnabled = Settings.Global.getInt(
                    contentResolver,
                    Settings.Global.ADB_ENABLED,
                    0
                )
                val isEnabled = adbEnabled == 1

                withContext(Dispatchers.Main) {
                    promise.resolve(isEnabled)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    promise.reject(
                        "DEVELOPER_OPTIONS_ERROR",
                        "Failed to check developer options: ${e.message}",
                        e
                    )
                }
            }
        }
    }

    // --- Root Detection Methods ---

    // Method 1: Check build tags for test-keys
    private fun checkRootMethod1(): Boolean {
        val buildTags = Build.TAGS
        return buildTags?.contains("test-keys") == true
    }

    // Method 2: Check for known root binary paths
    private fun checkRootMethod2(): Boolean {
        val paths = arrayOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su",
            "/su/bin/su",
            "/system/xbin/daemonsu",
            "/system/etc/init.d/99SuperSUDaemon",
            "/dev/com.koushikdutta.superuser.daemon/",
            "/system/app/Superuser",
            "/system/xbin/sugote",
            "/vendor/bin/su",
            "/cache/su",
            "/data/su",
            "/dev/su",
            "/system/bin/.ext/su",
            "/system/usr/we-need-root/su"
        )
        return paths.any { File(it).exists() }
    }

    // Method 3: Check using which command
    private fun checkRootMethod3(): Boolean {
        var process: Process? = null
        return try {
            process = Runtime.getRuntime().exec(arrayOf("/system/xbin/which", "su"))
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            reader.readLine() != null
        } catch (t: Throwable) {
            false
        } finally {
            process?.destroy()
        }
    }

    // Method 4: Check dangerous properties
    private fun checkRootMethod4(): Boolean {
        return try {
            val dangerousProps = mapOf(
                "ro.debuggable" to "1",
                "ro.secure" to "0"
            )

            dangerousProps.any { (prop, dangerousValue) ->
                val value = getSystemProperty(prop)
                value == dangerousValue
            }
        } catch (e: Exception) {
            false
        }
    }

    // Method 5: Check for root management apps
    private fun checkRootMethod5(): Boolean {
        return try {
            val rootApps = arrayOf(
                "com.noshufou.android.su",
                "com.noshufou.android.su.elite",
                "eu.chainfire.supersu",
                "com.koushikdutta.superuser",
                "com.thirdparty.superuser",
                "com.yellowes.su",
                "com.koushikdutta.rommanager",
                "com.koushikdutta.rommanager.license",
                "com.dimonvideo.luckypatcher",
                "com.chelpus.lackypatch",
                "com.ramdroid.appquarantine",
                "com.ramdroid.appquarantinepro",
                "com.topjohnwu.magisk"
            )

            val packageManager = reactApplicationContext.packageManager
            rootApps.any { packageName ->
                try {
                    packageManager.getPackageInfo(packageName, 0)
                    true
                } catch (e: Exception) {
                    false
                }
            }
        } catch (e: Exception) {
            false
        }
    }

    // Helper method to get system properties
    private fun getSystemProperty(propName: String): String? {
        var process: Process? = null
        return try {
            process = Runtime.getRuntime().exec("getprop $propName")
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            reader.readLine()?.trim()
        } catch (e: Exception) {
            null
        } finally {
            process?.destroy()
        }
    }


  companion object {
    const val NAME = "ReactNativeRootDetection"
  }
}
