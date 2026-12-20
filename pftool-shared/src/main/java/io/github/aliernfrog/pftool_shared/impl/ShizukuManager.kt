package io.github.aliernfrog.pftool_shared.impl

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.IBinder
import android.util.Log
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.core.net.toUri
import com.aliernfrog.toptoast.state.TopToastState
import io.github.aliernfrog.pftool_shared.IFileService
import io.github.aliernfrog.pftool_shared.enum.ShizukuStatus
import io.github.aliernfrog.pftool_shared.service.FileService
import io.github.aliernfrog.pftool_shared.util.PFToolSharedString
import io.github.aliernfrog.pftool_shared.util.getSharedString
import io.github.aliernfrog.shared.util.SharedString
import io.github.aliernfrog.shared.util.TAG
import io.github.aliernfrog.shared.util.extension.showErrorToast
import io.github.aliernfrog.shared.util.getSharedString
import io.github.aliernfrog.shared.util.manager.BasePreferenceManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuProvider
import java.io.File
import java.util.Timer
import java.util.TimerTask
import kotlin.concurrent.schedule

class ShizukuManager(
    applicationId: String,
    isDebugBuild: Boolean,
    private val shizukuNeverLoadPref: () -> BasePreferenceManager.Preference<Boolean>,
    @Suppress("unused")
    private val shizukuForceUnrecommendedVersionPref: () -> BasePreferenceManager.Preference<Boolean>,
    private val topToastState: TopToastState,
    context: Context
) {
    companion object {
        const val SHIZUKU_DOWNLOAD_URL = "https://github.com/timschneeb/awesome-shizuku#shizuku-implementations"
        const val SHIZUKU_IMPLS_URL = "https://github.com/timschneeb/awesome-shizuku#shizuku-implementations"
        const val SUI_GITHUB = "https://github.com/RikkaApps/Sui"
    }

    val deviceRooted = System.getenv("PATH")?.split(":")?.any { path ->
        File(path, "su").canExecute()
    } ?: false

    private val _status = MutableStateFlow(ShizukuStatus.UNKNOWN)
    val status = _status.asStateFlow()
    val shizukuInstalled: Boolean
        get() = !listOf(ShizukuStatus.NOT_INSTALLED, ShizukuStatus.UNKNOWN).any {
            _status.value == it
        }

    var fileService: IFileService? = null
        private set

    private val _fileServiceRunning = MutableStateFlow(false)
    val fileServiceRunning = _fileServiceRunning.asStateFlow()

    // Kept for compatibility with existing settings/UI consumers. Every API-compatible
    // implementation is accepted; no signing-certificate allowlist is applied.
    private val _isRecommendedShizukuVersion = MutableStateFlow(true)
    val isRecommendedShizukuVersion = _isRecommendedShizukuVersion.asStateFlow()

    private val _timedOut = MutableStateFlow(false)
    val timedOut = _timedOut.asStateFlow()

    private var timeOutTask: TimerTask? = null
    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        checkAvailability(context)
    }
    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        _fileServiceRunning.value = false
        checkAvailability(context)
    }
    private val permissionResultListener = Shizuku.OnRequestPermissionResultListener { _, _ ->
        checkAvailability(context)
    }

    private val userServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(componentName: ComponentName, binder: IBinder) {
            val shizukuNeverLoad = shizukuNeverLoadPref().value
            Log.d(TAG, "user service connected, shizukuNeverLoad: $shizukuNeverLoad")
            if (shizukuNeverLoad) return
            fileService = IFileService.Stub.asInterface(binder)
            _fileServiceRunning.value = true
            timeOutTask?.cancel()
            timeOutTask = null
            _timedOut.value = false
        }

        override fun onServiceDisconnected(componentName: ComponentName) {
            Log.d(TAG, "user service disconnected")
            _fileServiceRunning.value = false
            topToastState.showToast(
                text = context.getSharedString(PFToolSharedString::infoShizukuDisconnected),
                icon = Icons.Default.Info
            )
        }
    }

    private val userServiceArgs = Shizuku.UserServiceArgs(
        ComponentName(applicationId, FileService::class.java.name)
    )
        .daemon(false)
        .processNameSuffix("service")
        .debuggable(isDebugBuild)
        .version(1)

    init {
        Shizuku.addBinderReceivedListener(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        Shizuku.addRequestPermissionResultListener(permissionResultListener)
        checkAvailability(context)
    }

    fun launchShizuku(context: Context) {
        try {
            val managerPackageName = getShizukuPackageName(context)
            val launchIntent = managerPackageName?.let {
                context.packageManager.getLaunchIntentForPackage(it)
            }

            if (launchIntent != null) {
                context.startActivity(launchIntent)
            } else {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, SHIZUKU_DOWNLOAD_URL.toUri())
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "ShizukuManager/launchShizuku: failed to start activity", e)
            topToastState.showErrorToast(
                text = context.getSharedString(SharedString::warningError)
            )
        }
    }

    fun checkAvailability(context: Context): ShizukuStatus {
        // Do not identify or approve implementations by package name, version, or
        // signing certificate. The Shizuku API binder and its permission are authoritative.
        _isRecommendedShizukuVersion.value = true
        _status.value = try {
            if (Shizuku.pingBinder()) {
                if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                    ShizukuStatus.AVAILABLE
                } else {
                    ShizukuStatus.UNAUTHORIZED
                }
            } else if (!isShizukuInstalled(context)) {
                ShizukuStatus.NOT_INSTALLED
            } else {
                ShizukuStatus.WAITING_FOR_BINDER
            }
        } catch (e: Exception) {
            Log.e(TAG, "ShizukuManager/checkAvailability: failed to determine status", e)
            ShizukuStatus.UNKNOWN
        }

        if (_status.value == ShizukuStatus.AVAILABLE && !_fileServiceRunning.value) {
            if (timeOutTask == null) timeOutTask = Timer().schedule(8000) {
                _timedOut.value = true
            }
            Shizuku.bindUserService(userServiceArgs, userServiceConnection)
        }
        return _status.value
    }

    fun getCurrentShizukuVersionNameSimplified(context: Context): String =
        "v" + getShizukuPackageInfo(context)?.versionName?.split(".")?.let {
            if (it.size > 3) it.take(3) else it
        }?.joinToString(".")

    fun disableShizukuNeverLoadPref() {
        shizukuNeverLoadPref().value = false
    }

    // Shizuku-compatible forks may use a different application ID. Resolve the provider
    // package from the shared API permission instead of assuming a fixed package name.
    private fun getShizukuPermissionInfo(context: Context) = runCatching {
        context.packageManager.getPermissionInfo(ShizukuProvider.PERMISSION, 0)
    }.getOrNull()

    private fun isShizukuInstalled(context: Context): Boolean =
        getShizukuPermissionInfo(context) != null

    private fun getShizukuPackageInfo(
        context: Context,
        flags: Int = 0
    ): PackageInfo? {
        val packageName = getShizukuPackageName(context) ?: return null
        return runCatching {
            context.packageManager.getPackageInfo(packageName, flags)
        }.getOrNull()
    }

    private fun getShizukuPackageName(context: Context): String? =
        getShizukuPermissionInfo(context)?.packageName

    /*override fun onCleared() {
        Shizuku.removeBinderReceivedListener(binderReceivedListener)
        Shizuku.removeBinderDeadListener(binderDeadListener)
        Shizuku.removeRequestPermissionResultListener(permissionResultListener)
        super.onCleared()
    }*/
}
