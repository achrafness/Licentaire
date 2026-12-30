package dz.estin.almany.licentaire.coeur.analyse

import dz.estin.almany.licentaire.coeur.modele.VersionDeclaree

/** Une version complète : trois nombres, puis un suffixe facultatif (`2.0.0-beta.1`, `1.0.0+3`). */
private const val COMPLETE = """\d+\.\d+\.\d+(?:[-+][0-9A-Za-z.+-]+)?"""
private val VERSION_FIXEE = Regex("""[=v\s]*($COMPLETE)""")
private val BORNE_BASSE = Regex("""^(?:\^|~|>=)\s*v?($COMPLETE)""")
private val SANS_CONTRAINTE = setOf("", "*", "x", "any", "latest")

/**
 * Comprend une version de `package.json` ou de `pubspec.yaml`. Les deux suivent les mêmes règles :
 * `1.2.3` est une version fixée ; `^1.2.3` en accepte plusieurs, mais `1.2.3` est une bonne version
 * à demander au registre, car le développeur est parti de celle-là.
 */
internal fun lireVersion(texte: String?): VersionDeclaree {
    val propre = texte?.trim().orEmpty()
    if (propre.lowercase() in SANS_CONTRAINTE) {
        return VersionDeclaree(propre.ifEmpty { null }, reference = null, fixee = false)
    }
    VERSION_FIXEE.matchEntire(propre)?.let {
        return VersionDeclaree(propre, reference = it.groupValues[1], fixee = true)
    }
    val bornee = BORNE_BASSE.find(propre)?.groupValues?.get(1)
    return VersionDeclaree(propre, reference = bornee, fixee = false)
}
