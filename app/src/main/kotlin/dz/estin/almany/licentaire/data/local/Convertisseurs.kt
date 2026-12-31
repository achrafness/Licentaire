package dz.estin.almany.licentaire.data.local

import androidx.room.TypeConverter
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonArray

/** Texte de licence tel que le registre l'a donné. */
@Serializable
data class TexteEntite(val nom: String?, val adresse: String?)

/** Dépendance laissée de côté. Sans [sdk], c'est un module interne du projet. */
@Serializable
data class RemarqueEntite(val nom: String, val sdk: String? = null)

/** SQLite n'a pas de type « liste » : les petites listes sont rangées en JSON dans une colonne de texte. */
class Convertisseurs {
    @TypeConverter
    fun ecrireTextes(textes: List<TexteEntite>): String = Json.encodeToString(textes)

    @TypeConverter
    fun lireTextes(json: String): List<TexteEntite> = Json.decodeFromString(json)

    @TypeConverter
    fun ecrireRemarques(remarques: List<RemarqueEntite>): String = Json.encodeToString(remarques)

    /** Avant la version 1.2, la colonne contenait des phrases en français : elles sont laissées de côté. */
    @TypeConverter
    fun lireRemarques(json: String): List<RemarqueEntite> =
        Json.parseToJsonElement(json).jsonArray.filterIsInstance<JsonObject>().map(Json::decodeFromJsonElement)
}
