package dz.estin.almany.licentaire.coeur.analyse

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class VersionsTest {

    @Test
    fun `une version complète est fixée`() {
        listOf("1.2.3", "=1.2.3", "v1.2.3", " 1.2.3 ").forEach {
            assertEquals(it, "1.2.3", lireVersion(it).reference)
            assertEquals(it, true, lireVersion(it).fixee)
        }
        assertEquals("2.0.0-beta.1", lireVersion("2.0.0-beta.1").reference)
        assertEquals("0.2.7+1", lireVersion("0.2.7+1").reference)
    }

    @Test
    fun `un intervalle garde sa borne basse, sans être fixé`() {
        mapOf("^1.2.3" to "1.2.3", "~2.0.1" to "2.0.1", ">=3.0.0 <4.0.0" to "3.0.0", "^1.0.0 || ^2.0.0" to "1.0.0")
            .forEach { (texte, attendu) ->
                assertEquals(texte, attendu, lireVersion(texte).reference)
                assertEquals(texte, false, lireVersion(texte).fixee)
            }
    }

    @Test
    fun `une version souple ne donne pas de référence`() {
        listOf(null, "", "*", "latest", "any", "1.x", "^1", "1.2", "<3.0.0", "next").forEach {
            assertNull("$it", lireVersion(it).reference)
            assertEquals("$it", false, lireVersion(it).fixee)
        }
    }

    @Test
    fun `le nom du fichier choisit l'analyseur`() {
        listOf("package.json", "pubspec.yaml", "package (1).json", "Pubspec.yaml").forEach {
            assertNotNull(it, Analyseurs.pour(it))
        }
        listOf("package-lock.json", "pubspec.lock", "autre.json", "").forEach { assertNull(it, Analyseurs.pour(it)) }
    }
}
