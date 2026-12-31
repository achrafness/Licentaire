package dz.estin.almany.licentaire.coeur.inventaire

import dz.estin.almany.licentaire.coeur.licence.Certitude

/** Raison pour laquelle une ligne demande l'attention de l'utilisateur, de la plus à la moins urgente. */
enum class PointAVerifier {
    LICENCE_NON_RENSEIGNEE,
    INTROUVABLE,
    HORS_REGISTRE,
    REGISTRE_INJOIGNABLE,
    LICENCE_NON_RECONNUE,
    FAMILLE_REFUSEE,
    FAMILLE_A_DISCUTER,
    VARIANTE_NON_PRECISEE,
    VERSION_NON_INDIQUEE,
}

/** Cherche les points à vérifier d'une ligne, du plus au moins urgent. */
fun Ligne.pointsAVerifier(politique: Politique): List<PointAVerifier> {
    val points = buildList {
        val licence = licence
        if (licence == null) {
            pointSansLicence(recherche.etat)?.let(::add)
        } else {
            when (licence.certitude) {
                Certitude.INCONNUE -> add(PointAVerifier.LICENCE_NON_RECONNUE)
                Certitude.PARTIELLE -> add(PointAVerifier.VARIANTE_NON_PRECISEE)
                Certitude.EXACTE, Certitude.DEDUITE -> Unit
            }
            if (licence.certitude != Certitude.INCONNUE) {
                when (politique[licence.famille]) {
                    Decision.REFUSEE -> add(PointAVerifier.FAMILLE_REFUSEE)
                    Decision.A_DISCUTER -> add(PointAVerifier.FAMILLE_A_DISCUTER)
                    Decision.ACCEPTEE -> Unit
                }
            }
        }
        if (dependance.publiee && !dependance.version.fixee && dependance.version.reference == null) {
            add(PointAVerifier.VERSION_NON_INDIQUEE)
        }
    }
    return points.sorted()
}

private fun pointSansLicence(etat: EtatRecherche): PointAVerifier? = when (etat) {
    EtatRecherche.NON_RENSEIGNEE -> PointAVerifier.LICENCE_NON_RENSEIGNEE
    EtatRecherche.INTROUVABLE -> PointAVerifier.INTROUVABLE
    EtatRecherche.HORS_REGISTRE -> PointAVerifier.HORS_REGISTRE
    EtatRecherche.INDISPONIBLE -> PointAVerifier.REGISTRE_INJOIGNABLE
    EtatRecherche.DECLAREE -> null
}
