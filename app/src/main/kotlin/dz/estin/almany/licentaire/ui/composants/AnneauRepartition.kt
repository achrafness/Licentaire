package dz.estin.almany.licentaire.ui.composants

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dz.estin.almany.licentaire.R
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import dz.estin.almany.licentaire.ui.theme.couleur

private const val TOUR_COMPLET = 360f
private const val DEPART_EN_HAUT = -90f
private const val ECART_DEGRES = 3f
private val Epaisseur = 14.dp

/** Un arc de l'anneau : début et longueur, en degrés. */
internal data class Arc(val famille: FamilleLicence, val debut: Float, val longueur: Float)

/**
 * Calcule les arcs. Chaque famille reçoit une part égale à son nombre de bibliothèques,
 * moins un petit écart qui sépare les couleurs. Une seule famille fait un tour complet, sans écart.
 */
internal fun calculerArcs(repartition: Map<FamilleLicence, Int>): List<Arc> {
    val total = repartition.values.sum()
    if (total == 0) return emptyList()
    val ecart = if (repartition.size > 1) ECART_DEGRES else 0f
    var debut = DEPART_EN_HAUT
    return repartition.map { (famille, nombre) ->
        val part = TOUR_COMPLET * nombre / total
        // Une très petite part reste visible.
        Arc(famille, debut + ecart / 2, (part - ecart).coerceAtLeast(1f)).also { debut += part }
    }
}

/**
 * Anneau de répartition des familles, avec le nombre total au centre.
 *
 * @param avecMot faux pour un petit anneau, où le mot « dépendances » toucherait le bord.
 */
@Composable
fun AnneauRepartition(
    repartition: Map<FamilleLicence, Int>,
    modifier: Modifier = Modifier,
    avecMot: Boolean = true,
) {
    val total = repartition.values.sum()
    val arcs = calculerArcs(repartition).map { it to it.famille.couleur }
    val description = repartition.entries.joinToString { (famille, nombre) -> "${famille.libelle} : $nombre" }
    val fond = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = modifier.aspectRatio(1f).semantics(mergeDescendants = true) { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val trait = Stroke(width = Epaisseur.toPx(), cap = StrokeCap.Butt)
            val origine = Offset(trait.width / 2, trait.width / 2)
            val taille = Size(size.width - trait.width, size.height - trait.width)
            fun tracer(couleur: Color, debut: Float, longueur: Float) =
                drawArc(couleur, debut, longueur, useCenter = false, topLeft = origine, size = taille, style = trait)

            if (arcs.isEmpty()) tracer(fond, 0f, TOUR_COMPLET)
            arcs.forEach { (arc, couleur) -> tracer(couleur, arc.debut, arc.longueur) }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$total", style = MaterialTheme.typography.headlineMedium)
            if (avecMot) {
                Text(
                    pluralStringResource(R.plurals.anneau_dependances, total),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
