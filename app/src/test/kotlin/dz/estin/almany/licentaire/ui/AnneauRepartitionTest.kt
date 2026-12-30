package dz.estin.almany.licentaire.ui

import dz.estin.almany.licentaire.coeur.modele.FamilleLicence.COPYLEFT_FORT
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence.INCONNUE
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence.PERMISSIVE
import dz.estin.almany.licentaire.ui.composants.calculerArcs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AnneauRepartitionTest {

    @Test
    fun `les arcs se suivent et remplissent le tour`() {
        val arcs = calculerArcs(mapOf(PERMISSIVE to 6, COPYLEFT_FORT to 2, INCONNUE to 4))
        assertEquals(listOf(180f - 3, 60f - 3, 120f - 3), arcs.map { it.longueur })
        assertEquals(-90f + 1.5f, arcs.first().debut)
        arcs.zipWithNext { a, b -> assertEquals(a.debut + a.longueur + 3, b.debut, 0.001f) }
    }

    @Test
    fun `une seule famille fait un tour complet`() {
        assertEquals(360f, calculerArcs(mapOf(PERMISSIVE to 3)).single().longueur)
    }

    @Test
    fun `sans dépendance il n'y a pas d'arc, et une petite part reste visible`() {
        assertTrue(calculerArcs(emptyMap()).isEmpty())
        val arcs = calculerArcs(mapOf(PERMISSIVE to 999, INCONNUE to 1))
        assertEquals(1f, arcs.last().longueur)
    }
}
