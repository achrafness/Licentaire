package dz.estin.almany.licentaire.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dz.estin.almany.licentaire.coeur.inventaire.Inventaire
import dz.estin.almany.licentaire.coeur.inventaire.Politique
import dz.estin.almany.licentaire.coeur.inventaire.pointsAVerifier
import dz.estin.almany.licentaire.coeur.inventaire.repartition
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import dz.estin.almany.licentaire.data.reglages.ReglagesRepository
import dz.estin.almany.licentaire.repository.InventaireRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Une ligne de l'écran d'accueil. */
data class ResumeInventaire(val inventaire: Inventaire, val nombreAVerifier: Int)

/** Total affiché en haut de l'accueil. */
data class Bilan(
    val projets: Int,
    val bibliotheques: Int,
    val aVerifier: Int,
    val repartition: Map<FamilleLicence, Int>,
)

sealed interface AccueilEtat {
    data object Chargement : AccueilEtat

    /** @property inventaires du plus récent au plus ancien. */
    data class Pret(val inventaires: List<ResumeInventaire>) : AccueilEtat {
        /** Un projet importé plusieurs fois ne compte qu'une fois, avec son dernier inventaire. */
        val bilan: Bilan = inventaires.distinctBy { it.inventaire.nomProjet }.let { derniers ->
            val lignes = derniers.flatMap { it.inventaire.lignes }
            Bilan(
                projets = derniers.size,
                bibliotheques = lignes.size,
                aVerifier = derniers.sumOf(ResumeInventaire::nombreAVerifier),
                repartition = lignes.repartition(),
            )
        }
    }
}

class AccueilViewModel(
    private val inventaires: InventaireRepository,
    reglages: ReglagesRepository,
) : ViewModel() {

    /**
     * L'ancienne liste est oubliée quand l'accueil n'est plus affiché : sinon, après un premier import, elle
     * serait encore vide au retour et l'écran montrerait un instant « Quelles licences utilise votre projet ? ».
     */
    val etat: StateFlow<AccueilEtat> = combine(inventaires.inventaires, reglages.reglages) { liste, choix ->
        AccueilEtat.Pret(liste.map { ResumeInventaire(it, it.nombreAVerifier(choix.politique)) })
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(DELAI_ARRET_MS, replayExpirationMillis = 0),
        AccueilEtat.Chargement,
    )

    fun supprimer(id: Long) {
        viewModelScope.launch { inventaires.supprimer(id) }
    }

    private fun Inventaire.nombreAVerifier(politique: Politique) =
        lignes.count { it.pointsAVerifier(politique).isNotEmpty() }
}

/** Garde les données chargées pendant une rotation de l'écran, puis arrête la lecture de la base. */
internal const val DELAI_ARRET_MS = 5_000L
