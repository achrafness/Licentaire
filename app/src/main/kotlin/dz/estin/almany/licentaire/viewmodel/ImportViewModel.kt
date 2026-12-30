package dz.estin.almany.licentaire.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dz.estin.almany.licentaire.coeur.analyse.Analyseurs
import dz.estin.almany.licentaire.coeur.analyse.ManifesteIllisible
import dz.estin.almany.licentaire.coeur.analyse.ResultatAnalyse
import dz.estin.almany.licentaire.data.fichiers.DocumentInaccessible
import dz.estin.almany.licentaire.data.fichiers.DocumentLu
import dz.estin.almany.licentaire.data.fichiers.DocumentTrouve
import dz.estin.almany.licentaire.data.fichiers.Documents
import dz.estin.almany.licentaire.repository.InventaireRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Raison pour laquelle l'import n'a pas abouti. L'écran la traduit en phrase. */
sealed interface ErreurImport {
    data object FormatNonPrisEnCharge : ErreurImport
    data object FichierTropGros : ErreurImport
    data object FichierIllisible : ErreurImport
    data object AucuneDependance : ErreurImport
    data object DossierSansFichier : ErreurImport

    /** @property explication phrase écrite par l'analyseur. */
    data class ContenuInvalide(val explication: String) : ErreurImport
}

/** Étapes de l'import, dans l'ordre. */
sealed interface ImportEtat {
    data class Choix(val erreur: ErreurImport? = null) : ImportEtat
    data class ChoixDansDossier(val trouves: List<DocumentTrouve>) : ImportEtat
    data class Apercu(val nomFichier: String, val nomProjet: String, val analyse: ResultatAnalyse) : ImportEtat
    data class Recherche(val traitees: Int, val total: Int) : ImportEtat
    data class Termine(val id: Long) : ImportEtat
}

class ImportViewModel(
    private val documents: Documents,
    private val inventaires: InventaireRepository,
) : ViewModel() {

    private val _etat = MutableStateFlow<ImportEtat>(ImportEtat.Choix())
    val etat: StateFlow<ImportEtat> = _etat.asStateFlow()

    private var recherche: Job? = null

    fun ouvrirFichier(uri: Uri) = avecErreurs { analyser(documents.lire(uri)) }

    fun ouvrirDossier(uri: Uri) = avecErreurs {
        val trouves = documents.chercher(uri)
        when (trouves.size) {
            0 -> _etat.value = ImportEtat.Choix(ErreurImport.DossierSansFichier)
            1 -> analyser(documents.lire(trouves.single().uri))
            else -> _etat.value = ImportEtat.ChoixDansDossier(trouves)
        }
    }

    /** Exemple fourni avec l'application, pour l'essayer sans avoir de projet sous la main. */
    fun ouvrirExemple(nom: String, contenu: String) = analyser(DocumentLu(nom, contenu))

    private fun analyser(document: DocumentLu) {
        val analyseur = Analyseurs.pour(document.nom)
        if (analyseur == null) {
            _etat.value = ImportEtat.Choix(ErreurImport.FormatNonPrisEnCharge)
            return
        }
        _etat.value = try {
            val analyse = analyseur.analyser(document.contenu)
            if (analyse.dependances.isEmpty()) {
                ImportEtat.Choix(ErreurImport.AucuneDependance)
            } else {
                ImportEtat.Apercu(analyseur.nomFichier, analyse.nomProjet.orEmpty(), analyse)
            }
        } catch (e: ManifesteIllisible) {
            ImportEtat.Choix(ErreurImport.ContenuInvalide(e.message.orEmpty()))
        }
    }

    fun renommer(nom: String) = _etat.update { if (it is ImportEtat.Apercu) it.copy(nomProjet = nom) else it }

    fun lancerRecherche() {
        val apercu = _etat.value as? ImportEtat.Apercu ?: return
        val total = apercu.analyse.dependances.size
        _etat.value = ImportEtat.Recherche(traitees = 0, total)
        recherche = viewModelScope.launch {
            val id = inventaires.creer(
                nomProjet = apercu.nomProjet.trim().ifEmpty { apercu.nomFichier },
                nomFichier = apercu.nomFichier,
                analyse = apercu.analyse,
                progression = { traitees -> _etat.value = ImportEtat.Recherche(traitees, total) },
            )
            _etat.value = ImportEtat.Termine(id)
        }
    }

    /** Revient au choix du fichier et arrête une recherche en cours. */
    fun recommencer() {
        recherche?.cancel()
        _etat.value = ImportEtat.Choix()
    }

    private fun avecErreurs(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (e: DocumentInaccessible) {
                _etat.value = ImportEtat.Choix(
                    when (e.raison) {
                        DocumentInaccessible.Raison.TROP_GROS -> ErreurImport.FichierTropGros
                        else -> ErreurImport.FichierIllisible
                    },
                )
            }
        }
    }
}
