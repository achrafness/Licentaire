package dz.estin.almany.licentaire

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import dz.estin.almany.licentaire.data.local.BaseLicentaire
import dz.estin.almany.licentaire.data.reglages.ReglagesRepository
import dz.estin.almany.licentaire.repository.InventaireRepository
import dz.estin.almany.licentaire.repository.LicenceRepository
import dz.estin.almany.licentaire.ui.textes.Textes
import dz.estin.almany.licentaire.veille.PlanificateurVeille
import java.io.File

/** Les vraies classes de l'application, autour d'un faux registre et d'un faux sélecteur de fichiers. */
class ConteneurDeTest(contexte: Context) : Conteneur, AutoCloseable {
    private val base = Room.inMemoryDatabaseBuilder(contexte, BaseLicentaire::class.java).build()
    private val fichierReglages = File.createTempFile("reglages", ".preferences_pb", contexte.cacheDir)

    val source = FausseSource("react" to "MIT", "qs" to null, "ffmpeg-static" to "GPL-3.0-or-later", "vite" to "MIT")

    override val documents = FauxDocuments()
    override val inventaires = InventaireRepository(
        base.inventaires(),
        LicenceRepository(source, base.licencesConnues()),
    )
    override val reglages = ReglagesRepository(PreferenceDataStoreFactory.create { fichierReglages })
    override val planificateur = FauxPlanificateur()
    override val textes = Textes(contexte)

    /** Le registre sera interrogé de nouveau, même pour une version déjà connue. */
    suspend fun oublierLicences() = base.licencesConnues().vider()

    override fun close() {
        base.close()
        fichierReglages.delete()
    }

    companion object {
        const val PACKAGE = """{"name":"boutique","dependencies":{"react":"19.0.0","qs":"0.6.6",
            "ffmpeg-static":"5.2.0"},"devDependencies":{"vite":"6.0.1"}}"""
    }
}

class FauxPlanificateur : PlanificateurVeille {
    var actif = false

    override fun programmer() {
        actif = true
    }

    override fun arreter() {
        actif = false
    }
}
