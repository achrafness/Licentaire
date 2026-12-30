package dz.estin.almany.licentaire.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
import dz.estin.almany.licentaire.ui.composants.Chargement
import dz.estin.almany.licentaire.ui.composants.EtiquetteFamille
import dz.estin.almany.licentaire.ui.composants.MessageCentre
import dz.estin.almany.licentaire.ui.composants.TitreDeSection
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
        CarteLicence(ligne)
        if (etat.points.isNotEmpty()) PointsAVerifier(etat.points)
        Provenance(ligne, actions.ouvrirPage)
        SaisieCorrection(ligne.correction, actions)
    }
}

@Composable
private fun CarteLicence(ligne: Ligne) {
    Card(
        Modifier.fillMaxWidth().padding(top = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(ligne.resumeLicence, style = MaterialTheme.typography.titleLarge)
            EtiquetteFamille(ligne.famille)
            Text(ligne.famille.explication, style = MaterialTheme.typography.bodyLarge)
            ligne.licence?.expression?.let { ConseilDeChoix(it) }
        }
    }
}

/** Avec « MIT OR GPL-3.0-only », dit quelle licence choisir pour avoir le moins d'obligations. */
@Composable
private fun ConseilDeChoix(expression: ExpressionLicence) {
    val aRespecter = expression.licencesARespecter()
    val texte = aRespecter.joinToString(" et ") { it.ecriture }
    when {
        texte == expression.ecriture -> return
        expression is ExpressionLicence.Et && aRespecter.joinToString(" AND ") { it.ecriture } == expression.ecriture ->
            Text(stringResource(R.string.toutes_a_respecter, texte), style = MaterialTheme.typography.bodyMedium)
        else -> Text(stringResource(R.string.choix_le_plus_simple, texte), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun PointsAVerifier(points: List<PointAVerifier>) {
    TitreDeSection(stringResource(R.string.titre_a_verifier))
    points.forEach { point ->
        Column(Modifier.padding(bottom = 12.dp)) {
            Text(
                point.libelle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.error,
            )
            Text(point.conseil, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun Provenance(ligne: Ligne, ouvrirPage: (String) -> Unit) {
    val dependance = ligne.dependance
    TitreDeSection(stringResource(R.string.titre_provenance))
    SelectionContainer {
        Column {
            Champ(R.string.champ_registre, dependance.registre.libelle)
            Champ(R.string.champ_usage, dependance.usage.libelle)
            Champ(R.string.champ_version_ecrite, dependance.version.texte ?: stringResource(R.string.version_absente))
            val consultee = ligne.recherche.versionConsultee
                ?: stringResource(R.string.version_derniere).takeIf {
                    dependance.registre == Registre.PUB_DEV &&
                        dependance.publiee
                }
            if (consultee != null) Champ(R.string.champ_version_consultee, consultee)
            Champ(R.string.champ_texte_declare, ligne.recherche.texteDeclare ?: stringResource(R.string.texte_absent))
            val fiabilite = if (ligne.correction == null) {
                ligne.licence?.certitude?.libelle
            } else {
                stringResource(R.string.certitude_correction)
            }
            if (fiabilite != null) Champ(R.string.champ_certitude, fiabilite)
        }
    }
    if (dependance.publiee) {
        OutlinedButton(onClick = { ouvrirPage(dependance.pagePublique) }, Modifier.padding(top = 8.dp)) {
            Text(stringResource(R.string.ouvrir_page, dependance.registre.libelle))
        }
    }
}

/** Page de la bibliothèque sur le site du registre. */
internal val Dependance.pagePublique: String
    get() = when (registre) {
        Registre.NPM -> "https://www.npmjs.com/package/$nom"
        Registre.PUB_DEV -> "https://pub.dev/packages/$nom"
    }

@Composable
private fun Champ(nom: Int, valeur: String) {
    Column(Modifier.padding(vertical = 6.dp)) {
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
    Text(
        stringResource(if (correction == null) R.string.correction_aide else R.string.correction_active),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    OutlinedTextField(
        value = licence,
        onValueChange = { licence = it },
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        label = { Text(stringResource(R.string.correction_licence)) },
        placeholder = { Text("MIT") },
        singleLine = true,
    )
    OutlinedTextField(
        value = note,
        onValueChange = { note = it },
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        label = { Text(stringResource(R.string.correction_note)) },
        minLines = 2,
    )
    Button(
        onClick = { actions.corriger(licence, note) },
        modifier = Modifier.padding(top = 12.dp),
        enabled = licence.isNotBlank(),
    ) { Text(stringResource(R.string.enregistrer)) }
    if (correction != null) {
        TextButton(onClick = actions.retirerCorrection) { Text(stringResource(R.string.correction_retirer)) }
    }
    Spacer(Modifier.height(24.dp))
}
