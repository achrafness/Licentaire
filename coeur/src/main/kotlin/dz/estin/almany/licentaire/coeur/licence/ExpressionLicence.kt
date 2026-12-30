package dz.estin.almany.licentaire.coeur.licence

import dz.estin.almany.licentaire.coeur.modele.FamilleLicence

/**
 * Une licence, ou plusieurs licences reliées par `AND` et `OR`.
 *
 * L'expression forme un arbre : `(MIT OR GPL-3.0-only) AND Apache-2.0` est un [Et] dont la branche
 * gauche est un [Ou]. Chaque nœud sait calculer sa famille à partir de celle de ses branches.
 */
sealed interface ExpressionLicence {
    val famille: FamilleLicence

    /** L'expression écrite dans la forme SPDX. */
    val ecriture: String

    /** Licences à respecter si l'on prend, à chaque `OR`, le côté le moins contraignant. */
    fun licencesARespecter(): List<Simple>

    data class Simple(
        val identifiant: String,
        val familleSansException: FamilleLicence,
        val exception: String? = null,
    ) : ExpressionLicence {

        /** Une exception de liaison ramène un copyleft fort à un copyleft faible. */
        override val famille: FamilleLicence
            get() {
                val allegee = exception != null && CatalogueSpdx.estExceptionDeLiaison(exception)
                return if (allegee && familleSansException == FamilleLicence.COPYLEFT_FORT) {
                    FamilleLicence.COPYLEFT_FAIBLE
                } else {
                    familleSansException
                }
            }

        override val ecriture: String
            get() = if (exception == null) identifiant else "$identifiant WITH $exception"

        override fun licencesARespecter() = listOf(this)
    }

    /** Les deux licences s'appliquent en même temps : la plus contraignante décide. */
    data class Et(val gauche: ExpressionLicence, val droite: ExpressionLicence) : ExpressionLicence {
        override val famille: FamilleLicence get() = maxOf(gauche.famille, droite.famille, PAR_NIVEAU)

        override val ecriture: String get() = "${gauche.entreParenthesesSiOu()} AND ${droite.entreParenthesesSiOu()}"

        override fun licencesARespecter() =
            (gauche.licencesARespecter() + droite.licencesARespecter()).distinct()

        private fun ExpressionLicence.entreParenthesesSiOu() = if (this is Ou) "($ecriture)" else ecriture
    }

    /** On choisit l'une des deux licences : la moins contraignante est possible. */
    data class Ou(val gauche: ExpressionLicence, val droite: ExpressionLicence) : ExpressionLicence {
        override val famille: FamilleLicence get() = minOf(gauche.famille, droite.famille, PAR_NIVEAU)

        override val ecriture: String get() = "${gauche.ecriture} OR ${droite.ecriture}"

        override fun licencesARespecter(): List<Simple> {
            val choix = if (gauche.famille.niveau <= droite.famille.niveau) gauche else droite
            return choix.licencesARespecter()
        }
    }

    private companion object {
        val PAR_NIVEAU = compareBy<FamilleLicence> { it.niveau }
    }
}
