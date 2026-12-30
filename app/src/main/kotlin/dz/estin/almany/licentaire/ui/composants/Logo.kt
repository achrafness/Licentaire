package dz.estin.almany.licentaire.ui.composants

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dz.estin.almany.licentaire.R
import dz.estin.almany.licentaire.ui.theme.CouleursLogo
import dz.estin.almany.licentaire.ui.theme.couleursLogo

// Mêmes proportions que l'icône : un bloc fait 20, l'écart 4 et le bloc du bas 60, sur une hauteur de 68.
private const val HAUTEUR = 68f
private const val LARGEUR = 60f
private const val BLOC = 20f
private const val PAS = 24f
private const val ARRONDI = 6f
private const val NOMBRE_DE_BLOCS = 3

/**
 * Le logo : deux bibliothèques posées sur un projet, qui forment un L.
 *
 * @param avancement de 0 à 1. Les blocs s'allument l'un après l'autre, du bas vers le haut : le logo sert aussi
 * d'indicateur pendant la recherche des licences.
 */
@Composable
internal fun Logo(
    modifier: Modifier = Modifier,
    couleurs: CouleursLogo = couleursLogo,
    avancement: Float = 1f,
) {
    val blocs = listOf(couleurs.projet to LARGEUR, couleurs.milieu to BLOC, couleurs.haut to BLOC)
    Canvas(modifier.aspectRatio(LARGEUR / HAUTEUR)) {
        val unite = size.height / HAUTEUR
        blocs.forEachIndexed { rang, (couleur, largeur) ->
            val allume = (avancement * NOMBRE_DE_BLOCS - rang).coerceIn(ETEINT, 1f)
            drawRoundRect(
                color = couleur.copy(alpha = allume),
                topLeft = Offset(0f, (NOMBRE_DE_BLOCS - 1 - rang) * PAS * unite),
                size = Size(largeur * unite, BLOC * unite),
                cornerRadius = CornerRadius(ARRONDI * unite),
            )
        }
    }
}

private const val ETEINT = 0.18f

/** Le logo et le nom de l'application. */
@Composable
fun NomEtLogo(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Logo(Modifier.height(28.dp))
        Text(stringResource(R.string.app_nom), style = MaterialTheme.typography.headlineSmall)
    }
}
