package dz.estin.almany.licentaire.coeur.licence

import dz.estin.almany.licentaire.coeur.modele.FamilleLicence

/** Ce qu'un registre déclare : un nom, une adresse, ou les deux. */
data class TexteLicence(val nom: String?, val adresse: String? = null)

/** Degré de confiance dans l'identifiant trouvé. */
enum class Certitude(val libelle: String) {
    /** Le texte est déjà un identifiant SPDX ou le nom officiel de la licence. */
    EXACTE("Identifiant déclaré"),

    /** L'identifiant est déduit d'un texte libre ou d'une adresse. */
    DEDUITE("Identifiant déduit du texte"),

    /** On connaît la famille, mais pas la version ou la variante. */
    PARTIELLE("Variante non précisée"),

    INCONNUE("Non reconnue"),
}

data class LicenceNormalisee(val expression: ExpressionLicence, val certitude: Certitude) {
    val famille: FamilleLicence get() = expression.famille
}

/**
 * Ramène les textes déclarés dans les registres à des identifiants SPDX.
 *
 * On essaie du plus sûr au moins sûr : expression SPDX, nom officiel, plusieurs licences au choix,
 * règles sur le texte, puis adresse. Le premier essai qui réussit donne le résultat.
 */
object NormaliseurLicence {

    /** Les anciens paquets npm déclarent une liste de licences : npm précise qu'elles sont au choix. */
    fun normaliserAuChoix(textes: List<TexteLicence>): LicenceNormalisee? =
        textes.mapNotNull(::normaliser)
            .distinctBy { it.expression }
            .reduceOrNull(::auChoix)

    fun normaliser(texte: TexteLicence): LicenceNormalisee? {
        val nom = texte.nom?.trim().orEmpty()
        if (nom.isEmpty() && texte.adresse.isNullOrBlank()) return null
        return expressionConnue(nom)
            ?: nomOfficiel(nom)
            ?: textesAuChoix(nom)
            ?: ReglesTexte.appliquer(nom)
            ?: ReglesTexte.appliquerAdresse(texte.adresse ?: nom)
            ?: inconnue(nom.ifEmpty { texte.adresse.orEmpty() })
    }

    private fun auChoix(a: LicenceNormalisee, b: LicenceNormalisee) = LicenceNormalisee(
        expression = ExpressionLicence.Ou(a.expression, b.expression),
        certitude = maxOf(a.certitude, b.certitude),
    )

    private fun expressionConnue(texte: String): LicenceNormalisee? {
        val expression = LecteurExpression.lireOuNull(texte) ?: return null
        // `MIT OR LicenseRef-Interne` reste lisible : au moins une licence est connue.
        return if (expression.contientUneLicenceConnue()) LicenceNormalisee(expression, Certitude.EXACTE) else null
    }

    private fun ExpressionLicence.contientUneLicenceConnue(): Boolean = when (this) {
        is ExpressionLicence.Simple -> familleSansException != FamilleLicence.INCONNUE
        is ExpressionLicence.Et -> gauche.contientUneLicenceConnue() || droite.contientUneLicenceConnue()
        is ExpressionLicence.Ou -> gauche.contientUneLicenceConnue() || droite.contientUneLicenceConnue()
    }

    private fun nomOfficiel(texte: String): LicenceNormalisee? = CatalogueSpdx.parNom(texte)?.let {
        LicenceNormalisee(ExpressionLicence.Simple(it.id, it.famille), Certitude.EXACTE)
    }

    /** « MIT or Apache 2.0 », « BSD / GPL ». On ne coupe pas « GPL v2 or later », qui est une seule licence. */
    private fun textesAuChoix(texte: String): LicenceNormalisee? {
        if (texte.length > LONGUEUR_MAXIMUM_NOM || OU_PLUS_RECENTE.containsMatchIn(texte) || "://" in texte) return null
        val morceaux = SEPARATEUR_CHOIX.split(texte).filter(String::isNotBlank)
        if (morceaux.size < 2) return null
        val licences = morceaux.map { expressionConnue(it.trim()) ?: ReglesTexte.appliquer(it) ?: return null }
        return licences.reduce(::auChoix).copy(certitude = Certitude.DEDUITE)
    }

    private fun inconnue(texte: String) = LicenceNormalisee(
        ExpressionLicence.Simple(texte.lineSequence().first().take(LONGUEUR_AFFICHEE), FamilleLicence.INCONNUE),
        Certitude.INCONNUE,
    )

    private const val LONGUEUR_MAXIMUM_NOM = 200
    private const val LONGUEUR_AFFICHEE = 80
    private val SEPARATEUR_CHOIX = Regex("""\s+(?:or|ou)\s+|\s*/\s*|\s*;\s*""", RegexOption.IGNORE_CASE)
    internal val OU_PLUS_RECENTE =
        Regex("""or[ -](?:any[ -])?(?:later|newer)|ou ult[ée]rieure|\d\+|>=""", RegexOption.IGNORE_CASE)
}
