package dz.estin.almany.licentaire.viewmodel

import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import dz.estin.almany.licentaire.ConteneurDeTest
import dz.estin.almany.licentaire.coeur.analyse.AnalyseurPackageJson
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Attend en temps réel que l'accueil, quitté pendant un import, arrête de lire la base. */
@RunWith(AndroidJUnit4::class)
class AccueilViewModelTest {

    private suspend fun AccueilViewModel.liste() =
        (etat.first { it is AccueilEtat.Pret } as AccueilEtat.Pret).inventaires

    @Test
    fun au_retour_d_un_premier_import_l_accueil_ne_se_montre_pas_vide() = runBlocking {
        ConteneurDeTest(ApplicationProvider.getApplicationContext()).use { conteneur ->
            val modele = AccueilViewModel(conteneur.inventaires, conteneur.reglages)
            val ecran = ViewModelStore().apply { put("accueil", modele) }
            assertTrue(modele.liste().isEmpty())

            val analyse = AnalyseurPackageJson().analyser(ConteneurDeTest.PACKAGE)
            conteneur.inventaires.creer("Boutique", "package.json", analyse)
            delay(DELAI_ARRET_MS + 1_000)

            assertEquals(AccueilEtat.Chargement, modele.etat.value)
            assertEquals(listOf("Boutique"), modele.liste().map { it.inventaire.nomProjet })
            ecran.clear()
        }
    }
}
