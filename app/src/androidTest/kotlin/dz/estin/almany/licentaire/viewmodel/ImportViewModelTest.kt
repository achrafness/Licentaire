package dz.estin.almany.licentaire.viewmodel

import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import dz.estin.almany.licentaire.ConteneurDeTest
import dz.estin.almany.licentaire.coeur.analyse.ManifesteIllisible.Defaut
import dz.estin.almany.licentaire.data.fichiers.DocumentLu
import dz.estin.almany.licentaire.data.fichiers.DocumentTrouve
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ImportViewModelTest {

    @get:Rule
    val principal = RegleMain()

    private lateinit var conteneur: ConteneurDeTest
    private lateinit var modele: ImportViewModel
    private val adresse: Uri = Uri.parse("content://essai/fichier")

    @Before
    fun preparer() {
        conteneur = ConteneurDeTest(ApplicationProvider.getApplicationContext())
        modele = ImportViewModel(conteneur.documents, conteneur.inventaires)
    }

    @After
    fun fermer() = conteneur.close()

    private fun ouvrir(nom: String, contenu: String): ImportEtat {
        conteneur.documents.fichiers[adresse] = DocumentLu(nom, contenu)
        modele.ouvrirFichier(adresse)
        return modele.etat.value
    }

    @Test
    fun du_fichier_choisi_a_l_inventaire_enregistre() = runTest {
        val apercu = ouvrir("package.json", ConteneurDeTest.PACKAGE) as ImportEtat.Apercu
        assertEquals("boutique", apercu.nomProjet)
        assertEquals(4, apercu.analyse.dependances.size)

        modele.renommer("  Ma boutique ")
        modele.lancerRecherche()
        val termine = modele.etat.first { it is ImportEtat.Termine } as ImportEtat.Termine
        assertEquals("Ma boutique", conteneur.inventaires.observer(termine.id).first()?.nomProjet)
    }

    @Test
    fun chaque_probleme_a_son_explication() {
        assertEquals(ImportEtat.Choix(ErreurImport.FormatNonPrisEnCharge), ouvrir("notes.txt", "texte"))
        assertEquals(ImportEtat.Choix(ErreurImport.AucuneDependance), ouvrir("package.json", "{}"))
        assertEquals(
            ImportEtat.Choix(ErreurImport.ContenuInvalide(Defaut.JSON_INVALIDE)),
            ouvrir("package.json", "{ pas du json"),
        )

        modele.ouvrirFichier(Uri.parse("content://essai/absent"))
        assertEquals(ImportEtat.Choix(ErreurImport.FichierIllisible), modele.etat.value)
    }

    @Test
    fun un_dossier_peut_contenir_zero_un_ou_plusieurs_projets() {
        val racine = Uri.parse("content://essai/dossier")
        modele.ouvrirDossier(racine)
        assertEquals(ImportEtat.Choix(ErreurImport.DossierSansFichier), modele.etat.value)

        conteneur.documents.fichiers[adresse] = DocumentLu("package.json", ConteneurDeTest.PACKAGE)
        val trouve = DocumentTrouve(adresse, "package.json", "web/package.json")
        conteneur.documents.dossiers[racine] = listOf(trouve)
        modele.ouvrirDossier(racine)
        assertTrue(modele.etat.value is ImportEtat.Apercu)

        conteneur.documents.dossiers[racine] = listOf(trouve, trouve.copy(chemin = "api/package.json"))
        modele.ouvrirDossier(racine)
        assertEquals(2, (modele.etat.value as ImportEtat.ChoixDansDossier).trouves.size)
    }

    @Test
    fun recommencer_revient_au_choix_du_fichier() {
        ouvrir("package.json", ConteneurDeTest.PACKAGE)
        modele.recommencer()
        assertEquals(ImportEtat.Choix(), modele.etat.value)
    }
}
