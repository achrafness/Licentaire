package dz.estin.almany.licentaire.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import dz.estin.almany.licentaire.ConteneurDeTest
import dz.estin.almany.licentaire.R
import dz.estin.almany.licentaire.coeur.analyse.AnalyseurPackageJson
import dz.estin.almany.licentaire.coeur.inventaire.Decision
import dz.estin.almany.licentaire.coeur.inventaire.PointAVerifier
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InventaireViewModelTest {

    /** Le vrai fil principal du téléphone, comme dans l'application : la base répond depuis un autre fil. */
    private val ecran = ViewModelStore()
    private lateinit var conteneur: ConteneurDeTest

    @Before
    fun preparer() {
        conteneur = ConteneurDeTest(ApplicationProvider.getApplicationContext())
    }

    @After
    fun fermer() {
        ecran.clear()
        conteneur.close()
    }

    private suspend fun ouvrir(): InventaireViewModel {
        val analyse = AnalyseurPackageJson().analyser(ConteneurDeTest.PACKAGE)
        val id = conteneur.inventaires.creer("Boutique", "package.json", analyse)
        return InventaireViewModel(
            id, conteneur.inventaires, conteneur.reglages, conteneur.documents, conteneur.textes,
        ).also { ecran.put("inventaire", it) }
    }

    private suspend fun InventaireViewModel.attendre(condition: (InventaireEtat.Pret) -> Boolean = { true }) =
        etat.first { it is InventaireEtat.Pret && condition(it) } as InventaireEtat.Pret

    private val InventaireEtat.Pret.noms get() = lignes.map { it.ligne.dependance.nom }

    @Test
    fun les_lignes_a_verifier_sont_en_tete_la_licence_non_renseignee_d_abord() = runBlocking {
        val etat = ouvrir().attendre()
        assertEquals(listOf("qs", "ffmpeg-static", "react", "vite"), etat.noms)
        assertEquals(PointAVerifier.LICENCE_NON_RENSEIGNEE, etat.lignes.first().points.first())
        assertEquals(2, etat.nombreAVerifier)
    }

    @Test
    fun les_filtres_se_combinent_et_s_effacent() = runBlocking {
        val modele = ouvrir()
        modele.chercher("MIT")
        assertEquals(listOf("react", "vite"), modele.attendre { it.filtre.texte == "MIT" }.noms)
        modele.effacerFiltre()
        modele.choisirFamille(FamilleLicence.COPYLEFT_FORT)
        assertEquals(listOf("ffmpeg-static"), modele.attendre { it.filtre.famille != null }.noms)
        modele.choisirFamille(FamilleLicence.COPYLEFT_FORT)
        modele.basculerAVerifier()
        assertEquals(listOf("qs", "ffmpeg-static"), modele.attendre { it.filtre.seulementAVerifier }.noms)
        modele.effacerFiltre()
        assertEquals(4, modele.attendre { !it.filtre.actif }.noms.size)
    }

    @Test
    fun la_recherche_porte_sur_le_texte_affiche_dans_la_langue_de_l_utilisateur() = runBlocking {
        val modele = ouvrir()
        val texte = conteneur.textes.ressources.getString(R.string.licence_non_renseignee)
        modele.chercher(texte.uppercase())
        assertEquals(listOf("qs"), modele.attendre { it.filtre.texte.isNotEmpty() }.noms)
    }

    @Test
    fun changer_la_politique_change_les_points_a_verifier() = runBlocking {
        val modele = ouvrir()
        conteneur.reglages.decider(FamilleLicence.COPYLEFT_FORT, Decision.ACCEPTEE)
        assertEquals(1, modele.attendre { it.nombreAVerifier != 2 }.nombreAVerifier)
    }

    @Test
    fun l_export_ecrit_un_fichier_JSON_ou_explique_l_echec() = runBlocking {
        val modele = ouvrir()
        val adresse = Uri.parse("content://essai/export.json")
        modele.exporter(adresse)
        assertEquals(MessageInventaire.EXPORT_REUSSI, modele.messages.first())
        assertTrue("\"LICENCE_NON_RENSEIGNEE\"" in conteneur.documents.ecrits.getValue(adresse))

        conteneur.documents.refuserEcriture = true
        modele.exporter(adresse)
        assertEquals(MessageInventaire.EXPORT_IMPOSSIBLE, modele.messages.first())
    }

    @Test
    fun sans_reseau_relancer_le_dit_au_lieu_de_se_taire() = runBlocking {
        conteneur.source.reseauCoupe = true
        val modele = ouvrir()
        assertEquals(4, modele.attendre().nombreSansReponse)
        modele.completer()
        assertEquals(MessageInventaire.TOUJOURS_SANS_RESEAU, modele.messages.first())

        conteneur.source.reseauCoupe = false
        modele.completer()
        assertEquals(0, modele.attendre { it.nombreSansReponse == 0 }.nombreSansReponse)
    }
}
