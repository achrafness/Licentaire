package dz.estin.almany.licentaire.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import dz.estin.almany.licentaire.FausseSource
import dz.estin.almany.licentaire.coeur.analyse.AnalyseurPackageJson
import dz.estin.almany.licentaire.coeur.analyse.AnalyseurPubspec
import dz.estin.almany.licentaire.coeur.analyse.Remarque
import dz.estin.almany.licentaire.coeur.inventaire.Correction
import dz.estin.almany.licentaire.coeur.inventaire.EtatRecherche
import dz.estin.almany.licentaire.coeur.inventaire.Inventaire
import dz.estin.almany.licentaire.data.local.BaseLicentaire
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Vérifie la chaîne complète entre le registre (remplacé) et la vraie base Room, en mémoire. */
@RunWith(AndroidJUnit4::class)
class InventaireRepositoryTest {

    private val base = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext<Context>(),
        BaseLicentaire::class.java,
    ).build()
    private val source = FausseSource("react" to "MIT", "qs" to null, "jszip" to "(MIT OR GPL-3.0-or-later)")
    private var maintenant = Instant.parse("2026-12-30T18:00:00Z")
    private val horloge = object : Clock() {
        override fun instant() = maintenant
        override fun getZone(): ZoneId = ZoneOffset.UTC
        override fun withZone(zone: ZoneId?) = this
    }
    private val repository =
        InventaireRepository(base.inventaires(), LicenceRepository(source, base.licencesConnues(), horloge), horloge)

    private val analyse = AnalyseurPackageJson().analyser(
        """{"dependencies":{"react":"19.0.0","qs":"0.6.6","jszip":"*","local":"file:../x"}}""",
    )

    @After
    fun fermer() = base.close()

    private suspend fun lire(id: Long): Inventaire = checkNotNull(repository.observer(id).first())

    @Test
    fun l_inventaire_relu_est_identique_a_celui_qui_a_ete_cree() = runTest {
        val avancement = mutableListOf<Int>()
        val id = repository.creer("Boutique", "package.json", analyse, avancement::add)
        val inventaire = lire(id)
        assertEquals("Boutique", inventaire.nomProjet)
        assertEquals(maintenant, inventaire.date)
        assertEquals(analyse.dependances, inventaire.lignes.map { it.dependance })
        assertEquals(
            listOf("MIT", "NON_RENSEIGNEE", "MIT OR GPL-3.0-or-later"),
            inventaire.lignes.map { it.resumeLicence },
        )
        assertEquals(listOf(Remarque.ModuleInterne("local")), inventaire.remarques)
        assertEquals(listOf(1, 2, 3), avancement)
    }

    @Test
    fun une_licence_trouvee_n_est_pas_redemandee_une_absence_l_est() = runTest {
        repository.creer("Un", "package.json", analyse)
        source.demandes.clear()
        repository.creer("Deux", "package.json", analyse)
        assertEquals(listOf("qs"), source.demandes)
    }

    @Test
    fun sans_version_precise_la_memoire_est_valable_un_jour() = runTest {
        repository.creer("Un", "package.json", analyse)
        source.demandes.clear()
        maintenant += Duration.ofDays(2)
        repository.creer("Deux", "package.json", analyse)
        assertEquals(setOf("qs", "jszip"), source.demandes.toSet())
    }

    @Test
    fun une_reponse_sur_la_plus_recente_n_est_pas_gardee_pour_une_version_precise() = runTest {
        // pub.dev analyse seulement la dernière version : sa réponse ne dit pas laquelle.
        val pubspec = AnalyseurPubspec().analyser("name: essai\ndependencies:\n  http: ^1.2.0\n")
        source.licences["http"] = "BSD-3-Clause"
        source.donnerVersion = false
        repository.creer("Un", "pubspec.yaml", pubspec)
        source.demandes.clear()
        repository.creer("Le même jour", "pubspec.yaml", pubspec)
        assertEquals(emptyList<String>(), source.demandes)

        maintenant += Duration.ofDays(2)
        repository.creer("Plus tard", "pubspec.yaml", pubspec)
        assertEquals(listOf("http"), source.demandes)
    }

    @Test
    fun relancer_complete_seulement_les_lignes_sans_reponse() = runTest {
        source.reseauCoupe = true
        val id = repository.creer("Hors ligne", "package.json", analyse)
        assertTrue(lire(id).lignes.all { it.recherche.etat == EtatRecherche.INDISPONIBLE })
        assertTrue(repository.completer(id).isEmpty())

        source.reseauCoupe = false
        assertEquals(3, repository.completer(id).size)
        assertEquals("MIT", lire(id).lignes.first().resumeLicence)
    }

    @Test
    fun la_verification_rend_les_licences_changees_et_garde_les_anciennes_en_cas_de_panne() = runTest {
        val id = repository.creer("Veille", "package.json", analyse)
        source.licences["react"] = "SSPL-1.0"
        assertEquals(listOf("react"), repository.reverifier(id).map { it.nom })
        assertEquals("SSPL-1.0", lire(id).lignes.first().resumeLicence)

        source.reseauCoupe = true
        assertTrue(repository.reverifier(id).isEmpty())
        assertEquals("SSPL-1.0", lire(id).lignes.first().resumeLicence)
    }

    @Test
    fun une_correction_est_gardee_puis_peut_etre_retiree() = runTest {
        val id = repository.creer("Correction", "package.json", analyse)
        val cle = lire(id).lignes[1].dependance.cle
        repository.corriger(id, cle, Correction("BSD-3-Clause", "Lu dans LICENSE"))
        assertEquals("BSD-3-Clause", lire(id).lignes[1].resumeLicence)

        // Une nouvelle recherche ne doit pas effacer ce que l'utilisateur a écrit.
        repository.reverifier(id)
        assertEquals("Lu dans LICENSE", lire(id).lignes[1].correction?.note)

        repository.corriger(id, cle, null)
        assertNull(lire(id).lignes[1].correction)
    }

    @Test
    fun une_correction_est_reprise_dans_l_inventaire_suivant_si_rien_n_a_change() = runTest {
        val correction = Correction("MIT", "Lu dans Readme.md")
        val premier = repository.creer("Version 1", "package.json", analyse)
        repository.corriger(premier, lire(premier).lignes[1].dependance.cle, correction)
        val deuxieme = repository.creer("Version 2", "package.json", analyse)
        assertEquals(listOf(null, correction, null), lire(deuxieme).lignes.map { it.correction })

        val autreVersion = AnalyseurPackageJson().analyser("""{"dependencies":{"qs":"0.6.5"}}""")
        assertNull(lire(repository.creer("Autre version", "package.json", autreVersion)).lignes.single().correction)
        source.licences["qs"] = "BSD-3-Clause"
        assertNull(lire(repository.creer("Autre réponse", "package.json", analyse)).lignes[1].correction)
    }

    @Test
    fun supprimer_un_inventaire_supprime_aussi_ses_lignes() = runTest {
        val id = repository.creer("Bientôt supprimé", "package.json", analyse)
        repository.supprimer(id)
        assertNull(repository.observer(id).first())
        base.openHelper.readableDatabase.query("SELECT COUNT(*) FROM ligne").use {
            it.moveToFirst()
            assertEquals(0, it.getInt(0))
        }
    }

    @Test
    fun les_inventaires_sont_ranges_du_plus_recent_au_plus_ancien() = runTest {
        val premier = repository.creer("Premier", "package.json", analyse)
        maintenant += Duration.ofHours(1)
        val second = repository.creer("Second", "package.json", analyse)
        assertEquals(listOf(second, premier), repository.inventaires.first().map { it.id })
        assertEquals(second, repository.idLePlusRecent())
    }
}
