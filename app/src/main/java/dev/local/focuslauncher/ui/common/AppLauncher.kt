// AppLauncher.kt - starts another app from the launcher (NEW_TASK so it opens outside our task).

package dev.local.focuslauncher.ui.common

import android.content.Context
import android.content.Intent

object AppLauncher {
    fun isLaunchable(context: Context, packageName: String): Boolean =
        context.packageManager.getLaunchIntentForPackage(packageName) != null

    fun open(context: Context, packageName: String) {
        val pm = context.packageManager
        val intent = pm.getLaunchIntentForPackage(packageName) ?: return
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            android.util.Log.w("FocusLauncher", "Could not open $packageName: ${e.message}")
        }
    }

    fun openCamera(context: Context) {
        val intent = Intent(android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            android.util.Log.w("FocusLauncher", "No camera app: ${e.message}")
        }
    }
}
