package dz.estin.almany.licentaire.veille

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/** Met en route ou arrête la vérification hebdomadaire. */
interface PlanificateurVeille {
    fun programmer()
    fun arreter()
}

class PlanificateurWorkManager(private val contexte: Context) : PlanificateurVeille {

    override fun programmer() {
        val demande = PeriodicWorkRequestBuilder<VeilleWorker>(INTERVALLE_JOURS, TimeUnit.DAYS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            // L'inventaire vient d'être fait : la première vérification attend une semaine.
            .setInitialDelay(INTERVALLE_JOURS, TimeUnit.DAYS)
            .build()
        WorkManager.getInstance(contexte)
            .enqueueUniquePeriodicWork(NOM, ExistingPeriodicWorkPolicy.KEEP, demande)
    }

    override fun arreter() {
        WorkManager.getInstance(contexte).cancelUniqueWork(NOM)
    }

    companion object {
        const val NOM = "veille-licences"
        private const val INTERVALLE_JOURS = 7L
    }
}
