package dz.estin.almany.licentaire

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import dz.estin.almany.licentaire.data.reglages.Reglages
import dz.estin.almany.licentaire.ui.NavigationLicentaire
import dz.estin.almany.licentaire.ui.theme.ThemeLicentaire
import dz.estin.almany.licentaire.viewmodel.Fabriques

/** Seule activité de l'application : les écrans sont des fonctions Compose. */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val conteneur = (application as LicentaireApplication).conteneur
        setContent {
            val reglages by conteneur.reglages.reglages.collectAsStateWithLifecycle(Reglages())
            val fabriques = remember { Fabriques(conteneur) }
            ThemeLicentaire(reglages.theme) {
                val navigateur = rememberNavController()
                NavigationLicentaire(navigateur, fabriques)
            }
        }
    }
}
