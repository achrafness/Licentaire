package dz.estin.almany.licentaire.data.local

import dz.estin.almany.licentaire.coeur.analyse.Remarque
import dz.estin.almany.licentaire.coeur.inventaire.Correction
import dz.estin.almany.licentaire.coeur.inventaire.EtatRecherche
import dz.estin.almany.licentaire.coeur.inventaire.Inventaire
import dz.estin.almany.licentaire.coeur.inventaire.LicenceTrouvee
import dz.estin.almany.licentaire.coeur.inventaire.Ligne
import dz.estin.almany.licentaire.coeur.licence.TexteLicence
import dz.estin.almany.licentaire.coeur.modele.Dependance
import dz.estin.almany.licentaire.coeur.modele.Registre
import dz.estin.almany.licentaire.coeur.modele.Usage
import dz.estin.almany.licentaire.coeur.modele.VersionDeclaree
import java.time.Instant

/** Passage entre les objets du module `coeur` et les lignes de la base. */

fun InventaireAvecLignes.versModele() = Inventaire(
    id = inventaire.id,
    nomProjet = inventaire.nomProjet,
    nomFichier = inventaire.nomFichier,
    date = Instant.ofEpochMilli(inventaire.dateMs),
    lignes = lignes.sortedBy(LigneEntite::rang).map(LigneEntite::versModele),
    remarques = inventaire.remarques.map(RemarqueEntite::versModele),
)

fun LigneEntite.versModele() = Ligne(
    dependance = Dependance(
        nom = nom,
        version = VersionDeclaree(versionTexte, versionReference, versionFixee),
        registre = Registre.valueOf(registre),
        usage = Usage.valueOf(usage),
        publiee = publiee,
    ),
    recherche = reponse.versModele(),
    correction = correctionLicence?.let { Correction(it, correctionNote.orEmpty()) },
)

fun Ligne.versEntite(inventaireId: Long, rang: Int) = LigneEntite(
    inventaireId = inventaireId,
    cle = dependance.cle,
    rang = rang,
    nom = dependance.nom,
    registre = dependance.registre.name,
    usage = dependance.usage.name,
    versionTexte = dependance.version.texte,
    versionReference = dependance.version.reference,
    versionFixee = dependance.version.fixee,
    publiee = dependance.publiee,
    reponse = recherche.versEntite(),
    correctionLicence = correction?.licence,
    correctionNote = correction?.note,
)

fun ReponseEntite.versModele() = LicenceTrouvee(
    etat = EtatRecherche.valueOf(etat),
    textes = textes.map { TexteLicence(it.nom, it.adresse) },
    versionConsultee = versionConsultee,
)

fun LicenceTrouvee.versEntite() = ReponseEntite(
    etat = etat.name,
    textes = textes.map { TexteEntite(it.nom, it.adresse) },
    versionConsultee = versionConsultee,
)

fun RemarqueEntite.versModele(): Remarque =
    if (sdk == null) Remarque.ModuleInterne(nom) else Remarque.FournieAvecSdk(nom, sdk)

fun Remarque.versEntite() = RemarqueEntite(nom, (this as? Remarque.FournieAvecSdk)?.sdk)
