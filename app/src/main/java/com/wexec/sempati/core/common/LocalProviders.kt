package com.wexec.sempati.core.common

import androidx.compose.runtime.staticCompositionLocalOf

val LocalGlobalUiViewModel = staticCompositionLocalOf<GlobalUiViewModel> {
    error("GlobalUiViewModel sağlanmadı!")
}