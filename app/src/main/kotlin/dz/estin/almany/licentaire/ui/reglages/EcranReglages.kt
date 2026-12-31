package dz.estin.almany.licentaire.ui.reglages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dz.estin.almany.licentaire.R
import dz.estin.almany.licentaire.coeur.inventaire.Decision
import dz.estin.almany.licentaire.coeur.inventaire.Politique
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import dz.estin.almany.licentaire.data.reglages.ChoixLangue
import dz.estin.almany.licentaire.data.reglages.ChoixTheme
import dz.estin.almany.licentaire.data.reglages.Reglages
import dz.estin.almany.licentaire.ui.composants.BarreDuHaut
import dz.estin.almany.licentaire.ui.composants.Carte
import dz.estin.almany.licentaire.ui.composants.EtiquetteFamille
import dz.estin.almany.licentaire.ui.composants.NomEtLogo
import dz.estin.almany.licentaire.ui.composants.TitreDeSection
import dz.estin.almany.licentaire.ui.textes.libelle

/** Actions possibles dans les réglages. */
class ActionsReglages(
    val retour: () -> Unit,
    val choisirLangue: (ChoixLangue) -> Unit,
    val choisirTheme: (ChoixTheme) -> Unit,
    val decider: (FamilleLicence, Decision) -> Unit,
    val activerVeille: (Boolean) -> Unit,
)

@Composable
fun EcranReglages(reglages: Reglages, langue: ChoixLangue, version: String, actions: ActionsReglages) {
    Scaffold(topBar = { BarreDuHaut(stringResource(R.string.reglages), surRetour = actions.retour) }) { marges ->
        Column(
            Modifier.padding(marges).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        ) {
            SectionLangue(langue, actions.choisirLangue)
            SectionPolitique(reglages.politique, actions.decider)
            SectionTheme(reglages.theme, actions.choisirTheme)
            SectionVeille(reglages.veilleActive, actions.activerVeille)
            SectionAPropos(version)
        }
    }
}

@Composable
private fun SectionLangue(langue: ChoixLangue, choisir: (ChoixLangue) -> Unit) {
    TitreDeSection(stringResource(R.string.langue_titre), espace = 8.dp)
    Carte { ChoixUnique(ChoixLangue.entries, langue, ChoixLangue::libelle, choisir) }
}

@Composable
private fun SectionPolitique(politique: Politique, decider: (FamilleLicence, Decision) -> Unit) {
    TitreDeSection(stringResource(R.string.politique_titre))
    Text(
        stringResource(R.string.politique_aide),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Carte(Modifier.padding(top = 12.dp)) {
        Politique.FAMILLES_REGLABLES.forEachIndexed { rang, famille ->
            EtiquetteFamille(famille, Modifier.padding(top = if (rang == 0) 0.dp else 18.dp, bottom = 6.dp))
            ChoixUnique(
                options = Decision.entries,
                choisie = politique[famille],
                libelle = Decision::libelle,
                surChoix = { decider(famille, it) },
            )
        }
    }
}

@Composable
private fun SectionTheme(theme: ChoixTheme, choisir: (ChoixTheme) -> Unit) {
    TitreDeSection(stringResource(R.string.theme_titre))
    Carte { ChoixUnique(ChoixTheme.entries, theme, ChoixTheme::libelle, choisir) }
}

private val ChoixLangue.libelle: Int
    get() = when (this) {
        ChoixLangue.SYSTEME -> R.string.langue_systeme
        ChoixLangue.FRANCAIS -> R.string.langue_francais
        ChoixLangue.ANGLAIS -> R.string.langue_anglais
    }

private val ChoixTheme.libelle: Int
    get() = when (this) {
        ChoixTheme.SYSTEME -> R.string.theme_systeme
        ChoixTheme.CLAIR -> R.string.theme_clair
        ChoixTheme.SOMBRE -> R.string.theme_sombre
    }

/** @param libelle texte d'une option, dans les ressources. */
@Composable
private fun <T> ChoixUnique(options: List<T>, choisie: T, libelle: (T) -> Int, surChoix: (T) -> Unit) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        options.forEachIndexed { rang, option ->
            SegmentedButton(
                selected = option == choisie,
                onClick = { surChoix(option) },
                shape = SegmentedButtonDefaults.itemShape(rang, options.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primary,
                    activeContentColor = MaterialTheme.colorScheme.onPrimary,
                    inactiveContainerColor = Color.Transparent,
                    inactiveBorderColor = MaterialTheme.colorScheme.outline,
                ),
                label = { Text(stringResource(libelle(option)), maxLines = 1) },
                icon = {},
            )
        }
    }
}

@Composable
private fun SectionVeille(active: Boolean, activer: (Boolean) -> Unit) {
    TitreDeSection(stringResource(R.string.veille_section))
    Row(
        Modifier.fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .toggleable(value = active, role = Role.Switch, onValueChange = activer)
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.veille_aide), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Switch(checked = active, onCheckedChange = null)
    }
}

@Composable
private fun SectionAPropos(version: String) {
    TitreDeSection(stringResource(R.string.a_propos))
    Carte {
        NomEtLogo()
        Text(
            stringResource(R.string.a_propos_texte, version),
            Modifier.padding(top = 14.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            stringResource(R.string.a_propos_bibliotheques),
            Modifier.padding(top = 20.dp, bottom = 4.dp),
            style = MaterialTheme.typography.titleMedium,
        )
        stringArrayResource(R.array.bibliotheques).forEach { ligne ->
            Text(
                ligne,
                Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    Spacer(Modifier.height(24.dp))
}
