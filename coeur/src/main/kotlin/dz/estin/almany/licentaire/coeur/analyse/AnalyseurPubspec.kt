package dz.estin.almany.licentaire.coeur.analyse

import dz.estin.almany.licentaire.coeur.modele.Dependance
import dz.estin.almany.licentaire.coeur.modele.Registre
import dz.estin.almany.licentaire.coeur.modele.Usage
import dz.estin.almany.licentaire.coeur.modele.VersionDeclaree
import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import org.snakeyaml.engine.v2.exceptions.YamlEngineException

/** Lit `pubspec.yaml` (projets Dart et Flutter). */
class AnalyseurPubspec : AnalyseurManifeste {

    override val nomFichier = "pubspec.yaml"

    override fun analyser(contenu: String): ResultatAnalyse {
        val racine = lireTable(contenu)
        val remplacements = racine.table("dependency_overrides")
        val remarques = mutableListOf<String>()
        val dependances = SECTIONS.flatMap { (section, usage) ->
            racine.table(section).mapNotNull { (nom, valeur) ->
                // Une version imposée par dependency_overrides remplace celle de la section.
                val source = if (nom in remplacements) remplacements[nom] else valeur
                creer(nom, source, usage, remarques)
            }
        }
        return ResultatAnalyse(
            nomProjet = (racine["name"] as? String)?.takeIf(String::isNotBlank),
            dependances = dependances.distinctBy(Dependance::cle),
            remarques = remarques,
        )
    }

    private fun lireTable(contenu: String): Map<String, Any?> {
        val document = try {
            Load(LoadSettings.builder().setLabel(nomFichier).build()).loadFromString(contenu)
        } catch (e: YamlEngineException) {
            throw ManifesteIllisible("Ce fichier n'est pas un document YAML valide.", e)
        }
        if (document !is Map<*, *>) {
            throw ManifesteIllisible("Un fichier pubspec.yaml doit contenir une liste de champs.")
        }
        return document.enTexte()
    }

    private fun creer(nom: String, source: Any?, usage: Usage, remarques: MutableList<String>): Dependance? {
        if (source !is Map<*, *>) {
            return Dependance(nom, lireVersion(source?.toString()), Registre.PUB_DEV, usage)
        }
        val details = source.enTexte()
        return when {
            "sdk" in details -> {
                remarques += "$nom est fourni avec le SDK ${details["sdk"]} : il n'est pas compté."
                null
            }
            "path" in details -> {
                remarques += "$nom est un module interne du projet : il n'est pas compté."
                null
            }
            "git" in details -> horsRegistre(nom, adresseGit(details["git"]), usage)
            else -> depuisServeur(nom, details, usage)
        }
    }

    /** `hosted` indique un autre serveur, sauf s'il nomme pub.dev lui-même. */
    private fun depuisServeur(nom: String, details: Map<String, Any?>, usage: Usage): Dependance {
        val serveur = when (val hosted = details["hosted"]) {
            is Map<*, *> -> hosted["url"]?.toString()
            else -> hosted?.toString()
        }
        val vraiNom = (details["hosted"] as? Map<*, *>)?.get("name")?.toString() ?: nom
        return if (serveur == null || SERVEURS_PUBLICS.any { serveur.startsWith(it) }) {
            Dependance(vraiNom, lireVersion(details["version"]?.toString()), Registre.PUB_DEV, usage)
        } else {
            horsRegistre(nom, serveur, usage)
        }
    }

    private fun adresseGit(git: Any?): String =
        ((git as? Map<*, *>)?.get("url") ?: git)?.toString() ?: "dépôt Git"

    private fun horsRegistre(nom: String, adresse: String, usage: Usage): Dependance {
        val version = VersionDeclaree(adresse, reference = null, fixee = false)
        return Dependance(nom, version, Registre.PUB_DEV, usage, publiee = false)
    }

    private fun Map<String, Any?>.table(cle: String): Map<String, Any?> =
        (this[cle] as? Map<*, *>)?.enTexte().orEmpty()

    private fun Map<*, *>.enTexte(): Map<String, Any?> = entries.associate { (cle, valeur) -> cle.toString() to valeur }

    private companion object {
        val SECTIONS = listOf(
            "dependencies" to Usage.EXECUTION,
            "dev_dependencies" to Usage.DEVELOPPEMENT,
        )
        val SERVEURS_PUBLICS = listOf("https://pub.dev", "https://pub.dartlang.org")
    }
}
