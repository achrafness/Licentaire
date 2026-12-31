package dz.estin.almany.licentaire.ui.composants

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dz.estin.almany.licentaire.R
import dz.estin.almany.licentaire.coeur.inventaire.Ligne
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import dz.estin.almany.licentaire.ui.textes.libelle
import dz.estin.almany.licentaire.ui.textes.resumer
import dz.estin.almany.licentaire.ui.theme.couleur
import dz.estin.almany.licentaire.ui.theme.couleurVive
import dz.estin.almany.licentaire.ui.theme.teinte

/** Barre du haut, la même sur tous les écrans. Sans [surRetour], il n'y a pas de flèche. */
@Composable
fun BarreDuHaut(titre: String, surRetour: (() -> Unit)? = null, actions: @Composable RowScope.() -> Unit = {}) {
    BarreDuHaut({ Text(titre, maxLines = 1, overflow = TextOverflow.Ellipsis) }, surRetour, actions)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarreDuHaut(
    titre: @Composable () -> Unit,
    surRetour: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = titre,
        navigationIcon = {
            if (surRetour != null) BoutonIcone(R.drawable.ic_retour, stringResource(R.string.retour), surRetour)
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

@Composable
fun BoutonIcone(@DrawableRes icone: Int, description: String, surClic: () -> Unit, actif: Boolean = true) {
    IconButton(onClick = surClic, enabled = actif) {
        Icon(painterResource(icone), contentDescription = description)
    }
}

/** Pastille de couleur suivie du nom de la famille. */
@Composable
fun EtiquetteFamille(famille: FamilleLicence, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Pastille(famille)
        Text(stringResource(famille.libelle), style = MaterialTheme.typography.labelLarge, color = famille.couleur)
    }
}

/** Le bouton le plus important d'un écran, un seul par écran. */
@Composable
fun BoutonPrincipal(texte: String, surClic: () -> Unit, modifier: Modifier = Modifier, actif: Boolean = true) {
    Button(
        onClick = surClic,
        modifier = modifier.fillMaxWidth().heightIn(min = 54.dp),
        enabled = actif,
        shape = MaterialTheme.shapes.medium,
    ) { Text(texte, style = MaterialTheme.typography.titleMedium) }
}

/** Petit bloc de couleur, comme ceux du logo. */
@Composable
fun Pastille(famille: FamilleLicence, modifier: Modifier = Modifier) {
    Box(modifier.size(12.dp).clip(FormePastille).background(famille.couleurVive))
}

private val FormePastille = RoundedCornerShape(4.dp)

/** La licence d'une ligne, sur un fond à la couleur de sa famille. Une licence manquante est mise en avant. */
@Composable
fun EtiquetteLicence(ligne: Ligne, modifier: Modifier = Modifier) {
    val manque = ligne.licence == null
    val couleurs = MaterialTheme.colorScheme
    val encre = if (manque) couleurs.onErrorContainer else ligne.famille.couleur
    Row(
        modifier
            .background(if (manque) couleurs.errorContainer else ligne.famille.teinte, MaterialTheme.shapes.extraSmall)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (manque) Icon(painterResource(R.drawable.ic_alerte), null, Modifier.size(16.dp), tint = encre)
        Text(
            LocalResources.current.resumer(ligne),
            style = MaterialTheme.typography.labelLarge,
            color = encre,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Un point à vérifier, avec son icône. */
@Composable
fun LigneAlerte(texte: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(
            painterResource(R.drawable.ic_alerte),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.error,
        )
        Text(texte, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
    }
}

/**
 * Forme d'une ligne dans une liste. Les lignes sont des blocs empilés, comme dans le logo :
 * seuls les coins extérieurs de la liste sont bien arrondis.
 */
fun formeDeLigne(rang: Int, total: Int): Shape {
    val haut = if (rang == 0) ARRONDI_LISTE else ARRONDI_LIGNE
    val bas = if (rang == total - 1) ARRONDI_LISTE else ARRONDI_LIGNE
    return RoundedCornerShape(topStart = haut, topEnd = haut, bottomStart = bas, bottomEnd = bas)
}

private val ARRONDI_LISTE = 20.dp
private val ARRONDI_LIGNE = 6.dp

/** Espace entre deux lignes d'une liste. */
val EcartLignes = 3.dp

/** Ligne d'une liste. Sans [surClic], elle ne réagit pas à un appui. */
@Composable
fun LigneDeListe(
    rang: Int,
    total: Int,
    modifier: Modifier = Modifier,
    surClic: (() -> Unit)? = null,
    contenu: @Composable RowScope.() -> Unit,
) {
    val forme = formeDeLigne(rang, total)
    val clic = if (surClic == null) Modifier else Modifier.clickable(onClick = surClic)
    Row(
        modifier.fillMaxWidth()
            .clip(forme)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .then(clic)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        content = contenu,
    )
}

/** Flèche discrète : la ligne ouvre un autre écran. */
@Composable
fun Suite() {
    Icon(
        painterResource(R.drawable.ic_suivant),
        contentDescription = null,
        modifier = Modifier.size(20.dp),
        tint = MaterialTheme.colorScheme.outline,
    )
}

/** Carte blanche qui regroupe des informations. */
@Composable
fun Carte(modifier: Modifier = Modifier, contenu: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.large)
            .padding(20.dp),
        content = contenu,
    )
}

/** Ce qu'il reste à vérifier : une icône et un texte, jamais une couleur seule. */
@Composable
fun EtatVerification(nombre: Int, modifier: Modifier = Modifier) {
    val rien = nombre == 0
    val couleurs = MaterialTheme.colorScheme
    Row(
        modifier
            .background(if (rien) couleurs.secondaryContainer else couleurs.errorContainer, CircleShape)
            .padding(start = 8.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val encre = if (rien) couleurs.onSecondaryContainer else couleurs.onErrorContainer
        Icon(
            painterResource(if (rien) R.drawable.ic_valide else R.drawable.ic_alerte),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = encre,
        )
        Text(texteAVerifier(nombre), style = MaterialTheme.typography.labelLarge, color = encre)
    }
}

@Composable
fun texteAVerifier(nombre: Int): String = if (nombre == 0) {
    stringResource(R.string.rien_a_verifier)
} else {
    pluralStringResource(R.plurals.a_verifier, nombre, nombre)
}

@Composable
fun TitreDeSection(texte: String, espace: Dp = 28.dp) {
    Text(
        texte,
        modifier = Modifier.padding(top = espace, bottom = 10.dp).semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
    )
}

/** Écran sans contenu : il dit pourquoi, et propose quoi faire. */
@Composable
fun MessageCentre(
    @DrawableRes icone: Int,
    titre: String,
    texte: String,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {},
) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painterResource(icone),
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(20.dp))
        Text(titre, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            texte,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        actions()
    }
}

@Composable
fun Chargement(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}
