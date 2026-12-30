package dz.estin.almany.licentaire.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import dz.estin.almany.licentaire.data.reglages.ChoixTheme

private val LocalThemeSombre = staticCompositionLocalOf { false }

/** Titres plus serrés et plus gras que la valeur par défaut, pour bien séparer titres et contenu. */
private val Typographie = Typography().run {
    copy(
        headlineMedium = headlineMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.02).em),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.01).em),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold),
    )
}

/** Vrai si ce choix donne un thème sombre en ce moment. */
@Composable
@ReadOnlyComposable
fun ChoixTheme.estSombre(): Boolean = when (this) {
    ChoixTheme.SYSTEME -> isSystemInDarkTheme()
    ChoixTheme.CLAIR -> false
    ChoixTheme.SOMBRE -> true
}

@Composable
fun ThemeLicentaire(sombre: Boolean = isSystemInDarkTheme(), contenu: @Composable () -> Unit) {
    CompositionLocalProvider(LocalThemeSombre provides sombre) {
        MaterialTheme(
            colorScheme = if (sombre) CouleursSombres else CouleursClaires,
            typography = Typographie,
        ) {
            // Ce fond reste visible entre deux écrans.
            Surface(color = MaterialTheme.colorScheme.background, content = contenu)
        }
    }
}

/** Couleur de la famille dans le thème en cours. */
val FamilleLicence.couleur: Color
    @Composable @ReadOnlyComposable
    get() = couleur(LocalThemeSombre.current)
