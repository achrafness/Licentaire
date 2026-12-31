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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dz.estin.almany.licentaire.R

// Le sceau tient dans une grille de 12 sur 12. Le passage en forme de L est large de 2.
private const val GRILLE = 12f
private const val GAUCHE = 3f
private const val LARGEUR = 2f
private const val HAUT = 2f
private const val BAS = 9f
private const val LONGUEUR = 7f

/** Le sceau dans un carré de côté [cote]. À 0 il est fermé ; à 1 le L est ouvert et sort par la droite. */
internal fun cheminDuSceau(cote: Float, avancement: Float = 1f): Path {
    val u = cote / GRILLE
    val parcours = avancement.coerceIn(0f, 1f) * 2 * LONGUEUR
    val descente = parcours.coerceAtMost(LONGUEUR)
    val sortie = parcours - descente
    val disque = Path().apply { addOval(Rect(Offset.Zero, Size(cote, cote))) }
    val passage = Path().apply {
        addRect(Rect(GAUCHE * u, HAUT * u, (GAUCHE + LARGEUR) * u, (HAUT + descente) * u))
        if (sortie > 0f) {
            val debut = GAUCHE + LARGEUR
            addRect(Rect(GAUCHE * u, (BAS - LARGEUR) * u, (debut + sortie) * u, BAS * u))
        }
    }
    return Path.combine(PathOperation.Difference, disque, passage)
}

/**
 * Le logo : un sceau ouvert. Le L, coupé dans le disque, sort par la droite.
 *
 * @param avancement de 0 à 1. Le sceau s'ouvre peu à peu : le logo sert aussi d'indicateur pendant la recherche
 * des licences.
 */
@Composable
internal fun Logo(
    modifier: Modifier = Modifier,
    couleur: Color = MaterialTheme.colorScheme.primary,
    avancement: Float = 1f,
) {
    Canvas(modifier.aspectRatio(1f)) { drawPath(cheminDuSceau(size.minDimension, avancement), couleur) }
}

/** Le logo et le nom de l'application. */
@Composable
fun NomEtLogo(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Logo(Modifier.height(32.dp))
        Text(stringResource(R.string.app_nom), style = MaterialTheme.typography.headlineSmall)
    }
}
