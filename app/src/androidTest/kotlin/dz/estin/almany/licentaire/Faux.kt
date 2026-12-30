package dz.estin.almany.licentaire

import android.net.Uri
import dz.estin.almany.licentaire.coeur.inventaire.EtatRecherche
import dz.estin.almany.licentaire.coeur.inventaire.LicenceTrouvee
import dz.estin.almany.licentaire.coeur.licence.TexteLicence
import dz.estin.almany.licentaire.coeur.modele.Dependance
import dz.estin.almany.licentaire.data.fichiers.DocumentInaccessible
import dz.estin.almany.licentaire.data.fichiers.DocumentLu
import dz.estin.almany.licentaire.data.fichiers.DocumentTrouve
import dz.estin.almany.licentaire.data.fichiers.Documents
import dz.estin.almany.licentaire.data.remote.SourceLicences

/** Registre de remplacement : les licences sont dans une table, et on peut couper le réseau. */
class FausseSource(vararg licences: Pair<String, String?>) : SourceLicences {
    val licences = licences.toMap().toMutableMap()
    val demandes = mutableListOf<String>()
    var reseauCoupe = false

    /** Faux pour imiter pub.dev, qui répond toujours sur la dernière version sans la nommer. */
    var donnerVersion = true

    override suspend fun chercher(dependance: Dependance): LicenceTrouvee {
        demandes += dependance.nom
        return when {
            reseauCoupe -> LicenceTrouvee(EtatRecherche.INDISPONIBLE)
            !dependance.publiee -> LicenceTrouvee(EtatRecherche.HORS_REGISTRE)
            dependance.nom !in licences -> LicenceTrouvee(EtatRecherche.INTROUVABLE)
            else -> LicenceTrouvee.depuis(
                listOfNotNull(licences[dependance.nom]?.let { TexteLicence(it) }),
                dependance.version.reference.takeIf { donnerVersion },
            )
        }
    }
}

/** Sélecteur de fichiers de remplacement. Une adresse absente se comporte comme un fichier illisible. */
class FauxDocuments : Documents {
    val fichiers = mutableMapOf<Uri, DocumentLu>()
    val dossiers = mutableMapOf<Uri, List<DocumentTrouve>>()
    val ecrits = mutableMapOf<Uri, String>()
    var refuserEcriture = false

    override suspend fun lire(uri: Uri): DocumentLu =
        fichiers[uri] ?: throw DocumentInaccessible(DocumentInaccessible.Raison.ILLISIBLE)

    override suspend fun chercher(dossier: Uri): List<DocumentTrouve> = dossiers[dossier].orEmpty()

    override suspend fun ecrire(uri: Uri, texte: String) {
        if (refuserEcriture) throw DocumentInaccessible(DocumentInaccessible.Raison.ECRITURE_IMPOSSIBLE)
        ecrits[uri] = texte
    }
}
