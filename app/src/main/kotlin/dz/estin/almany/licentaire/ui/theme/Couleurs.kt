package dz.estin.almany.licentaire.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence

internal val CouleursClaires = lightColorScheme(
    primary = Color(0xFF1F4E5F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD3E6EC),
    onPrimaryContainer = Color(0xFF0B2A35),
    secondary = Color(0xFF4A626B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDDE7EA),
    onSecondaryContainer = Color(0xFF1B2B31),
    background = Color(0xFFF5F7F6),
    onBackground = Color(0xFF162126),
    surface = Color(0xFFF5F7F6),
    onSurface = Color(0xFF162126),
    surfaceVariant = Color(0xFFE3E9EA),
    onSurfaceVariant = Color(0xFF47565C),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFEDF1F1),
    surfaceContainerHigh = Color(0xFFE7ECEC),
    surfaceContainerHighest = Color(0xFFE0E6E7),
    outline = Color(0xFF7A898F),
    outlineVariant = Color(0xFFCAD3D5),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9E0DD),
    onErrorContainer = Color(0xFF4A100C),
)

internal val CouleursSombres = darkColorScheme(
    primary = Color(0xFF8CCBE0),
    onPrimary = Color(0xFF06303F),
    primaryContainer = Color(0xFF1F4E5F),
    onPrimaryContainer = Color(0xFFD3E6EC),
    secondary = Color(0xFFB1C9D1),
    onSecondary = Color(0xFF1C333B),
    secondaryContainer = Color(0xFF2B3E45),
    onSecondaryContainer = Color(0xFFD5E4E9),
    background = Color(0xFF0F1619),
    onBackground = Color(0xFFDFE7E9),
    surface = Color(0xFF0F1619),
    onSurface = Color(0xFFDFE7E9),
    surfaceVariant = Color(0xFF2A363B),
    onSurfaceVariant = Color(0xFFB4C1C6),
    surfaceContainerLowest = Color(0xFF0A1012),
    surfaceContainerLow = Color(0xFF182226),
    surfaceContainer = Color(0xFF1B262B),
    surfaceContainerHigh = Color(0xFF243136),
    surfaceContainerHighest = Color(0xFF2E3C42),
    outline = Color(0xFF87969C),
    outlineVariant = Color(0xFF35434A),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF5A2320),
    onErrorContainer = Color(0xFFF9DEDC),
)

/**
 * Couleur d'une famille. Chaque ton garde un contraste d'au moins 4,5 avec le fond de son thème,
 * et la couleur n'est jamais seule : le nom de la famille est toujours écrit à côté.
 */
internal fun FamilleLicence.couleur(sombre: Boolean): Color = when (this) {
    FamilleLicence.PERMISSIVE -> if (sombre) Color(0xFF7FD1AC) else Color(0xFF1F7A55)
    FamilleLicence.COPYLEFT_FAIBLE -> if (sombre) Color(0xFF8FBDF0) else Color(0xFF2560A8)
    FamilleLicence.COPYLEFT_FORT -> if (sombre) Color(0xFFF0C36A) else Color(0xFF8A5A00)
    FamilleLicence.COPYLEFT_RESEAU -> if (sombre) Color(0xFFFDA77A) else Color(0xFFB04309)
    FamilleLicence.NON_LIBRE -> if (sombre) Color(0xFFF29AA5) else Color(0xFFA8183A)
    FamilleLicence.INCONNUE -> if (sombre) Color(0xFFB4BEC6) else Color(0xFF55626A)
}
