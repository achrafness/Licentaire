package dz.estin.almany.licentaire.coeur.analyse

import dz.estin.almany.licentaire.coeur.modele.Dependance
import dz.estin.almany.licentaire.coeur.modele.Registre
import dz.estin.almany.licentaire.coeur.modele.Usage
import dz.estin.almany.licentaire.coeur.modele.VersionDeclaree
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/** Lit `package.json` (projets JavaScript et TypeScript). */
class AnalyseurPackageJson : AnalyseurManifeste {

    override val nomFichier = "package.json"

    override fun analyser(contenu: String): ResultatAnalyse {
        val racine = lireObjet(contenu)
        val remarques = mutableListOf<String>()
        val dependances = SECTIONS.flatMap { (section, usage) ->
            (racine[section] as? JsonObject).orEmpty().mapNotNull { (nom, valeur) ->
                val texte = (valeur as? JsonPrimitive)?.contentOrNull.orEmpty().trim()
                if (PREFIXES_INTERNES.any(texte::startsWith)) {
                    remarques += "$nom est un module interne du projet : il n'est pas compté."
                    null
                } else {
                    creer(nom, texte, usage)
                }
            }
        }
        // Une bibliothèque peut être dans deux sections : la première, la plus importante, est gardée.
        return ResultatAnalyse(
            nomProjet = (racine["name"] as? JsonPrimitive)?.contentOrNull?.takeIf(String::isNotBlank),
            dependances = dependances.distinctBy(Dependance::cle),
            remarques = remarques,
        )
    }

    private fun lireObjet(contenu: String): JsonObject {
        val element = try {
            Json.parseToJsonElement(contenu.removePrefix(MARQUE_UTF8))
        } catch (e: SerializationException) {
            throw ManifesteIllisible("Ce fichier n'est pas un document JSON valide.", e)
        }
        return element as? JsonObject
            ?: throw ManifesteIllisible("Un fichier package.json doit contenir un objet JSON.")
    }

    private fun creer(nom: String, texte: String, usage: Usage): Dependance {
        // Un alias s'écrit "npm:vrai-nom@1.0.0" : c'est la vraie bibliothèque qui compte.
        if (texte.startsWith(PREFIXE_ALIAS)) {
            val cible = texte.removePrefix(PREFIXE_ALIAS)
            val arobase = cible.lastIndexOf('@')
            // Un nom peut commencer par @ : "@portee/nom". Ce premier @ n'annonce pas une version.
            return if (arobase > 0) {
                Dependance(cible.substring(0, arobase), lireVersion(cible.substring(arobase + 1)), Registre.NPM, usage)
            } else {
                Dependance(cible, VersionDeclaree.ABSENTE, Registre.NPM, usage)
            }
        }
        // `git+https://…`, `https://…`, `github:a/b` ou la forme courte `utilisateur/depot`.
        val horsRegistre = '/' in texte || texte.startsWith("github:")
        val version = if (horsRegistre) VersionDeclaree(texte, reference = null, fixee = false) else lireVersion(texte)
        return Dependance(nom, version, Registre.NPM, usage, publiee = !horsRegistre)
    }

    private companion object {
        const val MARQUE_UTF8 = "\uFEFF"
        const val PREFIXE_ALIAS = "npm:"
        val PREFIXES_INTERNES = listOf("file:", "link:", "workspace:", "portal:")
        val SECTIONS = listOf(
            "dependencies" to Usage.EXECUTION,
            "optionalDependencies" to Usage.EXECUTION,
            "peerDependencies" to Usage.EXECUTION,
            "devDependencies" to Usage.DEVELOPPEMENT,
        )
    }
}
