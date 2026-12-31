package dz.estin.almany.licentaire.coeur.export

import dz.estin.almany.licentaire.coeur.inventaire.Correction
import dz.estin.almany.licentaire.coeur.inventaire.Ligne
import dz.estin.almany.licentaire.coeur.inventaire.Politique
import dz.estin.almany.licentaire.coeur.inventaire.inventaire
import dz.estin.almany.licentaire.coeur.inventaire.ligne
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Test

class ExportJsonTest {

    private fun exporter(vararg lignes: Ligne): JsonObject =
        Json.parseToJsonElement(ExportJson.ecrire(inventaire(*lignes), Politique())).jsonObject

    private fun JsonObject.texte(cle: String) = getValue(cle).jsonPrimitive.content

    @Test
    fun `écrit l'en-tête et le résumé`() {
        val document = exporter(ligne("a", "MIT"), ligne("b", null))
        assertEquals("licentaire-inventaire", document.texte("format"))
        assertEquals("2026-12-30T18:00:00Z", document.texte("date"))
        val resume = document.getValue("resume").jsonObject
        assertEquals(2, resume.getValue("dependances").jsonPrimitive.int)
        assertEquals(1, resume.getValue("licencesNonRenseignees").jsonPrimitive.int)
        assertEquals(1, resume.getValue("familles").jsonObject.getValue("PERMISSIVE").jsonPrimitive.int)
    }

    @Test
    fun `une licence non renseignée est écrite null et signalée`() {
        val ligne = exporter(ligne("qs", null)).getValue("dependances").jsonArray.single().jsonObject
        val licence = ligne.getValue("licence").jsonObject
        assertEquals(JsonNull, licence["declaree"])
        assertEquals(JsonNull, licence["spdx"])
        assertEquals("LICENCE_NON_RENSEIGNEE", ligne.getValue("aVerifier").jsonArray.single().jsonPrimitive.content)
    }

    @Test
    fun `une correction reste reconnaissable`() {
        val corrigee = ligne("qs", null).copy(correction = Correction("MIT", "Lu dans \"LICENSE\"\nle 30/12"))
        val ligne = exporter(corrigee).getValue("dependances").jsonArray.single().jsonObject
        val licence = ligne.getValue("licence").jsonObject
        assertEquals(true, licence.getValue("corrigeeParUtilisateur").jsonPrimitive.boolean)
        assertEquals("Lu dans \"LICENSE\"\nle 30/12", licence.texte("note"))
        assertEquals("NON_RENSEIGNEE", licence.texte("etat"))
    }

    @Test
    fun `propose un nom de fichier sans caractère interdit`() {
        val boutique = inventaire(nom = "Ma boutique : été/")
        assertEquals("inventaire-ma-boutique-été.json", ExportJson.nomDeFichier(boutique, debut = "inventaire"))
        assertEquals("inventory-ma-boutique-été.json", ExportJson.nomDeFichier(boutique, debut = "inventory"))
        assertEquals("inventaire.json", ExportJson.nomDeFichier(inventaire(nom = "???"), debut = "inventaire"))
    }
}
