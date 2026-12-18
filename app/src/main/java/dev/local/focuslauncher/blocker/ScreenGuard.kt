// ScreenGuard.kt - BUG 2 fix (E-134): the blocker must do NOTHING while the screen is off
// or the keyguard is locked. Acting then (GLOBAL_ACTION_HOME, shade dismissal) is what made
// the screen blink and wake itself. Re-checks happen when ACTION_SCREEN_ON / ACTION_USER_PRESENT
// arrives (FocusAccessibilityService registers those receivers).

package dev.local.focuslauncher.blocker

import android.app.KeyguardManager
import android.content.Context
import android.os.PowerManager

object ScreenGuard {

    /** True only when enforcement actions are allowed: screen on AND keyguard not locked. */
    fun canAct(context: Context): Boolean = try {
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        pm.isInteractive && !km.isKeyguardLocked
    } catch (e: Exception) {
        true // cannot tell: behave as before instead of disabling enforcement
    }
}
