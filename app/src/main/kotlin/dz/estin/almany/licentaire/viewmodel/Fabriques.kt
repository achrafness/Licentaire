package dz.estin.almany.licentaire.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dz.estin.almany.licentaire.Conteneur

/** Donne à chaque ViewModel les objets dont il a besoin. */
class Fabriques(private val conteneur: Conteneur) {

    val accueil: ViewModelProvider.Factory = viewModelFactory {
        initializer { AccueilViewModel(conteneur.inventaires, conteneur.reglages) }
    }

    val import: ViewModelProvider.Factory = viewModelFactory {
        initializer { ImportViewModel(conteneur.documents, conteneur.inventaires) }
    }

    val comparaison: ViewModelProvider.Factory = viewModelFactory {
        initializer { ComparaisonViewModel(conteneur.inventaires) }
    }

    val reglages: ViewModelProvider.Factory = viewModelFactory {
        initializer { ReglagesViewModel(conteneur.reglages, conteneur.planificateur) }
    }

    fun inventaire(id: Long): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            InventaireViewModel(
                id, conteneur.inventaires, conteneur.reglages, conteneur.documents, conteneur.textes,
            )
        }
    }

    fun detail(inventaireId: Long, cle: String): ViewModelProvider.Factory = viewModelFactory {
        initializer { DetailViewModel(inventaireId, cle, conteneur.inventaires, conteneur.reglages) }
    }
}
