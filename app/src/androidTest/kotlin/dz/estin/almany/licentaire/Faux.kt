package dz.estin.almany.licentaire

import dz.estin.almany.licentaire.coeur.inventaire.EtatRecherche
import dz.estin.almany.licentaire.coeur.inventaire.LicenceTrouvee
import dz.estin.almany.licentaire.coeur.licence.TexteLicence
import dz.estin.almany.licentaire.coeur.modele.Dependance
import dz.estin.almany.licentaire.data.remote.SourceLicences

/** Registre de remplacement : les licences sont dans une table, et on peut couper le réseau. */
class FausseSource(vararg licences: Pair<String, String?>) : SourceLicences {
    val licences = licences.toMap().toMutableMap()
    val demandes = mutableListOf<String>()
    var reseauCoupe = false

    override suspend fun chercher(dependance: Dependance): LicenceTrouvee {
        demandes += dependance.nom
        return when {
            reseauCoupe -> LicenceTrouvee(EtatRecherche.INDISPONIBLE)
            !dependance.publiee -> LicenceTrouvee(EtatRecherche.HORS_REGISTRE)
            dependance.nom !in licences -> LicenceTrouvee(EtatRecherche.INTROUVABLE)
            else -> LicenceTrouvee.depuis(
                listOfNotNull(licences[dependance.nom]?.let { TexteLicence(it) }),
                dependance.version.reference,
            )
        }
    }
}
