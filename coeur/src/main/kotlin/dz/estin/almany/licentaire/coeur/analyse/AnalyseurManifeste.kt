package dz.estin.almany.licentaire.coeur.analyse

import dz.estin.almany.licentaire.coeur.modele.Dependance

/**
 * Ce qu'un analyseur a compris d'un fichier.
 *
 * @property nomProjet nom écrit dans le fichier, pour le proposer à l'utilisateur.
 * @property remarques ce qui a été laissé de côté, et pourquoi.
 */
data class ResultatAnalyse(
    val nomProjet: String?,
    val dependances: List<Dependance>,
    val remarques: List<Remarque> = emptyList(),
)

/** Dépendance écrite dans le fichier, mais qui ne vient d'aucun registre : elle n'est pas comptée. */
sealed interface Remarque {
    val nom: String

    /** Un module du projet lui-même, désigné par un chemin. */
    data class ModuleInterne(override val nom: String) : Remarque

    /** Une bibliothèque livrée avec un SDK, par exemple `flutter`. */
    data class FournieAvecSdk(override val nom: String, val sdk: String) : Remarque
}

/** Lit un format de fichier de dépendances. Il existe une implémentation par format. */
interface AnalyseurManifeste {
    val nomFichier: String

    /**
     * Extrait les dépendances directes.
     *
     * @throws ManifesteIllisible si le texte n'est pas dans le format annoncé par son nom.
     */
    fun analyser(contenu: String): ResultatAnalyse
}

/** Le fichier porte le bon nom, mais son contenu n'a pas la forme attendue. */
class ManifesteIllisible(val defaut: Defaut, cause: Throwable? = null) : Exception(defaut.name, cause) {
    enum class Defaut {
        JSON_INVALIDE,

        /** Du JSON correct, mais pas un objet. */
        OBJET_JSON_ATTENDU,
        YAML_INVALIDE,

        /** Du YAML correct, mais pas une liste de champs. */
        CHAMPS_YAML_ATTENDUS,
    }
}

/** Formats que l'application sait lire. */
object Analyseurs {
    private val TOUS = listOf(AnalyseurPackageJson(), AnalyseurPubspec())

    val nomsAcceptes: List<String> = TOUS.map(AnalyseurManifeste::nomFichier)

    /**
     * Analyseur qui correspond au nom du fichier, ou `null` si le format n'est pas pris en charge.
     *
     * Un téléphone renomme parfois un fichier reçu deux fois : `package (1).json` est accepté.
     */
    fun pour(nomFichier: String): AnalyseurManifeste? {
        val sansNumero = nomFichier.trim().replace(NUMERO_DE_COPIE, "$1")
        return TOUS.firstOrNull { it.nomFichier.equals(sansNumero, ignoreCase = true) }
    }

    private val NUMERO_DE_COPIE = Regex("""\s*\(\d+\)(\.[A-Za-z]+)$""")
}
