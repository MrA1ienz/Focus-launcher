// WidgetIds.kt - pure rules for the saved widget id (no Android APIs, so JVM unit tests can run them):
// which old id to delete after a replace, and when a saved id is dead.

package dev.local.focuslauncher.widget

object WidgetIds {
    /** The saved value that means "no widget placed". */
    const val NONE = 0

    /**
     * After the user successfully picked [newId] while [oldId] was saved: the id of the OLD widget
     * that must now be deleted from the AppWidgetHost, or [NONE] when there is nothing to delete
     * (no old widget, or the "new" id is the same one).
     */
    fun idToDeleteAfterReplace(oldId: Int, newId: Int): Int =
        if (oldId > NONE && oldId != newId) oldId else NONE

    /**
     * Clearing a DEAD id must not clear a different widget that was saved in the meantime
     * (e.g. the user just picked a replacement): clear only if the saved id is still [deadId].
     */
    fun shouldClearDead(savedId: Int, deadId: Int): Boolean = deadId > NONE && savedId == deadId

    /** A saved id is dead when a widget is saved but its provider (app) can no longer be loaded. */
    fun isDead(savedId: Int, providerExists: Boolean): Boolean = savedId > NONE && !providerExists
}
