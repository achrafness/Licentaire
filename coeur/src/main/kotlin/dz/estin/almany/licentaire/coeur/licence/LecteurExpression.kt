package dz.estin.almany.licentaire.coeur.licence

import dz.estin.almany.licentaire.coeur.modele.FamilleLicence

/** Le texte n'a pas la forme d'une expression de licence. */
class ExpressionInvalide(message: String) : Exception(message)

/**
 * Lit une expression SPDX et construit son arbre.
 *
 * Trois fonctions s'appellent l'une l'autre, de la priorité la plus faible à la plus forte :
 * [lireOu] demande ses morceaux à [lireEt], qui les demande à [lireElement].
 * C'est cet ordre d'appel qui fait passer `AND` avant `OR` sans aucune règle supplémentaire.
 *
 * La norme écrit les opérateurs en majuscules ; on accepte aussi les minuscules,
 * car les registres contiennent les deux.
 */
class LecteurExpression private constructor(private val mots: List<String>) {
    private var position = 0
    private var profondeur = 0

    private fun lireOu(): ExpressionLicence {
        var resultat = lireEt()
        while (avancerSi(OU)) resultat = ExpressionLicence.Ou(resultat, lireEt())
        return resultat
    }

    private fun lireEt(): ExpressionLicence {
        var resultat = lireElement()
        while (avancerSi(ET)) resultat = ExpressionLicence.Et(resultat, lireElement())
        return resultat
    }

    /** Une parenthèse contient une expression entière : on repart alors de [lireOu]. */
    private fun lireElement(): ExpressionLicence {
        if (avancerSi("(")) {
            if (++profondeur > PROFONDEUR_MAXIMUM) throw ExpressionInvalide("Trop de parenthèses.")
            val interieur = lireOu()
            if (!avancerSi(")")) throw ExpressionInvalide("Parenthèse fermante attendue.")
            profondeur--
            return interieur
        }
        val identifiant = lireIdentifiant()
        val exception = if (avancerSi(AVEC)) lireIdentifiant() else null
        val connue = CatalogueSpdx.parIdentifiant(identifiant)
        return ExpressionLicence.Simple(
            identifiant = connue?.id ?: identifiant,
            familleSansException = connue?.famille ?: FamilleLicence.INCONNUE,
            exception = exception,
        )
    }

    private fun lireIdentifiant(): String {
        val mot = mots.getOrNull(position) ?: throw ExpressionInvalide("Identifiant attendu à la fin.")
        if (mot.uppercase() in MOTS_RESERVES) throw ExpressionInvalide("Identifiant attendu, « $mot » trouvé.")
        position++
        return mot
    }

    private fun avancerSi(attendu: String): Boolean {
        val present = mots.getOrNull(position).equals(attendu, ignoreCase = true)
        if (present) position++
        return present
    }

    companion object {
        private const val OU = "OR"
        private const val ET = "AND"
        private const val AVEC = "WITH"
        private const val PROFONDEUR_MAXIMUM = 50
        private val MOTS_RESERVES = setOf(OU, ET, AVEC, "(", ")")
        private val MOT = Regex("""[()]|[A-Za-z0-9.:+\-]+""")

        /** @throws ExpressionInvalide si le texte n'est pas une expression complète. */
        fun lire(texte: String): ExpressionLicence {
            val mots = decouper(texte)
            val lecteur = LecteurExpression(mots)
            val expression = lecteur.lireOu()
            if (lecteur.position < mots.size) {
                throw ExpressionInvalide("« ${mots[lecteur.position]} » n'est pas à sa place.")
            }
            return expression
        }

        fun lireOuNull(texte: String): ExpressionLicence? = try {
            lire(texte)
        } catch (_: ExpressionInvalide) {
            null
        }

        private fun decouper(texte: String): List<String> {
            val reste = MOT.replace(texte, "").trim()
            if (reste.isNotEmpty()) throw ExpressionInvalide("Caractère inattendu : « ${reste.first()} ».")
            return MOT.findAll(texte).map { it.value }.toList()
        }
    }
}
