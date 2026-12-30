package dz.estin.almany.licentaire.coeur.inventaire

import dz.estin.almany.licentaire.coeur.licence.Certitude

/** Raison pour laquelle une ligne demande l'attention de l'utilisateur, de la plus à la moins urgente. */
enum class PointAVerifier(val libelle: String, val conseil: String) {
    LICENCE_NON_RENSEIGNEE(
        "Licence non renseignée",
        "Le registre ne donne aucune licence. Cherchez un fichier LICENSE dans le dépôt du projet, ou écrivez à l'auteur.",
    ),
    INTROUVABLE(
        "Absente du registre",
        "Vérifiez le nom de la bibliothèque. Elle a peut-être été retirée ou elle est privée.",
    ),
    HORS_REGISTRE(
        "Hors registre",
        "Elle vient d'un dépôt Git ou d'un serveur privé. Lisez la licence directement à la source.",
    ),
    REGISTRE_INJOIGNABLE(
        "Recherche incomplète",
        "Le registre n'a pas répondu. Relancez la recherche avec une connexion.",
    ),
    LICENCE_NON_RECONNUE(
        "Licence non reconnue",
        "Un texte est déclaré, mais ce n'est pas une licence connue de l'application. Lisez-le avant de décider.",
    ),
    FAMILLE_REFUSEE(
        "Famille refusée",
        "Votre politique refuse cette famille de licences. Cherchez une autre bibliothèque ou changez la politique.",
    ),
    FAMILLE_A_DISCUTER(
        "Famille à discuter",
        "Votre politique demande une discussion avant d'utiliser cette famille de licences.",
    ),
    VARIANTE_NON_PRECISEE(
        "Variante non précisée",
        "La famille est connue, mais pas la version exacte de la licence. Lisez le fichier LICENSE du projet.",
    ),
    VERSION_NON_INDIQUEE(
        "Version non indiquée",
        "Le projet accepte n'importe quelle version. Écrivez une version : la licence peut changer de l'une à l'autre.",
    ),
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
