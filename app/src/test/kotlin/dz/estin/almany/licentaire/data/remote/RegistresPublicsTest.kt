package dz.estin.almany.licentaire.data.remote

import dz.estin.almany.licentaire.coeur.inventaire.EtatRecherche
import dz.estin.almany.licentaire.coeur.inventaire.LicenceTrouvee
import dz.estin.almany.licentaire.coeur.modele.Dependance
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import dz.estin.almany.licentaire.coeur.modele.Registre
import dz.estin.almany.licentaire.coeur.modele.Usage
import dz.estin.almany.licentaire.coeur.modele.VersionDeclaree
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.SocketEffect
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Un serveur local joue le rôle des registres : les tests n'ont pas besoin d'Internet. */
class RegistresPublicsTest {

    @get:Rule
    val dossier = TemporaryFolder()

    private val serveur = MockWebServer()
    private lateinit var source: SourceLicences

    @Before
    fun demarrer() {
        serveur.start()
        val adresse = serveur.url("/").toString()
        source = Reseau.registres(Reseau.client(dossier.root, "Essai/1.0"), adresse, adresse)
    }

    @After
    fun arreter() = serveur.close()

    private fun repondre(vararg reponses: Pair<Int, String>) = reponses.forEach { (code, corps) ->
        serveur.enqueue(MockResponse.Builder().code(code).body(corps).build())
    }

    private fun chercher(
        nom: String,
        version: String? = "1.0.0",
        registre: Registre = Registre.NPM,
        publiee: Boolean = true,
    ): LicenceTrouvee = runBlocking {
        val declaree = VersionDeclaree(version, version, fixee = version != null)
        source.chercher(Dependance(nom, declaree, registre, Usage.EXECUTION, publiee))
    }

    @Test
    fun `npm, licence écrite en texte`() {
        repondre(200 to """{"name":"react","version":"19.0.0","license":"MIT","dist":{"tarball":"…"}}""")
        val resultat = chercher("react", "19.0.0")
        assertEquals(EtatRecherche.DECLAREE, resultat.etat)
        assertEquals("MIT", resultat.normalisee?.expression?.ecriture)
        assertEquals("19.0.0", resultat.versionConsultee)
        val demande = serveur.takeRequest()
        assertEquals("/react/19.0.0", demande.target)
        assertEquals("Essai/1.0", demande.headers["User-Agent"])
    }

    @Test
    fun `npm, un nom avec portée est écrit correctement dans l'adresse`() {
        repondre(200 to """{"version":"1.0.0","license":"MIT"}""")
        chercher("@types/react")
        assertEquals("/@types%2Freact/1.0.0", serveur.takeRequest().target)
    }

    @Test
    fun `npm, anciennes écritures en objet et en liste`() {
        repondre(
            200 to """{"version":"1.0.0","license":{"type":"BSD-3-Clause","url":"https://exemple.org"}}""",
            200 to """{"version":"1.0.0","licenses":[{"type":"MIT"},{"type":"GPL-2.0"}]}""",
        )
        assertEquals("BSD-3-Clause", chercher("a").texteDeclare)
        val auChoix = chercher("b")
        assertEquals("MIT OR GPL-2.0-only", auChoix.normalisee?.expression?.ecriture)
        assertEquals(FamilleLicence.PERMISSIVE, auChoix.normalisee?.famille)
    }

    @Test
    fun `npm, licence non renseignée`() {
        repondre(200 to """{"version":"0.6.6"}""", 200 to """{"version":"1.0.0","license":""}""")
        assertEquals(EtatRecherche.NON_RENSEIGNEE, chercher("qs", "0.6.6").etat)
        assertEquals(EtatRecherche.NON_RENSEIGNEE, chercher("vide").etat)
    }

    @Test
    fun `npm, une version absente fait lire la plus récente`() {
        repondre(404 to "\"version not found: 2.0.0\"", 200 to """{"version":"3.19.0","license":"BSD-2-Clause"}""")
        val resultat = chercher("uglify-js", "2.0.0")
        assertEquals("3.19.0", resultat.versionConsultee)
        assertEquals("/uglify-js/2.0.0", serveur.takeRequest().target)
        assertEquals("/uglify-js/latest", serveur.takeRequest().target)
    }

    @Test
    fun `npm, bibliothèque absente du registre`() {
        repondre(404 to "\"Not Found\"", 404 to "\"Not Found\"")
        assertEquals(EtatRecherche.INTROUVABLE, chercher("n-existe-pas").etat)
    }

    @Test
    fun `pub_dev, une licence, plusieurs, ou aucune`() {
        repondre(
            200 to
                """{"grantedPoints":160,"tags":["sdk:dart","license:bsd-3-clause","license:fsf-libre","license:osi-approved"]}""",
            200 to """{"tags":["license:mit","license:lgpl-3.0"]}""",
            200 to """{"tags":["sdk:flutter","license:unknown"]}""",
            200 to """{"tags":null}""",
        )
        val http = chercher("http", registre = Registre.PUB_DEV)
        assertEquals("BSD-3-Clause", http.normalisee?.expression?.ecriture)
        assertNull(http.versionConsultee)
        assertEquals("/api/packages/http/score", serveur.takeRequest().target)

        val deux = chercher("deux", registre = Registre.PUB_DEV)
        assertEquals("MIT AND LGPL-3.0-only", deux.normalisee?.expression?.ecriture)
        assertEquals(FamilleLicence.COPYLEFT_FAIBLE, deux.normalisee?.famille)
        assertEquals(EtatRecherche.NON_RENSEIGNEE, chercher("inconnue", registre = Registre.PUB_DEV).etat)
        assertEquals(EtatRecherche.NON_RENSEIGNEE, chercher("nouvelle", registre = Registre.PUB_DEV).etat)
    }

    @Test
    fun `les pannes deviennent un état, jamais une exception`() {
        repondre(500 to "panne", 429 to "trop de demandes", 200 to "<html>Connectez-vous au Wi-Fi</html>")
        serveur.enqueue(MockResponse.Builder().onRequestStart(SocketEffect.CloseSocket()).build())
        repeat(4) { assertEquals(EtatRecherche.INDISPONIBLE, chercher("a").etat) }
    }

    @Test
    fun `hors registre, aucune demande n'est envoyée`() {
        assertEquals(EtatRecherche.HORS_REGISTRE, chercher("prive", publiee = false).etat)
        assertEquals(0, serveur.requestCount)
    }
}
