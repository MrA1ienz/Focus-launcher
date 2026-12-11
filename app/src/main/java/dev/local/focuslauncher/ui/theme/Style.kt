// Style.kt - named look presets. "Old" is today's look and the only option for now.
// Adding a style later = one enum entry + one tokens entry here; screens read the tokens.

package dev.local.focuslauncher.ui.theme

import androidx.compose.ui.text.font.FontFamily

/** Saved order matches the stored style index. */
enum class Style(val label: String) {
    OLD("Old"),
}

/** The values one style controls today. Add a field here when a new look needs more than a font. */
data class StyleTokens(val font: FontFamily)

/** Style -> tokens. One entry per style; nothing else changes when a style is added. */
object Styles {
    private val tokens = mapOf(Style.OLD to StyleTokens(font = Inter))

    fun of(style: Style): StyleTokens = tokens.getValue(style)
}

/** The style for a saved index (unknown / missing = Old). */
fun styleOf(index: Int): Style = Style.entries.getOrElse(index) { Style.OLD }
