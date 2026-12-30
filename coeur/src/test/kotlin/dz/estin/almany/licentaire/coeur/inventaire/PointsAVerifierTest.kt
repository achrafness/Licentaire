package dz.estin.almany.licentaire.coeur.inventaire

import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PointsAVerifierTest {

    private val politique = Politique()

    @Test
    fun `une licence permissive avec une version ne demande rien`() {
        assertTrue(ligne("react", "MIT").pointsAVerifier(politique).isEmpty())
    }

    @Test
    fun `une licence non renseignée est signalée en premier`() {
        assertEquals(
            listOf(PointAVerifier.LICENCE_NON_RENSEIGNEE, PointAVerifier.VERSION_NON_INDIQUEE),
            ligne("qs", licence = null, version = null).pointsAVerifier(politique),
        )
    }

    @Test
    fun `chaque état de recherche sans licence donne son point`() {
        val attendus = mapOf(
            EtatRecherche.INTROUVABLE to PointAVerifier.INTROUVABLE,
            EtatRecherche.HORS_REGISTRE to PointAVerifier.HORS_REGISTRE,
            EtatRecherche.INDISPONIBLE to PointAVerifier.REGISTRE_INJOIGNABLE,
        )
        attendus.forEach { (etat, point) ->
            val essai = ligne("a", "MIT").copy(recherche = LicenceTrouvee(etat))
            assertEquals(listOf(point), essai.pointsAVerifier(politique))
        }
    }

    @Test
    fun `la politique décide pour les familles connues`() {
        val gpl = ligne("a", "GPL-3.0-only")
        assertEquals(listOf(PointAVerifier.FAMILLE_A_DISCUTER), gpl.pointsAVerifier(politique))
        val stricte = politique.avec(FamilleLicence.COPYLEFT_FORT, Decision.REFUSEE)
        assertEquals(listOf(PointAVerifier.FAMILLE_REFUSEE), gpl.pointsAVerifier(stricte))
        val souple = politique.avec(FamilleLicence.COPYLEFT_FORT, Decision.ACCEPTEE)
        assertTrue(gpl.pointsAVerifier(souple).isEmpty())
    }

    @Test
    fun `un texte non reconnu et une variante imprécise sont signalés`() {
        assertEquals(listOf(PointAVerifier.LICENCE_NON_RECONNUE), ligne("a", "Voir le site").pointsAVerifier(politique))
        assertEquals(listOf(PointAVerifier.VARIANTE_NON_PRECISEE), ligne("a", "BSD").pointsAVerifier(politique))
    }

    @Test
    fun `une correction remplace la réponse du registre`() {
        val corrigee = ligne("qs", licence = null).copy(correction = Correction("BSD-3-Clause", "Lu dans LICENSE"))
        assertEquals("BSD-3-Clause", corrigee.resumeLicence)
        assertEquals(FamilleLicence.PERMISSIVE, corrigee.famille)
        assertTrue(corrigee.pointsAVerifier(politique).isEmpty())
    }

    @Test
    fun `la répartition suit l'ordre des niveaux`() {
        val essai = inventaire(ligne("a", null), ligne("b", "GPL-3.0-only"), ligne("c", "MIT"), ligne("d", "ISC"))
        assertEquals(
            listOf(FamilleLicence.PERMISSIVE to 2, FamilleLicence.COPYLEFT_FORT to 1, FamilleLicence.INCONNUE to 1),
            essai.repartition.toList(),
        )
        assertEquals(1, essai.nombreNonRenseignees)
    }
}
