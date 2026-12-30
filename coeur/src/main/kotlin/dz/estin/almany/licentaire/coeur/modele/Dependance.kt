package dz.estin.almany.licentaire.coeur.modele

/** Registre public dans lequel une bibliothèque est publiée. */
enum class Registre(val libelle: String) {
    NPM("npm"),
    PUB_DEV("pub.dev"),
}

/** À quoi sert la bibliothèque dans le projet analysé. */
enum class Usage(val libelle: String) {
    EXECUTION("Exécution"),
    DEVELOPPEMENT("Développement"),
}

/**
 * Version écrite dans le fichier du projet.
 *
 * @property texte ce que le développeur a écrit, par exemple `^1.2.0` ; `null` si rien n'est écrit.
 * @property reference version précise à demander au registre, ou `null` pour demander la plus récente.
 * @property fixee vrai si le texte désigne une seule version possible.
 */
data class VersionDeclaree(
    val texte: String?,
    val reference: String?,
    val fixee: Boolean,
) {
    companion object {
        /** Aucune version n'est écrite dans le fichier. */
        val ABSENTE = VersionDeclaree(texte = null, reference = null, fixee = false)
    }
}

/**
 * Une dépendance directe : le projet la nomme lui-même dans son fichier.
 *
 * @property publiee faux si la bibliothèque vient d'un dépôt Git ou d'un serveur privé, donc hors du registre.
 */
data class Dependance(
    val nom: String,
    val version: VersionDeclaree,
    val registre: Registre,
    val usage: Usage,
    val publiee: Boolean = true,
) {
    /** Deux dépendances qui ont la même clé parlent de la même bibliothèque. */
    val cle: String get() = "${registre.name}:$nom"
}
