package dz.estin.almany.licentaire.coeur.analyse

import dz.estin.almany.licentaire.coeur.analyse.ManifesteIllisible.Defaut
import dz.estin.almany.licentaire.coeur.modele.Usage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class AnalyseurPackageJsonTest {

    private fun analyser(json: String) = AnalyseurPackageJson().analyser(json)

    @Test
    fun `lit les quatre sections et leur usage`() {
        val resultat = analyser(
            """{"name":"boutique","dependencies":{"react":"^19.0.0"},"devDependencies":{"vite":"6.0.1"},
               "peerDependencies":{"react-dom":">=18.2.0 <20"},"optionalDependencies":{"fsevents":"~2.3.3"}}""",
        )
        val parNom = resultat.dependances.associateBy { it.nom }
        assertEquals("boutique", resultat.nomProjet)
        assertEquals(4, parNom.size)
        assertEquals(Usage.EXECUTION, parNom.getValue("react").usage)
        assertEquals(Usage.DEVELOPPEMENT, parNom.getValue("vite").usage)
        assertTrue(parNom.getValue("vite").version.fixee)
        assertFalse(parNom.getValue("react").version.fixee)
        assertEquals("18.2.0", parNom.getValue("react-dom").version.reference)
    }

    @Test
    fun `suit les alias et repère ce qui n'est pas dans le registre`() {
        val resultat = analyser(
            """{"dependencies":{"alias":"npm:@portee/vraie@2.0.0","sans-version":"npm:@portee/autre",
               "git":"git+https://exemple.org/a.git","court":"utilisateur/depot",
               "local":"file:../b","espace":"workspace:*"}}""",
        )
        assertEquals(
            listOf("@portee/vraie", "@portee/autre", "git", "court"),
            resultat.dependances.map { it.nom },
        )
        assertEquals("2.0.0", resultat.dependances.first().version.reference)
        assertEquals(listOf(true, true, false, false), resultat.dependances.map { it.publiee })
        assertEquals(listOf(Remarque.ModuleInterne("local"), Remarque.ModuleInterne("espace")), resultat.remarques)
    }

    @Test
    fun `une bibliothèque citée deux fois n'est comptée qu'une fois`() {
        val resultat = analyser("""{"devDependencies":{"react":"19.0.0"},"peerDependencies":{"react":">=18.0.0"}}""")
        assertEquals(Usage.EXECUTION, resultat.dependances.single().usage)
    }

    @Test
    fun `accepte un projet sans dépendances`() {
        val resultat = analyser("""{"private":true,"dependencies":null}""")
        assertNull(resultat.nomProjet)
        assertTrue(resultat.dependances.isEmpty())
    }

    @Test
    fun `refuse un texte qui n'est pas un objet JSON`() {
        mapOf(
            "" to Defaut.JSON_INVALIDE,
            "{ pas du json" to Defaut.JSON_INVALIDE,
            "[1, 2]" to Defaut.OBJET_JSON_ATTENDU,
            "\"texte\"" to Defaut.OBJET_JSON_ATTENDU,
            "name: yaml" to Defaut.JSON_INVALIDE,
        ).forEach { (contenu, defaut) ->
            val erreur = assertThrows(contenu, ManifesteIllisible::class.java) { analyser(contenu) }
            assertEquals(contenu, defaut, erreur.defaut)
        }
    }
}
