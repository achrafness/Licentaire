package dz.estin.almany.licentaire.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import dz.estin.almany.licentaire.ApplicationDeTest
import dz.estin.almany.licentaire.MainActivity
import dz.estin.almany.licentaire.data.reglages.ChoixLangue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Joue les gestes d'un utilisateur dans l'application entière. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class ParcoursTest {

    @get:Rule
    val ecran = createAndroidComposeRule<MainActivity>()

    private val conteneur = ApplicationProvider.getApplicationContext<ApplicationDeTest>().conteneur

    /** Les textes attendus sont en français, quelle que soit la langue du téléphone. */
    @Before
    fun preparer() = runBlocking {
        conteneur.inventaires.inventaires.first().forEach { conteneur.inventaires.supprimer(it.id) }
        parler(ChoixLangue.FRANCAIS)
    }

    @After
    fun rendreLaLangue() = parler(ChoixLangue.SYSTEME)

    private fun parler(langue: ChoixLangue) = ecran.runOnUiThread { langue.appliquer() }

    private fun attendre(texte: String) = ecran.waitUntilAtLeastOneExists(hasText(texte), ATTENTE)

    private fun toucher(texte: String) {
        attendre(texte)
        ecran.onNodeWithText(texte).performClick()
    }

    private fun importerExemple() {
        toucher("Essayer avec un exemple")
        toucher("Chercher les licences")
        attendre("Chercher un nom ou une licence")
    }

    @Test
    fun de_l_exemple_a_la_correction_d_une_licence_manquante() {
        importerExemple()
        ecran.onNodeWithText("Chercher un nom ou une licence").performTextInput("qs")
        // Le champ de recherche contient aussi « qs » : on touche la ligne de la liste.
        ecran.onNode(hasText("qs") and hasSetTextAction().not()).performClick()
        attendre("À vérifier")

        ecran.onNodeWithText("Licence").performScrollTo().performTextInput("BSD-3-Clause")
        ecran.onNodeWithText("Enregistrer").performScrollTo().performClick()
        attendre("Retirer la correction")

        val inventaire = runBlocking { conteneur.inventaires.inventaires.first().single() }
        assertEquals("BSD-3-Clause", inventaire.lignes.single { it.dependance.nom == "qs" }.resumeLicence)
    }

    @Test
    fun supprimer_un_inventaire_demande_une_confirmation() {
        importerExemple()
        ecran.onNodeWithContentDescription("Retour").performClick()
        attendre("Nouvel inventaire")
        ecran.onNodeWithContentDescription("Supprimer l’inventaire boutique-exemple").performClick()
        toucher("Annuler")
        ecran.onNodeWithText("boutique-exemple").assertIsDisplayed()

        ecran.onNodeWithContentDescription("Supprimer l’inventaire boutique-exemple").performClick()
        toucher("Supprimer")
        attendre("Quelles licences utilise votre projet ?")
    }

    @Test
    fun la_veille_est_arretee_tant_que_l_utilisateur_ne_l_active_pas() {
        ecran.onNodeWithContentDescription("Réglages").performClick()
        attendre("Veille hebdomadaire")
        assertEquals(false, conteneur.planificateur.actif)

        ecran.onNode(isToggleable()).performScrollTo().performClick()
        ecran.waitUntil(ATTENTE) { conteneur.planificateur.actif }
        assertTrue(runBlocking { conteneur.reglages.reglages.first() }.veilleActive)
        ecran.onNode(isToggleable()).assertIsOn()
    }

    @Test
    fun la_langue_se_choisit_dans_les_reglages_et_change_tout_l_ecran() {
        importerExemple()
        ecran.onNodeWithContentDescription("Retour").performClick()
        attendre("Nouvel inventaire")
        ecran.onNodeWithContentDescription("Réglages").performClick()
        attendre("Langue")
        ecran.onNodeWithText("English").performScrollTo().performClick()
        attendre("Settings")
        ecran.onNodeWithText("English").performScrollTo().assertIsSelected()

        ecran.onNodeWithContentDescription("Back").performClick()
        // L'inventaire existait déjà : ses textes suivent aussi la nouvelle langue.
        attendre("Your inventories")
        ecran.onNodeWithText("10 dependencies in package.json").assertExists()
        ecran.onNodeWithContentDescription("Settings").performClick()
        attendre("Language")
        ecran.onNodeWithText("Français").performScrollTo().performClick()
        attendre("Réglages")
    }

    private companion object {
        const val ATTENTE = 60_000L
    }
}
