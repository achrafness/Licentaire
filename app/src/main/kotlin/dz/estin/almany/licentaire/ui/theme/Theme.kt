package dz.estin.almany.licentaire.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dz.estin.almany.licentaire.R
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import dz.estin.almany.licentaire.data.reglages.ChoixTheme

private val LocalThemeSombre = staticCompositionLocalOf { false }

/** Titres : une police de caractère, serrée. */
private val Titres = FontFamily(Font(R.font.bricolage_grotesque_gras, FontWeight.Bold))

/** Tout le reste : une police simple, lisible en petit. */
private val Texte = FontFamily(
    Font(R.font.figtree_normal, FontWeight.Normal),
    Font(R.font.figtree_demi_gras, FontWeight.SemiBold),
    Font(R.font.figtree_gras, FontWeight.Bold),
)

private val Typographie = Typography().run {
    fun TextStyle.titre() = copy(fontFamily = Titres, fontWeight = FontWeight.Bold, letterSpacing = (-0.02).em)
    fun TextStyle.fort() = copy(fontFamily = Texte, fontWeight = FontWeight.SemiBold, letterSpacing = 0.em)
    fun TextStyle.simple() = copy(fontFamily = Texte, letterSpacing = 0.em)
    copy(
        displayMedium = displayMedium.titre(),
        displaySmall = displaySmall.titre(),
        headlineMedium = headlineMedium.titre(),
        headlineSmall = headlineSmall.titre(),
        titleLarge = titleLarge.titre().copy(fontSize = 20.sp),
        titleMedium = titleMedium.fort(),
        titleSmall = titleSmall.fort(),
        bodyLarge = bodyLarge.simple(),
        bodyMedium = bodyMedium.simple(),
        bodySmall = bodySmall.simple(),
        labelLarge = labelLarge.fort(),
        labelMedium = labelMedium.fort(),
        labelSmall = labelSmall.fort(),
    )
}

private val Formes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/** Vrai si ce choix donne un thème sombre en ce moment. */
@Composable
@ReadOnlyComposable
fun ChoixTheme.estSombre(): Boolean = when (this) {
    ChoixTheme.SYSTEME -> isSystemInDarkTheme()
    ChoixTheme.CLAIR -> false
    ChoixTheme.SOMBRE -> true
}

@Composable
fun ThemeLicentaire(sombre: Boolean = isSystemInDarkTheme(), contenu: @Composable () -> Unit) {
    CompositionLocalProvider(LocalThemeSombre provides sombre) {
        MaterialTheme(
            colorScheme = if (sombre) CouleursSombres else CouleursClaires,
            typography = Typographie,
            shapes = Formes,
        ) {
            // Ce fond reste visible entre deux écrans.
            Surface(color = MaterialTheme.colorScheme.background, content = contenu)
        }
    }
}

/**
 * Panneau bleu pétrole, presque le même dans les deux thèmes. Son contenu prend les couleurs claires du thème sombre :
 * les familles et les textes restent lisibles sur ce fond.
 */
@Composable
fun Panneau(modifier: Modifier = Modifier, forme: Shape = MaterialTheme.shapes.large, contenu: @Composable () -> Unit) {
    val fond = if (LocalThemeSombre.current) CouleursSombres.primaryContainer else CouleursClaires.primary
    CompositionLocalProvider(LocalThemeSombre provides true) {
        MaterialTheme(colorScheme = CouleursSombres.copy(onSurfaceVariant = CouleursSombres.onPrimaryContainer)) {
            Surface(modifier, shape = forme, color = fond, contentColor = Color.White, content = contenu)
        }
    }
}

/** Couleur de la famille pour un graphique ou une pastille. */
val FamilleLicence.couleurVive: Color
    @Composable @ReadOnlyComposable
    get() = couleurVive(LocalThemeSombre.current)

/** Couleur de la famille pour un texte, dans le thème en cours. */
val FamilleLicence.couleur: Color
    @Composable @ReadOnlyComposable
    get() = couleur(LocalThemeSombre.current)

/** Fond d'étiquette de la famille dans le thème en cours. */
val FamilleLicence.teinte: Color
    @Composable @ReadOnlyComposable
    get() = teinte(LocalThemeSombre.current)

/** Couleurs du logo sur le fond de l'écran. */
internal val couleursLogo: CouleursLogo
    @Composable @ReadOnlyComposable
    get() = if (LocalThemeSombre.current) CouleursLogo.SurSombre else CouleursLogo.SurClair
