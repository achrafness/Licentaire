package dz.estin.almany.licentaire.viewmodel

import android.content.res.Resources
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dz.estin.almany.licentaire.coeur.export.ExportJson
import dz.estin.almany.licentaire.coeur.inventaire.EtatRecherche
import dz.estin.almany.licentaire.coeur.inventaire.Inventaire
import dz.estin.almany.licentaire.coeur.inventaire.Ligne
import dz.estin.almany.licentaire.coeur.inventaire.PointAVerifier
import dz.estin.almany.licentaire.coeur.inventaire.Politique
import dz.estin.almany.licentaire.coeur.inventaire.pointsAVerifier
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import dz.estin.almany.licentaire.data.fichiers.DocumentInaccessible
import dz.estin.almany.licentaire.data.fichiers.Documents
import dz.estin.almany.licentaire.data.reglages.ReglagesRepository
import dz.estin.almany.licentaire.repository.InventaireRepository
import dz.estin.almany.licentaire.ui.textes.Textes
import dz.estin.almany.licentaire.ui.textes.resumer
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Ce que l'utilisateur a choisi d'afficher. `famille == null` veut dire « toutes ». */
data class Filtre(
    val texte: String = "",
    val famille: FamilleLicence? = null,
    val seulementAVerifier: Boolean = false,
) {
    val actif: Boolean get() = texte.isNotBlank() || famille != null || seulementAVerifier
}

data class LigneAffichee(val ligne: Ligne, val points: List<PointAVerifier>)

sealed interface InventaireEtat {
    data object Chargement : InventaireEtat

    /** L'inventaire a été supprimé. */
    data object Absent : InventaireEtat

    data class Pret(
        val inventaire: Inventaire,
        val filtre: Filtre,
        val lignes: List<LigneAffichee>,
        val nombreAVerifier: Int,
        val nombreSansReponse: Int,
        val rechercheEnCours: Boolean,
    ) : InventaireEtat
}

/** Messages brefs, affichés une seule fois. */
enum class MessageInventaire { EXPORT_REUSSI, EXPORT_IMPOSSIBLE, TOUJOURS_SANS_RESEAU }

class InventaireViewModel(
    private val id: Long,
    private val inventaires: InventaireRepository,
    private val reglages: ReglagesRepository,
    private val documents: Documents,
    private val textes: Textes,
) : ViewModel() {

    private val filtre = MutableStateFlow(Filtre())
    private val rechercheEnCours = MutableStateFlow(false)
    private val _messages = Channel<MessageInventaire>(Channel.BUFFERED)
    val messages: Flow<MessageInventaire> = _messages.receiveAsFlow()

    val etat: StateFlow<InventaireEtat> = combine(
        inventaires.observer(id), reglages.reglages, filtre, rechercheEnCours,
    ) { inventaire, choix, filtre, enCours ->
        if (inventaire == null) InventaireEtat.Absent else preparer(inventaire, choix.politique, filtre, enCours)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(DELAI_ARRET_MS), InventaireEtat.Chargement)

    private fun preparer(
        inventaire: Inventaire,
        politique: Politique,
        filtre: Filtre,
        enCours: Boolean,
    ): InventaireEtat.Pret {
        val toutes = inventaire.lignes.map { LigneAffichee(it, it.pointsAVerifier(politique)) }
        val ressources by lazy { textes.ressources }
        return InventaireEtat.Pret(
            inventaire = inventaire,
            filtre = filtre,
            lignes = toutes.filter { it.correspond(filtre) { ressources } }.sortedWith(ORDRE),
            nombreAVerifier = toutes.count { it.points.isNotEmpty() },
            nombreSansReponse = inventaire.lignes.count { it.recherche.etat == EtatRecherche.INDISPONIBLE },
            rechercheEnCours = enCours,
        )
    }

    /** Le texte est cherché dans ce que l'utilisateur voit : « propriétaire » en français, « proprietary » en anglais. */
    private fun LigneAffichee.correspond(filtre: Filtre, ressources: () -> Resources): Boolean {
        val texte = filtre.texte.trim().lowercase()
        return (texte.isEmpty() || texte in "${ligne.dependance.nom} ${ressources().resumer(ligne)}".lowercase()) &&
            (filtre.famille == null || ligne.famille == filtre.famille) &&
            (!filtre.seulementAVerifier || points.isNotEmpty())
    }

    fun chercher(texte: String) = filtre.update { it.copy(texte = texte) }

    /** Choisir une seconde fois la même famille enlève le filtre. */
    fun choisirFamille(famille: FamilleLicence) =
        filtre.update { it.copy(famille = famille.takeIf { choix -> choix != it.famille }) }

    fun basculerAVerifier() = filtre.update { it.copy(seulementAVerifier = !it.seulementAVerifier) }

    fun effacerFiltre() = filtre.update { Filtre() }

    fun completer() {
        if (rechercheEnCours.value) return
        rechercheEnCours.value = true
        viewModelScope.launch {
            val completees = try {
                inventaires.completer(id)
            } finally {
                rechercheEnCours.value = false
            }
            // Le message part quand la recherche est vraiment finie : l'utilisateur peut relancer aussitôt.
            if (completees.isEmpty()) _messages.send(MessageInventaire.TOUJOURS_SANS_RESEAU)
        }
    }

    fun exporter(uri: Uri) {
        viewModelScope.launch {
            val inventaire = inventaires.observer(id).first() ?: return@launch
            val politique = reglages.reglages.first().politique
            val message = try {
                documents.ecrire(uri, ExportJson.ecrire(inventaire, politique))
                MessageInventaire.EXPORT_REUSSI
            } catch (_: DocumentInaccessible) {
                MessageInventaire.EXPORT_IMPOSSIBLE
            }
            _messages.send(message)
        }
    }

    private companion object {
        /** Les lignes à vérifier d'abord, la plus urgente en tête, puis l'ordre alphabétique. */
        val ORDRE = compareBy<LigneAffichee>(
            { it.points.firstOrNull()?.ordinal ?: Int.MAX_VALUE },
            { it.ligne.dependance.nom.lowercase() },
        )
    }
}
