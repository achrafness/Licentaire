package dz.estin.almany.licentaire.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import retrofit2.http.GET
import retrofit2.http.Path

/** Registre npm. Documentation : https://github.com/npm/registry/blob/main/docs/REGISTRY-API.md */
interface ServiceNpm {

    /**
     * Métadonnées d'une version. [version] peut aussi être `latest`.
     *
     * Retrofit écrit la barre oblique de `@portee/nom` sous la forme `%2F`, comme npm le demande.
     */
    @GET("{nom}/{version}")
    suspend fun version(@Path("nom") nom: String, @Path("version") version: String): PaquetNpm

    companion object {
        const val ADRESSE = "https://registry.npmjs.org/"
        const val DERNIERE_VERSION = "latest"
    }
}

/**
 * Champs utiles d'une réponse npm.
 *
 * `license` est en général un texte, mais d'anciens paquets y mettent un objet `{type, url}`,
 * ou une liste dans `licenses` : on garde donc l'élément JSON brut.
 */
@Serializable
data class PaquetNpm(
    val version: String? = null,
    @SerialName("license") val licence: JsonElement? = null,
    @SerialName("licenses") val licences: JsonElement? = null,
)
