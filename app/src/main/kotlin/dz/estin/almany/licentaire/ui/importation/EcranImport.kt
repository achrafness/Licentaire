package dz.estin.almany.licentaire.ui.importation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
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
import dz.estin.almany.licentaire.ui.composants.BoutonPrincipal
import dz.estin.almany.licentaire.ui.composants.Chargement
import dz.estin.almany.licentaire.ui.composants.EcartLignes
import dz.estin.almany.licentaire.ui.composants.LigneDeListe
import dz.estin.almany.licentaire.ui.composants.Logo
import dz.estin.almany.licentaire.ui.composants.Suite
import dz.estin.almany.licentaire.ui.composants.TitreDeSection
import dz.estin.almany.licentaire.ui.textes.ecrire
import dz.estin.almany.licentaire.ui.textes.libelle
import dz.estin.almany.licentaire.ui.theme.CouleursLogo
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
    val vives = CouleursLogo.SurSombre
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            stringResource(R.string.import_consigne),
            Modifier.padding(bottom = 8.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (erreur != null) CarteErreur(erreur)
        CarteChoix(
            R.drawable.ic_fichier, vives.haut, stringResource(R.string.import_fichier),
            stringResource(R.string.import_fichier_aide), actions.choisirFichier,
        )
        CarteChoix(
            R.drawable.ic_dossier, vives.milieu, stringResource(R.string.import_dossier),
            stringResource(R.string.import_dossier_aide), actions.choisirDossier,
        )
        CarteChoix(
            R.drawable.ic_exemple, MaterialTheme.colorScheme.primaryContainer, stringResource(R.string.essayer_exemple),
            stringResource(R.string.import_exemple_aide), actions.essayerExemple,
            encre = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
private fun CarteChoix(
    @DrawableRes icone: Int,
    fond: Color,
    titre: String,
    aide: String,
    surClic: () -> Unit,
    encre: Color = CouleursLogo.SurClair.projet,
) {
    Card(
        onClick = surClic,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(Modifier.size(56.dp).background(fond, MaterialTheme.shapes.medium), Alignment.Center) {
                Icon(painterResource(icone), contentDescription = null, tint = encre)
            }
            Column(Modifier.weight(1f)) {
                Text(titre, style = MaterialTheme.typography.titleMedium)
                Text(
                    aide,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Suite()
        }
    }
}

@Composable
private fun CarteErreur(erreur: ErreurImport) {
    val encre = MaterialTheme.colorScheme.onErrorContainer
    Row(
        Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.errorContainer, MaterialTheme.shapes.medium)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(painterResource(R.drawable.ic_alerte), contentDescription = null, tint = encre)
        Text(texteErreur(erreur), style = MaterialTheme.typography.bodyMedium, color = encre)
    }
}

@Composable
private fun texteErreur(erreur: ErreurImport): String = when (erreur) {
    ErreurImport.FormatNonPrisEnCharge -> stringResource(R.string.erreur_format)
    ErreurImport.FichierTropGros -> stringResource(R.string.erreur_taille)
    ErreurImport.FichierIllisible -> stringResource(R.string.erreur_lecture)
    ErreurImport.AucuneDependance -> stringResource(R.string.erreur_vide)
    ErreurImport.DossierSansFichier -> stringResource(R.string.erreur_dossier)
    is ErreurImport.ContenuInvalide -> stringResource(R.string.erreur_contenu, stringResource(erreur.defaut.libelle))
}

@Composable
private fun ChoixDansDossier(trouves: List<DocumentTrouve>, actions: ActionsImport, modifier: Modifier) {
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(EcartLignes),
    ) {
        item {
            Text(
                stringResource(R.string.import_plusieurs),
                Modifier.padding(bottom = 12.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        itemsIndexed(trouves, key = { _, trouve -> trouve.uri.toString() }) { rang, trouve ->
            LigneDeListe(rang, trouves.size, surClic = { actions.ouvrirTrouve(trouve) }) {
                Icon(
                    painterResource(R.drawable.ic_fichier),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(trouve.chemin, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Suite()
            }
        }
    }
}

@Composable
private fun Apercu(etat: ImportEtat.Apercu, actions: ActionsImport, modifier: Modifier) {
    val dependances = etat.analyse.dependances
    Column(modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(EcartLignes),
        ) {
            item {
                OutlinedTextField(
                    value = etat.nomProjet,
                    onValueChange = actions.renommer,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.nom_projet)) },
                    placeholder = { Text(etat.nomFichier) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                )
                val nombre = dependances.size
                TitreDeSection(pluralStringResource(R.plurals.dependances_lues, nombre, nombre, etat.nomFichier))
            }
            itemsIndexed(dependances, key = { _, dependance -> dependance.cle }) { rang, dependance ->
                LigneDeListe(rang, dependances.size) { Dependance(dependance) }
            }
            items(etat.analyse.remarques) { remarque ->
                Text(
                    LocalResources.current.ecrire(remarque),
                    modifier = Modifier.padding(top = 12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp)) {
            BoutonPrincipal(stringResource(R.string.chercher_licences), actions.lancer)
            TextButton(onClick = actions.recommencer, Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.changer_fichier))
            }
        }
    }
}

@Composable
private fun RowScope.Dependance(dependance: Dependance) {
    Text(dependance.nom, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
    Text(
        dependance.version.texte ?: stringResource(R.string.version_absente),
        Modifier.widthIn(max = 160.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.End,
    )
}

/** Le logo se construit bloc par bloc : il montre l'avancement, comme la barre et le nombre en dessous. */
@Composable
private fun RechercheEnCours(etat: ImportEtat.Recherche, actions: ActionsImport, modifier: Modifier) {
    val avancement = etat.traitees.toFloat() / etat.total.coerceAtLeast(1)
    Column(
        modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Logo(Modifier.height(132.dp), avancement = avancement)
        Text(
            stringResource(R.string.recherche_titre),
            Modifier.padding(top = 24.dp),
            style = MaterialTheme.typography.headlineSmall,
        )
        LinearProgressIndicator(
            progress = { avancement },
            modifier = Modifier.fillMaxWidth().height(10.dp),
            gapSize = 4.dp,
        )
        Text(
            stringResource(R.string.recherche_progression, etat.traitees, etat.total),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(onClick = actions.recommencer) { Text(stringResource(R.string.annuler)) }
    }
}
