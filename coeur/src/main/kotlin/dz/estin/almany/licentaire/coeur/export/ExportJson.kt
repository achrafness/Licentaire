package dz.estin.almany.licentaire.coeur.export

import dz.estin.almany.licentaire.coeur.inventaire.Inventaire
import dz.estin.almany.licentaire.coeur.inventaire.Ligne
import dz.estin.almany.licentaire.coeur.inventaire.Politique
import dz.estin.almany.licentaire.coeur.inventaire.pointsAVerifier
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/**
 * Écrit un inventaire en JSON.
 *
 * Le champ `version` porte sur la forme du fichier : il augmentera si un champ change de sens,
 * pour qu'un programme qui lit ces fichiers sache à quoi s'attendre.
 */
object ExportJson {
    private const val FORMAT = "licentaire-inventaire"
    private const val VERSION = 1

    private val json = Json { prettyPrint = true }

    fun ecrire(inventaire: Inventaire, politique: Politique): String =
        json.encodeToString(JsonObject.serializer(), document(inventaire, politique)) + "\n"

    /**
     * Nom proposé à l'utilisateur, sans caractère interdit dans un nom de fichier.
     *
     * @param debut premier mot du nom, dans la langue de l'utilisateur.
     */
    fun nomDeFichier(inventaire: Inventaire, debut: String): String {
        val projet = inventaire.nomProjet.lowercase()
            .replace(Regex("""[^\p{L}\p{N}]+"""), "-")
            .trim('-')
            .take(LONGUEUR_NOM)
        return listOf(debut, projet).filter(String::isNotEmpty).joinToString("-", postfix = ".json")
    }

    private fun document(inventaire: Inventaire, politique: Politique) = buildJsonObject {
        put("format", FORMAT)
        put("version", VERSION)
        put("projet", inventaire.nomProjet)
        put("fichier", inventaire.nomFichier)
        put("date", inventaire.date.toString())
        putJsonObject("resume") {
            put("dependances", inventaire.lignes.size)
            put("licencesNonRenseignees", inventaire.nombreNonRenseignees)
            putJsonObject("familles") {
                inventaire.repartition.forEach { (famille, nombre) -> put(famille.name, nombre) }
            }
        }
        putJsonArray("dependances") {
            inventaire.lignes.forEach { ligne -> addJsonObject { ecrireLigne(ligne, politique) } }
        }
    }

    private fun JsonObjectBuilder.ecrireLigne(ligne: Ligne, politique: Politique) {
        val dependance = ligne.dependance
        put("nom", dependance.nom)
        put("registre", dependance.registre.nomPublic)
        put("usage", dependance.usage.name)
        put("versionEcrite", dependance.version.texte)
        put("versionConsultee", ligne.recherche.versionConsultee)
        putJsonObject("licence") {
            put("etat", ligne.recherche.etat.name)
            put("declaree", ligne.recherche.texteDeclare)
            put("spdx", ligne.licence?.expression?.ecriture)
            put("famille", ligne.famille.name)
            put("certitude", ligne.licence?.certitude?.name)
            put("corrigeeParUtilisateur", ligne.correction != null)
            ligne.correction?.let { put("note", it.note) }
        }
        putJsonArray("aVerifier") { ligne.pointsAVerifier(politique).forEach { add(it.name) } }
    }

    private const val LONGUEUR_NOM = 60
}
