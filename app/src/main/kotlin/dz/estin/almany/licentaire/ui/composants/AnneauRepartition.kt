package dz.estin.almany.licentaire.ui.composants

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dz.estin.almany.licentaire.R
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import dz.estin.almany.licentaire.ui.textes.decrire
import dz.estin.almany.licentaire.ui.theme.couleurVive

private const val TOUR_COMPLET = 360f
private const val DEPART_EN_HAUT = -90f
private const val ECART_DEGRES = 3f
private const val DUREE_MS = 700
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

/** Anneau de répartition des familles, avec le nombre total au centre. Il se dessine une fois, à l'ouverture. */
@Composable
fun AnneauRepartition(repartition: Map<FamilleLicence, Int>, modifier: Modifier = Modifier) {
    val total = repartition.values.sum()
    val arcs = calculerArcs(repartition).map { it to it.famille.couleurVive }
    val description = LocalResources.current.decrire(repartition)
    val fond = MaterialTheme.colorScheme.surfaceVariant
    var dejaDessine by rememberSaveable { mutableStateOf(false) }
    val trace = remember { Animatable(if (dejaDessine) 1f else 0f) }
    LaunchedEffect(Unit) {
        trace.animateTo(1f, tween(DUREE_MS))
        dejaDessine = true
    }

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
            val part = trace.value
            arcs.forEach { (arc, couleur) ->
                tracer(couleur, DEPART_EN_HAUT + (arc.debut - DEPART_EN_HAUT) * part, arc.longueur * part)
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$total", style = MaterialTheme.typography.headlineMedium)
            Text(
                pluralStringResource(R.plurals.anneau_dependances, total),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
