package dz.estin.almany.licentaire.data.remote

import dz.estin.almany.licentaire.coeur.inventaire.EtatRecherche
import dz.estin.almany.licentaire.coeur.inventaire.LicenceTrouvee
import dz.estin.almany.licentaire.coeur.modele.Dependance
import dz.estin.almany.licentaire.coeur.modele.Registre
import java.io.IOException
import java.net.HttpURLConnection
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

/** Cherche la licence déclarée d'une bibliothèque. Ne lance jamais d'exception réseau : l'échec est un état. */
interface SourceLicences {
    suspend fun chercher(dependance: Dependance): LicenceTrouvee
}

/** Envoie chaque dépendance au bon registre et traduit les erreurs en états lisibles par l'utilisateur. */
class RegistresPublics(
    private val npm: LecteurNpm,
    private val pubDev: LecteurPubDev,
) : SourceLicences {

    override suspend fun chercher(dependance: Dependance): LicenceTrouvee {
        if (!dependance.publiee) return LicenceTrouvee(EtatRecherche.HORS_REGISTRE)
        return try {
            when (dependance.registre) {
                Registre.NPM -> npm.chercher(dependance)
                Registre.PUB_DEV -> pubDev.chercher(dependance)
            }
        } catch (e: HttpException) {
            LicenceTrouvee(if (e.estIntrouvable) EtatRecherche.INTROUVABLE else EtatRecherche.INDISPONIBLE)
        } catch (_: IOException) {
            LicenceTrouvee(EtatRecherche.INDISPONIBLE)
        } catch (_: SerializationException) {
            // Le registre a répondu autre chose que du JSON, par exemple la page de connexion d'un Wi-Fi public.
            LicenceTrouvee(EtatRecherche.INDISPONIBLE)
        }
    }
}

internal val HttpException.estIntrouvable: Boolean get() = code() == HttpURLConnection.HTTP_NOT_FOUND
