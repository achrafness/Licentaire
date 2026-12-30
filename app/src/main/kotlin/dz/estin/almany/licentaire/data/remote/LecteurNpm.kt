package dz.estin.almany.licentaire.data.remote

import dz.estin.almany.licentaire.coeur.inventaire.LicenceTrouvee
import dz.estin.almany.licentaire.coeur.licence.TexteLicence
import dz.estin.almany.licentaire.coeur.modele.Dependance
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import retrofit2.HttpException

/** Lit la licence d'une bibliothèque npm. */
class LecteurNpm(private val service: ServiceNpm) {

    suspend fun chercher(dependance: Dependance): LicenceTrouvee {
        val paquet = lirePaquet(dependance)
        return LicenceTrouvee.depuis(textes(paquet.licence) + textes(paquet.licences), paquet.version)
    }

    /** Si la version écrite n'existe pas (la borne `^2.0.0`, par exemple), on lit la plus récente. */
    private suspend fun lirePaquet(dependance: Dependance): PaquetNpm {
        val reference = dependance.version.reference
            ?: return service.version(dependance.nom, ServiceNpm.DERNIERE_VERSION)
        return try {
            service.version(dependance.nom, reference)
        } catch (e: HttpException) {
            if (!e.estIntrouvable) throw e
            service.version(dependance.nom, ServiceNpm.DERNIERE_VERSION)
        }
    }

    /** `"MIT"`, `{"type":"MIT","url":"…"}`, ou une liste de l'un ou de l'autre. */
    private fun textes(element: JsonElement?): List<TexteLicence> = when (element) {
        null, JsonNull -> emptyList()
        is JsonPrimitive -> listOfNotNull(element.texteOuNull()?.let { TexteLicence(it) })
        is JsonArray -> element.flatMap(::textes)
        is JsonObject -> {
            val nom = (element["type"] ?: element["name"]).texteOuNull()
            val adresse = element["url"].texteOuNull()
            if (nom == null && adresse == null) emptyList() else listOf(TexteLicence(nom, adresse))
        }
    }

    private fun JsonElement?.texteOuNull(): String? =
        (this as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf(String::isNotEmpty)
}
