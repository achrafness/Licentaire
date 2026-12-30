package dz.estin.almany.licentaire.ui.comparaison

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dz.estin.almany.licentaire.R
import dz.estin.almany.licentaire.coeur.inventaire.Changement
import dz.estin.almany.licentaire.coeur.inventaire.Inventaire
import dz.estin.almany.licentaire.coeur.inventaire.Ligne
import dz.estin.almany.licentaire.ui.composants.BarreDuHaut
import dz.estin.almany.licentaire.ui.composants.Chargement
import dz.estin.almany.licentaire.ui.composants.MessageCentre
import dz.estin.almany.licentaire.ui.composants.TitreDeSection
import dz.estin.almany.licentaire.ui.composants.enTexte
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
    LazyColumn(modifier, contentPadding = PaddingValues(16.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Selecteur(stringResource(R.string.comparaison_avant), etat.ancien, etat.inventaires, choisirAncien)
                Selecteur(stringResource(R.string.comparaison_apres), etat.recent, etat.inventaires, choisirRecent)
            }
        }
        if (comparaison.sansDifference) {
            item {
                Text(
                    stringResource(R.string.comparaison_identique),
                    Modifier.padding(top = 24.dp),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        changements(titres.licences, comparaison.licencesChangees) { it.resumeLicence }
        lignes(titres.ajoutees, comparaison.ajoutees)
        lignes(titres.retirees, comparaison.retirees)
        changements(titres.versions, comparaison.versionsChangees) { it.dependance.version.texte.orEmpty() }
        val identiques = comparaison.identiques
        if (identiques > 0) {
            item {
                Text(
                    pluralStringResource(R.plurals.comparaison_sans_changement, identiques, identiques),
                    Modifier.padding(top = 24.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private class TitresComparaison(val licences: String, val ajoutees: String, val retirees: String, val versions: String)

private fun LazyListScope.changements(titre: String, liste: List<Changement>, valeur: (Ligne) -> String) {
    if (liste.isEmpty()) return
    item { TitreDeSection("$titre (${liste.size})") }
    items(liste) { changement ->
        LigneTexte(changement.nom, "${valeur(changement.avant)} → ${valeur(changement.apres)}")
    }
}

private fun LazyListScope.lignes(titre: String, liste: List<Ligne>) {
    if (liste.isEmpty()) return
    item { TitreDeSection("$titre (${liste.size})") }
    items(liste) { ligne -> LigneTexte(ligne.dependance.nom, ligne.resumeLicence) }
}

@Composable
private fun LigneTexte(nom: String, texte: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(nom, style = MaterialTheme.typography.titleMedium)
        Text(texte, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

/** Carte qui montre l'inventaire choisi ; un appui ouvre la liste des autres. */
@Composable
private fun Selecteur(titre: String, choisi: Inventaire, tous: List<Inventaire>, choisir: (Long) -> Unit) {
    var ouvert by remember { mutableStateOf(false) }
    Box {
        OutlinedCard(onClick = { ouvert = true }, Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text(titre, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(choisi.nomProjet, style = MaterialTheme.typography.titleMedium)
                Text(choisi.date.enTexte(), style = MaterialTheme.typography.bodySmall)
            }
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
