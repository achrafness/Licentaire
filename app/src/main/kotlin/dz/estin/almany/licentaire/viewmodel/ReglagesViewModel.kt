package dz.estin.almany.licentaire.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dz.estin.almany.licentaire.coeur.inventaire.Decision
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import dz.estin.almany.licentaire.data.reglages.ChoixTheme
import dz.estin.almany.licentaire.data.reglages.Reglages
import dz.estin.almany.licentaire.data.reglages.ReglagesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReglagesViewModel(private val repository: ReglagesRepository) : ViewModel() {

    val reglages: StateFlow<Reglages> = repository.reglages
        .stateIn(viewModelScope, SharingStarted.Eagerly, Reglages())

    fun choisirTheme(theme: ChoixTheme) {
        viewModelScope.launch { repository.choisirTheme(theme) }
    }

    fun decider(famille: FamilleLicence, decision: Decision) {
        viewModelScope.launch { repository.decider(famille, decision) }
    }
}
