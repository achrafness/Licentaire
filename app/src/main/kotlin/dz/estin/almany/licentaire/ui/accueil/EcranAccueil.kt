package dz.estin.almany.licentaire.ui.accueil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dz.estin.almany.licentaire.R
import dz.estin.almany.licentaire.coeur.inventaire.Inventaire
import dz.estin.almany.licentaire.ui.composants.AnneauRepartition
import dz.estin.almany.licentaire.ui.composants.BarreDuHaut
import dz.estin.almany.licentaire.ui.composants.BoutonIcone
import dz.estin.almany.licentaire.ui.composants.Chargement
import dz.estin.almany.licentaire.ui.composants.MessageCentre
import dz.estin.almany.licentaire.ui.composants.enTexte
import dz.estin.almany.licentaire.viewmodel.AccueilEtat
import dz.estin.almany.licentaire.viewmodel.ResumeInventaire

/** Actions possibles depuis l'accueil. */
class ActionsAccueil(
    val nouvelInventaire: () -> Unit,
    val essayerExemple: () -> Unit,
    val ouvrir: (Long) -> Unit,
    val comparer: () -> Unit,
    val reglages: () -> Unit,
    val supprimer: (Long) -> Unit,
)

@Composable
fun EcranAccueil(etat: AccueilEtat, actions: ActionsAccueil) {
    val inventaires = (etat as? AccueilEtat.Pret)?.inventaires.orEmpty()
    Scaffold(
        topBar = {
            BarreDuHaut(stringResource(R.string.app_nom)) {
                if (inventaires.size > 1) {
                    BoutonIcone(R.drawable.ic_comparer, stringResource(R.string.comparer), actions.comparer)
                }
                BoutonIcone(R.drawable.ic_reglages, stringResource(R.string.reglages), actions.reglages)
            }
        },
        floatingActionButton = {
            if (inventaires.isNotEmpty()) {
                // Avec les paramètres `icon` et `text`, Material 3 cache le texte à TalkBack : on passe le contenu.
                ExtendedFloatingActionButton(onClick = actions.nouvelInventaire) {
                    Icon(painterResource(R.drawable.ic_ajouter), contentDescription = null)
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.nouvel_inventaire))
                }
            }
        },
    ) { marges ->
        when {
            etat is AccueilEtat.Chargement -> Chargement(Modifier.padding(marges))
            inventaires.isEmpty() -> AccueilVide(actions, Modifier.padding(marges))
            else -> ListeInventaires(inventaires, actions, marges)
        }
    }
}

@Composable
private fun AccueilVide(actions: ActionsAccueil, modifier: Modifier) {
    MessageCentre(
        icone = R.drawable.ic_inventaire,
        titre = stringResource(R.string.accueil_vide_titre),
        texte = stringResource(R.string.accueil_vide_texte),
        modifier = modifier,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Button(onClick = actions.nouvelInventaire) { Text(stringResource(R.string.nouvel_inventaire)) }
            TextButton(onClick = actions.essayerExemple) { Text(stringResource(R.string.essayer_exemple)) }
        }
    }
}

@Composable
private fun ListeInventaires(inventaires: List<ResumeInventaire>, actions: ActionsAccueil, marges: PaddingValues) {
    var aSupprimer by remember { mutableStateOf<Inventaire?>(null) }
    LazyColumn(
        modifier = Modifier.padding(marges),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(inventaires, key = { it.inventaire.id }) { resume ->
            CarteInventaire(
                resume,
                surClic = { actions.ouvrir(resume.inventaire.id) },
                surSupprimer = { aSupprimer = resume.inventaire },
            )
        }
    }
    aSupprimer?.let { inventaire ->
        ConfirmationSuppression(
            nom = inventaire.nomProjet,
            surConfirmer = {
                actions.supprimer(inventaire.id)
                aSupprimer = null
            },
            surAnnuler = { aSupprimer = null },
        )
    }
}

@Composable
private fun CarteInventaire(resume: ResumeInventaire, surClic: () -> Unit, surSupprimer: () -> Unit) {
    val inventaire = resume.inventaire
    Card(
        onClick = surClic,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            Modifier.padding(start = 16.dp, top = 16.dp, bottom = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AnneauRepartition(inventaire.repartition, Modifier.size(84.dp), avecMot = false)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    inventaire.nomProjet,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val nombre = inventaire.lignes.size
                listOf(
                    pluralStringResource(R.plurals.dependances_du_fichier, nombre, nombre, inventaire.nomFichier),
                    inventaire.date.enTexte(),
                ).forEach {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    texteAVerifier(resume.nombreAVerifier),
                    modifier = Modifier.padding(top = 6.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (resume.nombreAVerifier == 0) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                )
            }
            BoutonIcone(
                R.drawable.ic_supprimer,
                stringResource(R.string.supprimer_inventaire, inventaire.nomProjet),
                surSupprimer,
            )
        }
    }
}

@Composable
fun texteAVerifier(nombre: Int): String = if (nombre == 0) {
    stringResource(R.string.rien_a_verifier)
} else {
    pluralStringResource(R.plurals.a_verifier, nombre, nombre)
}

@Composable
private fun ConfirmationSuppression(nom: String, surConfirmer: () -> Unit, surAnnuler: () -> Unit) {
    AlertDialog(
        onDismissRequest = surAnnuler,
        title = { Text(stringResource(R.string.supprimer_titre)) },
        text = { Text(stringResource(R.string.supprimer_texte, nom)) },
        confirmButton = { TextButton(onClick = surConfirmer) { Text(stringResource(R.string.supprimer)) } },
        dismissButton = { TextButton(onClick = surAnnuler) { Text(stringResource(R.string.annuler)) } },
    )
}
