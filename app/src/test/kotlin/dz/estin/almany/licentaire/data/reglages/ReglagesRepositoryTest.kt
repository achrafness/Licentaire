package dz.estin.almany.licentaire.data.reglages

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import dz.estin.almany.licentaire.coeur.inventaire.Decision
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ReglagesRepositoryTest {

    @get:Rule
    val dossier = TemporaryFolder()

    @Test
    fun `les réglages ont une valeur par défaut, puis gardent les choix`() = runTest {
        val stockage = PreferenceDataStoreFactory.create(scope = backgroundScope) {
            dossier.root.resolve("essai.preferences_pb")
        }
        val repository = ReglagesRepository(stockage)
        assertEquals(Reglages(), repository.reglages.first())

        repository.choisirTheme(ChoixTheme.SOMBRE)
        repository.activerVeille(true)
        repository.decider(FamilleLicence.COPYLEFT_FORT, Decision.REFUSEE)
        val choix = repository.reglages.first()
        assertEquals(ChoixTheme.SOMBRE, choix.theme)
        assertEquals(true, choix.veilleActive)
        assertEquals(Decision.REFUSEE, choix.politique[FamilleLicence.COPYLEFT_FORT])
        assertEquals(Decision.ACCEPTEE, choix.politique[FamilleLicence.PERMISSIVE])
    }
}
