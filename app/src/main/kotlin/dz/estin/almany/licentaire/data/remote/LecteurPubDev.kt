package dz.estin.almany.licentaire.data.remote

import dz.estin.almany.licentaire.coeur.inventaire.LicenceTrouvee
import dz.estin.almany.licentaire.coeur.licence.TexteLicence
import dz.estin.almany.licentaire.coeur.modele.Dependance

/**
 * Lit la licence d'une bibliothèque pub.dev.
 *
 * pub.dev n'a pas de champ « licence » : il analyse le fichier LICENSE du paquet et pose des étiquettes.
 * L'analyse porte sur la dernière version publiée, pas sur la version écrite dans le projet.
 */
class LecteurPubDev(private val service: ServicePubDev) {

    suspend fun chercher(dependance: Dependance): LicenceTrouvee {
        val licences = service.analyse(dependance.nom).tags.orEmpty()
            .filter { it.startsWith(PREFIXE) }
            .map { it.removePrefix(PREFIXE) }
            .filterNot(ETIQUETTES_SANS_LICENCE::contains)
        // Plusieurs licences trouvées dans le même fichier s'appliquent ensemble : un seul texte, avec AND.
        val expression = licences.joinToString(" AND ").ifEmpty { null }
        return LicenceTrouvee.depuis(listOfNotNull(expression?.let { TexteLicence(it) }))
    }

    private companion object {
        const val PREFIXE = "license:"

        /** Ces étiquettes qualifient la licence sans la nommer, ou disent qu'elle n'est pas reconnue. */
        val ETIQUETTES_SANS_LICENCE = setOf("fsf-libre", "osi-approved", "unknown", "pending")
    }
}
