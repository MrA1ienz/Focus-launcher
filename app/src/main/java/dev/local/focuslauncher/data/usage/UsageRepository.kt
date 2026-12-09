// UsageRepository.kt - today's screen time total and per-app breakdown (UsageStatsManager).

package dev.local.focuslauncher.data.usage

import android.app.AppOpsManager
import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Process
import androidx.core.content.ContextCompat
import java.time.LocalDate
import java.time.ZoneId

data class DayUsage(
    val totalMs: Long,
    val perAppMs: Map<String, Long>,   // package name -> ms today
)

object UsageRepository {

    fun hasUsageAccess(context: Context): Boolean {
        val ops = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = ops.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName,
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun todayUsage(context: Context): DayUsage {
        if (!hasUsageAccess(context)) return DayUsage(0, emptyMap())
        val usm = ContextCompat.getSystemService(context, UsageStatsManager::class.java) ?: return DayUsage(0, emptyMap())
        val zone = ZoneId.systemDefault()
        val start = LocalDate.now().atStartOfDay(zone).toInstant().toEpochMilli()
        val now = System.currentTimeMillis()
        val stats: List<UsageStats> = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, now)
        val perApp = mutableMapOf<String, Long>()
        for (s in stats) {
            val used = s.totalTimeInForeground
            if (used > 0) perApp[s.packageName] = (perApp[s.packageName] ?: 0L) + used
        }
        return DayUsage(perApp.values.sum(), perApp)
    }

    fun format(ms: Long): String {
        val min = ms / 60000
        val h = min / 60
        val m = min % 60
        return when {
            h > 0 -> "${h}h ${m}m"
            min > 0 -> "${m}m"
            else -> "<1m"
        }
    }
}
