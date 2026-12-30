package dz.estin.almany.licentaire.veille

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import dz.estin.almany.licentaire.MainActivity
import dz.estin.almany.licentaire.R
import dz.estin.almany.licentaire.coeur.inventaire.Changement

/** Prévient que la licence d'une ou de plusieurs bibliothèques a changé. */
class NotificationVeille(private val contexte: Context) {

    fun afficher(inventaireId: Long, changements: List<Changement>) {
        val gestionnaire = NotificationManagerCompat.from(contexte)
        gestionnaire.createNotificationChannel(
            NotificationChannelCompat.Builder(CANAL, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(contexte.getString(R.string.veille_canal))
                .build(),
        )
        if (!autorisee()) return

        val details = changements.joinToString("\n") {
            contexte.getString(R.string.veille_changement, it.nom, it.avant.resumeLicence, it.apres.resumeLicence)
        }
        val titre = contexte.resources.getQuantityString(R.plurals.veille_titre, changements.size, changements.size)
        val notification = NotificationCompat.Builder(contexte, CANAL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(titre)
            .setContentText(details.lineSequence().first())
            .setStyle(NotificationCompat.BigTextStyle().bigText(details))
            .setContentIntent(ouvrirInventaire(inventaireId))
            .setAutoCancel(true)
            .build()
        gestionnaire.notify(IDENTIFIANT, notification)
    }

    /** Depuis Android 13, l'utilisateur doit accepter les notifications. */
    private fun autorisee(): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(contexte, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED

    private fun ouvrirInventaire(id: Long): PendingIntent {
        val intention = Intent(contexte, MainActivity::class.java)
            .putExtra(MainActivity.EXTRA_INVENTAIRE, id)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        return PendingIntent.getActivity(
            contexte, 0, intention, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private companion object {
        const val CANAL = "veille"
        const val IDENTIFIANT = 1
    }
}
