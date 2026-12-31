package dz.estin.almany.licentaire.ui.textes

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import dz.estin.almany.licentaire.R
import dz.estin.almany.licentaire.coeur.analyse.Remarque
import dz.estin.almany.licentaire.coeur.licence.NormaliseurLicence
import dz.estin.almany.licentaire.coeur.licence.TexteLicence
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** Les mêmes codes du module `coeur`, dans les deux langues. */
@RunWith(AndroidJUnit4::class)
class TextesTest {

    private fun ressources(langue: String): Resources {
        val contexte = ApplicationProvider.getApplicationContext<Context>()
        val configuration = Configuration(contexte.resources.configuration)
        configuration.setLocale(Locale.forLanguageTag(langue))
        return contexte.createConfigurationContext(configuration).resources
    }

    private fun Resources.licence(texte: String) =
        ecrire(checkNotNull(NormaliseurLicence.normaliser(TexteLicence(texte))).expression)

    @Test
    fun seules_les_licences_imprecises_sont_traduites() {
        val francais = ressources("fr")
        val anglais = ressources("en")
        listOf(francais, anglais).forEach {
            assertEquals("(MIT OR GPL-3.0-only) AND ISC", it.licence("(MIT OR GPL-3.0) AND ISC"))
        }
        assertEquals("MIT OR BSD (variante non précisée)", francais.licence("MIT or BSD license"))
        assertEquals("MIT OR BSD (variant not specified)", anglais.licence("MIT or BSD license"))
        assertEquals("Licence propriétaire", francais.licence("Proprietary"))
        assertEquals("Proprietary licence", anglais.licence("Proprietary"))
    }

    @Test
    fun les_remarques_et_la_description_du_graphique_sont_traduites() {
        val anglais = ressources("en")
        assertEquals(
            "flutter comes with the flutter SDK: it is not counted.",
            anglais.ecrire(Remarque.FournieAvecSdk("flutter", sdk = "flutter")),
        )
        val repartition = mapOf(FamilleLicence.PERMISSIVE to 6, FamilleLicence.INCONNUE to 2)
        assertEquals("Permissive: 6, Unknown: 2", anglais.decrire(repartition))
        assertEquals("Permissive : 6, Inconnue : 2", ressources("fr").decrire(repartition))
    }

    @Test
    fun une_langue_sans_traduction_donne_le_francais() {
        assertEquals("Réglages", ressources("de").getString(R.string.reglages))
        assertEquals("fr", ressources("de").getString(R.string.langue_des_textes))
    }
}
