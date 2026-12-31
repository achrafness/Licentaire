package dz.estin.almany.licentaire.coeur.analyse

import dz.estin.almany.licentaire.coeur.analyse.ManifesteIllisible.Defaut
import dz.estin.almany.licentaire.coeur.modele.Usage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class AnalyseurPubspecTest {

    private fun analyser(yaml: String) = AnalyseurPubspec().analyser(yaml.trimIndent())

    @Test
    fun `lit les dépendances et leur usage`() {
        val resultat = analyser(
            """
            name: carnet
            environment:
              sdk: ^3.5.0
            dependencies:
              http: ^1.2.0        # commentaire
              intl: any
              vide:
              path: "1.9.0"
            dev_dependencies:
              test: '>=1.21.2 <2.0.0'
            """,
        )
        assertEquals("carnet", resultat.nomProjet)
        assertEquals(listOf("http", "intl", "vide", "path", "test"), resultat.dependances.map { it.nom })
        assertEquals(listOf("1.2.0", null, null, "1.9.0", "1.21.2"), resultat.dependances.map { it.version.reference })
        assertEquals(Usage.DEVELOPPEMENT, resultat.dependances.last().usage)
    }

    @Test
    fun `laisse de côté le SDK et les modules internes, avec une remarque`() {
        val resultat = analyser(
            """
            dependencies:
              flutter:
                sdk: flutter
              commun:
                path: ../commun
              dio: 5.9.0
            """,
        )
        assertEquals(listOf("dio"), resultat.dependances.map { it.nom })
        assertEquals(
            listOf(Remarque.FournieAvecSdk("flutter", sdk = "flutter"), Remarque.ModuleInterne("commun")),
            resultat.remarques,
        )
        assertNull(resultat.nomProjet)
    }

    @Test
    fun `distingue pub_dev, un dépôt Git et un serveur privé`() {
        val resultat = analyser(
            """
            dependencies:
              a: {git: https://exemple.org/a.git}
              b:
                git:
                  url: https://exemple.org/b.git
                  ref: main
              c: {hosted: https://prive.exemple.org, version: ^1.0.0}
              d: {hosted: {name: vrai_d, url: https://pub.dev}, version: ^2.0.0}
            """,
        )
        assertEquals(listOf(false, false, false, true), resultat.dependances.map { it.publiee })
        assertEquals("https://exemple.org/b.git", resultat.dependances[1].version.texte)
        assertEquals("vrai_d", resultat.dependances[3].nom)
        assertEquals("2.0.0", resultat.dependances[3].version.reference)
    }

    @Test
    fun `dependency_overrides remplace la version`() {
        val resultat = analyser("dependencies:\n  http: ^1.0.0\ndependency_overrides:\n  http: 1.5.0")
        assertEquals("1.5.0", resultat.dependances.single().version.reference)
        assertTrue(resultat.dependances.single().version.fixee)
    }

    @Test
    fun `refuse un texte qui n'est pas un pubspec`() {
        mapOf(
            "" to Defaut.CHAMPS_YAML_ATTENDUS,
            "juste une phrase" to Defaut.CHAMPS_YAML_ATTENDUS,
            "- a\n- b" to Defaut.CHAMPS_YAML_ATTENDUS,
            "a: [1, 2" to Defaut.YAML_INVALIDE,
            "a: b: c" to Defaut.YAML_INVALIDE,
        ).forEach { (contenu, defaut) ->
            val erreur = assertThrows(contenu, ManifesteIllisible::class.java) { AnalyseurPubspec().analyser(contenu) }
            assertEquals(contenu, defaut, erreur.defaut)
        }
    }

    @Test
    fun `un document piégé est refusé au lieu de remplir la mémoire`() {
        val niveaux = (1..60).joinToString("\n") { n -> "n$n: &n$n [${List(9) { "*n${n - 1}" }.joinToString()}]" }
        assertThrows(ManifesteIllisible::class.java) { AnalyseurPubspec().analyser("n0: &n0 [x]\n$niveaux") }
    }
}
