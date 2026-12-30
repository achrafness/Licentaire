package dz.estin.almany.licentaire.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence

internal val CouleursClaires = lightColorScheme(
    primary = Color(0xFF0B4F5C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCFE9EA),
    onPrimaryContainer = Color(0xFF06303A),
    secondary = Color(0xFF3F6268),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCEBEA),
    onSecondaryContainer = Color(0xFF14302F),
    background = Color(0xFFF2F6F5),
    onBackground = Color(0xFF10201F),
    surface = Color(0xFFF2F6F5),
    onSurface = Color(0xFF10201F),
    surfaceVariant = Color(0xFFE0E9E8),
    onSurfaceVariant = Color(0xFF435655),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFEAF0EF),
    surfaceContainerHigh = Color(0xFFE4ECEA),
    surfaceContainerHighest = Color(0xFFDCE6E4),
    outline = Color(0xFF758886),
    outlineVariant = Color(0xFFCBD7D5),
    error = Color(0xFFB3321E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFE3DC),
    onErrorContainer = Color(0xFF651A0B),
)

internal val CouleursSombres = darkColorScheme(
    primary = Color(0xFF7FD6D3),
    onPrimary = Color(0xFF00363B),
    primaryContainer = Color(0xFF0F4854),
    onPrimaryContainer = Color(0xFFD6F1F0),
    secondary = Color(0xFFAFCBC9),
    onSecondary = Color(0xFF17312F),
    secondaryContainer = Color(0xFF243B3D),
    onSecondaryContainer = Color(0xFFD3E8E6),
    background = Color(0xFF0B1416),
    onBackground = Color(0xFFDEE8E7),
    surface = Color(0xFF0B1416),
    onSurface = Color(0xFFDEE8E7),
    surfaceVariant = Color(0xFF253437),
    onSurfaceVariant = Color(0xFFB0C0BF),
    surfaceContainerLowest = Color(0xFF070E10),
    surfaceContainerLow = Color(0xFF132124),
    surfaceContainer = Color(0xFF17272A),
    surfaceContainerHigh = Color(0xFF1F3134),
    surfaceContainerHighest = Color(0xFF293C3F),
    outline = Color(0xFF839694),
    outlineVariant = Color(0xFF2F4245),
    error = Color(0xFFFFB4A3),
    onError = Color(0xFF5C1808),
    errorContainer = Color(0xFF54241A),
    onErrorContainer = Color(0xFFFFDAD1),
)

/** Couleurs du logo : le projet en bas, puis deux bibliothèques. Elles changent avec le fond, pas avec l'écran. */
internal class CouleursLogo(val projet: Color, val milieu: Color, val haut: Color) {
    companion object {
        val SurClair = CouleursLogo(projet = Color(0xFF0B4F5C), milieu = Color(0xFFF0A92E), haut = Color(0xFF1F9D6B))
        val SurSombre = CouleursLogo(projet = Color(0xFFEEF4F3), milieu = Color(0xFFF6C35C), haut = Color(0xFF7FE3B8))
    }
}

/**
 * Couleur d'une famille pour les textes. Chaque ton garde un contraste d'au moins 4,5 avec le fond de son thème,
 * et la couleur n'est jamais seule : le nom de la famille est toujours écrit à côté.
 */
internal fun FamilleLicence.couleur(sombre: Boolean): Color = when (this) {
    FamilleLicence.PERMISSIVE -> if (sombre) Color(0xFF7FD1AC) else Color(0xFF13704A)
    FamilleLicence.COPYLEFT_FAIBLE -> if (sombre) Color(0xFF8FBDF0) else Color(0xFF1F5AA3)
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
