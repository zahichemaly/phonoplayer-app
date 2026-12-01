package com.zc.phonoplayer.feature.library.components

import com.zc.phonoplayer.core.designsystem.component.PhonoIndexLetter
import java.text.Normalizer

/**
 * The A–Z index of a list sorted by name: the letters to show, and where in
 * the list each one starts.
 *
 * Names are grouped by their first letter, ignoring case and accents ("Émile"
 * is under E). Names starting with a digit or a symbol are under "#", which
 * the library's sort puts first. Names in other scripts (Japanese, Arabic…)
 * and missing names are under "…", which the sort puts last. A–Z are always
 * shown, dimmed when nothing starts with them; "#" and "…" only when used.
 */
internal class ListLetters private constructor(
    val letters: List<PhonoIndexLetter>,
    private val starts: List<Int?>,
) {
    /** Where the list's first item under [letters]`[letter]` is, or `null` for a dimmed letter. */
    fun startOf(letter: Int): Int? = starts.getOrNull(letter)

    companion object {
        /** The index of a list whose items, in the order shown, have these [names]. */
        fun of(names: List<String?>): ListLetters {
            val firstOf = HashMap<String, Int>()
            names.forEachIndexed { index, name -> firstOf.putIfAbsent(groupOf(name), index) }
            val labels = buildList {
                if (OTHER_SYMBOLS in firstOf) add(OTHER_SYMBOLS)
                addAll(Alphabet)
                if (OTHER_SCRIPTS in firstOf) add(OTHER_SCRIPTS)
            }
            return ListLetters(
                letters = labels.map { PhonoIndexLetter(it, enabled = it in firstOf) },
                starts = labels.map(firstOf::get),
            )
        }
    }
}

private const val OTHER_SYMBOLS = "#"
private const val OTHER_SCRIPTS = "…"
private val Alphabet = ('A'..'Z').map(Char::toString)
private val Accents = Regex("\\p{Mn}+")

/** The letter a name is listed under. */
internal fun groupOf(name: String?): String {
    val letter = name?.trim()?.firstOrNull()?.let { first ->
        Normalizer.normalize(first.toString(), Normalizer.Form.NFD).replace(Accents, "").uppercase().firstOrNull()
    }
    return when {
        letter == null -> OTHER_SCRIPTS
        letter in 'A'..'Z' -> letter.toString()
        letter.isLetter() -> OTHER_SCRIPTS
        else -> OTHER_SYMBOLS
    }
}
