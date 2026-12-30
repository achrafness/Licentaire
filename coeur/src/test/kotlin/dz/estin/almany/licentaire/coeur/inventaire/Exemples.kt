package dz.estin.almany.licentaire.coeur.inventaire

import dz.estin.almany.licentaire.coeur.licence.NormaliseurLicence
import dz.estin.almany.licentaire.coeur.licence.TexteLicence
import dz.estin.almany.licentaire.coeur.modele.Dependance
import dz.estin.almany.licentaire.coeur.modele.Registre
import dz.estin.almany.licentaire.coeur.modele.Usage
import dz.estin.almany.licentaire.coeur.modele.VersionDeclaree
import java.time.Instant

/** Petites fabriques partagées par les tests. */
internal fun ligne(nom: String, licence: String?, version: String? = "1.0.0", publiee: Boolean = true): Ligne {
    val etat = when {
        !publiee -> EtatRecherche.HORS_REGISTRE
        licence == null -> EtatRecherche.NON_RENSEIGNEE
        else -> EtatRecherche.DECLAREE
    }
    return Ligne(
        dependance = Dependance(
            nom, VersionDeclaree(version, version, fixee = version != null), Registre.NPM, Usage.EXECUTION, publiee,
        ),
        recherche = LicenceTrouvee(
            etat, licence, licence?.let { NormaliseurLicence.normaliser(TexteLicence(it)) }, version,
        ),
    )
}

internal fun inventaire(vararg lignes: Ligne, nom: String = "Essai") = Inventaire(
    id = 1,
    nomProjet = nom,
    nomFichier = "package.json",
    date = Instant.parse("2026-12-30T18:00:00Z"),
    lignes = lignes.toList(),
)
