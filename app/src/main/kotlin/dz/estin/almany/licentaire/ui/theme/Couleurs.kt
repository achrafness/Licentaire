package dz.estin.almany.licentaire.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence

/** Les deux couleurs de la marque : l'encre du sceau et le lilas, qu'aucune famille de licences n'utilise. */
internal val Encre = Color(0xFF06303A)
internal val Lilas = Color(0xFFC9BBFF)

internal val CouleursClaires = lightColorScheme(
    primary = Color(0xFF06303A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDAD0FF),
    onPrimaryContainer = Color(0xFF06303A),
    secondary = Color(0xFF3F5F67),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8E2FF),
    onSecondaryContainer = Color(0xFF06303A),
    background = Color(0xFFF4F5FA),
    onBackground = Color(0xFF0B2128),
    surface = Color(0xFFF4F5FA),
    onSurface = Color(0xFF0B2128),
    surfaceVariant = Color(0xFFE3E6ED),
    onSurfaceVariant = Color(0xFF46595F),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFECEEF4),
    surfaceContainerHigh = Color(0xFFE6E8F0),
    surfaceContainerHighest = Color(0xFFDFE2EB),
    outline = Color(0xFF74868C),
    outlineVariant = Color(0xFFCBD2D9),
    error = Color(0xFFB3321E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFE3DC),
    onErrorContainer = Color(0xFF651A0B),
)

internal val CouleursSombres = darkColorScheme(
    primary = Color(0xFFC9BBFF),
    onPrimary = Color(0xFF06303A),
    primaryContainer = Color(0xFF0F4552),
    onPrimaryContainer = Color(0xFFE8E2FF),
    secondary = Color(0xFFB3C7CC),
    onSecondary = Color(0xFF0A2A32),
    secondaryContainer = Color(0xFF363F66),
    onSecondaryContainer = Color(0xFFE8E2FF),
    background = Color(0xFF04191F),
    onBackground = Color(0xFFDCE7EA),
    surface = Color(0xFF04191F),
    onSurface = Color(0xFFDCE7EA),
    surfaceVariant = Color(0xFF213A41),
    onSurfaceVariant = Color(0xFFAFC1C6),
    surfaceContainerLowest = Color(0xFF021216),
    surfaceContainerLow = Color(0xFF0A252C),
    surfaceContainer = Color(0xFF0E2B33),
    surfaceContainerHigh = Color(0xFF15343C),
    surfaceContainerHighest = Color(0xFF1D3E47),
    outline = Color(0xFF7F959B),
    outlineVariant = Color(0xFF274048),
    error = Color(0xFFFFB4A3),
    onError = Color(0xFF5C1808),
    errorContainer = Color(0xFF54241A),
    onErrorContainer = Color(0xFFFFDAD1),
)

/**
 * Couleur d'une famille pour les textes. Chaque ton garde un contraste d'au moins 4,5 avec le fond de son thème,
 * et la couleur n'est jamais seule : le nom de la famille est toujours écrit à côté.
 */
internal fun FamilleLicence.couleur(sombre: Boolean): Color = when (this) {
    FamilleLicence.PERMISSIVE -> if (sombre) Color(0xFF7FD1AC) else Color(0xFF13704A)
    FamilleLicence.COPYLEFT_FAIBLE -> if (sombre) Color(0xFF74C6F4) else Color(0xFF1F5AA3)
    FamilleLicence.COPYLEFT_FORT -> if (sombre) Color(0xFFF0C36A) else Color(0xFF805200)
    FamilleLicence.COPYLEFT_RESEAU -> if (sombre) Color(0xFFFDA77A) else Color(0xFFA83E07)
    FamilleLicence.NON_LIBRE -> if (sombre) Color(0xFFF29AA5) else Color(0xFFA8183A)
    FamilleLicence.INCONNUE -> if (sombre) Color(0xFFB4BEC6) else Color(0xFF55626A)
}

/**
 * Couleur plus vive de la famille, pour les graphiques et les pastilles. Une forme demande moins de contraste
 * qu'un texte : au moins 3. Sur un fond sombre, la couleur des textes est déjà assez vive.
 */
internal fun FamilleLicence.couleurVive(sombre: Boolean): Color = if (sombre) {
    couleur(sombre = true)
} else {
    when (this) {
        FamilleLicence.PERMISSIVE -> Color(0xFF1C9A68)
        FamilleLicence.COPYLEFT_FAIBLE -> Color(0xFF2F7DD1)
        FamilleLicence.COPYLEFT_FORT -> Color(0xFFBD7F06)
        FamilleLicence.COPYLEFT_RESEAU -> Color(0xFFDD5F1E)
        FamilleLicence.NON_LIBRE -> Color(0xFFD23457)
        FamilleLicence.INCONNUE -> Color(0xFF75858D)
    }
}

/** Teinte légère de la famille, pour le fond d'une étiquette posée sur une carte. */
internal fun FamilleLicence.teinte(sombre: Boolean): Color {
    val carte = (if (sombre) CouleursSombres else CouleursClaires).surfaceContainerLow
    return couleur(sombre).copy(alpha = if (sombre) TEINTE_SOMBRE else TEINTE_CLAIRE).compositeOver(carte)
}

private const val TEINTE_CLAIRE = 0.11f
private const val TEINTE_SOMBRE = 0.16f
