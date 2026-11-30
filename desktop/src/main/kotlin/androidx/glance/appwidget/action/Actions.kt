package androidx.glance.appwidget.action

import android.content.Intent
import androidx.glance.action.Action

private class InertAction : Action

fun actionStartActivity(intent: Intent): Action = InertAction()
fun actionStartService(intent: Intent, isForegroundService: Boolean = false): Action = InertAction()
fun actionSendBroadcast(intent: Intent): Action = InertAction()
