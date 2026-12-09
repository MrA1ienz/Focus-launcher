// AdminReceiver.kt - Phase 11: DeviceAdminReceiver for uninstall protection.
// Never activates itself; the owner turns it on by hand from the in-app screen.

package dev.local.focuslauncher.receiver

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class AdminReceiver : DeviceAdminReceiver() {
    override fun onEnabled(context: Context, intent: Intent) {
        Log.i("FocusLauncher", "Device admin enabled (owner action)")
    }

    override fun onDisabled(context: Context, intent: Intent) {
        Log.i("FocusLauncher", "Device admin disabled (owner action)")
    }
}
