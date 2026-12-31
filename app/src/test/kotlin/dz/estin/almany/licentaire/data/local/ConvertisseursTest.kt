package dz.estin.almany.licentaire.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

class ConvertisseursTest {
    private val convertisseurs = Convertisseurs()

    @Test
    fun les_remarques_relues_sont_identiques() {
        val remarques = listOf(RemarqueEntite("commun"), RemarqueEntite("flutter", sdk = "flutter"))
        assertEquals(remarques, convertisseurs.lireRemarques(convertisseurs.ecrireRemarques(remarques)))
    }

    @Test
    fun un_inventaire_de_la_version_1_1_reste_lisible() {
        val ancienne = """["commun est un module interne du projet : il n'est pas compté."]"""
        assertEquals(emptyList<RemarqueEntite>(), convertisseurs.lireRemarques(ancienne))
        assertEquals(emptyList<RemarqueEntite>(), convertisseurs.lireRemarques("[]"))
    }
}
