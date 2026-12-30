package dz.estin.almany.licentaire.ui.accueil

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dz.estin.almany.licentaire.R
import dz.estin.almany.licentaire.coeur.inventaire.Inventaire
import dz.estin.almany.licentaire.ui.composants.BarreDuHaut
import dz.estin.almany.licentaire.ui.composants.BarreRepartition
import dz.estin.almany.licentaire.ui.composants.BoutonIcone
import dz.estin.almany.licentaire.ui.composants.BoutonPrincipal
import dz.estin.almany.licentaire.ui.composants.Chargement
import dz.estin.almany.licentaire.ui.composants.EtatVerification
import dz.estin.almany.licentaire.ui.composants.LegendeRepartition
import dz.estin.almany.licentaire.ui.composants.NomEtLogo
import dz.estin.almany.licentaire.ui.composants.TitreDeSection
import dz.estin.almany.licentaire.ui.composants.enTexte
import dz.estin.almany.licentaire.ui.theme.CouleursLogo
import dz.estin.almany.licentaire.ui.theme.Panneau
import dz.estin.almany.licentaire.ui.theme.couleursLogo
import dz.estin.almany.licentaire.viewmodel.AccueilEtat
import dz.estin.almany.licentaire.viewmodel.Bilan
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
    val pret = etat as? AccueilEtat.Pret
    val inventaires = pret?.inventaires.orEmpty()
    Scaffold(
        topBar = {
            BarreDuHaut(titre = { NomEtLogo() }) {
                if (inventaires.size > 1) {
                    BoutonIcone(R.drawable.ic_comparer, stringResource(R.string.comparer), actions.comparer)
                }
                BoutonIcone(R.drawable.ic_reglages, stringResource(R.string.reglages), actions.reglages)
            }
        },
        floatingActionButton = {
            if (inventaires.isNotEmpty()) {
                // Avec les paramètres `icon` et `text`, Material 3 cache le texte à TalkBack : on passe le contenu.
                ExtendedFloatingActionButton(
                    onClick = actions.nouvelInventaire,
                    containerColor = MaterialTheme.colorScheme.primary,
                ) {
                    Icon(painterResource(R.drawable.ic_ajouter), contentDescription = null)
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.nouvel_inventaire))
                }
            }
        },
    ) { marges ->
        when {
            pret == null -> Chargement(Modifier.padding(marges))
            inventaires.isEmpty() -> AccueilVide(actions, Modifier.padding(marges))
            else -> ListeInventaires(pret, actions, marges)
        }
    }
}

/** Premier lancement : le logo agrandi montre l'idée, un projet posé sur des bibliothèques qui ont chacune leur licence. */
@Composable
private fun AccueilVide(actions: ActionsAccueil, modifier: Modifier) {
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        ProjetEtLicences()
        Text(
            stringResource(R.string.accueil_vide_titre),
            Modifier.padding(top = 36.dp),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(R.string.accueil_vide_texte),
            Modifier.padding(top = 12.dp, bottom = 28.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        BoutonPrincipal(stringResource(R.string.nouvel_inventaire), actions.nouvelInventaire)
        TextButton(onClick = actions.essayerExemple, Modifier.padding(top = 4.dp)) {
            Text(stringResource(R.string.essayer_exemple))
        }
    }
}

/** Dessin seulement : TalkBack lit le titre et le texte qui suivent. */
@Composable
private fun ProjetEtLicences() {
    val vives = CouleursLogo.SurSombre
    Column(Modifier.clearAndSetSemantics {}, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Bloc("MIT", vives.haut, Modifier.width(84.dp))
        Bloc("GPL", vives.milieu, Modifier.width(84.dp))
        Bloc(
            stringResource(R.string.accueil_votre_projet),
            couleursLogo.projet,
            Modifier.width(236.dp),
            encre = MaterialTheme.colorScheme.background,
        )
    }
}

@Composable
private fun Bloc(texte: String, fond: Color, modifier: Modifier, encre: Color = CouleursLogo.SurClair.projet) {
    Box(modifier.height(60.dp).background(fond, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
        Text(texte, style = MaterialTheme.typography.titleLarge, color = encre)
    }
}

@Composable
private fun ListeInventaires(etat: AccueilEtat.Pret, actions: ActionsAccueil, marges: PaddingValues) {
    var aSupprimer by remember { mutableStateOf<Inventaire?>(null) }
    LazyColumn(
        modifier = Modifier.padding(marges),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "bilan") { PanneauBilan(etat.bilan) }
        item(key = "titre") { TitreDeSection(stringResource(R.string.accueil_inventaires), espace = 12.dp) }
        items(etat.inventaires, key = { it.inventaire.id }) { resume ->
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

/** Où en sont tous les projets : ce qui reste à vérifier d'abord, puis la répartition des licences. */
@Composable
private fun PanneauBilan(bilan: Bilan) {
    Panneau(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp)) {
            if (bilan.aVerifier == 0) {
                Text(stringResource(R.string.rien_a_verifier), style = MaterialTheme.typography.headlineMedium)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "${bilan.aVerifier}",
                        Modifier.alignByBaseline(),
                        style = MaterialTheme.typography.displayMedium,
                    )
                    Text(
                        stringResource(R.string.bilan_a_verifier),
                        Modifier.alignByBaseline(),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }
            }
            Text(
                stringResource(
                    R.string.bilan_total,
                    pluralStringResource(R.plurals.projets, bilan.projets, bilan.projets),
                    pluralStringResource(R.plurals.bibliotheques, bilan.bibliotheques, bilan.bibliotheques),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            BarreRepartition(bilan.repartition, Modifier.padding(top = 18.dp, bottom = 12.dp))
            LegendeRepartition(bilan.repartition, Modifier.clearAndSetSemantics {})
        }
    }
}

@Composable
private fun CarteInventaire(resume: ResumeInventaire, surClic: () -> Unit, surSupprimer: () -> Unit) {
    val inventaire = resume.inventaire
    val nombre = inventaire.lignes.size
    Card(
        onClick = surClic,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.padding(start = 20.dp, top = 12.dp, end = 8.dp)) {
            Column(Modifier.weight(1f).padding(top = 6.dp)) {
                Text(
                    inventaire.nomProjet,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                listOf(
                    pluralStringResource(R.plurals.dependances_du_fichier, nombre, nombre, inventaire.nomFichier),
                    inventaire.date.enTexte(),
                ).forEach {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            BoutonIcone(
                R.drawable.ic_supprimer,
                stringResource(R.string.supprimer_inventaire, inventaire.nomProjet),
                surSupprimer,
            )
        }
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 18.dp)) {
            BarreRepartition(inventaire.repartition)
            EtatVerification(resume.nombreAVerifier, Modifier.padding(top = 14.dp))
        }
    }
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
