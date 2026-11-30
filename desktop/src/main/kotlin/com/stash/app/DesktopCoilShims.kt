package com.stash.app

import android.content.Context
import android.content.DesktopContext
import coil3.PlatformContext
import com.stash.core.common.DataSaverArtCap
import com.stash.core.data.prefs.DataSaverSnapshot

/* On Android PlatformContext is Context; here it's a supertype, so narrow it (the app passes its Context). */

private fun PlatformContext.asContext(): Context = this as? Context ?: DesktopContext

fun DataSaverArtCap(context: PlatformContext, inAppDataSaver: () -> Boolean = { false }): DataSaverArtCap =
    DataSaverArtCap(context.asContext(), inAppDataSaver)

fun DataSaverSnapshot.isOn(context: PlatformContext): Boolean = isOn(context.asContext())
