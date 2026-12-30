package dz.estin.almany.licentaire.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dz.estin.almany.licentaire.coeur.inventaire.Comparaison
import dz.estin.almany.licentaire.coeur.inventaire.Inventaire
import dz.estin.almany.licentaire.coeur.inventaire.comparer
import dz.estin.almany.licentaire.repository.InventaireRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

sealed interface ComparaisonEtat {
    data object Chargement : ComparaisonEtat

    /** Il faut au moins deux inventaires. */
    data object PasAssez : ComparaisonEtat

    data class Pret(
        val inventaires: List<Inventaire>,
        val ancien: Inventaire,
        val recent: Inventaire,
        val comparaison: Comparaison,
    ) : ComparaisonEtat
}

class ComparaisonViewModel(repository: InventaireRepository) : ViewModel() {

    private data class Choix(val ancien: Long? = null, val recent: Long? = null)

    private val choix = MutableStateFlow(Choix())

    val etat: StateFlow<ComparaisonEtat> = combine(repository.inventaires, choix) { liste, choix ->
        if (liste.size < 2) return@combine ComparaisonEtat.PasAssez
        // La liste va du plus récent au plus ancien. Par défaut, on compare avec le même projet s'il existe.
        val recent = liste.firstOrNull { it.id == choix.recent } ?: liste.first()
        val autres = liste.filter { it.id != recent.id }
        val ancien = liste.firstOrNull { it.id == choix.ancien }
            ?: autres.firstOrNull { it.nomProjet == recent.nomProjet }
            ?: autres.first()
        ComparaisonEtat.Pret(liste, ancien, recent, comparer(ancien, recent))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(DELAI_ARRET_MS), ComparaisonEtat.Chargement)

    fun choisirAncien(id: Long) {
        choix.value = choix.value.copy(ancien = id)
    }

    fun choisirRecent(id: Long) {
        choix.value = choix.value.copy(recent = id)
    }
}
