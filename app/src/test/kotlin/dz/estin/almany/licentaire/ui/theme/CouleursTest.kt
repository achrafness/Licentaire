package dz.estin.almany.licentaire.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import org.junit.Assert.assertTrue
import org.junit.Test

/** Règles WCAG, niveau AA : un contraste d'au moins 4,5 pour un texte, et d'au moins 3 pour une forme. */
class CouleursTest {

    private fun contraste(texte: Color, fond: Color): Float {
        val (clair, fonce) = listOf(texte.luminance(), fond.luminance()).sortedDescending()
        return (clair + 0.05f) / (fonce + 0.05f)
    }

    private fun verifier(nom: String, texte: Color, fond: Color, minimum: Float = 4.5f) {
        val valeur = contraste(texte, fond)
        assertTrue("$nom : contraste $valeur", valeur >= minimum)
    }

    @Test
    fun les_familles_se_lisent_sur_tous_les_fonds() {
        for (sombre in listOf(false, true)) {
            val couleurs = if (sombre) CouleursSombres else CouleursClaires
            for (famille in FamilleLicence.entries) {
                val nom = "${famille.libelle}, thème ${if (sombre) "sombre" else "clair"}"
                val texte = famille.couleur(sombre)
                verifier("$nom, fond de l'écran", texte, couleurs.background)
                verifier("$nom, carte", texte, couleurs.surfaceContainerLow)
                verifier("$nom, étiquette", texte, famille.teinte(sombre))
                verifier("$nom, graphique", famille.couleurVive(sombre), couleurs.surfaceContainerLow, minimum = 3f)
            }
        }
    }

    @Test
    fun les_textes_se_lisent_dans_les_deux_themes() {
        for (couleurs in listOf(CouleursClaires, CouleursSombres)) verifierTextes(couleurs)
    }

    private fun verifierTextes(couleurs: ColorScheme) = with(couleurs) {
        for (fond in listOf(background, surfaceContainerLow)) {
            verifier("texte", onSurface, fond)
            verifier("texte secondaire", onSurfaceVariant, fond)
            verifier("titre de section", primary, fond)
            verifier("alerte", error, fond)
        }
        verifier("bouton principal", onPrimary, primary)
        verifier("panneau", onPrimaryContainer, primaryContainer)
        verifier("filtre choisi", onSecondaryContainer, secondaryContainer)
        verifier("carte d'alerte", onErrorContainer, errorContainer)
    }
}
