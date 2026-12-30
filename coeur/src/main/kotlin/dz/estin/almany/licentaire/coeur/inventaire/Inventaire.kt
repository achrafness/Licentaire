package dz.estin.almany.licentaire.coeur.inventaire

import dz.estin.almany.licentaire.coeur.licence.LicenceNormalisee
import dz.estin.almany.licentaire.coeur.licence.NormaliseurLicence
import dz.estin.almany.licentaire.coeur.licence.TexteLicence
import dz.estin.almany.licentaire.coeur.modele.Dependance
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import java.time.Instant

/** Comment s'est terminée la recherche dans le registre. */
enum class EtatRecherche(val libelle: String) {
    DECLAREE("Licence déclarée"),
    NON_RENSEIGNEE("Licence non renseignée"),
    INTROUVABLE("Absente du registre"),
    HORS_REGISTRE("Hors registre"),
    INDISPONIBLE("Registre injoignable"),
}

/**
 * Ce que le registre a répondu pour une bibliothèque.
 *
 * @property texteDeclare texte exact du registre, montré tel quel à l'utilisateur.
 * @property versionConsultee version dont les métadonnées ont été lues.
 */
data class LicenceTrouvee(
    val etat: EtatRecherche,
    val texteDeclare: String? = null,
    val normalisee: LicenceNormalisee? = null,
    val versionConsultee: String? = null,
)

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

    /** Texte court pour les listes : l'identifiant SPDX, ou la raison de son absence. */
    val resumeLicence: String get() = licence?.expression?.ecriture ?: recherche.etat.libelle
}

/** Photo des dépendances d'un projet à une date donnée. */
data class Inventaire(
    val id: Long,
    val nomProjet: String,
    val nomFichier: String,
    val date: Instant,
    val lignes: List<Ligne>,
    val remarques: List<String> = emptyList(),
) {
    /** Nombre de bibliothèques par famille, dans l'ordre des niveaux et sans les familles vides. */
    val repartition: Map<FamilleLicence, Int>
        get() = lignes.groupingBy(Ligne::famille).eachCount().toSortedMap(compareBy(FamilleLicence::niveau))

    val nombreNonRenseignees: Int
        get() = lignes.count { it.licence == null && it.recherche.etat == EtatRecherche.NON_RENSEIGNEE }
}
