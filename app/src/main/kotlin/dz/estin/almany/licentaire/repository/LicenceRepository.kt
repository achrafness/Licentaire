package dz.estin.almany.licentaire.repository

import dz.estin.almany.licentaire.coeur.inventaire.EtatRecherche
import dz.estin.almany.licentaire.coeur.inventaire.LicenceTrouvee
import dz.estin.almany.licentaire.coeur.modele.Dependance
import dz.estin.almany.licentaire.data.local.LicenceConnueDao
import dz.estin.almany.licentaire.data.local.LicenceConnueEntite
import dz.estin.almany.licentaire.data.local.versEntite
import dz.estin.almany.licentaire.data.local.versModele
import dz.estin.almany.licentaire.data.remote.SourceLicences
import java.time.Clock
import java.time.Duration

/**
 * Donne la licence d'une bibliothèque : d'abord dans la mémoire du téléphone, sinon dans le registre.
 *
 * Seules les licences trouvées sont gardées. Une absence ou une panne est redemandée à chaque fois,
 * car l'éditeur a pu corriger son paquet, ou le réseau être revenu.
 */
class LicenceRepository(
    private val source: SourceLicences,
    private val memoire: LicenceConnueDao,
    private val horloge: Clock = Clock.systemUTC(),
) {
    /** @param redemander vrai pour ignorer la mémoire, par exemple pendant la veille. */
    suspend fun chercher(dependance: Dependance, redemander: Boolean = false): LicenceTrouvee {
        if (!redemander) lireMemoire(dependance)?.let { return it }
        val trouvee = source.chercher(dependance)
        if (trouvee.etat == EtatRecherche.DECLAREE) {
            memoire.enregistrer(LicenceConnueEntite(cle(dependance), horloge.millis(), trouvee.versEntite()))
        }
        return trouvee
    }

    private suspend fun lireMemoire(dependance: Dependance): LicenceTrouvee? {
        val connue = memoire.lire(cle(dependance)) ?: return null
        // Une version publiée ne change plus. Sans version précise, « la plus récente » vieillit.
        val age = horloge.millis() - connue.dateMs
        val valable = dependance.version.reference != null || age < DUREE_SANS_VERSION.toMillis()
        return connue.reponse.versModele().takeIf { valable }
    }

    private fun cle(dependance: Dependance) = "${dependance.cle}@${dependance.version.reference ?: "derniere"}"

    private companion object {
        val DUREE_SANS_VERSION: Duration = Duration.ofDays(1)
    }
}
