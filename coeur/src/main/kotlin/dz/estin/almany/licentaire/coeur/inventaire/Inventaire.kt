package dz.estin.almany.licentaire.coeur.inventaire

import dz.estin.almany.licentaire.coeur.analyse.Remarque
import dz.estin.almany.licentaire.coeur.licence.LicenceNormalisee
import dz.estin.almany.licentaire.coeur.licence.NormaliseurLicence
import dz.estin.almany.licentaire.coeur.licence.TexteLicence
import dz.estin.almany.licentaire.coeur.modele.Dependance
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import java.time.Instant

/** Comment s'est terminée la recherche dans le registre. */
enum class EtatRecherche {
    DECLAREE,
    NON_RENSEIGNEE,

    /** Le registre ne connaît pas ce nom. */
    INTROUVABLE,

    /** Dépôt Git ou serveur privé : le registre n'est pas interrogé. */
    HORS_REGISTRE,

    /** Le registre n'a pas répondu. */
    INDISPONIBLE,
}

/**
 * Ce que le registre a répondu pour une bibliothèque.
 *
 * On garde les textes tels qu'ils ont été déclarés ; la licence normalisée est recalculée à la lecture.
 * Ainsi, un ancien inventaire profite des règles ajoutées depuis.
 *
 * @property textes textes du registre. S'il y en a plusieurs, ils sont au choix.
 * @property versionConsultee version dont les métadonnées ont été lues, si le registre la donne.
 */
data class LicenceTrouvee(
    val etat: EtatRecherche,
    val textes: List<TexteLicence> = emptyList(),
    val versionConsultee: String? = null,
) {
    val normalisee: LicenceNormalisee? by lazy { NormaliseurLicence.normaliserAuChoix(textes) }

    /** Texte montré à l'utilisateur, sans aucune interprétation. */
    val texteDeclare: String?
        get() = textes.mapNotNull { it.nom ?: it.adresse }.joinToString(" OR ").ifEmpty { null }

    companion object {
        /** `DECLAREE` ou `NON_RENSEIGNEE`, selon que le registre donne au moins un texte. */
        fun depuis(textes: List<TexteLicence>, versionConsultee: String? = null) = LicenceTrouvee(
            etat = if (textes.isEmpty()) EtatRecherche.NON_RENSEIGNEE else EtatRecherche.DECLAREE,
            textes = textes,
            versionConsultee = versionConsultee,
        )
    }
}

/** Licence saisie par l'utilisateur quand le registre ne suffit pas. */
data class Correction(val licence: String, val note: String) {
    val normalisee: LicenceNormalisee? get() = NormaliseurLicence.normaliser(TexteLicence(licence))
}

/** Une ligne de l'inventaire : une dépendance, la réponse du registre et une correction éventuelle. */
data class Ligne(
    val dependance: Dependance,
    val recherche: LicenceTrouvee,
    val correction: Correction? = null,
) {
    /** La correction de l'utilisateur passe avant la réponse du registre. */
    val licence: LicenceNormalisee? get() = correction?.normalisee ?: recherche.normalisee

    val famille: FamilleLicence get() = licence?.famille ?: FamilleLicence.INCONNUE

    /** Écriture de la licence, ou code de la raison de son absence. Deux lignes au même résumé ont la même licence. */
    val resumeLicence: String get() = licence?.expression?.ecriture ?: recherche.etat.name
}

/** Nombre de bibliothèques par famille, dans l'ordre des niveaux et sans les familles vides. */
fun List<Ligne>.repartition(): Map<FamilleLicence, Int> =
    groupingBy(Ligne::famille).eachCount().toSortedMap(compareBy(FamilleLicence::niveau))

/** Photo des dépendances d'un projet à une date donnée. */
data class Inventaire(
    val id: Long,
    val nomProjet: String,
    val nomFichier: String,
    val date: Instant,
    val lignes: List<Ligne>,
    val remarques: List<Remarque> = emptyList(),
) {
    val repartition: Map<FamilleLicence, Int> get() = lignes.repartition()

    val nombreNonRenseignees: Int
        get() = lignes.count { it.licence == null && it.recherche.etat == EtatRecherche.NON_RENSEIGNEE }
}
