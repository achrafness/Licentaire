package dz.estin.almany.licentaire.ui.inventaire

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import dz.estin.almany.licentaire.ui.composants.Chargement
import dz.estin.almany.licentaire.ui.composants.EtiquetteFamille
import dz.estin.almany.licentaire.ui.composants.MessageCentre
import dz.estin.almany.licentaire.ui.composants.Pastille
import dz.estin.almany.licentaire.ui.composants.enTexte
import dz.estin.almany.licentaire.ui.composants.texteAVerifier
import dz.estin.almany.licentaire.ui.theme.couleur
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
    LazyColumn(modifier, contentPadding = PaddingValues(bottom = 24.dp)) {
        item(key = "resume") { Resume(etat, actions.choisirFamille) }
        if (etat.nombreSansReponse > 0) {
            item(key = "completer") { CarteCompleter(etat, actions.completer) }
        }
        item(key = "filtres") { Filtres(etat, actions) }
        if (etat.lignes.isEmpty()) {
            item(key = "vide") { AucunResultat(actions.effacerFiltre) }
        }
        items(etat.lignes, key = { it.ligne.dependance.cle }) { ligne ->
            LigneDependance(ligne, surClic = { actions.ouvrirLigne(ligne.ligne.dependance.cle) })
        }
    }
}

/** L'anneau, et sa légende qui sert aussi de filtre. */
@Composable
private fun Resume(etat: InventaireEtat.Pret, choisirFamille: (FamilleLicence) -> Unit) {
    val inventaire = etat.inventaire
    Column(Modifier.padding(horizontal = 16.dp)) {
        Text(
            "${inventaire.nomFichier}, ${inventaire.date.enTexte()}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            Modifier.padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AnneauRepartition(inventaire.repartition, Modifier.size(140.dp))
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
    val fond = if (choisie) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.background
    Row(
        Modifier.fillMaxWidth()
            .background(fond, MaterialTheme.shapes.small)
            .clickable(onClickLabel = stringResource(R.string.filtrer_famille), onClick = surClic)
            .padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Pastille(famille)
        Text(famille.libelle, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text("$nombre", style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun CarteCompleter(etat: InventaireEtat.Pret, completer: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Row(
            Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                pluralStringResource(R.plurals.sans_reponse, etat.nombreSansReponse, etat.nombreSansReponse),
                Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
            )
            if (etat.rechercheEnCours) {
                CircularProgressIndicator(Modifier.padding(12.dp).size(24.dp))
            } else {
                TextButton(onClick = completer) { Text(stringResource(R.string.relancer)) }
            }
        }
    }
}

@Composable
private fun Filtres(etat: InventaireEtat.Pret, actions: ActionsInventaire) {
    val filtre: Filtre = etat.filtre
    Column {
        OutlinedTextField(
            value = filtre.texte,
            onValueChange = actions.chercher,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            placeholder = { Text(stringResource(R.string.chercher)) },
            leadingIcon = { Icon(painterResource(R.drawable.ic_chercher), contentDescription = null) },
            singleLine = true,
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                FilterChip(
                    selected = filtre.seulementAVerifier,
                    onClick = actions.basculerAVerifier,
                    label = { Text(texteAVerifier(etat.nombreAVerifier)) },
                )
            }
            filtre.famille?.let { famille ->
                item {
                    FilterChip(
                        selected = true,
                        onClick = { actions.choisirFamille(famille) },
                        label = { Text(famille.libelle) },
                        leadingIcon = { Pastille(famille) },
                    )
                }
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

/** Une dépendance : la barre de couleur donne la famille, le texte de droite donne la licence. */
@Composable
private fun LigneDependance(affichee: LigneAffichee, surClic: () -> Unit) {
    val ligne = affichee.ligne
    Column(Modifier.clickable(onClick = surClic)) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(horizontal = 16.dp)) {
            Box(
                Modifier.padding(vertical = 10.dp).width(4.dp).fillMaxHeight()
                    .background(ligne.famille.couleur, MaterialTheme.shapes.extraSmall),
            )
            Column(
                Modifier.weight(1f).padding(start = 12.dp, top = 12.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                    Text(
                        ligne.dependance.nom,
                        Modifier.weight(1f, fill = false),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        ligne.recherche.versionConsultee ?: ligne.dependance.version.reference.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
                Text(
                    ligne.resumeLicence,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (ligne.licence == null) MaterialTheme.colorScheme.error else Color.Unspecified,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                // Sans licence, le point à vérifier dirait la même chose que la ligne du dessus.
                val point = affichee.points.firstOrNull { it.libelle != ligne.resumeLicence }
                if (point != null) {
                    Text(
                        point.libelle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            EtiquetteFamille(ligne.famille, Modifier.align(Alignment.CenterVertically).padding(start = 8.dp))
        }
        HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
    }
}
