package dz.estin.almany.licentaire.ui.inventaire

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dz.estin.almany.licentaire.R
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import dz.estin.almany.licentaire.ui.composants.AnneauRepartition
import dz.estin.almany.licentaire.ui.composants.BarreDuHaut
import dz.estin.almany.licentaire.ui.composants.BoutonIcone
import dz.estin.almany.licentaire.ui.composants.Carte
import dz.estin.almany.licentaire.ui.composants.Chargement
import dz.estin.almany.licentaire.ui.composants.EcartLignes
import dz.estin.almany.licentaire.ui.composants.EtiquetteLicence
import dz.estin.almany.licentaire.ui.composants.LigneAlerte
import dz.estin.almany.licentaire.ui.composants.LigneDeListe
import dz.estin.almany.licentaire.ui.composants.MessageCentre
import dz.estin.almany.licentaire.ui.composants.Pastille
import dz.estin.almany.licentaire.ui.composants.Suite
import dz.estin.almany.licentaire.ui.composants.enTexte
import dz.estin.almany.licentaire.ui.composants.texteAVerifier
import dz.estin.almany.licentaire.ui.textes.libelle
import dz.estin.almany.licentaire.ui.theme.couleur
import dz.estin.almany.licentaire.ui.theme.teinte
import dz.estin.almany.licentaire.viewmodel.Filtre
import dz.estin.almany.licentaire.viewmodel.InventaireEtat
import dz.estin.almany.licentaire.viewmodel.LigneAffichee

/** Actions possibles sur un inventaire. */
class ActionsInventaire(
    val retour: () -> Unit,
    val exporter: () -> Unit,
    val completer: () -> Unit,
    val ouvrirLigne: (String) -> Unit,
    val chercher: (String) -> Unit,
    val choisirFamille: (FamilleLicence) -> Unit,
    val basculerAVerifier: () -> Unit,
    val effacerFiltre: () -> Unit,
)

@Composable
fun EcranInventaire(etat: InventaireEtat, actions: ActionsInventaire, messages: SnackbarHostState) {
    val pret = etat as? InventaireEtat.Pret
    Scaffold(
        topBar = {
            BarreDuHaut(pret?.inventaire?.nomProjet.orEmpty(), surRetour = actions.retour) {
                BoutonIcone(
                    R.drawable.ic_exporter,
                    stringResource(R.string.exporter_json),
                    actions.exporter,
                    actif = pret != null,
                )
            }
        },
        snackbarHost = { SnackbarHost(messages) },
    ) { marges ->
        val modifier = Modifier.padding(marges)
        when (etat) {
            InventaireEtat.Chargement -> Chargement(modifier)
            InventaireEtat.Absent -> MessageCentre(
                R.drawable.ic_inventaire,
                stringResource(R.string.inventaire_absent_titre),
                stringResource(R.string.inventaire_absent_texte),
                modifier,
            )
            is InventaireEtat.Pret -> Contenu(etat, actions, modifier)
        }
    }
}

@Composable
private fun Contenu(etat: InventaireEtat.Pret, actions: ActionsInventaire, modifier: Modifier) {
    LazyColumn(
        modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(EcartLignes),
    ) {
        item(key = "resume") { Resume(etat, actions.choisirFamille) }
        if (etat.nombreSansReponse > 0) {
            item(key = "completer") { CarteCompleter(etat, actions.completer) }
        }
        item(key = "filtres") { Filtres(etat, actions) }
        if (etat.lignes.isEmpty()) {
            item(key = "vide") { AucunResultat(actions.effacerFiltre) }
        }
        itemsIndexed(etat.lignes, key = { _, affichee -> affichee.ligne.dependance.cle }) { rang, affichee ->
            LigneDeListe(rang, etat.lignes.size, surClic = { actions.ouvrirLigne(affichee.ligne.dependance.cle) }) {
                Dependance(affichee, Modifier.weight(1f))
                Suite()
            }
        }
    }
}

/** L'anneau, et sa légende qui sert aussi de filtre. */
@Composable
private fun Resume(etat: InventaireEtat.Pret, choisirFamille: (FamilleLicence) -> Unit) {
    val inventaire = etat.inventaire
    Carte {
        Text(
            "${inventaire.nomFichier}, ${inventaire.date.enTexte()}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            Modifier.padding(top = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AnneauRepartition(inventaire.repartition, Modifier.size(126.dp))
            Column(Modifier.weight(1f)) {
                inventaire.repartition.forEach { (famille, nombre) ->
                    LigneLegende(famille, nombre, choisie = etat.filtre.famille == famille) { choisirFamille(famille) }
                }
            }
        }
    }
}

@Composable
private fun LigneLegende(famille: FamilleLicence, nombre: Int, choisie: Boolean, surClic: () -> Unit) {
    val fond = if (choisie) famille.teinte else Color.Transparent
    Row(
        Modifier.fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(fond)
            .clickable(onClickLabel = stringResource(R.string.filtrer_famille), onClick = surClic)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Pastille(famille)
        Text(stringResource(famille.libelle), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text("$nombre", style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun CarteCompleter(etat: InventaireEtat.Pret, completer: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(top = 8.dp)
            .background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.medium)
            .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            pluralStringResource(R.plurals.sans_reponse, etat.nombreSansReponse, etat.nombreSansReponse),
            Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        if (etat.rechercheEnCours) {
            CircularProgressIndicator(Modifier.padding(12.dp).size(24.dp))
        } else {
            TextButton(onClick = completer) { Text(stringResource(R.string.relancer)) }
        }
    }
}

@Composable
private fun Filtres(etat: InventaireEtat.Pret, actions: ActionsInventaire) {
    val filtre: Filtre = etat.filtre
    Column(Modifier.padding(top = 12.dp)) {
        OutlinedTextField(
            value = filtre.texte,
            onValueChange = actions.chercher,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.chercher), style = MaterialTheme.typography.bodyMedium) },
            leadingIcon = { Icon(painterResource(R.drawable.ic_chercher), contentDescription = null) },
            trailingIcon = {
                if (filtre.texte.isNotEmpty()) {
                    BoutonIcone(
                        R.drawable.ic_fermer,
                        stringResource(R.string.effacer_recherche),
                        surClic = { actions.chercher("") },
                    )
                }
            },
            singleLine = true,
            shape = CircleShape,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
        )
        FlowRow(Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = filtre.seulementAVerifier,
                onClick = actions.basculerAVerifier,
                label = { Text(texteAVerifier(etat.nombreAVerifier)) },
                leadingIcon = {
                    Icon(
                        painterResource(if (etat.nombreAVerifier == 0) R.drawable.ic_valide else R.drawable.ic_alerte),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                },
            )
            filtre.famille?.let { famille ->
                FilterChip(
                    selected = true,
                    onClick = { actions.choisirFamille(famille) },
                    label = { Text(stringResource(famille.libelle)) },
                    leadingIcon = { Pastille(famille) },
                )
            }
        }
    }
}

@Composable
private fun AucunResultat(effacer: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.aucun_resultat), style = MaterialTheme.typography.bodyLarge)
        TextButton(onClick = effacer) { Text(stringResource(R.string.effacer_filtres)) }
    }
}

/** Une dépendance : son nom, sa licence à la couleur de sa famille, et ce qu'il faut vérifier. */
@Composable
private fun Dependance(affichee: LigneAffichee, modifier: Modifier) {
    val ligne = affichee.ligne
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                ligne.dependance.nom,
                Modifier.weight(1f, fill = false).alignByBaseline(),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                ligne.recherche.versionConsultee ?: ligne.dependance.version.reference.orEmpty(),
                Modifier.alignByBaseline(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            EtiquetteLicence(ligne)
            Text(
                stringResource(ligne.famille.libelle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        // Sans licence, le point à vérifier dirait la même chose que la ligne du dessus.
        affichee.points.firstOrNull { ligne.licence != null || it.libelle != ligne.recherche.etat.libelle }
            ?.let { LigneAlerte(stringResource(it.libelle)) }
    }
}
