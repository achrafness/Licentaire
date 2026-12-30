package dz.estin.almany.licentaire.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dz.estin.almany.licentaire.coeur.inventaire.Correction
import dz.estin.almany.licentaire.coeur.inventaire.Ligne
import dz.estin.almany.licentaire.coeur.inventaire.PointAVerifier
import dz.estin.almany.licentaire.coeur.inventaire.pointsAVerifier
import dz.estin.almany.licentaire.data.reglages.ReglagesRepository
import dz.estin.almany.licentaire.repository.InventaireRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DetailEtat {
    data object Chargement : DetailEtat
    data object Absent : DetailEtat
    data class Pret(val ligne: Ligne, val points: List<PointAVerifier>) : DetailEtat
}

class DetailViewModel(
    private val inventaireId: Long,
    private val cle: String,
    private val inventaires: InventaireRepository,
    reglages: ReglagesRepository,
) : ViewModel() {

    val etat: StateFlow<DetailEtat> =
        combine(inventaires.observer(inventaireId), reglages.reglages) { inventaire, choix ->
            val ligne = inventaire?.lignes?.firstOrNull { it.dependance.cle == cle }
            if (ligne == null) DetailEtat.Absent else DetailEtat.Pret(ligne, ligne.pointsAVerifier(choix.politique))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(DELAI_ARRET_MS), DetailEtat.Chargement)

    /** Une licence vide n'est pas une correction : elle est ignorée. */
    fun corriger(licence: String, note: String) {
        if (licence.isBlank()) return
        viewModelScope.launch { inventaires.corriger(inventaireId, cle, Correction(licence.trim(), note.trim())) }
    }

    fun retirerCorrection() {
        viewModelScope.launch { inventaires.corriger(inventaireId, cle, correction = null) }
    }
}
