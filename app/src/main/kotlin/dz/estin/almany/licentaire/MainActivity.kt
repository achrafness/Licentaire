package dz.estin.almany.licentaire

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import dz.estin.almany.licentaire.viewmodel.Fabriques

/** Seule activité de l'application : les écrans sont des fonctions Compose. */
class MainActivity : ComponentActivity() {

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
            ThemeLicentaire(reglages.theme) {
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
