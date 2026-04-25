package com.yourname.smartlockscreen

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

class ScreenStatusReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_SCREEN_ON = "com.yourname.smartlockscreen.ACTION_SCREEN_ON"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_SCREEN_ON) {
            launchLockScreen(context)
        }
    }

    private fun launchLockScreen(context: Context) {
        val lockScreenIntent = Intent(context, LockScreenActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            context.startActivity(lockScreenIntent)
        } else {
            context.startActivity(lockScreenIntent)
        }
    }
}