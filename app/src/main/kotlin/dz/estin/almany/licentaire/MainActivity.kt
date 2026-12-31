package dz.estin.almany.licentaire

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import dz.estin.almany.licentaire.data.reglages.Reglages
import dz.estin.almany.licentaire.ui.Destination
import dz.estin.almany.licentaire.ui.NavigationLicentaire
import dz.estin.almany.licentaire.ui.theme.ThemeLicentaire
import dz.estin.almany.licentaire.ui.theme.estSombre
import dz.estin.almany.licentaire.viewmodel.Fabriques

/** Seule activité de l'application : les écrans sont des fonctions Compose. */
class MainActivity : AppCompatActivity() {

    /** Inventaire demandé par une notification, ou `null`. */
    private var inventaireDemande by mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Après une rotation, l'écran ouvert est déjà rétabli : la demande a été traitée.
        if (savedInstanceState == null) lireDemande(intent)

        val conteneur = (application as LicentaireApplication).conteneur
        setContent {
            val reglages by conteneur.reglages.reglages.collectAsStateWithLifecycle(Reglages())
            val fabriques = remember { Fabriques(conteneur) }
            val sombre = reglages.theme.estSombre()
            LaunchedEffect(sombre) { accorderBarresSysteme(sombre) }
            ThemeLicentaire(sombre) {
                val navigateur = rememberNavController()
                NavigationLicentaire(navigateur, fabriques)
                LaunchedEffect(inventaireDemande) {
                    inventaireDemande?.let {
                        navigateur.navigate(Destination.Inventaire(it)) { popUpTo<Destination.Accueil>() }
                        inventaireDemande = null
                    }
                }
            }
        }
    }

    /** Icônes claires sur un thème sombre, foncées sur un thème clair, même si le téléphone a l'autre réglage. */
    private fun accorderBarresSysteme(sombre: Boolean) {
        val style = if (sombre) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        }
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        lireDemande(intent)
    }

    private fun lireDemande(intention: Intent) {
        inventaireDemande = intention.getLongExtra(EXTRA_INVENTAIRE, 0L).takeIf { it > 0 }
    }

    companion object {
        const val EXTRA_INVENTAIRE = "inventaire"
    }
}
