package com.lifeos.common

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.annotation.RequiresPermission
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Coroutine extensions
fun CoroutineScope.launchMain(block: suspend CoroutineScope.() -> Unit) =
    launch(Dispatchers.Main, block = block)

fun CoroutineScope.launchIO(block: suspend CoroutineScope.() -> Unit) =
    launch(Dispatchers.IO, block = block)

suspend fun <T> withIO(block: suspend () -> T): T = withContext(Dispatchers.IO) { block() }
suspend fun <T> withMain(block: suspend () -> T): T = withContext(Dispatchers.Main) { block() }

// Lifecycle extensions
fun LifecycleOwner.onStart(block: () -> Unit) {
    lifecycle.addObserver(LifecycleEventObserver { _, event ->
        if (event == Lifecycle.Event.ON_START) block()
    })
}

fun LifecycleOwner.onResume(block: () -> Unit) {
    lifecycle.addObserver(LifecycleEventObserver { _, event ->
        if (event == Lifecycle.Event.ON_RESUME) block()
    })
}

fun LifecycleOwner.onPause(block: () -> Unit) {
    lifecycle.addObserver(LifecycleEventObserver { _, event ->
        if (event == Lifecycle.Event.ON_PAUSE) block()
    })
}

// Context extensions
@RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
fun Context.isNetworkAvailable(): Boolean {
    if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_NETWORK_STATE) != PackageManager.PERMISSION_GRANTED) {
        return false
    }
    val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val activeNetwork = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(activeNetwork) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) &&
           caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

fun Context.getStringSafe(resId: Int): String = getString(resId)

fun Context.getStringSafe(resId: Int, vararg formatArgs: Any): String = getString(resId, *formatArgs)

// Compose extensions
@Composable
fun <T> rememberMutableState(value: T): androidx.compose.runtime.MutableState<T> =
    remember { mutableStateOf(value) }

// Format extensions
fun Long.formatDuration(): String {
    val hours = this / 3600000
    val minutes = (this % 3600000) / 60000
    val seconds = (this % 60000) / 1000
    return if (hours > 0) String.format("%d:%02d:%02d", hours, minutes, seconds)
    else String.format("%02d:%02d", minutes, seconds)
}

fun Int.formatFileSize(): String {
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    var size = this.toDouble()
    var unitIndex = 0
    while (size >= 1024 && unitIndex < units.lastIndex) {
        size /= 1024
        unitIndex++
    }
    return String.format("%.1f %s", size, units[unitIndex])
}

fun Double.formatPercentage(decimals: Int = 1): String {
    val format = "%.${decimals}f%%"
    return String.format(format, this * 100)
}

// Validation extensions
fun String.isValidEmail(): Boolean = android.util.Patterns.EMAIL_ADDRESS.matcher(this).matches()

fun String.isValidPhone(): Boolean = android.util.Patterns.PHONE.matcher(this).matches()

fun String.isValidUrl(): Boolean = android.util.Patterns.WEB_URL.matcher(this).matches()
