package dz.estin.almany.licentaire.data.reglages

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

/**
 * Langue de l'interface.
 *
 * Android garde ce choix lui-même : depuis Android 13, il est aussi dans les réglages du téléphone,
 * et AppCompat fait le même travail sur les versions plus anciennes.
 *
 * @property code langue choisie, ou `null` pour suivre celle du téléphone.
 */
enum class ChoixLangue(private val code: String?) {
    SYSTEME(null),
    FRANCAIS("fr"),
    ANGLAIS("en"),
    ;

    /** L'activité est recréée si la langue affichée change. */
    fun appliquer() = AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(code))

    companion object {
        fun actuel(): ChoixLangue {
            val code = AppCompatDelegate.getApplicationLocales()[0]?.language
            return entries.firstOrNull { it.code == code } ?: SYSTEME
        }
    }
}
