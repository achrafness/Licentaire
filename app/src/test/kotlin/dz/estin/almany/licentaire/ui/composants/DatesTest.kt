package dz.estin.almany.licentaire.ui.composants

import java.time.Instant
import java.util.Locale
import org.junit.Assert.assertTrue
import org.junit.Test

class DatesTest {

    @Test
    fun les_dates_suivent_la_langue_des_textes_et_non_celle_du_telephone() {
        val telephone = Locale.getDefault()
        try {
            Locale.setDefault(Locale.GERMANY)
            mapOf("fr" to "30 déc. 2026", "en-GB" to "30 Dec 2026").forEach { (langue, debut) ->
                val texte = Instant.parse("2026-12-30T12:00:00Z").enTexte(Locale.forLanguageTag(langue))
                assertTrue(texte, texte.startsWith(debut))
            }
        } finally {
            Locale.setDefault(telephone)
        }
    }
}
