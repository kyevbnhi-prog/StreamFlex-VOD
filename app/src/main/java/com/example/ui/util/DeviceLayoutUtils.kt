package com.example.ui.util

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

enum class DeviceFormFactor {
    PHONE,
    TABLET,
    TV
}

fun isAndroidTv(context: Context): Boolean {
    val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    return uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
}

@Composable
fun rememberDeviceFormFactor(widthSizeClass: WindowWidthSizeClass): DeviceFormFactor {
    val context = LocalContext.current
    val tv = remember(context) { isAndroidTv(context) }
    return remember(tv, widthSizeClass) {
        when {
            tv -> DeviceFormFactor.TV
            widthSizeClass == WindowWidthSizeClass.Compact -> DeviceFormFactor.PHONE
            else -> DeviceFormFactor.TABLET
        }
    }
}
