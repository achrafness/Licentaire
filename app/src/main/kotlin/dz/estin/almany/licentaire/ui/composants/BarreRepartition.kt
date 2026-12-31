package dz.estin.almany.licentaire.ui.composants

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import dz.estin.almany.licentaire.ui.textes.decrire
import dz.estin.almany.licentaire.ui.textes.libelle
import dz.estin.almany.licentaire.ui.theme.couleurVive

private val Bloc = RoundedCornerShape(4.dp)

/** Répartition des familles en une ligne de blocs. La largeur d'un bloc suit le nombre de bibliothèques. */
@Composable
fun BarreRepartition(repartition: Map<FamilleLicence, Int>, modifier: Modifier = Modifier) {
    val description = LocalResources.current.decrire(repartition)
    Row(
        modifier.fillMaxWidth().height(12.dp).semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        repartition.forEach { (famille, nombre) ->
            Box(
                Modifier.weight(nombre.toFloat())
                    // Une très petite part reste visible.
                    .widthIn(min = 6.dp).fillMaxHeight().background(famille.couleurVive, Bloc),
            )
        }
    }
}

/** Nom et nombre de chaque famille, à la suite. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LegendeRepartition(repartition: Map<FamilleLicence, Int>, modifier: Modifier = Modifier) {
    FlowRow(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repartition.forEach { (famille, nombre) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Pastille(famille)
                Text("${stringResource(famille.libelle)} $nombre", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
