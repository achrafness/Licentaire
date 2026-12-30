package dz.estin.almany.licentaire.coeur.licence

import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LecteurExpressionTest {

    private fun famille(texte: String) = LecteurExpression.lire(texte).famille

    @Test
    fun `OR garde la famille la moins contraignante`() {
        assertEquals(FamilleLicence.PERMISSIVE, famille("MIT OR GPL-3.0-only"))
        assertEquals(FamilleLicence.PERMISSIVE, famille("GPL-3.0-only OR MIT"))
    }

    @Test
    fun `AND garde la famille la plus contraignante`() {
        assertEquals(FamilleLicence.COPYLEFT_FORT, famille("MIT AND GPL-3.0-only"))
        assertEquals(FamilleLicence.INCONNUE, famille("MIT AND LicenseRef-Interne"))
    }

    @Test
    fun `AND passe avant OR, et les parenthèses avant tout`() {
        // Sans parenthèses : MIT OR (Apache-2.0 AND GPL-3.0-only)
        assertEquals(FamilleLicence.PERMISSIVE, famille("MIT OR Apache-2.0 AND GPL-3.0-only"))
        assertEquals(FamilleLicence.COPYLEFT_FORT, famille("(MIT OR Apache-2.0) AND GPL-3.0-only"))
    }

    @Test
    fun `l'exemple de la fiche descriptive`() {
        assertEquals(FamilleLicence.PERMISSIVE, famille("(MIT OR GPL-3.0-only) AND Apache-2.0"))
        assertEquals(FamilleLicence.COPYLEFT_FORT, famille("(MIT AND GPL-3.0-only) AND Apache-2.0"))
    }

    @Test
    fun `une exception de liaison allège un copyleft fort`() {
        assertEquals(FamilleLicence.COPYLEFT_FAIBLE, famille("GPL-2.0-only WITH Classpath-exception-2.0"))
        assertEquals(FamilleLicence.COPYLEFT_FORT, famille("GPL-2.0-only WITH Autre-exception"))
        assertEquals(FamilleLicence.PERMISSIVE, famille("Apache-2.0 WITH LLVM-exception"))
    }

    @Test
    fun `les anciens identifiants GNU sont mis à jour`() {
        assertEquals("GPL-2.0-only", LecteurExpression.lire("GPL-2.0").ecriture)
        assertEquals("LGPL-2.1-or-later", LecteurExpression.lire("LGPL-2.1+").ecriture)
        assertEquals("MIT", LecteurExpression.lire("mit").ecriture)
    }

    @Test
    fun `dit quelles licences respecter`() {
        val expression = LecteurExpression.lire("(GPL-2.0-only OR MIT) AND (BSD-3-Clause OR AGPL-3.0-only)")
        assertEquals(listOf("MIT", "BSD-3-Clause"), expression.licencesARespecter().map { it.identifiant })
    }

    @Test
    fun `réécrit l'expression sans changer son sens`() {
        val texte = "(MIT OR Apache-2.0) AND BSD-3-Clause OR ISC"
        val premiere = LecteurExpression.lire(texte)
        assertEquals(texte, premiere.ecriture)
        assertEquals(premiere, LecteurExpression.lire(premiere.ecriture))
    }

    @Test
    fun `refuse les expressions mal formées`() {
        listOf("", "MIT OR", "OR MIT", "(MIT", "MIT)", "MIT Apache-2.0", "MIT & ISC", "()", "MIT WITH").forEach {
            assertThrows(it, ExpressionInvalide::class.java) { LecteurExpression.lire(it) }
        }
        assertThrows(ExpressionInvalide::class.java) { LecteurExpression.lire("(".repeat(100_000)) }
    }

    /**
     * Vérifie le calcul sur toutes les expressions de trois licences : le résultat doit être le même que
     * celui d'un calcul fait autrement, en essayant chaque choix possible.
     */
    @Test
    fun `le calcul est juste pour toutes les combinaisons de trois licences`() {
        val licences = listOf("MIT", "MPL-2.0", "GPL-3.0-only", "AGPL-3.0-only", "SSPL-1.0", "LicenseRef-X")
        val operateurs = listOf("AND", "OR")
        val expressions = licences.flatMap { a ->
            licences.flatMap { b -> licences.flatMap { c -> toutesLesEcritures(a, b, c, operateurs) } }
        }
        assertEquals(2_592, expressions.size)
        expressions.forEach { texte ->
            val expression = LecteurExpression.lire(texte)
            assertEquals(texte, plusFaibleChoix(expression), expression.famille.niveau)
        }
    }

    private fun toutesLesEcritures(a: String, b: String, c: String, operateurs: List<String>): List<String> =
        operateurs.flatMap { x ->
            operateurs.flatMap { y -> listOf("$a $x $b $y $c", "($a $x $b) $y $c", "$a $x ($b $y $c)") }
        }

    /** Énumère les ensembles de licences possibles, puis prend le moins contraignant. */
    private fun plusFaibleChoix(expression: ExpressionLicence): Int =
        choix(expression).minOf { ensemble -> ensemble.maxOf { it.famille.niveau } }

    private fun choix(expression: ExpressionLicence): List<List<ExpressionLicence.Simple>> = when (expression) {
        is ExpressionLicence.Simple -> listOf(listOf(expression))
        is ExpressionLicence.Ou -> choix(expression.gauche) + choix(expression.droite)
        is ExpressionLicence.Et -> choix(expression.gauche).flatMap { g -> choix(expression.droite).map { d -> g + d } }
    }
}
