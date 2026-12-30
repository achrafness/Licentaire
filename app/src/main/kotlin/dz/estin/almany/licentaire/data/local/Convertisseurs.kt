package dz.estin.almany.licentaire.data.local

import androidx.room.TypeConverter
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Texte de licence tel que le registre l'a donné. */
@Serializable
data class TexteEntite(val nom: String?, val adresse: String?)

/** SQLite n'a pas de type « liste » : les petites listes sont rangées en JSON dans une colonne de texte. */
class Convertisseurs {
    @TypeConverter
    fun ecrireTextes(textes: List<TexteEntite>): String = Json.encodeToString(textes)

    @TypeConverter
    fun lireTextes(json: String): List<TexteEntite> = Json.decodeFromString(json)

    @TypeConverter
    fun ecrireListe(liste: List<String>): String = Json.encodeToString(liste)

    @TypeConverter
    fun lireListe(json: String): List<String> = Json.decodeFromString(json)
}
