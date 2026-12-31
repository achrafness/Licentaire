package dz.estin.almany.licentaire.veille

import android.content.Context
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dz.estin.almany.licentaire.LicentaireApplication

/** Redemande les licences du dernier inventaire et prévient si l'une d'elles a changé. */
class VeilleWorker(contexte: Context, parametres: WorkerParameters) : CoroutineWorker(contexte, parametres) {

    override suspend fun doWork(): Result {
        val inventaires = (applicationContext as LicentaireApplication).conteneur.inventaires
        val id = inventaires.idLePlusRecent() ?: return Result.success()
        val changements = inventaires.reverifier(id)
        if (changements.isNotEmpty()) {
            // Aucun écran n'est ouvert : la langue choisie dans l'application se demande à part.
            NotificationVeille(ContextCompat.getContextForLanguage(applicationContext)).afficher(id, changements)
        }
        return Result.success()
    }
}
