package dz.estin.almany.licentaire.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Path

/** Registre pub.dev. Documentation : https://pub.dev/help/api */
interface ServicePubDev {

    /** Résultat de l'analyse que pub.dev fait de la dernière version publiée. */
    @GET("api/packages/{nom}/score")
    suspend fun analyse(@Path("nom") nom: String): AnalysePubDev

    companion object {
        const val ADRESSE = "https://pub.dev/"
    }
}

/** Les licences sont dans les étiquettes, sous la forme `license:bsd-3-clause`. */
@Serializable
data class AnalysePubDev(val tags: List<String>? = null)
