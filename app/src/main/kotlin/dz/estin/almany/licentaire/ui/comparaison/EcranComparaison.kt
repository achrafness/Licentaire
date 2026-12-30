package dz.estin.almany.licentaire.ui.comparaison

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dz.estin.almany.licentaire.R
import dz.estin.almany.licentaire.coeur.inventaire.Inventaire
import dz.estin.almany.licentaire.coeur.inventaire.Ligne
import dz.estin.almany.licentaire.ui.composants.BarreDuHaut
import dz.estin.almany.licentaire.ui.composants.Chargement
import dz.estin.almany.licentaire.ui.composants.EcartLignes
import dz.estin.almany.licentaire.ui.composants.EtiquetteLicence
import dz.estin.almany.licentaire.ui.composants.LigneDeListe
import dz.estin.almany.licentaire.ui.composants.MessageCentre
import dz.estin.almany.licentaire.ui.composants.TitreDeSection
import dz.estin.almany.licentaire.ui.composants.enTexte
import dz.estin.almany.licentaire.ui.theme.Panneau
import dz.estin.almany.licentaire.viewmodel.ComparaisonEtat

@Composable
fun EcranComparaison(
    etat: ComparaisonEtat,
    choisirAncien: (Long) -> Unit,
    choisirRecent: (Long) -> Unit,
    retour: () -> Unit,
) {
    Scaffold(topBar = { BarreDuHaut(stringResource(R.string.comparer), surRetour = retour) }) { marges ->
        val modifier = Modifier.padding(marges)
        when (etat) {
            ComparaisonEtat.Chargement -> Chargement(modifier)
            ComparaisonEtat.PasAssez -> MessageCentre(
                R.drawable.ic_comparer,
                stringResource(R.string.comparaison_pas_assez_titre),
                stringResource(R.string.comparaison_pas_assez_texte),
                modifier,
            )
            is ComparaisonEtat.Pret -> Contenu(etat, choisirAncien, choisirRecent, modifier)
        }
    }
}

@Composable
private fun Contenu(
    etat: ComparaisonEtat.Pret,
    choisirAncien: (Long) -> Unit,
    choisirRecent: (Long) -> Unit,
    modifier: Modifier,
) {
    val comparaison = etat.comparaison
    val titres = TitresComparaison(
        licences = stringResource(R.string.comparaison_licences),
        ajoutees = stringResource(R.string.comparaison_ajoutees),
        retirees = stringResource(R.string.comparaison_retirees),
        versions = stringResource(R.string.comparaison_versions),
    )
    LazyColumn(
        modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(EcartLignes),
    ) {
        item { AvantApres(etat, choisirAncien, choisirRecent) }
        if (comparaison.sansDifference) {
            item { TitreDeSection(stringResource(R.string.comparaison_identique)) }
        }
        section(titres.licences, comparaison.licencesChangees) { changement ->
            Bibliotheque(changement.nom) {
                EtiquetteLicence(changement.avant)
                Fleche()
                EtiquetteLicence(changement.apres)
            }
        }
        section(titres.ajoutees, comparaison.ajoutees) { ligne ->
            Bibliotheque(ligne.dependance.nom) { EtiquetteLicence(ligne) }
        }
        section(titres.retirees, comparaison.retirees) { ligne ->
            Bibliotheque(ligne.dependance.nom) { EtiquetteLicence(ligne) }
        }
        section(titres.versions, comparaison.versionsChangees) { changement ->
            Bibliotheque(changement.nom) {
                Version(changement.avant)
                Fleche()
                Version(changement.apres)
            }
        }
        val identiques = comparaison.identiques
        if (identiques > 0) {
            item {
                Text(
                    pluralStringResource(R.plurals.comparaison_sans_changement, identiques, identiques),
                    Modifier.padding(top = 20.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private class TitresComparaison(val licences: String, val ajoutees: String, val retirees: String, val versions: String)

/** Un titre avec le nombre de lignes, puis les lignes. Une section vide n'est pas montrée. */
private fun <T> LazyListScope.section(titre: String, liste: List<T>, ligne: @Composable (T) -> Unit) {
    if (liste.isEmpty()) return
    item { TitreDeSection("$titre (${liste.size})") }
    itemsIndexed(liste) { rang, element ->
        LigneDeListe(rang, liste.size) { ligne(element) }
    }
}

@Composable
private fun Bibliotheque(nom: String, detail: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(nom, style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) { detail() }
    }
}

@Composable
private fun Version(ligne: Ligne) {
    Text(
        ligne.dependance.version.texte ?: stringResource(R.string.version_absente),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun Fleche() {
    Icon(
        painterResource(R.drawable.ic_fleche),
        contentDescription = stringResource(R.string.comparaison_devient),
        modifier = Modifier.size(18.dp),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** Les deux inventaires comparés, côte à côte. */
@Composable
private fun AvantApres(etat: ComparaisonEtat.Pret, choisirAncien: (Long) -> Unit, choisirRecent: (Long) -> Unit) {
    Panneau(Modifier.fillMaxWidth()) {
        Row(
            Modifier.height(IntrinsicSize.Min).padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val moitie = Modifier.weight(1f).fillMaxHeight()
            Selecteur(R.string.comparaison_avant, etat.ancien, etat.inventaires, choisirAncien, moitie)
            Icon(painterResource(R.drawable.ic_fleche), contentDescription = null, Modifier.size(20.dp))
            Selecteur(R.string.comparaison_apres, etat.recent, etat.inventaires, choisirRecent, moitie)
        }
    }
}

/** Montre l'inventaire choisi ; un appui ouvre la liste des autres. */
@Composable
private fun Selecteur(
    @StringRes titre: Int,
    choisi: Inventaire,
    tous: List<Inventaire>,
    choisir: (Long) -> Unit,
    modifier: Modifier,
) {
    var ouvert by remember { mutableStateOf(false) }
    Box(modifier) {
        Column(
            Modifier.fillMaxSize()
                .clip(MaterialTheme.shapes.medium)
                .clickable(onClickLabel = stringResource(R.string.comparaison_choisir)) { ouvert = true }
                .padding(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(titre),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Icon(
                    painterResource(R.drawable.ic_deplier),
                    contentDescription = null,
                    modifier = Modifier.padding(start = 2.dp).size(18.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                choisi.nomProjet,
                Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                choisi.date.enTexte(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        DropdownMenu(expanded = ouvert, onDismissRequest = { ouvert = false }) {
            tous.forEach { inventaire ->
                DropdownMenuItem(
                    text = { Text("${inventaire.nomProjet}, ${inventaire.date.enTexte()}") },
                    onClick = {
                        choisir(inventaire.id)
                        ouvert = false
                    },
                )
            }
        }
    }
}
