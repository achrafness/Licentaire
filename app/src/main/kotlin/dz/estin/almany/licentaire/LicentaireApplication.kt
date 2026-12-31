package dz.estin.almany.licentaire

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import dz.estin.almany.licentaire.data.fichiers.Documents
import dz.estin.almany.licentaire.data.fichiers.DocumentsAndroid
import dz.estin.almany.licentaire.data.local.BaseLicentaire
import dz.estin.almany.licentaire.data.reglages.ReglagesRepository
import dz.estin.almany.licentaire.data.remote.Reseau
import dz.estin.almany.licentaire.repository.InventaireRepository
import dz.estin.almany.licentaire.repository.LicenceRepository
import dz.estin.almany.licentaire.ui.textes.Textes
import dz.estin.almany.licentaire.veille.PlanificateurVeille
import dz.estin.almany.licentaire.veille.PlanificateurWorkManager

private val Context.stockageReglages by preferencesDataStore(name = "reglages")

/**
 * Objets partagés par toute l'application.
 *
 * Le projet est petit : une classe écrite à la main suffit, sans bibliothèque d'injection.
 */
interface Conteneur {
    val inventaires: InventaireRepository
    val reglages: ReglagesRepository
    val documents: Documents
    val planificateur: PlanificateurVeille
    val textes: Textes
}

class ConteneurAndroid(contexte: Context) : Conteneur {
    private val base by lazy { BaseLicentaire.ouvrir(contexte) }
    private val registres by lazy {
        Reseau.registres(Reseau.client(contexte.cacheDir, agent = "Licentaire/${BuildConfig.VERSION_NAME}"))
    }

    override val inventaires by lazy {
        InventaireRepository(base.inventaires(), LicenceRepository(registres, base.licencesConnues()))
    }
    override val reglages by lazy { ReglagesRepository(contexte.stockageReglages) }
    override val documents by lazy { DocumentsAndroid(contexte.contentResolver) }
    override val planificateur by lazy { PlanificateurWorkManager(contexte) }
    override val textes = Textes(contexte)
}

open class LicentaireApplication : Application() {
    open val conteneur: Conteneur by lazy { ConteneurAndroid(this) }
}
