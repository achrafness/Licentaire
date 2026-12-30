package dz.estin.almany.licentaire.ui.importation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dz.estin.almany.licentaire.R
import dz.estin.almany.licentaire.coeur.modele.Dependance
import dz.estin.almany.licentaire.data.fichiers.DocumentTrouve
import dz.estin.almany.licentaire.ui.composants.BarreDuHaut
import dz.estin.almany.licentaire.ui.composants.Chargement
import dz.estin.almany.licentaire.viewmodel.ErreurImport
import dz.estin.almany.licentaire.viewmodel.ImportEtat

/** Actions possibles pendant l'import. */
class ActionsImport(
    val choisirFichier: () -> Unit,
    val choisirDossier: () -> Unit,
    val essayerExemple: () -> Unit,
    val ouvrirTrouve: (DocumentTrouve) -> Unit,
    val renommer: (String) -> Unit,
    val lancer: () -> Unit,
    val recommencer: () -> Unit,
    val retour: () -> Unit,
)

@Composable
fun EcranImport(etat: ImportEtat, actions: ActionsImport) {
    Scaffold(
        topBar = { BarreDuHaut(stringResource(R.string.nouvel_inventaire), surRetour = actions.retour) },
    ) { marges ->
        val modifier = Modifier.padding(marges)
        when (etat) {
            is ImportEtat.Choix -> ChoixSource(etat.erreur, actions, modifier)
            is ImportEtat.ChoixDansDossier -> ChoixDansDossier(etat.trouves, actions, modifier)
            is ImportEtat.Apercu -> Apercu(etat, actions, modifier)
            is ImportEtat.Recherche -> RechercheEnCours(etat, actions, modifier)
            is ImportEtat.Termine -> Chargement(modifier)
        }
    }
}

@Composable
private fun ChoixSource(erreur: ErreurImport?, actions: ActionsImport, modifier: Modifier) {
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.import_consigne), style = MaterialTheme.typography.bodyLarge)
        if (erreur != null) CarteErreur(erreur)
        CarteChoix(
            R.drawable.ic_fichier, stringResource(R.string.import_fichier),
            stringResource(R.string.import_fichier_aide), actions.choisirFichier,
        )
        CarteChoix(
            R.drawable.ic_dossier, stringResource(R.string.import_dossier),
            stringResource(R.string.import_dossier_aide), actions.choisirDossier,
        )
        CarteChoix(
            R.drawable.ic_exemple, stringResource(R.string.essayer_exemple),
            stringResource(R.string.import_exemple_aide), actions.essayerExemple,
        )
    }
}

@Composable
private fun CarteChoix(@DrawableRes icone: Int, titre: String, aide: String, surClic: () -> Unit) {
    Card(
        onClick = surClic,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Icon(painterResource(icone), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column {
                Text(titre, style = MaterialTheme.typography.titleMedium)
                Text(
                    aide,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun CarteErreur(erreur: ErreurImport) {
    Card(
        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
    ) {
        Text(texteErreur(erreur), Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun texteErreur(erreur: ErreurImport): String = when (erreur) {
    ErreurImport.FormatNonPrisEnCharge -> stringResource(R.string.erreur_format)
    ErreurImport.FichierTropGros -> stringResource(R.string.erreur_taille)
    ErreurImport.FichierIllisible -> stringResource(R.string.erreur_lecture)
    ErreurImport.AucuneDependance -> stringResource(R.string.erreur_vide)
    ErreurImport.DossierSansFichier -> stringResource(R.string.erreur_dossier)
    is ErreurImport.ContenuInvalide -> stringResource(R.string.erreur_contenu, erreur.explication)
}

@Composable
private fun ChoixDansDossier(trouves: List<DocumentTrouve>, actions: ActionsImport, modifier: Modifier) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
        item {
            Text(
                stringResource(R.string.import_plusieurs),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }
        items(trouves, key = { it.uri.toString() }) { trouve ->
            TextButton(onClick = { actions.ouvrirTrouve(trouve) }, modifier = Modifier.fillMaxWidth()) {
                Text(trouve.chemin, Modifier.fillMaxWidth())
            }
            HorizontalDivider()
        }
    }
}

@Composable
private fun Apercu(etat: ImportEtat.Apercu, actions: ActionsImport, modifier: Modifier) {
    val dependances = etat.analyse.dependances
    Column(modifier.fillMaxSize()) {
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(16.dp)) {
            item {
                OutlinedTextField(
                    value = etat.nomProjet,
                    onValueChange = actions.renommer,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.nom_projet)) },
                    placeholder = { Text(etat.nomFichier) },
                    singleLine = true,
                )
                val nombre = dependances.size
                Text(
                    pluralStringResource(R.plurals.dependances_lues, nombre, nombre, etat.nomFichier),
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            items(dependances, key = Dependance::cle) { LigneApercu(it) }
            items(etat.analyse.remarques) { remarque ->
                Text(
                    remarque,
                    modifier = Modifier.padding(top = 12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp)) {
            Button(onClick = actions.lancer, Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.chercher_licences))
            }
            TextButton(onClick = actions.recommencer, Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.changer_fichier))
            }
        }
    }
}

@Composable
private fun LigneApercu(dependance: Dependance) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(dependance.nom, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Text(
            dependance.version.texte ?: stringResource(R.string.version_absente),
            Modifier.widthIn(max = 160.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
        )
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun RechercheEnCours(etat: ImportEtat.Recherche, actions: ActionsImport, modifier: Modifier) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.recherche_titre), style = MaterialTheme.typography.titleLarge)
        LinearProgressIndicator(
            progress = { etat.traitees.toFloat() / etat.total.coerceAtLeast(1) },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            stringResource(R.string.recherche_progression, etat.traitees, etat.total),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(onClick = actions.recommencer) { Text(stringResource(R.string.annuler)) }
    }
}
