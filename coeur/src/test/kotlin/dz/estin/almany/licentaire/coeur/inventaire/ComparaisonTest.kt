package dz.estin.almany.licentaire.coeur.inventaire

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ComparaisonTest {

    @Test
    fun `range chaque bibliothèque dans une seule catégorie`() {
        val ancien = inventaire(
            ligne("retiree", "MIT"),
            ligne("version", "MIT", "1.0.0"),
            ligne("licence", "MIT", "1.0.0"),
            ligne("identique", "ISC"),
        )
        val recent = inventaire(
            ligne("version", "MIT", "2.0.0"),
            ligne("licence", "SSPL-1.0", "2.0.0"),
            ligne("identique", "ISC"),
            ligne("ajoutee", "MIT"),
        )
        val resultat = comparer(ancien, recent)
        assertEquals(listOf("ajoutee"), resultat.ajoutees.map { it.dependance.nom })
        assertEquals(listOf("retiree"), resultat.retirees.map { it.dependance.nom })
        assertEquals(listOf("licence"), resultat.licencesChangees.map { it.nom })
        assertEquals(listOf("version"), resultat.versionsChangees.map { it.nom })
        assertEquals(1, resultat.identiques)
        assertFalse(resultat.sansDifference)
    }

    @Test
    fun `un inventaire comparé à lui-même est sans différence`() {
        val essai = inventaire(ligne("a", "MIT"), ligne("b", null))
        assertTrue(comparer(essai, essai).sansDifference)
    }

    @Test
    fun `échanger les deux inventaires échange ajouts et retraits`() {
        val a = inventaire(ligne("x", "MIT"))
        val b = inventaire(ligne("y", "MIT"))
        assertEquals(comparer(a, b).ajoutees, comparer(b, a).retirees)
    }
}
