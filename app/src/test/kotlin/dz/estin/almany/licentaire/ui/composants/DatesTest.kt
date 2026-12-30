package dz.estin.almany.licentaire.ui.composants

import java.time.Instant
import java.util.Locale
import org.junit.Assert.assertTrue
import org.junit.Test

class DatesTest {

    @Test
    fun les_dates_sont_en_francais_meme_sur_un_telephone_en_anglais() {
        val langue = Locale.getDefault()
        try {
            Locale.setDefault(Locale.US)
            val texte = Instant.parse("2026-12-30T12:00:00Z").enTexte()
            assertTrue(texte, texte.startsWith("30 déc. 2026"))
        } finally {
            Locale.setDefault(langue)
        }
    }
}
