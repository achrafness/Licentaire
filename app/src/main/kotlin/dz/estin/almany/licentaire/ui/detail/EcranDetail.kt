package dz.estin.almany.licentaire.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dz.estin.almany.licentaire.R
import dz.estin.almany.licentaire.coeur.inventaire.Correction
import dz.estin.almany.licentaire.coeur.inventaire.Ligne
import dz.estin.almany.licentaire.coeur.inventaire.PointAVerifier
import dz.estin.almany.licentaire.coeur.licence.ExpressionLicence
import dz.estin.almany.licentaire.coeur.modele.Dependance
import dz.estin.almany.licentaire.coeur.modele.Registre
import dz.estin.almany.licentaire.ui.composants.BarreDuHaut
import dz.estin.almany.licentaire.ui.composants.BoutonPrincipal
import dz.estin.almany.licentaire.ui.composants.Carte
import dz.estin.almany.licentaire.ui.composants.Chargement
import dz.estin.almany.licentaire.ui.composants.EtiquetteFamille
import dz.estin.almany.licentaire.ui.composants.MessageCentre
import dz.estin.almany.licentaire.ui.composants.TitreDeSection
import dz.estin.almany.licentaire.ui.textes.conseil
import dz.estin.almany.licentaire.ui.textes.ecrire
import dz.estin.almany.licentaire.ui.textes.explication
import dz.estin.almany.licentaire.ui.textes.libelle
import dz.estin.almany.licentaire.ui.textes.resumer
import dz.estin.almany.licentaire.ui.theme.teinte
import dz.estin.almany.licentaire.viewmodel.DetailEtat

/** Actions possibles sur une dépendance. */
class ActionsDetail(
    val retour: () -> Unit,
    val ouvrirPage: (String) -> Unit,
    val corriger: (licence: String, note: String) -> Unit,
    val retirerCorrection: () -> Unit,
)

@Composable
fun EcranDetail(etat: DetailEtat, actions: ActionsDetail) {
    val titre = (etat as? DetailEtat.Pret)?.ligne?.dependance?.nom.orEmpty()
    Scaffold(topBar = { BarreDuHaut(titre, surRetour = actions.retour) }) { marges ->
        val modifier = Modifier.padding(marges)
        when (etat) {
            DetailEtat.Chargement -> Chargement(modifier)
            DetailEtat.Absent -> MessageCentre(
                R.drawable.ic_inventaire,
                stringResource(R.string.inventaire_absent_titre),
                stringResource(R.string.inventaire_absent_texte),
                modifier,
            )
            is DetailEtat.Pret -> Contenu(etat, actions, modifier)
        }
    }
}

@Composable
private fun Contenu(etat: DetailEtat.Pret, actions: ActionsDetail, modifier: Modifier) {
    val ligne = etat.ligne
    Column(modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        PanneauLicence(ligne)
        if (etat.points.isNotEmpty()) PointsAVerifier(etat.points)
        Provenance(ligne, actions.ouvrirPage)
        SaisieCorrection(ligne.correction, actions)
    }
}

/** La réponse de l'application : la licence, sa famille et ce qu'elle demande, à la couleur de la famille. */
@Composable
private fun PanneauLicence(ligne: Ligne) {
    Column(
        Modifier.fillMaxWidth().padding(top = 4.dp)
            .background(ligne.famille.teinte, MaterialTheme.shapes.large)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        EtiquetteFamille(ligne.famille)
        Text(LocalResources.current.resumer(ligne), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(ligne.famille.explication), style = MaterialTheme.typography.bodyLarge)
        ligne.licence?.expression?.let { ConseilDeChoix(it) }
    }
}

/** Avec « MIT OR GPL-3.0-only », dit quelle licence choisir pour avoir le moins d'obligations. */
@Composable
private fun ConseilDeChoix(expression: ExpressionLicence) {
    val aRespecter = expression.licencesARespecter()
    val ressources = LocalResources.current
    val texte = aRespecter.map(ressources::ecrire)
        .reduce { debut, licence -> ressources.getString(R.string.licences_ensemble, debut, licence) }
    val conseil = when {
        aRespecter.singleOrNull() == expression -> return
        expression is ExpressionLicence.Et && aRespecter.joinToString(" AND ") { it.ecriture } == expression.ecriture ->
            stringResource(R.string.toutes_a_respecter, texte)
        else -> stringResource(R.string.choix_le_plus_simple, texte)
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(painterResource(R.drawable.ic_valide), contentDescription = null, modifier = Modifier.size(20.dp))
        Text(conseil, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun PointsAVerifier(points: List<PointAVerifier>) {
    TitreDeSection(stringResource(R.string.titre_a_verifier))
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        points.forEach { point ->
            Row(
                Modifier.fillMaxWidth()
                    .background(MaterialTheme.colorScheme.errorContainer, MaterialTheme.shapes.medium)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val encre = MaterialTheme.colorScheme.onErrorContainer
                Icon(painterResource(R.drawable.ic_alerte), contentDescription = null, tint = encre)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(stringResource(point.libelle), style = MaterialTheme.typography.titleMedium, color = encre)
                    Text(stringResource(point.conseil), style = MaterialTheme.typography.bodyMedium, color = encre)
                }
            }
        }
    }
}

@Composable
private fun Provenance(ligne: Ligne, ouvrirPage: (String) -> Unit) {
    val dependance = ligne.dependance
    TitreDeSection(stringResource(R.string.titre_provenance))
    Carte {
        SelectionContainer {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                champs(ligne).forEach { (nom, valeur) -> Champ(nom, valeur) }
            }
        }
        if (dependance.publiee) {
            FilledTonalButton(
                onClick = { ouvrirPage(dependance.pagePublique) },
                modifier = Modifier.padding(top = 16.dp),
            ) {
                Icon(painterResource(R.drawable.ic_lien), contentDescription = null, Modifier.size(18.dp))
                Text(
                    stringResource(R.string.ouvrir_page, dependance.registre.nomPublic),
                    Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}

/** Ce que l'on sait de la bibliothèque : le nom du champ et sa valeur. Un champ sans valeur n'est pas montré. */
@Composable
private fun champs(ligne: Ligne): List<Pair<Int, String>> {
    val dependance = ligne.dependance
    val derniere = dependance.registre == Registre.PUB_DEV && dependance.publiee
    return listOf(
        R.string.champ_registre to dependance.registre.nomPublic,
        R.string.champ_usage to stringResource(dependance.usage.libelle),
        R.string.champ_version_ecrite to (dependance.version.texte ?: stringResource(R.string.version_absente)),
        R.string.champ_version_consultee to
            (ligne.recherche.versionConsultee ?: stringResource(R.string.version_derniere).takeIf { derniere }),
        R.string.champ_texte_declare to (ligne.recherche.texteDeclare ?: stringResource(R.string.texte_absent)),
        R.string.champ_certitude to if (ligne.correction == null) {
            ligne.licence?.certitude?.let { stringResource(it.libelle) }
        } else {
            stringResource(R.string.certitude_correction)
        },
    ).mapNotNull { (nom, valeur) -> valeur?.let { nom to it } }
}

/** Page de la bibliothèque sur le site du registre. */
internal val Dependance.pagePublique: String
    get() = when (registre) {
        Registre.NPM -> "https://www.npmjs.com/package/$nom"
        Registre.PUB_DEV -> "https://pub.dev/packages/$nom"
    }

@Composable
private fun Champ(nom: Int, valeur: String) {
    Column {
        Text(
            stringResource(nom),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(valeur, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun SaisieCorrection(correction: Correction?, actions: ActionsDetail) {
    var licence by rememberSaveable(correction) { mutableStateOf(correction?.licence.orEmpty()) }
    var note by rememberSaveable(correction) { mutableStateOf(correction?.note.orEmpty()) }

    TitreDeSection(stringResource(R.string.titre_correction))
    Carte {
        Text(
            stringResource(if (correction == null) R.string.correction_aide else R.string.correction_active),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = licence,
            onValueChange = { licence = it },
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            label = { Text(stringResource(R.string.correction_licence)) },
            placeholder = { Text("MIT") },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
        )
        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            label = { Text(stringResource(R.string.correction_note)) },
            minLines = 2,
            shape = MaterialTheme.shapes.medium,
        )
        BoutonPrincipal(
            stringResource(R.string.enregistrer),
            surClic = { actions.corriger(licence, note) },
            modifier = Modifier.padding(top = 16.dp),
            actif = licence.isNotBlank(),
        )
        if (correction != null) {
            TextButton(onClick = actions.retirerCorrection, Modifier.align(Alignment.CenterHorizontally)) {
                Text(stringResource(R.string.correction_retirer))
            }
        }
    }
    Spacer(Modifier.height(24.dp))
}
