package com.stash.core.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheetProperties

/**
 * Android's ModalBottomSheetProperties overload with the system bars' icon appearance. A desktop
 * window has no status or navigation bar, so only the defaults remain.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Suppress("UNUSED_PARAMETER")
fun ModalBottomSheetProperties(isAppearanceLightStatusBars: Boolean, isAppearanceLightNavigationBars: Boolean): ModalBottomSheetProperties =
    ModalBottomSheetProperties()
